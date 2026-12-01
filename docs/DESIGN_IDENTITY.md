# Design Identity — DebtThaw (`io.appfactory.debtthaw`)

## 1. Visual Archetype & Brand Mood
- **Archetype**: **Nordic Ledger & Glacier-Thaw Clarity** (refined editorial Swiss-ledger precision with organic glacial warmth).
- **Brand Mood**: Calm financial sovereignty. Crisp alpine frost surfaces, high-legibility tabular numbers, zero bank-app anxiety, zero red panic banners. Watching debt melt away feels measured, serene, and tactile — like glacial ice thawing into clear fjord water.
- **Anti-Slop Guarantee**: No generic purple Material defaults, no neon crypto dashboards, no cluttered fintech carousels. Clean 1dp hairline ledger borders, generous 16–20dp spacing, and unmistakable teal-to-amber thaw progression.

## 2. Color System (`ui/theme/Color.kt`)
Material You dynamic color is available as an **optional toggle in Settings** (default `OFF`) so DebtThaw's Nordic Ledger palette is unmistakable on first launch and screenshots.

### Light Palette (Alpine Frost)
| Token | Hex | Role |
|---|---|---|
| `primary` | `#0D9488` | Glacier Teal — primary CTAs, active tabs, accelerated payoff curve |
| `onPrimary` | `#FFFFFF` | High-contrast label on Glacier Teal |
| `primaryContainer` | `#CCFBF1` | Soft meltwater tint for active chips & KPI pills |
| `onPrimaryContainer` | `#042F2E` | Deep pine ink on primary container |
| `secondary` | `#D97706` | Freedom Milestone Amber — interest-shaved area, milestone badges, Pro accents |
| `onSecondary` | `#FFFFFF` | Label on amber accent |
| `secondaryContainer` | `#FEF3C7` | Warm sunrise highlight for savings callouts |
| `onSecondaryContainer` | `#451A03` | Deep umber ink on secondary container |
| `tertiary` | `#0F766E` | Deep Fjord Teal — secondary emphasis & widget accent |
| `background` / `surface` | `#F4F7FA` | Frost White canvas |
| `surfaceContainerLowest` | `#FFFFFF` | Pure snow ledger cards |
| `surfaceContainerLow` | `#EEF3F8` | Subtle recessed chart/summary wells |
| `surfaceContainer` | `#E6EEF5` | Navigation bar & secondary card surfaces |
| `onSurface` | `#0F172A` | Slate-900 primary ink (> 14:1 contrast on Frost White) |
| `onSurfaceVariant` | `#475569` | Slate-600 secondary labels (> 6.5:1 contrast) |
| `outlineVariant` | `#CBD5E1` | Crisp 1dp hairline ledger dividers |
| `error` | `#B91C1C` | Muted crimson for validation errors only |

### Dark Palette (Deep Fjord Navy)
| Token | Hex | Role |
|---|---|---|
| `primary` | `#2DD4BF` | Luminous Glacial Teal for dark surfaces |
| `onPrimary` | `#042F2E` | Dark pine ink on luminous teal |
| `primaryContainer` | `#115E59` | Deep fjord container |
| `onPrimaryContainer` | `#CCFBF1` | Crisp ice text |
| `secondary` | `#F59E0B` | Warm Milestone Amber |
| `onSecondary` | `#451A03` | Dark umber ink |
| `secondaryContainer` | `#78350F` | Deep amber container |
| `onSecondaryContainer` | `#FEF3C7` | Soft gold text |
| `background` / `surface` | `#0D1520` | Deep Fjord Navy canvas |
| `surfaceContainerLowest` | `#091019` | Recessed chart well |
| `surfaceContainerLow` | `#131F2E` | Elevated ledger cards |
| `surfaceContainer` | `#1A293B` | Bottom bar & sheet surfaces |
| `onSurface` | `#F1F5F9` | Frost-100 primary ink (> 13:1 contrast) |
| `onSurfaceVariant` | `#94A3B8` | Slate-400 muted labels (> 5.8:1 contrast) |
| `outlineVariant` | `#243447` | Subtle fjord hairline dividers |

## 3. Typography Pairing (`ui/theme/Type.kt`)
Bundled locally in `app/src/main/res/font/` (100% SIL OFL, zero runtime network fetches):
- **Display & Headings**: `Plus Jakarta Sans` (`Regular`, `Medium`, `SemiBold`, `Bold`) — crisp geometric warmth with generous x-height.
- **Currency, APR, Dates & Tabular Ledger Figures**: `JetBrains Mono` (`Regular`, `Medium`) with `fontFeatureSettings = "tnum"` so every balance, monthly payment, and payoff countdown aligns vertically without jitter during slider scrubbing.

## 4. Signature Interactive Canvas & Micro-Interactions
1. **Dual-Curve Payoff Horizon Chart (`PayoffHorizonCanvas.kt`)**:
   - Custom Jetpack Compose `Canvas` plotting two smooth balance-decay curves over time:
     - **Baseline Curve** (dashed slate): minimum payments only.
     - **Accelerated Thaw Curve** (solid Glacier Teal stroke): Snowball / Avalanche / Custom + extra payments + windfalls.
   - **Interest-Shaved Area Shading**: translucent Glacier-Teal-to-Amber gradient polygon filling the delta between Baseline and Accelerated curves.
   - **Interactive Touch Scrubbing**: dragging across the chart moves a crisp vertical crosshair with haptic tick (`HapticFeedbackType.TextHandleMove`) and shows exact month, remaining balance, and cumulative interest saved.
2. **Thaw Progress Rings (`ThawProgressRing.kt`)**:
   - Animated circular arc showing percentage of original principal thawed per debt and across the entire portfolio.
3. **Tactile Extra-Payment Slider**:
   - Live drag slider in the Simulator tab with `AnimatedContent` numeric roll for debt-free date, months shaved, and interest saved.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`DebtThawWidget`)**:
   - Displays **Debt-Free Target Date**, **Principal Thawed %**, remaining total balance, and active strategy badge with deep-link tap into DebtThaw.
2. **Static App Shortcuts (`res/xml/shortcuts.xml`)**:
   - `Log Payment` -> opens Overview with quick-payment sheet ready.
   - `Extra-Payment Sim` -> opens Simulator tab directly.
   - `Snowball vs Avalanche` -> opens Plan/Comparison tab directly.

## 6. Accessibility, Layout & Edge-to-Edge Standards
- `enableEdgeToEdge()` with proper `Scaffold` `innerPadding` and `imePadding()` on all bottom sheets.
- Minimum `48.dp` touch targets on all buttons, chips, and icon controls.
- Explicit `contentDescription` on all icon buttons and custom Canvas charts.
- `maxLines` + `TextOverflow.Ellipsis` and wrapping/adaptive rows so `150%` system font scaling and landscape rotation never clip or overlap.
- Stable `Modifier.testTag(...)` on navigation items, primary CTAs, inputs, sliders, and Settings tier toggles.
