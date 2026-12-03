/* The board's week of prayer times lives in one shared cache: the app
   prefetches it at startup so the pairing → board transition never lands on
   an empty board, and the display keeps one copy for its 15-minute refresh
   and midnight rollover. */

import { Api } from "./api";
import { boardDayFromJson, dateKey, type BoardDay } from "./boardData";

const STORAGE_KEY = "screen.timings.week";

let days: BoardDay[] = [];
let inflight: Promise<void> | null = null;

/* A relaunch used to paint `--` until the first fetch landed — on a display
   that reboots nightly that flash is the first thing anyone sees. The last
   week is kept in localStorage instead, but only trusted while it still
   contains today: an ancient week would show stale times as truth. */
function hydrate(): void {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return;
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) return;
    const week = parsed
      .filter((d): d is Record<string, unknown> => !!d && typeof d === "object")
      .map(boardDayFromJson)
      .filter((d) => d.dateKey.length > 0);
    if (week.some((d) => d.dateKey === dateKey(new Date()))) days = week;
  } catch {
    /* corrupt or unavailable storage — start empty, the fetch fills it */
  }
}

function persist(): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(days));
  } catch {
    /* quota / private mode — the in-memory cache still works */
  }
}

hydrate();

/** The last successfully loaded week (possibly empty until the first fetch
    lands on a device that has never run). */
export function cachedDays(): BoardDay[] {
  return days;
}

/** Fetch (or join an in-flight fetch of) the week starting at [dateKey].
    Failures keep whatever is already cached — a dropped network must never
    blank a live display. */
export function refreshTimings(base: string, dateKey: string): Promise<void> {
  if (inflight) return inflight;
  inflight = (async () => {
    try {
      const raw = await new Api(base).timings(dateKey);
      const parsed = raw
        .filter((d): d is Record<string, unknown> => !!d && typeof d === "object")
        .map(boardDayFromJson);
      if (parsed.length > 0) {
        days = parsed;
        persist();
      }
    } catch {
      /* keep the last known week */
    } finally {
      inflight = null;
    }
  })();
  return inflight;
}
