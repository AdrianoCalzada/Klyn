# First-slice responsive evidence

Captured from the first manual-finance slice with fixed dates (`2026-05` expense on `2026-05-10`, empty month `2026-04`) using Playwright Chromium at 360, 768, and 1440 px widths. Each run also asserts there is no horizontal overflow at that width.

## Screenshots

| State | 360 px | 768 px | 1440 px |
|---|---|---|---|
| Empty personal space (no accounts) | [dashboard-empty-mobile-360.png](dashboard-empty-mobile-360.png) | [dashboard-empty-tablet-768.png](dashboard-empty-tablet-768.png) | [dashboard-empty-desktop-1440.png](dashboard-empty-desktop-1440.png) |
| Add expense | [add-expense-mobile-360.png](add-expense-mobile-360.png) | [add-expense-tablet-768.png](add-expense-tablet-768.png) | [add-expense-desktop-1440.png](add-expense-desktop-1440.png) |
| Populated dashboard | [dashboard-populated-mobile-360.png](dashboard-populated-mobile-360.png) | [dashboard-populated-tablet-768.png](dashboard-populated-tablet-768.png) | [dashboard-populated-desktop-1440.png](dashboard-populated-desktop-1440.png) |
| Empty selected month | [dashboard-empty-month-mobile-360.png](dashboard-empty-month-mobile-360.png) | [dashboard-empty-month-tablet-768.png](dashboard-empty-month-tablet-768.png) | [dashboard-empty-month-desktop-1440.png](dashboard-empty-month-desktop-1440.png) |

## Exact capture commands

Run from the repository root; adjust the Postgres host port if 5432 is already in use.

```bash
# 1. PostgreSQL (Compose exposes 5432 by default; on the capture machine it used 55432)
docker compose up -d postgres

# 2. API (capture machine used port 18081 because 8080 was occupied; default is 8080)
cd api
JAVA_HOME=/Library/Java/JavaVirtualMachines/ms-21.0.9/Contents/Home \
  DB_URL=jdbc:postgresql://localhost:55432/klyn DB_USER=klyn DB_PASSWORD=klyn PORT=18081 \
  java -jar target/klyn-api-0.0.1-SNAPSHOT.jar

# 3. Web dev server (proxy points at the API port above)
cd web
KLYN_API_URL=http://127.0.0.1:18081 npm run dev -- --host 127.0.0.1 --port 5173

# 4. Playwright capture at 360/768/1440
cd web
npx playwright install chromium
npm run e2e
```

The Playwright test writes the PNG files in this directory, named `<state>-<project>.png`.
