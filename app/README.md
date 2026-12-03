# Masjid As-Sunnah — Native Mobile App

Two **separate native codebases**, no Expo, no shared JS runtime:

| Platform | Path | Stack |
| --- | --- | --- |
| iOS | [`ios/`](ios/) | Swift + SwiftUI, Xcode |
| Android | [`android/`](android/) | Kotlin + Jetpack Compose, Gradle |

They share a **design spec and a data contract**, not code. Each is written idiomatically
for its platform.

---

## Brand

| Token | Value |
| --- | --- |
| Brand green | `#026839` |
| Brand green (pressed / deep) | `#01512D` |
| Brand mist (selected / tint) | `#E8F3EE` |
| Surface | `#FFFFFF` |
| Slab (image placeholder) | `#F2F6F4` |
| Ink (primary text) | `#0E1B14` |
| Ink soft (secondary text) | `#4A5B52` |
| Line (hairlines) | `#E6ECE8` |
| Gold (sparing accent) | `#C7A84B` |

White backgrounds with green accents. Rounded cards (`20pt`), soft shadows, and a
sparing Islamic geometric (girih) motif used only as a quiet background texture.

### Logos — used only where specified

| | File | Size | Used on |
| --- | --- | --- | --- |
| **A** | `logo-mark-white.png` | 120×116 | Loading screen only |
| **B** | `logo-white.png` | 440×120 | Home header only |

Both are copied into each platform's asset catalog. Nothing else renders a logo.

---

## Screens

1. **Loading** — `#026839` full bleed, white logo **A** near the bottom, centred spinner,
   fade into Home.
2. **Navigation** — four tabs: Home / Prayer / Events / Settings.
   - **iOS**: the platform-default `TabView` bar, selection `#026839`.
   - **Android**: an iOS-26-style *Liquid Glass* bar — floating, rounded, translucent,
     with a selection capsule that glides between tabs, selection `#026839`. Compose
     has no portable window-level backdrop blur, so the frost is emulated with a
     translucent white gradient, a white→hairline border and a soft shadow.
3. **Home** — white background; header logo **B** on `#026839` edge-to-edge and running
   behind the status bar (light status-bar content); then in order:
   greeting → next-prayer card → today's timetable → 3 nearest events → donate →
   hadith of the day.
4. **Prayer** — the same countdown card, plus a timetable with left/right day arrows
   showing Gregorian + Hijri dates, weekly batches prefetched at the edges.
5. **Events** — a native, pixel-faithful replica of the website's Events page: same hero,
   heading, tabs, toolbar, calendar, cards, content and ordering. Not a webview.
   **View Details / View recap** opens a **native** detail screen; the only control
   that ever leaves the app is **Register**, which opens the website's registration
   flow in an in-app browser (Safari sheet on iOS, Chrome Custom Tab on Android).
6. **Settings** — a "Coming soon" placeholder, styled to match and built to be extended.

---

## Data

### Prayer times — Masjidbox

```
GET https://api.masjidbox.com/1.0/masjidbox/landing/athany/masjidassunnah
     ?get=at&days=<n>[&begin=YYYY-MM-DD]
Header: apikey: JejYcMS7hsOsZTPDk2ZhKOAlW9IyQ6Px
```

`data.timetable[]` supplies athan + iqamah as ISO instants already offset for
`Australia/Sydney`, plus a `hijri` block.

**Jumu'ah:** the API emits a `jumuah: [<iso>]` array (and `iqamah.jumuah`) *only when the
requested window contains a Friday*. Every fetch therefore spans at least 7 days so a
Friday is always present, and on Fridays the Dhuhr row is replaced by Jumuah exactly as
the website does.

**Hijri:** `hijri.day` / `hijri.month` are Arabic. English is composed from the Gregorian
weekday + `hijri.dayOfMonth` + `hijri.monthISO` + `hijri.year`, e.g.
`Saturday 11 Jumada al-Thani 1448 AH`.

**Day rollover** and every "today" computation use `Australia/Sydney`, never the device
zone.

### Events — Supabase (same source as the website)

```
GET https://thhsnrnecsybbrskocwf.supabase.co/rest/v1/events
    ?select=*&status=eq.published&order=date_start.desc
Headers: apikey: <anon>, Authorization: Bearer <anon>
```

Registration buttons open the website's registration target in an in-app browser
(`form_id` → `/events/<slug>/register`, otherwise `register_url`). **Nothing else in the
app links out.**

### Hadith — `fawazahmed0/hadith-api`

Keyless, CDN-backed, canonical collections. One hadith per request
(`/editions/eng-bukhari/<n>.json`, falling back to `eng-qudsi`), chosen with a
deterministic hash of the Sydney date (`yyyy-MM-dd`) so the same hadith shows all
day on **both** platforms and only changes at Sydney midnight. The leading
narrator chain is stripped before display, and the resolved hadith is cached for
the day.

Rendered as:

```
The Messenger of Allah (ﷺ) said:
<text>
Sahih al-Bukhari 1234
```

---

## Caching & offline

Both platforms persist the last good payload to disk:

| | iOS | Android |
| --- | --- | --- |
| Store | JSON files in `Library/Application Support` | JSON files in `filesDir/MasjidAsSunnah` |
| Prayer window | last 21 days | last 21 days |
| Events | last full list | last full list |
| Hadith | one per day, kept 7 days | one per day, kept 7 days |

On launch the cached copy renders **immediately**; a refresh runs behind it. On failure
the cached copy is kept and a friendly inline notice is shown — never a bare spinner over
known data. Skeleton loaders cover the genuinely-empty first run, and every list has an
empty and an error state.

---

## Behaviour notes

- **Greeting** — "Salaam, `<first name>`" from the name saved in Settings, otherwise
  "Salaam, User". Neither platform ever reads the device address book, so both greet
  identically and the app requests no contacts permission.
- **Countdown** — counts down to the athan; after the athan passes it switches to a
  clearly labelled *Iqamah in …* countdown; after the iqamah it rolls to the next prayer
  (next day's Fajr when needed).
- **Friday** — the Dhuhr row is relabelled *Jumuah* with its own athan and iqamah.
- **Day browsing** — the Prayer tab's day arrows move one day at a time with an animated
  slide; the next week loads quietly as you approach either edge of the loaded range.
- **Reduce Motion** — every transition, card entrance, shimmer and countdown tick checks
  the system reduce-motion setting (`UIAccessibility.isReduceMotionEnabled` on iOS,
  `Settings.Global.ANIMATOR_DURATION_SCALE` on Android) and falls back to instant changes.
- **Contrast** — body text ≥ 4.5:1 on white; the header keeps a light status-bar style
  over `#026839`.
- **Time zone** — `Australia/Sydney` throughout, independent of the device setting.

---

## Project layout

```
app/
  ios/                      SwiftUI app (XcodeGen)
    project.yml             generated-project manifest
    MasjidAsSunnah/
      App/                  entry point, root, global AppModel
      Design/               Theme (tokens) + Components
      Models/               prayer, event and hadith models + Sydney calendar
      Services/             cache, prayer, events, hadith, countdown
      Views/                one file per screen and shared card
      Assets.xcassets/      LogoMark, LogoLockup, LaunchBackground
  android/                  Kotlin + Compose app (Gradle)
    app/src/main/
      java/com/masjidassunnah/app/
        data/               services, models, cache, HTTP, Sydney calendar
        state/              AppViewModel + Tab
        ui/theme/           Brand, Metrics, Motion, Theme
        ui/components/      shared card, buttons, labels, skeleton, notice
        ui/screens/         one file per screen and shared card
        util/               in-app browser (Custom Tabs)
      res/                  logos, launcher icon, theme, strings
      AndroidManifest.xml
```

---

## Building

### iOS

Requires Xcode 15+ and [XcodeGen](https://github.com/yonaskolb/XcodeGen).

```bash
cd ios
xcodegen          # generates MasjidAsSunnah.xcodeproj from project.yml
open MasjidAsSunnah.xcodeproj
```

Then run on a simulator or device. The two PNG logos are already in
`MasjidAsSunnah/Assets.xcassets`.

### Android

Requires JDK 17+ and the Android SDK (API 36).

The Gradle **wrapper is checked in**, so building from the command line needs only
a JDK on `JAVA_HOME` (Android Studio's bundled JBR works well):

```bash
cd android
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"   # or your JDK 17+
./gradlew :app:assembleDebug
# APK -> app/build/outputs/apk/debug/app-debug.apk
```

Opening the project in Android Studio works as well — the IDE supplies its own JDK
and creates `local.properties` for you. From the command line, `local.properties`
must point at your SDK (`sdk.dir=...`), or set `ANDROID_HOME`;
`local.properties.example` shows the expected shape.
