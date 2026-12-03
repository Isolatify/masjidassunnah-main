/* The slice of /api/prayer/timings the board renders, plus the rule that
   picks the prayer the headline is counting down to. Ported from the
   reference app's board_data.dart. */

export interface BoardDay {
  dateKey: string; // YYYY-MM-DD
  timings: Record<string, string>; // Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha
  iqamah: Record<string, string>; // fajr, dhuhr, asr, maghrib, isha
}

function str(v: unknown): string {
  return typeof v === "string" ? v : "";
}

export function boardDayFromJson(json: Record<string, unknown>): BoardDay {
  const timings: Record<string, string> = {};
  const rawTimings = json.timings;
  if (rawTimings && typeof rawTimings === "object") {
    for (const [k, v] of Object.entries(rawTimings as Record<string, unknown>)) {
      timings[k] = str(v);
    }
  }
  const iqamah: Record<string, string> = {};
  const rawIqamah = json.iqamah;
  if (rawIqamah && typeof rawIqamah === "object") {
    for (const [k, v] of Object.entries(rawIqamah as Record<string, unknown>)) {
      iqamah[k] = str(v);
    }
  }
  return { dateKey: str(json.dateKey), timings, iqamah };
}

/** "04:04" on this day, or "" when the API hasn't sent it. */
export function dayTime(day: BoardDay, key: string): string {
  const raw = day.timings[key] ?? "";
  return raw.length >= 5 ? raw.substring(0, 5) : "";
}

/** The iqamah box under a prayer; sunrise has none, so it reads "--". */
export function iqamahFor(day: BoardDay, key: string): string {
  return day.iqamah[key] ?? "--";
}

/** The six columns the strip shows, in board order. */
export const COLUMN_KEYS = [
  "Fajr",
  "Sunrise",
  "Dhuhr",
  "Asr",
  "Maghrib",
  "Isha",
] as const;

export const COLUMN_LABELS = [
  "FAJR",
  "SHURUQ",
  "DHUHR",
  "ASR",
  "MAGHRIB",
  "ISHA",
];

/** The five prayers the call to prayer counts down to. */
export const ATHAN_KEYS = ["Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"];

export interface NextPrayer {
  name: string; // display label, e.g. "Asr"
  key: string; // timing key, e.g. "Asr"
  at: Date; // the athan moment
}

function athanAt(day: BoardDay, key: string): Date | null {
  const time = dayTime(day, key);
  if (!time) return null;
  const at = new Date(`${day.dateKey}T${time}:00`);
  return Number.isNaN(at.getTime()) ? null : at;
}

/** The next athan after [now], looking through the preloaded week so the
    countdown rolls over into tomorrow's Fajr after Isha. */
export function nextAthan(days: BoardDay[], now: Date): NextPrayer | null {
  let best: NextPrayer | null = null;
  for (const day of days) {
    for (const key of ATHAN_KEYS) {
      const at = athanAt(day, key);
      if (!at || at.getTime() <= now.getTime()) continue;
      if (best === null || at.getTime() < best.at.getTime()) {
        best = { name: key, key, at };
      }
    }
  }
  return best;
}

export function two(value: number): string {
  return String(value).padStart(2, "0");
}

/** 24-hour clock, "15:01". */
export function hhmm(t: Date): string {
  return `${two(t.getHours())}:${two(t.getMinutes())}`;
}

/** The countdown split into its three pill-sized pieces. */
export function countdownParts(d: Date, now: Date): [string, string, string] {
  const ms = d.getTime() - now.getTime();
  const total = Math.max(0, Math.floor(ms / 1000));
  return [
    two(Math.floor(total / 3600)),
    two(Math.floor(total / 60) % 60),
    two(total % 60),
  ];
}

const WEEKDAYS = [
  "SUNDAY",
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
  "SATURDAY",
];

const MONTHS = [
  "JAN",
  "FEB",
  "MAR",
  "APR",
  "MAY",
  "JUN",
  "JUL",
  "AUG",
  "SEP",
  "OCT",
  "NOV",
  "DEC",
];

/** "THURSDAY JUN 4, 2026" — the reference's date line. */
export function boardDate(t: Date): string {
  return `${WEEKDAYS[t.getDay()]} ${MONTHS[t.getMonth()]} ${t.getDate()}, ${t.getFullYear()}`;
}

/** Local-time date key, "2026-11-14". */
export function dateKey(t: Date): string {
  return `${t.getFullYear()}-${two(t.getMonth() + 1)}-${two(t.getDate())}`;
}
