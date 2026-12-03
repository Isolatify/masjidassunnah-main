# Masjid As-Sunnah — Screens (`/screen`)

The display half of the Screens feature: a Flutter app that runs **identically on
Android, Windows and Raspberry Pi**, pairs with the dashboard through a 6-digit
code, and then shows a full-screen prayer countdown board.

It is a sibling of `/app`, `/admin` and `/web` — same repo, its own toolchain.

```
screen/
├── lib/
│   ├── main.dart              routing: intro → pairing or display
│   ├── theme.dart             design canvas, Korolev + Inter, colorway helpers
│   ├── board_data.dart        prayer days, nextAthan, countdownParts
│   ├── device.dart            persisted identity/pairing (SharedPreferences)
│   ├── api.dart               dashboard API client (register / status / timings)
│   ├── shot.dart              --dart-define=SHOT capture helper
│   ├── screens/
│   │   ├── intro_screen.dart      logo rise + "Screens" wordmark
│   │   ├── pairing_screen.dart    iOS-style PIN sheet
│   │   └── display_screen.dart    clock + polling + the board
│   └── widgets/
│       ├── board.dart         headline, countdown, unit pills, badge
│       └── strip.dart         clock panel + six prayer columns
└── test/                      widget tests, golden, font diagnostics
```

## Running it

```powershell
flutter pub get
flutter run -d windows            # or -d android / -d chrome
```

Useful `--dart-define` flags:

| Flag | Effect |
| --- | --- |
| `SERVER_URL=http://192.168.1.20:3000` | Where to reach the dashboard (default `http://localhost:3000`) |
| `PREVIEW=1` | Show the board **without** pairing — a design check with no device row |
| `SHOT=C:\path\board.png` | Write one PNG of the current screen a few seconds in |

`PREVIEW` is a development aid only: a previewed display never reports itself, so
never ship a build with it set.

Building a distributable Windows binary:

```powershell
flutter build windows
# → build\windows\x64\runner\Release\masjid_screen.exe
```

## Pairing

The device never talks to Supabase directly. Everything goes through the
dashboard's own API routes (service role stays server-side):

1. On first launch the app generates an `id` + `secret`, persists them, and
   `POST /api/screens/register` mints a 6-digit code.
2. The code is shown full-screen with the instruction to enter it on the
   dashboard's **Screens → Link New Device**.
3. The app polls `POST /api/screens/status` every 5s (30s once paired). The
   moment the row flips to `paired` the screen swaps itself for the board.
4. Identity, pairing and colour are all persisted, so **relaunching resumes on
   the board** — no re-pairing.

Long-press the footer to change the dashboard address; tap it to poll now.

`admin/supabase/migrations/20261108082520_create_screens_table.sql` creates the
`public.screens` table the API routes use.

## Design

Everything is composed on a **fixed 1920×1080 canvas** and scaled with
`FittedBox(BoxFit.contain)`, so proportions are identical on a phone, a kiosk TV
or a Pi panel. Each screen paints its own full-bleed background, so a display
that isn't exactly 16:9 letterboxes in the brand colour rather than black.

Two typefaces, deliberately split:

- **Korolev Condensed** — the board itself, matched to the reference artwork.
- **Inter** — the chrome around it (pairing sheet, dialogs). The board never
  uses it.

Colourway defaults to Masjid green `#0F4A36` and is overwritten by the `color`
column on this screen's row in the dashboard, so every display can be recoloured
independently. `mutedOf()` / `paleOf()` derive the supporting tones from it.

## Tests

```powershell
flutter analyze
flutter test                                   # full suite
flutter test --update-goldens test/board_golden_test.dart   # re-pin the board
```

- `test/board_golden_test.dart` renders the board headlessly at 1920×1080 with a
  pinned clock (`13:18:38` → `03 : 03 : 22`) against the reference figures.
- `test/measure_fonts_test.dart` prints real Korolev metrics so headline and
  countdown tracking can be checked against the reference without a display.
- `test/widget_test.dart` covers countdown maths, the date line, the intro and
  the strip.

Because the golden is a *fidelity* artifact, run the suite **without**
`--update-goldens` when checking work — updating it would just re-pin whatever
is currently rendered.
