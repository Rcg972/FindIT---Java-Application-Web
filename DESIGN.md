# Design System — FindIT

<!-- impeccable:design-schema 1 -->

## Direction
- **Mode:** Operate (Campus Lost & Found Directory & Matching Workspace)
- **Visual System:** Papan Direktori & Pencocokan Kampus (`seed:a612208614ee7e23`)
- **Principles:** Solid slate-navy shell, flat 1px-bordered white work panels on cool mineral ground, zero decorative gradients or drop-shadow cards, compact category icon badges in place of placeholder images, plain operational Indonesian copy with zero internal code/method leakage.

## Color Tokens
- `--fi-nav`: `#162436` (Top navigation bar)
- `--fi-nav-border`: `#24374f`
- `--fi-bg`: `#f5f7f9` (Page canvas)
- `--fi-surface`: `#ffffff` (Work panels & tables)
- `--fi-surface-subtle`: `#f8fafc` (Table headers, step cells)
- `--fi-border`: `#dce2e8` (Primary structural hairline)
- `--fi-border-strong`: `#c2ccd6` (Input & secondary button border)
- `--fi-ink`: `#0f172a` (Primary text)
- `--fi-ink-muted`: `#475569` (Secondary text)
- `--fi-accent`: `#1d4ed8` (Primary actions, links, active focus ring)
- `--fi-accent-hover`: `#1e40af`
- `--fi-lost-bg` / `--fi-lost-border` / `--fi-lost-ink`: `#fef3f2` / `#fecdca` / `#b42318`
- `--fi-found-bg` / `--fi-found-border` / `--fi-found-ink`: `#f0fdfa` / `#99f6e4` / `#0f766e`

## Typography
- **UI Sans:** `Public Sans`, `Segoe UI`, system-ui, sans-serif (`0.9375rem` body, `1.5rem` bold `h1`, `1.0625rem` semibold `h2`)
- **Data / Codes:** `ui-monospace`, `Cascadia Mono`, `Consolas`, monospace with `font-variant-numeric: tabular-nums` and `white-space: nowrap` for report IDs (`LAP-*`, `KLM-*`, `LOG-*`) and timestamps.

## Core Components
- **Metrics Strip (`.fi-metrics-strip`):** 4-column horizontal `1px`-divided operational bar (2x2 on mobile) replacing generic shadowed KPI cards.
- **Directory Table (`.fi-table`):** Dense tabular register with compact category icon badges (`fragments/layout :: kategoriBadge`), semantic type & status pills, and direct action links.
- **Custody Progress Rail (`.fi-steps`):** 4-stage horizontal lifecycle indicator (`1. Dilaporkan → 2. Verifikasi Pos → 3. Proses Klaim → 4. Selesai`) on report detail views.
- **Smart Match Comparison Cards:** Inline matched found-item cards on missing-item detail pages displaying percentage match score, location, and physical storage desk.
