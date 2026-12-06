#!/usr/bin/env bash
set -euo pipefail

APP_ID="io.appfactory.debtthaw"
LOCALES=(en es pt-BR fr de it ja ko zh-CN hi id tr ar)

mkdir -p maestro-artifacts/buttons maestro-artifacts/i18n

echo "Installing Maestro CLI..."
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$HOME/.maestro/bin:$PATH"
maestro --version

APK=$(find app/build/outputs/apk/foss/debug -name "*.apk" | head -n 1)
echo "Installing $APK..."
adb install -r "$APK"

# Suppress background system ANR/crash dialogs (e.g. Pixel Launcher warmup on CI)
# while preserving full logcat output for our strict 0-crash assertion.
adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put secure anr_show_background 0 || true

# Helper to tap a Compose testTag or Android resource-id via uiautomator dump
tap_by_tag() {
  local tag="$1"
  adb shell uiautomator dump /sdcard/uidump.xml >/dev/null 2>&1 || return 1
  local coords
  coords=$(adb shell cat /sdcard/uidump.xml | python3 -c "
import sys, re, xml.etree.ElementTree as ET
raw = sys.stdin.read()
start = raw.find('<hierarchy')
if start == -1:
    sys.exit(1)
root = ET.fromstring(raw[start:])
for node in root.iter('node'):
    if node.attrib.get('resource-id') == sys.argv[1]:
        m = re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', node.attrib.get('bounds', ''))
        if m:
            x = (int(m.group(1)) + int(m.group(3))) // 2
            y = (int(m.group(2)) + int(m.group(4))) // 2
            print(f'{x} {y}')
            sys.exit(0)
sys.exit(1)
" "$tag" 2>/dev/null || true)
  if [ -n "$coords" ]; then
    adb shell input tap $coords
    return 0
  fi
  return 1
}

dismiss_system_anr() {
  tap_by_tag "android:id/aerr_close" || tap_by_tag "android:id/aerr_wait" || true
}

dismiss_system_anr

# Clear logcat buffer before E2E run for strict 0-crash assertion
adb logcat -c

# Start background screen recording (max 180s) for PR visual review
adb shell screenrecord --time-limit 180 /sdcard/maestro-run.mp4 &
REC_PID=$!

MAESTRO_EXIT=0
if [ -d ".maestro" ] && [ -n "$(find .maestro -maxdepth 1 -name '*.yaml' -o -name '*.yml')" ]; then
  maestro test .maestro/ \
    --format junit \
    --output maestro-artifacts/maestro-report.xml \
    --debug-output maestro-artifacts/debug || MAESTRO_EXIT=$?
else
  echo "::error::No .maestro/*.yaml flows found!"
  MAESTRO_EXIT=1
fi

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb shell pkill -2 screenrecord || true
wait "$REC_PID" || true
sleep 2
adb pull /sdcard/maestro-run.mp4 maestro-artifacts/maestro-run.mp4 || true

# Maestro resolves relative takeScreenshot paths against the flow directory (.maestro/) or CWD;
# collect all captured button PNGs into maestro-artifacts/buttons/
find .maestro ~/.maestro -type f -name "*.png" -path "*buttons*" -exec cp -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
find . .maestro -maxdepth 3 -type f -regextype posix-extended -regex ".*/[0-9]{2}_.*\.png" ! -path "./maestro-artifacts/buttons/*" -exec cp -f {} maestro-artifacts/buttons/ \; 2>/dev/null || true
ls -la maestro-artifacts/buttons/ || true

echo "Seeding sample portfolio for 13-language screenshot sweep..."
dismiss_system_anr
adb shell pm clear "$APP_ID" >/dev/null
adb shell cmd locale set-app-locales "$APP_ID" --locales "en"
adb shell am start -W -n "${APP_ID}/.MainActivity" >/dev/null
sleep 3
dismiss_system_anr
tap_by_tag "btn_load_sample" || tap_by_tag "btn_empty_load_sample" || true
sleep 2

echo "Running 13-language real emulator screenshot sweep..."
for LOCALE in "${LOCALES[@]}"; do
  echo "--- Capturing locale: $LOCALE ---"
  adb shell cmd locale set-app-locales "$APP_ID" --locales "$LOCALE"
  adb shell am force-stop "$APP_ID"
  adb shell am start -W -n "${APP_ID}/.MainActivity" >/dev/null
  sleep 2
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_01_home.png"

  adb shell am force-stop "$APP_ID"
  adb shell am start -W -n "${APP_ID}/.MainActivity" --es shortcut_action "plan" >/dev/null
  sleep 2
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_02_plan.png"

  if tap_by_tag "nav_settings"; then
    sleep 1
    adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_03_settings.png"
  fi
done

# Reset app locale back to English
adb shell cmd locale set-app-locales "$APP_ID" --locales "en" || true

# Generate contact sheets using Pillow
python3 -m pip install --quiet pillow || true
python3 - <<'PY'
import glob, math, os
from PIL import Image, ImageDraw, ImageFont

def make_contact_sheet(pattern, out_path, cols=4, thumb_w=360):
    files = sorted(glob.glob(pattern))
    if not files:
        print(f"No files matched {pattern}")
        return
    sample = Image.open(files[0])
    aspect = sample.height / max(sample.width, 1)
    thumb_h = int(thumb_w * aspect)
    pad = 16
    label_h = 28
    rows = math.ceil(len(files) / cols)
    sheet_w = cols * thumb_w + (cols + 1) * pad
    sheet_h = rows * (thumb_h + label_h) + (rows + 1) * pad
    sheet = Image.new("RGB", (sheet_w, sheet_h), (24, 28, 36))
    draw = ImageDraw.Draw(sheet)
    font = ImageFont.load_default()
    for idx, fpath in enumerate(files):
        r, c = divmod(idx, cols)
        x = pad + c * (thumb_w + pad)
        y = pad + r * (thumb_h + label_h + pad)
        img = Image.open(fpath).convert("RGB").resize((thumb_w, thumb_h), Image.Resampling.LANCZOS)
        sheet.paste(img, (x, y))
        draw.text((x + 4, y + thumb_h + 6), os.path.basename(fpath), fill=(240, 244, 248), font=font)
    sheet.save(out_path)
    print(f"Generated contact sheet: {out_path} ({len(files)} images)")

make_contact_sheet("maestro-artifacts/buttons/*.png", "maestro-artifacts/buttons_contact_sheet.png", cols=5)
make_contact_sheet("maestro-artifacts/i18n/*_01_home.png", "maestro-artifacts/i18n_contact_sheet.png", cols=4)
make_contact_sheet("maestro-artifacts/i18n/*_02_plan.png", "maestro-artifacts/i18n_plan_contact_sheet.png", cols=4)
PY

# Capture full logcat and assert zero fatal crashes for our app package
adb logcat -d > maestro-artifacts/logcat.txt || true
if grep -E -B 1 -A 15 "FATAL EXCEPTION|ANR in ${APP_ID}" maestro-artifacts/logcat.txt | grep -q "${APP_ID}"; then
  echo "::error::Logcat 0-crash assertion FAILED for ${APP_ID}!"
  grep -E -B 2 -A 25 "FATAL EXCEPTION|ANR in ${APP_ID}" maestro-artifacts/logcat.txt | head -n 100
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for ${APP_ID} across Maestro flows and 13 locales."

exit $MAESTRO_EXIT
