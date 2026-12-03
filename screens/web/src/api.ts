/* Why the device talks to the dashboard's own API instead of Supabase: the
   device holds only a per-install secret, every write stays behind the
   dashboard's service role and the anon key never leaves the server.
   Ported from the reference app's api.dart. */

export class ApiException extends Error {
  readonly statusCode: number | undefined;

  constructor(message: string, statusCode?: number) {
    super(message);
    this.name = "ApiException";
    this.statusCode = statusCode;
  }

  /** The server has no row for this install (fresh device, or the table was
      reset) — the caller should register again. */
  get notRegistered(): boolean {
    return this.statusCode === 404;
  }

  get unreachable(): boolean {
    return this.statusCode === undefined;
  }
}

export interface ScreenStatus {
  status: string; // pending | paired
  /** status === "paired", precomputed so no caller has to string-compare. */
  isPaired: boolean;
  name?: string;
  color?: string;
  code?: string;
}

const TIMEOUT_MS = 10_000;

export class Api {
  /** "" means same origin — in dev the Vite proxy forwards /api to the
      admin server, in production the build may be served beside it. */
  readonly base: string;

  constructor(base: string) {
    this.base = (base ?? "").trim().replace(/\/+$/, "");
  }

  private get label(): string {
    return this.base || window.location.origin;
  }

  private async post(path: string, body: unknown): Promise<Response> {
    try {
      return await fetch(this.base + path, {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify(body),
        signal: AbortSignal.timeout(TIMEOUT_MS),
      });
    } catch {
      throw new ApiException(`Could not reach the dashboard at ${this.label}`);
    }
  }

  private async decode(res: Response): Promise<Record<string, unknown>> {
    try {
      const json: unknown = await res.json();
      if (json && typeof json === "object" && !Array.isArray(json)) {
        return json as Record<string, unknown>;
      }
    } catch {
      /* fall through — a proxy error page, not JSON */
    }
    throw new ApiException(
      `Unexpected answer from the dashboard (HTTP ${res.status})`,
      res.status,
    );
  }

  /** Called once per install: mints the pairing code the screen displays and
      starts the heartbeat that reads as Online in the dashboard. */
  async register(input: {
    id: string;
    deviceId: string;
    secret: string;
  }): Promise<string> {
    const res = await this.post("/api/screens/register", input);
    const json = await this.decode(res);
    if (res.status !== 200 || json.success !== true) {
      throw new ApiException(
        String(
          json.error ?? "The dashboard refused to register this screen",
        ),
        res.status,
      );
    }
    return String(json.code);
  }

  /** Pairing check + heartbeat. 404 means the row is gone (or the secret no
      longer matches) — the caller re-registers. */
  async status(input: { id: string; secret: string }): Promise<ScreenStatus> {
    const res = await this.post("/api/screens/status", input);
    const json = await this.decode(res);
    if (res.status === 404) {
      throw new ApiException("Screen not registered", 404);
    }
    if (res.status !== 200 || json.success !== true) {
      throw new ApiException(
        String(json.error ?? "Status check failed"),
        res.status,
      );
    }
    const status = String(json.status ?? "pending");
    return {
      status,
      isPaired: status === "paired",
      name: typeof json.name === "string" ? json.name : undefined,
      color: typeof json.color === "string" ? json.color : undefined,
      code: typeof json.code === "string" ? json.code : undefined,
    };
  }

  /** A week of times from [dateKey], the same payload the dashboard's board
      renders. */
  async timings(dateKey: string, days = 7): Promise<unknown[]> {
    let res: Response;
    try {
      res = await fetch(
        `${this.base}/api/prayer/timings?date=${encodeURIComponent(dateKey)}&days=${days}`,
        { signal: AbortSignal.timeout(TIMEOUT_MS) },
      );
    } catch {
      throw new ApiException(`Could not reach the dashboard at ${this.label}`);
    }
    const json = await this.decode(res);
    if (json.success !== true) {
      throw new ApiException(
        String(json.error ?? "Prayer times failed"),
        res.status,
      );
    }
    return Array.isArray(json.days) ? json.days : [];
  }
}

/** "#0f4a36" / "0f4a36" / anything unusable → the default colorway. */
export function parseColor(raw: unknown, fallback: string): string {
  let value = typeof raw === "string" ? raw.trim() : "";
  if (value.startsWith("#")) value = value.slice(1);
  if (value.length === 6 || value.length === 8) {
    if (/^[0-9a-fA-F]+$/.test(value)) {
      // 8-digit input is ARGB (the dashboard's Flutter-era rows): keep RGB.
      return "#" + value.slice(-6).toLowerCase();
    }
  }
  return fallback;
}
