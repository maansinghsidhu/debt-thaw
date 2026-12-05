# DebtThaw — Complete Button, Control & Feature Audit Matrix

**App ID (FOSS / Debug)**: `io.appfactory.debtthaw` | **App ID (Play)**: `com.debtthaw`  
**Audit Date**: 2026-12-05 | **Branch**: `feat/deep-qa-button-i18n-audit`

## 1. Global Navigation & Top Bar (`AppRoot.kt`, `DebtThawTab.kt`)

| Screen / Host | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| Top App Bar | Tier Status Badge (`OFFLINE` / `PRO`) | `badge_tier` | Opens `SubscriptionScreen` overlay | ✅ Wired (`onOpenSubscription`) |
| Ledger FAB | Add Debt FAB (`+`) | `fab_add_debt` | Opens `AddEditDebtSheet` in create mode (visible on Ledger tab) | ✅ Wired (`onAddDebt`) |
| Bottom Bar | Ledger Tab | `nav_ledger` | Switches active tab to `LedgerScreen` | ✅ Wired (`onSelect`) |
| Bottom Bar | Plan Tab | `nav_plan` | Switches active tab to `PlanScreen` | ✅ Wired (`onSelect`) |
| Bottom Bar | Simulate Tab | `nav_simulator` | Switches active tab to `SimulatorScreen` | ✅ Wired (`onSelect`) |
| Bottom Bar | Settings Tab | `nav_settings` | Switches active tab to `SettingsScreen` | ✅ Wired (`onSelect`) |

---

## 2. Ledger Screen (`LedgerScreen.kt`) & Sheets (`DebtSheets.kt`)

| Screen / Sheet | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| Onboarding Card | Add Debt CTA | `btn_onboarding_add` | Marks onboarding complete & opens `AddEditDebtSheet` | ✅ Wired |
| Onboarding Card | Try Sample CTA | `btn_load_sample` | Inserts 3 offline sample debts in Room & marks onboarding complete | ✅ Wired |
| Empty Ledger Card | Add First Debt CTA | `btn_empty_add_debt` | Opens `AddEditDebtSheet` | ✅ Wired |
| Empty Ledger Card | Load Sample CTA | `btn_empty_load_sample` | Inserts 3 offline sample debts in Room | ✅ Wired |
| Debt Account Card | Log Payment / Paid Off Button | `btn_log_payment_<id>` | Opens `LogPaymentSheet(debt)` (disabled once `currentBalanceCents <= 0`) | ✅ Wired |
| Debt Account Card | Move Priority Up (Pro + Custom) | `btn_move_up_<id>` | Decrements `customOrder` in Room transaction | ✅ Wired + `testTag` added |
| Debt Account Card | Move Priority Down (Pro + Custom) | `btn_move_down_<id>` | Increments `customOrder` in Room transaction | ✅ Wired + `testTag` added |
| Debt Account Card | Edit Debt IconButton | `btn_edit_debt_<id>` | Opens `AddEditDebtSheet(existing = debt)` | ✅ Wired + `testTag` added |
| Debt Account Card | Delete Debt IconButton | `btn_delete_debt_<id>` | Opens `ConfirmDestructiveActionDialog`; confirms `DeleteDebt(id)` | ✅ Wired + `testTag` added |
| `AddEditDebtSheet` | Category FilterChips (7 categories) | `chip_category_<name>` | Selects `DebtCategory` & defaults biweekly flag | ✅ Wired + `testTag` added |
| `AddEditDebtSheet` | Account Name Field | `input_debt_name` | Edits account name | ✅ Wired |
| `AddEditDebtSheet` | Current Balance ($) Field | `input_debt_balance` | Edits principal balance | ✅ Wired |
| `AddEditDebtSheet` | APR (%) Field | `input_debt_apr` | Edits APR in basis points | ✅ Wired |
| `AddEditDebtSheet` | Min Payment ($) Field | `input_debt_min_payment` | Edits monthly minimum | ✅ Wired |
| `AddEditDebtSheet` | Cancel Button | `btn_cancel_debt` | Dismisses sheet without saving | ✅ Wired |
| `AddEditDebtSheet` | Save Debt Button | `btn_save_debt` | Validates fields (`txt_debt_error` on failure), upserts Room debt, posts snackbar | ✅ Wired |
| `LogPaymentSheet` | Payment Amount ($) Field | `input_payment_amount` | Pre-filled with `min(minPayment, balance)`, editable | ✅ Wired |
| `LogPaymentSheet` | Extra Principal Switch | `switch_payment_extra` | Marks payment as extra principal | ✅ Wired + `testTag` added |
| `LogPaymentSheet` | Optional Note Field | `input_payment_note` | Attaches payment note | ✅ Wired + `testTag` added |
| `LogPaymentSheet` | Cancel Button | `btn_cancel_payment` | Dismisses sheet | ✅ Wired + `testTag` added |
| `LogPaymentSheet` | Confirm Payment Button | `btn_confirm_payment` | Validates > 0, inserts `PaymentRecord`, reduces balance in Room tx, updates widget/milestones | ✅ Wired |
| Delete Debt Dialog | Confirm Remove Button | `btn_confirm_destructive` | Deletes debt & payment history from Room | ✅ Wired + `testTag` added |
| Delete Debt Dialog | Cancel Button | `btn_cancel_destructive` | Dismisses dialog without deleting | ✅ Wired + `testTag` added |

---

## 3. Plan Screen (`PlanScreen.kt` & `PayoffHorizonCanvas.kt`)

| Screen / Component | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| Strategy Selector | Snowball Chip | `strategy_snowball` | Sets `PayoffStrategy.SNOWBALL` & recomputes amortization schedule | ✅ Wired |
| Strategy Selector | Avalanche Chip | `strategy_avalanche` | Sets `PayoffStrategy.AVALANCHE` & recomputes amortization schedule | ✅ Wired |
| Strategy Selector | Custom Order Chip | `strategy_custom` | Free: opens `SubscriptionScreen`; Pro: sets `PayoffStrategy.CUSTOM` | ✅ Wired |
| Horizon Chart | Interactive Dual-Curve Canvas | `payoff_horizon_chart` | Tap/horizontal drag scrubs month (`Mo X`, `Plan vs Base`), RTL-mirrored | ✅ Wired + footer overlap fixed |
| Export Bar | PDF Schedule Button | `btn_export_pdf` | Free: opens `SubscriptionScreen`; Pro: renders multi-page `PdfDocument`, opens system Share sheet | ✅ Wired |
| Export Bar | CSV Export Button | `btn_export_csv` | Free: opens `SubscriptionScreen`; Pro: writes CSV via `ExportFormatter`, opens system Share sheet | ✅ Wired |

---

## 4. Simulator Screen (`SimulatorScreen.kt` & `AddWindfallSheet`)

| Screen / Sheet | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| Pro Banner (Free) | Compare Plans & Unlock CTA | `btn_enable_pro_from_sim` | Opens `SubscriptionScreen` | ✅ Wired |
| Extra Payment Card | Extra Monthly Slider | `slider_extra_payment` | Free: opens `SubscriptionScreen`; Pro: snaps $25 steps ($0–$2000/mo) & updates schedule | ✅ Wired |
| Extra Payment Card | Preset Chips (`+100`, `+250`, `+500`, `+1000`) | `chip_extra_<val>` | Free: opens `SubscriptionScreen`; Pro: sets exact monthly boost & updates `txt_extra_monthly_value` | ✅ Wired |
| Bi-Weekly Card | Bi-Weekly Accelerator Switch | `switch_biweekly` | Free: opens `SubscriptionScreen`; Pro: toggles 26 half-payments/year in DataStore & engine | ✅ Wired |
| Windfalls Header | Add Windfall / Unlock Button | `btn_add_windfall` | Free: opens `SubscriptionScreen`; Pro: opens `AddWindfallSheet` | ✅ Wired |
| Windfall Row | Delete Windfall IconButton | `btn_delete_windfall_<id>` | Deletes windfall from Room & updates payoff schedule | ✅ Wired + `testTag` added |
| `AddWindfallSheet` | Label Field | `input_windfall_label` | Edits windfall label (localized default) | ✅ Wired |
| `AddWindfallSheet` | Amount ($) Field | `input_windfall_amount` | Edits windfall amount | ✅ Wired |
| `AddWindfallSheet` | Target Month Field | `input_windfall_month` | Edits month offset (1–360) | ✅ Wired |
| `AddWindfallSheet` | Cancel Button | `btn_cancel_windfall` | Dismisses sheet | ✅ Wired + `testTag` added |
| `AddWindfallSheet` | Add Windfall Button | `btn_save_windfall` | Validates inputs (`txt_windfall_error`), saves to Room, updates schedule | ✅ Wired |
| AI Strategist Card | Generate Strategy Plan / Unlock | `btn_generate_ai_plan` | Free: opens `SubscriptionScreen`; Pro: runs localized `OfflineDebtStrategist` (FOSS) or Gemini/fallback (Play) & renders `txt_ai_headline` | ✅ Fixed: fully localized across 13 locales |
| Refinance Card | Balance ($), New APR %, Fees ($) Inputs | `input_refinance_balance`, `input_refinance_apr`, `input_refinance_fees` | Disabled in Free; editable in Pro, live-updates Monthly Delta, Breakeven & Net Lifetime | ✅ Fixed: added `testTag`s & ellipsis |
| Refinance Card (Free) | Unlock Pro to Customize Button | `btn_unlock_refinance` | Opens `SubscriptionScreen` | ✅ Wired + `testTag` added |

---

## 5. Settings Screen (`SettingsScreen.kt`, `SettingsSections.kt`, `LegalAndAccountDialogs.kt`)

| Section / Dialog | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| Account & Cloud (Play) | Sign In / Create Account | `btn_open_auth` | Opens `AuthScreen` (hidden in FOSS offline card) | ✅ Wired |
| Account & Cloud (Play) | Online Privacy Policy / Deletion Portal | `btn_account_privacy_web`, `btn_account_deletion_portal` | Opens hosted HTTPS URLs | ✅ Wired |
| Account & Cloud (Play Signed-In) | Sync Now / Restore Cloud | `btn_sync_now`, `btn_restore_cloud` | Syncs/restores encrypted Firestore snapshot | ✅ Wired |
| Account & Cloud (Play Signed-In) | Log Out / Delete Account | `btn_logout` -> `btn_confirm_logout`, `btn_delete_account` -> `btn_delete_account_step1` -> `btn_confirm_delete_account` | Signs out or executes 2-step + reauth cloud account deletion | ✅ Wired |
| Plan Management | Compare Plans / Manage Plan CTA | `btn_open_subscription` | Opens `SubscriptionScreen` | ✅ Wired |
| App Preferences | Theme Chips (`System`, `Frost Light`, `Fjord Dark`) | `chip_theme_system`, `chip_theme_light`, `chip_theme_dark` | Persists `ThemeMode` in DataStore & updates `MainActivity` theme | ✅ Wired + `testTag` added |
| App Preferences | Default Strategy Chips | `chip_settings_strategy_snowball`, `..._avalanche`, `..._custom` | Persists default `PayoffStrategy` (Custom gated to Pro) | ✅ Wired + `testTag` added |
| App Preferences | Material You Dynamic Color Switch | `switch_dynamic_color` | Persists `dynamicColorEnabled` in DataStore & updates theme | ✅ Wired |
| App Preferences | Tactile Scrub Haptics Switch | `switch_haptics` | Persists `hapticsEnabled` in DataStore | ✅ Wired |
| Language Card | Language Picker Row | `card_language_picker` | Opens `LanguagePickerDialog` (`dialog_language_picker`) | ✅ Wired |
| Language Dialog | System Default + 13 Locale Options | `lang_option_<tag>` | Sets per-app locale via `LocaleManager` (API 33+) or `recreate()`, syncs `Locale.setDefault` | ✅ Fixed: added `testTagsAsResourceId` & tags |
| Language Dialog | Cancel Button | `btn_cancel_language` | Closes language picker | ✅ Wired + `testTag` added |
| Data & Privacy | Vault Passphrase Input | `input_vault_passphrase` | Masked passphrase input (enabled in Pro) | ✅ Wired |
| Data & Privacy | Encrypt & Export / Unlock Pro | `btn_encrypted_backup` | Free: opens `SubscriptionScreen`; Pro (>=6 chars): AES-256-GCM encrypts `.dtvault`, triggers Share | ✅ Wired |
| Data & Privacy | Paste Backup Envelope (Pro) | `input_vault_restore_payload` | Optional pasted `DT1:...` envelope | ✅ Wired + `testTag` added |
| Data & Privacy | Restore Encrypted Backup | `btn_encrypted_restore` | Decrypts `restorePayload` or `lastBackup` & restores Room DB | ✅ Wired |
| Data & Privacy | Clear Cache Button | `btn_clear_cache` | Opens confirm dialog -> `btn_confirm_destructive` clears `cacheDir/exports` | ✅ Wired |
| Data & Privacy | Erase Local Button | `btn_clear_local_data` | Opens confirm dialog -> `btn_confirm_destructive` wipes Room debts/payments/windfalls | ✅ Wired |
| Data & Privacy | Privacy Policy / Terms of Service | `btn_privacy_policy`, `btn_terms_of_service` | Opens `LegalDocumentSheet` (`sheet_legal_document` -> `btn_close_legal_sheet`) | ✅ Wired |
| About & Growth | Rate / Share / Feedback / Licenses | `btn_rate_app`, `btn_share_app`, `btn_send_feedback`, `btn_open_licenses` | Opens store/share/mailto/licenses sheet (with graceful snackbar fallback) | ✅ Wired |
| Developer Preview | Expand/Collapse Header | `btn_toggle_dev_section` | Expands/collapses QA tier preview section (DEBUG or FOSS) | ✅ Wired |
| Developer Preview | Pro Preview Switch | `switch_pro_preview` | Toggles `AppTier.PRO` <-> `AppTier.FREE` in DataStore | ✅ Wired |

---

## 6. Subscription Screen (`SubscriptionScreen.kt`) & Auth Screen (`AuthScreen.kt`)

| Screen | Control / Element | `testTag` | Expected Real Function | Code Status |
|---|---|---|---|---|
| `SubscriptionScreen` | Back Arrow | `btn_subscription_back` | Closes overlay back to previous tab | ✅ Wired |
| `SubscriptionScreen` | Plan Cards (Monthly, Annual, Lifetime) | `plan_card_monthly`, `plan_card_yearly`, `plan_card_lifetime` | Selects `BillingPlanOption` | ✅ Wired |
| `SubscriptionScreen` | Upgrade / Unlock Pro CTA | `btn_upgrade_pro` | Shown in DEBUG or live billing; unlocks Pro Preview / Play Billing | ✅ Wired |
| `SubscriptionScreen` | Restore Purchases Button | `btn_restore_purchases` | Refreshes entitlements & posts status snackbar | ✅ Wired |
| `SubscriptionScreen` | Manage in Play (Play flavor only) | `btn_manage_subscription` | Opens Play subscriptions URL | ✅ Wired |
| `SubscriptionScreen` | Terms & Privacy Footer Links | `btn_sub_terms`, `btn_sub_privacy` | Opens `LegalDocumentSheet` | ✅ Wired + `testTag` added |
| `AuthScreen` (Play) | Back, Skip, Continue Offline | `btn_auth_back`, `btn_auth_top_skip`, `btn_auth_continue_offline` | Closes Auth overlay | ✅ Wired |
| `AuthScreen` (Play) | Google Sign-In | `btn_auth_google` | Credential Manager Google OAuth (or Preview sign-in) | ✅ Wired |
| `AuthScreen` (Play) | Sign-In / Create Account Tabs | `tab_auth_signin`, `tab_auth_signup` | Switches email auth mode (`input_auth_name`) | ✅ Wired |
| `AuthScreen` (Play) | Email, Password, Visibility, Submit, Reset | `input_auth_email`, `input_auth_password`, `btn_toggle_password_visibility`, `btn_auth_email_submit`, `btn_forgot_password` | Validates form, signs in / creates account / sends password reset | ✅ Wired |

---

## 7. Native Android Superpowers

| Superpower | Component | Trigger | Expected Real Function | Code Status |
|---|---|---|---|---|
| Glance Home Widget | `DebtThawWidget` / `DebtThawWidgetReceiver` | Portfolio change or tap | Displays localized Debt-Free date, % Principal Thawed, Remaining Balance, Strategy; tap opens `MainActivity` | ✅ Wired |
| App Shortcuts (3) | `shortcuts.xml` (`foss` + `play`) | Launcher long-press | `log_payment`, `extra_payment_sim`, `snowball_vs_avalanche` route directly to sheet/tab in `MainActivity` | ✅ Wired |
