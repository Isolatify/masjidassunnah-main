# Masjid As Sunnah — Full Website Report

**Date:** 19 Oct 2026
**Scope:** `web/` (public site), `admin/` (CMS), `app/` (mobile), `_saved_assets/`, and the **live production domain**.

---

## 0. Headline findings (read this first)

| # | Severity | Finding |
|---|---|---|
| 1 | 🔴 **CRITICAL** | **The live domain does not run this codebase.** `masjidassunnah.com.au` serves a **WordPress 7.1.3 + Elementor** site. The Vite/Next.js stack in this repo appears undeployed anywhere on the domain. |
| 2 | 🔴 **CRITICAL** | **The apex and `www` domains are showing SSL errors to every visitor.** The server presents a cert valid only for `app.masjidassunnah.com.au` → hostname mismatch → browser interstitial. |
| 3 | 🔴 **CRITICAL** | **Admin privilege escalation:** any logged-in *manager* can promote themselves to admin (or delete any user's account) via `/api/managers` — no server-side role check, runs on the service-role key. |
| 4 | 🔴 **CRITICAL** | **RLS "hardening" may never have been applied.** Older migrations grant anon full read/write on `events` (`USING (true)` policy named "Service role full access"). `/api/setup` still serves that vulnerable SQL publicly. |
| 5 | 🟠 **HIGH** | **Unauthenticated public file upload** to a public Supabase bucket (`/api/forms/upload`) — free file hosting, SVG allowed (stored XSS). |
| 6 | 🟠 **HIGH** | **No Stripe webhook.** Donations are never verified or recorded server-side; `?paid=1` is forgeable; client-supplied `origin` = open redirect for post-payment phishing. |
| 7 | 🟠 **HIGH** | **Live WordPress site is exposed:** admin username enumerated, `debug.log` publicly readable with server paths, `readme.html` + version disclosure, `wp-login.php` open. |
| 8 | 🟡 **MEDIUM** | **SEO is near-zero** on the new site: pure client-side SPA, no prerender, no canonical/OG/JSON-LD, no `sitemap.xml`, no `robots.txt`. |
| 9 | 🟡 **MEDIUM** | **~9.5 MiB of duplicate image assets** + 12.6 MiB of PNG data saved under `.jpg` filenames (incl. a 4.1 MiB hero shipped to users). |
| 10 | 🟡 **MEDIUM** | **~3,290 lines duplicated 1:1** between `web/` and `admin/` (form engine) — 99%+ identical; any fix must be applied twice or drifts. |

---

## 1. Repository architecture

Three separate projects + one asset dump, in one folder. **No root README, no root `git` repo** (each subfolder has its own).

| Project | Stack | Status |
|---|---|---|
| `web/` | Vite 8 + React 19 + react-router-dom 7 + Tailwind v4 SPA | Feature-complete, not deployed |
| `admin/` | Next.js 16.3.5 (App Router) + TS strict + Supabase + Stripe | Feature-complete, not deployed |
| `app/` | Expo (SDK 57) | **Bare `create-expo-app` scaffold — no real code** |
| `_saved_assets/` | Images + empty `fonts/` dir | 12.8 MiB, mostly duplicates |

**Git remotes:** `Isolatify/masjidassunnah` (web), `Isolatify/masjidassunnah-admin` (admin). Env files are correctly gitignored and untracked in both. ✅

### Public site routes (`web/src/App.jsx`)
`/` · `/about` · `/contact` · `/prayer` · `/timetable` · `/colleges` · `/icoa` · `/donate` · `/events` · `/events/:slug` · `/events/:slug/register` · `*` (404)

### Admin routes
`/login` · `/invite-login` · `/auth/callback` · `/f/[slug]` (public form) · `/dashboard` (+ `events`, `events/[id]`, `register`, `register/[id]`, `prayer-times`, `prayer-settings`, `settings`) · 18 API routes under `/api/*`

---

## 2. 🔴 Live production: the biggest problem

The domain **resolves** (`masjidassunnah.com.au` → `45.32.246.186`), but:

- **It runs WordPress, not this codebase.** Server returns WordPress 7.1.3 + Elementor 3.30.4, custom theme `masjid-assunnah`. Title: "Masjid As-Sunnah – Download Now!"
- **TLS is broken on the main hostname.** Certificate presented: `CN=app.masjidassunnah.com.au`, issued by Let's Encrypt, valid 14 Oct 2026 → 12 Jan 2027, **SAN list contains only `app.masjidassunnah.com.au`**. So:
  - `https://app.masjidassunnah.com.au` → ✅ 200 (the WordPress site)
  - `https://masjidassunnah.com.au` → ❌ **SSL error** (hostname mismatch)
  - `https://www.masjidassunnah.com.au` → ❌ **SSL error**
  
  Every visitor to the naked domain or `www` sees a browser security warning.
- **Wildcard DNS catch-all.** `admin.`, `new.`, `staging.`, `dev.`, `cms.` all resolve to the same IP and serve the *identical* WordPress page — a default-server catch-all, not real deployments.

### WordPress security exposures (live, verified)

| Endpoint | Result | Risk |
|---|---|---|
| `/wp-json/wp/v2/users` | **200** — exposes admin username `wpauserhR7Wpq2e`, user ID, Gravatar hash | Credential stuffing / brute-force target |
| `/wp-content/debug.log` | **200**, `application/octet-stream`, 2083 bytes — PHP fatal errors leaking `/var/www/html/...` server paths | Info disclosure, path disclosure |
| `/readme.html` | **200** — WordPress version banner | Version-targeted exploits |
| `/wp-login.php` | **200** — login page exposed | Brute force |
| `/wp-content/themes/masjid-assunnah/functions.php` | **200** — theme source publicly readable | Source disclosure |
| `/wp-config.php.bak`, `/.env`, `/wp-content/uploads/` | Not exposed ✅ | — |

**This is the single most urgent item.** Either (a) point the domain at the new Vite/Next.js deployment and fix the cert, or (b) harden the WordPress install. Right now visitors get an SSL error on the main domain and the fallback site is leaky.

---

## 3. 🔴 Admin panel security (worst code findings)

### C1 — Privilege escalation & account takeover
`admin/src/app/api/managers/route.ts` uses the **service-role key** and calls `requireSession()`, which only checks *that a session exists*, never the role.

Any authenticated **manager** (not admin) can:
- `GET` the full user list (emails, sign-in times) — line 59
- `PATCH` themselves to `role: "admin"` — **line 192** (`if (body.role === "manager" || body.role === "admin") nextMeta.role = body.role;`)
- `POST` invites for arbitrary new admins and receive the working invite link — lines 134–170
- `DELETE` **any user's auth account** (`supabase.auth.deleteUser`) — line 221

All access control is **client-side only**: `AccessGate.tsx` hides UI, and "read-only" is literally CSS (`.ro-content { pointer-events: none }` in `globals.css:10566`). curl bypasses everything.

**Fix:** add a server-side `requireAdmin()` checking `app_metadata.role === "admin"`, apply to all of `/api/managers` (esp. PATCH role, DELETE), `/api/settings` PUT, and enforce `perms` server-side on events/forms writes.

### C2 — RLS state unverified; older migrations are wide open
- `supabase-migration-events.sql:31` + `api/setup/route.ts:32`:
  ```sql
  CREATE POLICY "Service role full access" ON events
    FOR ALL USING (true) WITH CHECK (true);
  ```
  The name is a lie — `USING (true)` grants **anon full read/write** on `events` via PostgREST. Same file: storage policy "Anyone can upload/update/delete events".
- `supabase-migration-latest.sql:144–147` grants `SELECT, INSERT, UPDATE, DELETE` on `events`, `forms`, `form_responses` to `anon`.
- Only `supabase-migration-rls-hardening.sql` drops these — **but nothing proves it was run against the live DB.**
- `/api/setup` is **unauthenticated** and still serves the vulnerable SQL + the Supabase project ref to anyone.

**Fix:** run the anon-key probes at the bottom of the hardening file against the live DB; then delete `events.sql`, the `USING (true)` policies, and the `/api/setup` route.

### C3 — Unauthenticated public upload
`api/forms/upload/route.ts` (POST) has **no auth**, uses the service-role key (line 23), auto-creates a **public** bucket (line 40), allows `image/svg+xml`, no server-side size/type re-check, `x-upsert: true`, CORS `*`. Anyone on the internet gets free file hosting on the masjid's Supabase; SVG enables stored XSS on the `*.supabase.co` origin.

### Other high/medium issues
- **H1** — Manager read-only/hide is cosmetic; all write APIs accept any session.
- **H2** — `/api/settings` **GET is unauthenticated** with `Access-Control-Allow-Origin: *` → anonymous callers read bank details/BSB/ABN, allowed domains, analytics ID. PUT only needs *any* session.
- **H3** — **SSRF** in `/api/events/ai-image`: server fetches an arbitrary user-supplied `url` (line 48) with no host allowlist → internal network / cloud-metadata probing.
- **H4** — Stripe: **no webhook exists anywhere**; `origin` validated only by `/^https?:\/\//` → open redirect to attacker domain after payment; no idempotency; raw Stripe errors returned.
- **H5** — `/api/prayer/timetable` is unauthenticated and unbounded: `?from=1970-01-01&to=2100-12-31` fires ~2,700 upstream requests at concurrency 16 → DoS amplification. Masjidbox API key **hardcoded in 3 files**.
- **M1** — No rate limiting on AI routes; `ai-rewrite`/`ai-date` are dead code (missing `OPENAI_API_KEY`) that will silently start billing when the key is added.
- **M2** — `/api/setup` should be deleted.
- **M3** — `next.config.ts` is an **empty object** → no CSP, HSTS, X-Frame-Options (admin is framable → clickjacking), X-Content-Type-Options, Referrer-Policy.
- **M4** — Mass assignment: `const { id, ...updates } = body; update(updates)` in events & forms.
- **M5** — TOCTOU race on `max_responses` (count-then-insert, no transaction).
- **M7** — Settings that look like security controls are **placebo**: `sessionHours`, `auditDays`, `logIp`, `allowedDomains`, `debug` are persisted but **nothing reads them**.

### Good news (verified)
- ✅ **No SQL injection** — all access via Supabase client with parameterized filters.
- ✅ **No secrets logged** — zero `console.*` in admin `src`; Gemini/OpenAI keys used only server-side in headers.
- ✅ `.env.local` correctly gitignored and untracked.
- ✅ `auth/callback` correctly prevents open redirect (`next.startsWith("/") && !next.startsWith("//")`).
- ✅ **TypeScript strict, zero `any`** — good hygiene overall.

---

## 4. 🟠 Public website (`web/`)

### Security
| Severity | Issue | Location |
|---|---|---|
| High | **XSS sink** — `dangerouslySetInnerHTML={{ __html: event.content_html }}` on CMS-supplied HTML with no sanitization | `src/pages/EventDetailPage.jsx:483` |
| High | **Hardcoded API keys in client bundle** — Masjidbox `JejYcMS7…`, YouTube `AIzaSyBE1…` | `src/lib/prayerTimes.js:2`, `src/lib/social.js:3` |
| High | **3 unvalidated `window.location.href =`** (open redirect): `data.register_url`, `json.url`, `ty.redirect_url` | `EventRegisterPage.jsx:51`, `DonatePage.jsx:108`, `FormRenderer.tsx:1167` |
| High | **No security headers** — `vercel.json` has only the SPA rewrite | `web/vercel.json` |
| Med | Supabase anon key exposed (by design) — safe **only if RLS is on** (see C2) | `src/lib/supabase.js` |

### 🔥 Likely crash bug
`src/components/Footer.jsx:31–33` builds social items with `icon: null` for TikTok/Telegram/WhatsApp. The filter at line 34 passes any item with a URL, and line 102 renders `<s.icon size={18} weight="fill" />` unconditionally. **If an admin sets any of those three URLs in settings, React throws "Element type is invalid" and the entire site crashes for every visitor.**

```jsx
{ name: "TikTok", url: s.socials?.tiktok, icon: null },   // line 31
...
<s.icon size={18} weight="fill" />                         // line 102  ← boom
```

### Performance
- **No route code-splitting** — all 11 pages + the 2,100-line form engine are eagerly imported (`App.jsx:6–17`); no `React.lazy` anywhere. **Single JS bundle: 1,096 KB.**
- **1 Hz full-tree re-renders** — `setInterval(() => setNow(new Date()), 1000)` in `PrayerTimesWidget.jsx:44` and `EventDetailPage.jsx:130`.
- **Render-blocking Google Fonts** (3 families) in `index.html:15`.
- **20 OTF Korolev font faces** shipped (`fonts-generated.css:1–20`) in OTF not WOFF2 — most weights unused.
- `dist/` total **4.04 MB**, incl. `phone-*.jpg` at 630 KB and `alfirdaus-hero` at 594 KB.
- Heavy third-party embeds: Facebook SDK iframe, YouTube embed, ~240 flag images from `flagcdn.com` when the phone dropdown opens.

### SEO (poor)
- **Pure client-side SPA**, no prerendering/SSG — crawlers get an empty `<div id="root">` until JS runs.
- `index.html` has only charset/favicon/viewport/description/theme-color/title. **Missing:** canonical, `og:*`, `twitter:*`, robots meta, **JSON-LD** (a mosque with prayer times + events is a prime candidate for `Organization`/`Event` markup).
- **No `sitemap.xml`, no `robots.txt`** (`web/public/` has only 2 SVGs).
- Per-route titles are patched at runtime via `document.title` mutation (`siteSettings.js:62–83`), so the first crawl snapshot gets the generic title.

### Accessibility
- Unnamed search input — `EventsPage.jsx:360–373` (label wraps only an SVG + input, no text).
- `Topbar.jsx:24` dropdown has `aria-haspopup="menu"` but **no `aria-expanded`**, no keyboard focus management.
- Donate preset amounts (`DonatePage.jsx:259–275`) and Timetable mode toggle (`TimetablePage.jsx:323–336`) and event filters (`EventsPage.jsx:377–390`) — **visual-only state**, no `aria-pressed`.
- `TimetablePage` table headers lack `scope="col"`.
- `ImageLightbox.jsx:138` has `role="dialog"` but **no focus trap, no initial focus, no focus restoration**.
- ✅ Positives: heading order generally good; many controls do carry `aria-label`; FAQ has `aria-expanded`; mobile menu has `aria-expanded`.

### Correctness
- Prayer times display correctly pins `Australia/Sydney` (`prayerTimes.js:21`) ✅
- But **countdowns compute in the viewer's timezone** (`prayerTimes.js:203–215`), and `eventTime.js` parses event dates at **local midnight of the visitor** — both wrong for anyone outside Sydney / across DST edges.

### Code quality
- ✅ **Zero `console.log`, TODO, FIXME, HACK** across all of `web/src`.
- ✅ oxlint passes (only 2 fast-refresh warnings in `PhoneInput.tsx`).
- ⚠️ Mixed `.jsx`/`.tsx` with **no `tsconfig.json`** — TS is transpiled by Vite but never type-checked.
- ⚠️ **No linter/test config or scripts** in `web/package.json`.
- ⚠️ **No error boundary anywhere** — any single render error blanks the whole app.
- ⚠️ Duplicated date/badge/countdown helpers across `Events.jsx`, `EventsPage.jsx`, `EventDetailPage.jsx`, `FormRenderer.tsx`.
- ⚠️ Two overlapping prayer components (`PrayerTimes.jsx`, `PrayerTimesWidget.jsx`).

---

## 5. 🟠 Dependency vulnerabilities

**`web/`** — 1 high:
- `source-map-js` (event-loop DoS) — dev-only transitive, `npm audit fix` resolves it.

**`admin/`** — **1 critical, 8 high, 2 moderate**:
- 🔴 **`next@16.3.5` — CRITICAL**, affected range `16.0.0–16.3.7`. 7 advisories incl. **RCE in `next/og` ImageResponse**, SSG/ISR cache poisoning, SSRF in image optimization, dev-server MCP info disclosure. **Fix: `next@16.4.2`.**
- `sharp` (librsvg CVE-2026-96889), `braces`, `brace-expansion`, `fast-glob`, `micromatch`, `decode-uri-component`, `query-string`, `source-map-js` — mostly dev-dep chain via `eslint-config-next`.
- Most fix via `npm audit fix`; the `braces` fix requires `--force` (breaking).

**Action:** upgrade `next` to 16.4.2 before deploying the admin panel.

---

## 6. 🟡 Assets — ~9.5 MiB of waste

**`_saved_assets/`** = 12.80 MiB across 19 files (+ empty `fonts/` dir).

**Critical finding: every file with a `.jpg` extension is actually PNG data.** 12.6 MiB of photo data stored losslessly under `.jpg` names across `_saved_assets` and `admin/public`.

**Exact duplicate groups (identical MD5):**

| Group | Copies | Each | Wasted |
|---|---:|---:|---:|
| `mosque-bg.jpg` + `mosque-bg.png` + `admin/public/masjid-hero.jpg` | 3 | 4,287,564 B | **8.18 MiB** |
| `icon.png`=`favicon.png`=`adaptive-icon.png`=`splash.png`+`web logo-mark.png` | 5 | 96,500 B | 0.37 MiB |
| `masjid-5.jpg` ≡ `admin/public/masjid-bg.jpg` | 2 | 550,571 B | 0.53 MiB |
| `masjid-4.jpg` ≡ `masjid-exterior.jpg` | 2 | 260,691 B | 0.25 MiB |
| `favicon.svg` (web) ≡ `favicon.svg` (admin) | 2 | 101,999 B | 0.10 MiB |
| **Total** | | | **~9.49 MiB** |

**Also >1 MiB individually:** `pattern-blue.png` (3.75 MiB), `pattern-green.png` (2.23 MiB), `admin/public/pattern.png` (1.44 MiB) — all bundled into the web build.

**Cleanup payoff (ordered):**
1. Delete `mosque-bg.png` + `mosque-bg.jpg` from `_saved_assets` → **4.09 MiB**; re-encode the 4.1 MiB `masjid-hero.jpg` to real JPEG/WebP (~450 KB) → **~3.8 MiB runtime saving** too.
2. Collapse 5 identical icon copies → 0.37 MiB.
3. Re-encode all PNG-in-`.jpg` as real JPEG/WebP → **12.6 MiB** format waste.
4. Compress the three pattern PNGs (7.7 MiB combined).

---

## 7. 🟡 Mobile app (`app/`) — empty scaffold

Verbatim `create-expo-app` template. `App.tsx` is the default hello-world (455 bytes). **No Supabase, no navigation, no screens, no network layer.**

- `app.json`: `"name": "app"`, `"slug": "app"` — generic placeholders; **slug must be unique for EAS** → will collide/fail.
- No `ios.bundleIdentifier`, no `android.package`, no `scheme` → cannot build.
- No `splash` entry despite `assets/splash-icon.png` existing.
- No `extra.eas.projectId` → not EAS-ready.
- `LICENSE` ships **Expo's MIT text (© 650 Industries)** — template leftover.
- `icon.png` and `android-icon-foreground.png` are byte-identical (0.4 MB each — very heavy for an icon).

**To make it real:** rename slug, add `expo-router`, install `@supabase/supabase-js` + `async-storage`, port features from `web/src` (ideally via a shared package), add fonts/branding, wire splash, add EAS config.

---

## 8. 🟡 Code duplication (~3,290 lines)

The form engine is copied verbatim between `web/` and `admin/`:

| File | admin | web | Identical | Overlap |
|---|---:|---:|---:|---|
| `lib/forms.ts` | 1,201 | 1,201 | 1,199 | **99.8%** |
| `components/forms/FormRenderer.tsx` | 1,721 | 1,723 | 1,716 | **99.7%** |
| `components/forms/PhoneInput.tsx` | 271 | 269 | 269 | **99.3%** |
| `components/forms/meta.tsx` | 88 | 88 | 87 | **98.9%** |

Plus ported copies of `eventTime.ts` ("Ported from web/src/lib/eventTime.js") and `dateLabels.ts` ("Mirrors web/src/lib/eventTime.js"), and `globals.css` mirroring `index.css`.

**Any form bug fix must now be applied twice** or the two will drift. → Extract a shared `packages/forms` package.

---

## 9. 🟡 Giant files & code smells

| File | Size | Issue |
|---|---|---|
| `admin/src/app/dashboard/register/[id]/page.tsx` | **100 KB / 2,324 lines** | One component: builder + 7 panels + preview + publish + results |
| `admin/src/app/globals.css` | **272 KB / ~10,600 lines** | Single stylesheet; **contains mojibake** (`â•â•â•` at 10584–86) — encoding corruption |
| `admin/src/app/dashboard/events/[id]/page.tsx` | 54 KB / 1,426 lines | |
| `web/src/components/forms/FormRenderer.tsx` | 58 KB / 1,723 lines | ~20 field types inline |
| `web/src/form.css` | 45 KB / 2,103 lines | For one route |

**Bugs found:**
- 🔴 **Broken password reset** — `login/page.tsx:86` redirects to `/reset-password`, **no such route exists** → reset emails land on a 404.
- `TopBar.tsx:10` — `const NOTIF_COUNT = 3;` fake notification badge rendered unconditionally; user role hardcoded `"Admin"` even for managers.
- Autosave race in `register/[id]` — concurrent whole-document PUTs, last-write-wins, stale `dirty` state.
- Uncancelled fetch in `events/[id]:191–218` → setState after unmount.
- Slug race in `api/events/route.ts:75–86` — check-then-insert; concurrent creates surface a raw 500 instead of 409.
- `newColumnsOk` module cache never invalidates → silently drops columns until restart.
- Permission-key mismatch: managers API only recognizes `overview|events|register|settings`, but UI uses `responses`/`prayer` → **the "Responses" permission column in settings is silently discarded**.

---

## 10. Prioritized action list

### 🔴 Immediate (this week)
1. **Fix the live domain.** The apex + `www` are showing SSL errors. Reissue the cert covering `masjidassunnah.com.au` + `www` (+ `app.`), and decide: deploy this codebase, or harden the WordPress site.
2. **Harden the live WordPress** — remove `/wp-content/debug.log` public access, disable user enumeration, delete `readme.html`, block direct theme source access.
3. **Add `requireAdmin()` server-side** to `/api/managers` (esp. PATCH role, DELETE), `/api/settings` PUT, and enforce `perms` on events/forms writes.
4. **Verify live RLS state** with the anon-key probes; delete `supabase-migration-events.sql`, the `USING (true)` policies, and the `/api/setup` route.
5. **Fix the Footer crash** — guard `s.icon` at `Footer.jsx:102`.
6. **Upgrade `next` to 16.4.2** (critical RCE).

### 🟠 High (this month)
7. Lock down `/api/forms/upload` (auth or signed intent, MIME sniffing, no SVG, per-IP quotas).
8. Add a signature-verified **Stripe webhook**; fix the `origin` open redirect with a strict allowlist; add idempotency.
9. Sanitize `event.content_html` with DOMPurify before `dangerouslySetInnerHTML`.
10. Move hardcoded Masjidbox + YouTube keys to env / proxy them; restrict YouTube key by HTTP referrer.
11. Cap and authenticate `/api/prayer/timetable` (validate `from`→`to` span).
12. Add security headers (CSP, HSTS, X-Frame-Options, X-Content-Type-Options, Referrer-Policy) to both apps.
13. Create the missing `/reset-password` route.
14. Fix SSRF in `/api/events/ai-image` with a `*.supabase.co` host allowlist.

### 🟡 Medium (next quarter)
15. Add route-level code-splitting (`React.lazy`) — should cut the 1.1 MB initial bundle substantially.
16. Add SEO: prerendering/SSG, canonical + OG + Twitter tags, **JSON-LD** (`Organization`, `Event`, prayer times), `sitemap.xml`, `robots.txt`.
17. A11y pass: search input label, `aria-expanded`/`aria-pressed` on toggles/filters, lightbox focus trap, table `scope`.
18. Extract the ~3,300 duplicated form lines into a shared package.
19. Clean up ~9.5 MiB duplicate assets; re-encode PNG-in-`.jpg` as real JPEG/WebP; compress the 3 pattern PNGs.
20. Replace 1 Hz `setInterval` re-renders with a targeted countdown.
21. Add an error boundary to the web app.
22. Decide the mobile app's fate — build it properly (shared package) or remove the scaffold.
23. Add tests + a lint script to `web/`; add `tsconfig.json` for the TS files there.
