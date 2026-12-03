# Masjid As-Sunnah — screen web app (`/screens/web`)

The pairing screen and prayer board for wall-mounted displays, as a web
app: open it in any kiosk browser (Chrome/Edge, `--kiosk`), pair it once
from the dashboard, and it boots straight back into the board on every
reload.

Both screens are composed on a fixed **1920×1080 design canvas** scaled to
fit the window, so the proportions are identical on a phone, a kiosk TV or
a panel that isn't exactly 16:9 — and the letterbox bars are painted in the
board's own colours (brand above the strip line, strip white below), never
black and never a green border.

## Run it

```sh
npm install
npm run dev        # http://localhost:5199  ( /api proxied → localhost:3000 )
```

The admin dev server (`cd admin && npm run dev`) must be running for
pairing and prayer times to answer.

```sh
npm run build      # type-check + production bundle in dist/
npm run preview    # serve the production build on :5199
```

## Pairing flow

1. The app registers itself once per install (`POST /api/screens/register`)
   and shows a 6-digit PIN — identity and pairing persist in
   `localStorage`, so a reload never asks for a code again.
2. In the dashboard: **Screens → Link New Device**, enter the PIN, name the
   screen.
3. The app polls `/api/screens/status` every 5 s; the moment the dashboard
   links it, the pairing screen zoom-crossfades into the board.

The board then keeps itself fresh: clock/countdown every second, status
heartbeat every 30 s (this is what reads as *Online* in the dashboard,
and where per-screen colour changes arrive), prayer times every 15 minutes
and at midnight rollover. A dropped network never blanks the display — it
keeps the last known state.

## Options

| What | How |
| --- | --- |
| Point at another dashboard | **Long-press the footer** → “Dashboard address” (also `screen.serverUrl` in localStorage) |
| Bake the API base in | `VITE_API_BASE=https://dashboard.example.com npm run build` (empty/same-origin by default) |
| Board design check, no pairing | open with `?preview` — never reports itself, so don't use it on a linked display |

Dev serves `/api` through the Vite proxy (same origin, no CORS); a
cross-origin production deployment needs the dashboard's `api/screens/*`
and `api/prayer/timings` routes to answer the app's origin (they follow
the existing `CORS_HEADERS` pattern in `admin/src/app/api/*/route.ts`).

## Layout

```
src/
  App.tsx            stage: which screen is on, the pairing → board crossfade
  PairingScreen.tsx  the wireframe: logo, wall-sized PIN, instruction, footer
  BoardScreen.tsx    headline, countdown, pills, scalloped strip, columns
  ServerDialog.tsx   the long-press “Dashboard address” dialog
  api.ts             /api/screens/* + /api/prayer/timings client
  device.ts          identity, pairing + colour persisted in localStorage
  boardData.ts       countdown rule, column data, date formats
  timings.ts         shared week-of-times cache (prefetched at startup)
  useViewport.ts     window size → design-canvas scale
public/
  fonts/             Inter 400–700, Korolev Condensed 300–900 (local, no CDN)
  logo-color.png
```

## Design references

- Pairing: `Wireframe - 1 (1).png` (1440×1024 centre-crop of the 1920×1080
  canvas → uniform ×1.0546875 with a 200.625 px x-offset).
- Board: the reference boards (500×281 → ×3.84), ported from the verified
  Flutter build kept in `_saved_assets/screen-flutter-reference/`.
- Type: Korolev Condensed (board) Light=300 / Medium=500 / Bold=700 /
  Heavy=900, Inter (chrome) 400–700. Korolev's ascent + descent is exactly
  1.0 em, which is why `line-height: 1` matches the reference measure.
