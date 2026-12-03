/* Everything the screen remembers between launches. Identity (id + secret)
   and the pairing itself are written the moment they exist, so reloading the
   page resumes on the display instead of asking for a code again. Ported
   from the reference app's device.dart — localStorage is synchronous, so
   there is no async load step like SharedPreferences needed. */

import { Api, parseColor, type ScreenStatus } from "./api";

/** Kept in sync with package.json (`version:`) — surfaced in the pairing
    screen's footer so a device in the field can be identified over the
    phone. */
export const APP_VERSION = "1.0.0";

/** `?preview` shows the board without a pairing — a design check that needs
    no device row in the dashboard. Never link a previewed display: it never
    reports itself. */
export const PREVIEW = new URLSearchParams(window.location.search).has(
  "preview",
);

/** Default colorway — Masjid green. Overwritten by the `color` stored on
    this screen's row in the dashboard, so every display can be recoloured. */
export const DEFAULT_BRAND = "#0f4a36";

/** What the build is pointed at until someone overrides it on the device:
    empty (same origin) by default — dev proxies through Vite, and a
    production build served beside the dashboard needs nothing either. Set
    VITE_API_BASE at build time or long-press the pairing footer. */
const DEFAULT_SERVER: string =
  (import.meta.env.VITE_API_BASE as string | undefined) ?? "";

const K = {
  id: "screen.id",
  deviceId: "screen.deviceId",
  secret: "screen.secret",
  status: "screen.status",
  code: "screen.code",
  name: "screen.name",
  color: "screen.color",
  server: "screen.serverUrl",
} as const;

function read(key: string): string | null {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function write(key: string, value: string | null): void {
  try {
    if (value === null) window.localStorage.removeItem(key);
    else window.localStorage.setItem(key, value);
  } catch {
    /* private mode / storage full — the session still works, it just
       won't remember across a reload */
  }
}

/** RFC-4122 shaped v4 uuid, made from getRandomValues — which is available
    even on insecure LAN origins where crypto.randomUUID is not. */
function uuid(): string {
  const b = new Uint8Array(16);
  crypto.getRandomValues(b);
  b[6] = (b[6] & 0x0f) | 0x40;
  b[8] = (b[8] & 0x3f) | 0x80;
  const hex: string[] = [];
  for (const v of b) hex.push(v.toString(16).padStart(2, "0"));
  return (
    `${hex.slice(0, 4).join("")}-${hex.slice(4, 6).join("")}-` +
    `${hex.slice(6, 8).join("")}-${hex.slice(8, 10).join("")}-` +
    hex.slice(10, 16).join("")
  );
}

function hexBytes(bytes: number): string {
  const b = new Uint8Array(bytes);
  crypto.getRandomValues(b);
  let out = "";
  for (const v of b) out += v.toString(16).padStart(2, "0");
  return out.toUpperCase();
}

/** WIN / MAC / AND / IOS / LNX — the same prefixes the reference app used,
    read off the user agent since a browser can't ask the OS. */
function platformCode(): string {
  const ua = navigator.userAgent;
  if (/Windows/i.test(ua)) return "WIN";
  if (/Android/i.test(ua)) return "AND";
  if (/iPhone|iPad|iPod/i.test(ua)) return "IOS";
  if (/Mac OS X|Macintosh/i.test(ua)) return "MAC";
  if (/Linux/i.test(ua)) return "LNX";
  return "WEB";
}

/** "Windows" / "macOS" / … for the footer, the way Platform.operatingSystem
    read to a Dart eye. */
export function osName(): string {
  const ua = navigator.userAgent;
  if (/Windows/i.test(ua)) return "Windows";
  if (/Android/i.test(ua)) return "Android";
  if (/iPhone|iPad|iPod/i.test(ua)) return "iOS";
  if (/Mac OS X|Macintosh/i.test(ua)) return "macOS";
  if (/Linux/i.test(ua)) return "Linux";
  return "Web";
}

/** The device model line: a browser can't read the OS hostname, so the
    page's host is the honest stand-in (the kiosk's own name when it is
    served from the device). */
export function deviceModel(): string {
  return window.location.hostname || "local";
}

export class DeviceState {
  /** Generated once per install; the dashboard row's primary key. Replaced
      only if the dashboard has no row for us any more (reidentify). */
  id: string;
  /** Human-readable install id ("WIN-8F3A2B") shown in the footer. */
  readonly deviceId: string;
  /** Proves ownership to the API — never leaves the device. */
  secret: string;
  status: string; // pending | paired
  code: string | null;
  name: string | null;
  colorHex: string;
  serverUrl: string;

  private constructor(init: {
    id: string;
    deviceId: string;
    secret: string;
    status: string;
    code: string | null;
    name: string | null;
    colorHex: string;
    serverUrl: string;
  }) {
    this.id = init.id;
    this.deviceId = init.deviceId;
    this.secret = init.secret;
    this.status = init.status;
    this.code = init.code;
    this.name = init.name;
    this.colorHex = init.colorHex;
    this.serverUrl = init.serverUrl;
  }

  static load(): DeviceState {
    let id = read(K.id);
    let secret = read(K.secret);
    let deviceId = read(K.deviceId);

    if (!id || !secret) {
      id = uuid();
      secret = uuid();
      write(K.id, id);
      write(K.secret, secret);
    }
    if (!deviceId) {
      deviceId = `${platformCode()}-${hexBytes(3)}`;
      write(K.deviceId, deviceId);
    }

    return new DeviceState({
      id,
      deviceId,
      secret,
      status: read(K.status) ?? "pending",
      code: read(K.code),
      name: read(K.name),
      colorHex: read(K.color) ?? DEFAULT_BRAND,
      serverUrl: read(K.server) ?? DEFAULT_SERVER,
    });
  }

  get isPaired(): boolean {
    return this.status === "paired";
  }

  get brand(): string {
    return parseColor(this.colorHex, DEFAULT_BRAND);
  }

  get api(): Api {
    return new Api(this.serverUrl);
  }

  private set(key: string, value: string | null): void {
    write(key, value);
  }

  /** First launch (or the row was deleted): mint the pairing code. */
  async register(): Promise<string> {
    const code = await this.api.register({
      id: this.id,
      deviceId: this.deviceId,
      secret: this.secret,
    });
    this.code = code;
    this.set(K.code, code);
    return code;
  }

  /** Poll result: picks up pairing, plus the latest name/color. A 404 wipes
      the identity so the next call starts a clean registration. */
  async refreshStatus(): Promise<ScreenStatus> {
    const result = await this.api.status({
      id: this.id,
      secret: this.secret,
    });
    this.status = result.status;
    this.code = result.code ?? this.code;
    this.name = result.name ?? null;
    this.colorHex = result.color ?? this.colorHex;
    this.set(K.status, this.status);
    this.set(K.code, this.code);
    this.set(K.name, this.name);
    this.set(K.color, this.colorHex);
    return result;
  }

  /** The dashboard unlinked this display, or its row disappeared. */
  resetPairing(): void {
    this.status = "pending";
    this.set(K.status, "pending");
  }

  /** The dashboard has no row for us (fresh database, or a wiped secret):
      take a fresh identity so the next registration creates a new row
      instead of colliding with a primary key we no longer own. */
  reidentify(): void {
    this.id = uuid();
    this.secret = uuid();
    this.status = "pending";
    this.code = null;
    this.name = null;
    this.set(K.id, this.id);
    this.set(K.secret, this.secret);
    this.set(K.status, "pending");
    this.set(K.code, null);
    this.set(K.name, null);
  }

  setServerUrl(url: string): void {
    this.serverUrl = url.trim();
    this.set(K.server, this.serverUrl);
  }

  /** Short form of the install id, same shape the dashboard prints:
      3F2A-91C4. */
  get shortId(): string {
    const hex = this.id.replaceAll("-", "").slice(0, 8).toUpperCase();
    return `${hex.slice(0, 4)}-${hex.slice(4)}`;
  }
}

/** One instance for the whole session — the page's identity is the
    install's identity. */
export const device = DeviceState.load();
