# DebtThaw (`io.appfactory.debtthaw`) — Product & Engineering Spec

- **Slug**: `debt-thaw`
- **Cluster**: Privacy-First Personal Finance & Amortization
- **Tagline**: Zero-bank-login offline debt snowball, avalanche & mortgage extra-payment payoff planner.
- **Primary ASO Keyword**: `debt snowball calculator offline no bank login`
- **Secondary ASO Keywords**: `mortgage extra payment amortization offline`, `debt avalanche payoff planner no ads`, `loan payoff tracker privacy android`, `credit card payoff simulator`

## Design Archetype & Visual Identity
Nordic Ledger & Glacier-Thaw Clarity — crisp frost white (#F4F7FA) / deep fjord navy (#0D1520) surfaces, glacier-teal (#0D9488) & freedom-milestone amber (#D97706), Plus Jakarta Sans display + tabular JetBrains Mono currency figures, and an interactive Canvas Dual-Curve Payoff Horizon Chart comparing baseline vs. accelerated payoff with interest-shaved area shading.

## Native Android Superpower
Glance Widget ('Debt-Free Target Date & Principal Thawed %') + App Shortcuts ('Log Payment', 'Extra-Payment Sim', 'Snowball vs Avalanche').

## Core Hardware / Algorithmic Engine
Pure-Kotlin BigDecimal Multi-Debt Amortization Engine (exact penny-accurate monthly compounding, Snowball vs. Avalanche vs. Custom priority rollover, recurring extra monthly budget + dated lump-sum snowflake/windfall injections, interest-saved & months-shaved delta calculator), Room DB (exportSchema = true), AES-256-GCM encrypted local backup.

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Unlimited offline debts (mortgages, auto loans, student loans, credit cards) with zero bank logins and zero cloud accounts
- Side-by-side Debt Snowball vs. Debt Avalanche comparison showing exact debt-free date and total interest saved
- Interactive Dual-Curve Payoff Horizon Chart and full month-by-month amortization breakdown
- Payment logging with balance progress rings and milestone celebration badges
- Glance Home Screen Widget tracking your debt-free countdown and total principal paid

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- 'What-If' Extra Monthly Payment & Lump-Sum Windfall Simulator (drag slider to watch years & interest vanish live)
- Refinance & Balance-Transfer Breakeven Analyzer (compare closing costs/transfer fees vs. APR reduction)
- Custom Debt Priority Drag-Order & Bi-Weekly Mortgage Payment Accelerator
- AES-256-GCM Password-Encrypted Local Backup + Printable Amortization Schedule PDF & CSV Export
- AI Debt-Freedom Strategist (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): explains Snowball vs. Avalanche tradeoffs and drafts custom extra-payment & windfall allocation plans.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Debt-Freedom Strategist (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): explains Snowball vs. Avalanche tradeoffs and drafts custom extra-payment & windfall allocation plans.

## Required Maestro E2E Flows
- `.maestro/launch-and-add-debt.yaml`
- `.maestro/snowball-vs-avalanche-chart.yaml`
- `.maestro/pro-preview-and-extra-payment-sim.yaml`
