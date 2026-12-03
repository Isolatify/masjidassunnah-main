import { useCallback, useEffect, useRef, useState } from "react";
import { ApiException, parseColor } from "./api";
import {
  boardDate,
  COLUMN_KEYS,
  COLUMN_LABELS,
  countdownParts,
  dateKey,
  dayTime,
  hhmm,
  iqamahFor,
  nextAthan,
  type BoardDay,
} from "./boardData";
import { DEFAULT_BRAND, device, PREVIEW } from "./device";
import { cachedDays, refreshTimings } from "./timings";
import { useViewport } from "./useViewport";
import "./BoardScreen.css";

interface Props {
  /** This screen is the one on stage: run its clock, polls and fetches. */
  active: boolean;
  /** It is playing its exit — stay visible for the crossfade, stop timers. */
  exiting: boolean;
  /** The dashboard dropped this device (or its row vanished). */
  onUnpaired: () => void;
}

const STRIP_HEIGHT = 288;
const MUTED_TARGET = "#9ba4ab";

/** Labels, dates and footers: the brand mixed toward gray so they read as
    the same family in any colorway (mutedOf). */
function lerpHex(from: string, to: string, t: number): string {
  const a = parseColor(from, "#000000");
  const b = parseColor(to, "#000000");
  const ch = (i: number): number =>
    Math.round(
      Number.parseInt(a.slice(1 + i * 2, 3 + i * 2), 16) * (1 - t) +
        Number.parseInt(b.slice(1 + i * 2, 3 + i * 2), 16) * t,
    );
  return `#${[ch(0), ch(1), ch(2)].map((v) => v.toString(16).padStart(2, "0")).join("")}`;
}

/** The live display: owns the clock, the polling and the fetching, and
   paints the board scaled to whatever screen it is on. */
export default function BoardScreen({ active, exiting, onUnpaired }: Props) {
  const [now, setNow] = useState(() => new Date());
  const [days, setDays] = useState<BoardDay[]>(cachedDays);
  const [brandHex, setBrandHex] = useState(device.colorHex);

  const viewport = useViewport();
  const unpairedRef = useRef(onUnpaired);
  unpairedRef.current = onUnpaired;
  const daysRef = useRef(days);
  daysRef.current = days;

  const brand = parseColor(brandHex, DEFAULT_BRAND);
  const muted = lerpHex(brand, MUTED_TARGET, 0.55);
  const pale = lerpHex("#ffffff", brand, 0.48);

  const load = useCallback(async (): Promise<void> => {
    await refreshTimings(device.serverUrl, dateKey(new Date()));
    setDays(cachedDays());
  }, []);

  /* Prefetch on mount (also warms the shared cache during pairing), then
     refresh on a timer while on stage. */
  useEffect(() => {
    void load();
  }, [load]);

  const pollStatus = useCallback(async (): Promise<void> => {
    if (PREVIEW) return;
    try {
      const status = await device.refreshStatus();
      if (!status.isPaired) {
        unpairedRef.current();
        return;
      }
      setBrandHex(device.colorHex);
    } catch (e) {
      if (e instanceof ApiException && e.notRegistered) {
        device.reidentify();
        unpairedRef.current();
      }
      /* Unreachable: carry on displaying the last known state. */
    }
  }, []);

  useEffect(() => {
    if (!active) return;

    /* One tick a second drives the countdown and the clock; the day
       rollover is checked here too, so a screen left up overnight fetches
       the new day. */
    const second = window.setInterval(() => {
      const t = new Date();
      const first = daysRef.current[0];
      if (first && first.dateKey !== dateKey(t)) void load();
      setNow(t);
    }, 1000);

    /* Heartbeat / colour changes — 30s matches the dashboard's Online
       window. */
    const heartbeat = window.setInterval(() => {
      void pollStatus();
    }, 30_000);

    const refresh = window.setInterval(() => {
      void load();
    }, 15 * 60 * 1000);

    return () => {
      window.clearInterval(second);
      window.clearInterval(heartbeat);
      window.clearInterval(refresh);
    };
  }, [active, load, pollStatus]);

  /* ── Data for this frame ── */
  const next = nextAthan(days, now);
  const parts = next
    ? countdownParts(next.at, now)
    : (["--", "--", "--"] as [string, string, string]);
  const today = days.length > 0 ? days[0] : null;
  const clock = hhmm(now);

  const cells = COLUMN_KEYS.map((key, i) => ({
    label: COLUMN_LABELS[i],
    time: today ? dayTime(today, key) : "",
    iqamah:
      key === "Sunrise"
        ? "--"
        : today
          ? iqamahFor(today, key.toLowerCase())
          : "--",
    isNext: next !== null && next.key === key,
  }));

  /* Letterbox the 1920×1080 canvas, then paint the bars in the two colours
     the board itself would have drawn there: brand above the strip line,
     strip white below it. Without this every non-16:9 display grew a green
     border. */
  const { s } = viewport;
  const offsetY = (viewport.h - 1080 * s) / 2;
  const stripTop = Math.max(0, offsetY + (1080 - STRIP_HEIGHT) * s);

  const rootStyle = {
    background: `linear-gradient(to bottom, ${brand} 0, ${brand} ${stripTop}px, var(--strip) ${stripTop}px, var(--strip) 100%)`,
    "--brand": brand,
    "--bd-muted": muted,
    "--bd-pale": pale,
  } as React.CSSProperties;

  return (
    <div
      className={`screen board-screen${active ? " screen-enter" : ""}${
        exiting ? " screen-exit" : ""
      }`}
      style={rootStyle}
    >
      <div className="zoom">
        <div className="canvas" style={{ "--s": s } as React.CSSProperties}>
          <div className="bd-headline">
            {next ? (
              <>
                THE CALL TO PRAYER OF{" "}
                <span className="bd-pale">{next.name.toUpperCase()} </span>IS IN
              </>
            ) : (
              "THE CALL TO PRAYER IS IN"
            )}
          </div>

          <div className="bd-countdown">
            <span className="bd-num">
              <span>{parts[0]}</span>
            </span>
            <span className="bd-colon">:</span>
            <span className="bd-num">
              <span>{parts[1]}</span>
            </span>
            <span className="bd-colon">:</span>
            <span className="bd-num">
              <span>{parts[2]}</span>
            </span>
          </div>

          <div className="bd-pills">
            <span className="bd-pill">
              <span>HOURS</span>
            </span>
            <span className="bd-pill">
              <span>MINUTES</span>
            </span>
            <span className="bd-pill">
              <span>SECONDS</span>
            </span>
          </div>

          <div className="bd-strip">
            <div className="bd-panel" />
            <div className="bd-scallop" />

            {[640, 896, 1152, 1408, 1664].map((x) => (
              <div key={x}>
                <div className="bd-divider" style={{ left: x }} />
                <div className="bd-node" style={{ left: x }} />
              </div>
            ))}

            <div className="bd-clock">
              <span>{clock.replace(":", " : ")}</span>
            </div>
            <div className="bd-date">
              <span>{boardDate(now)}</span>
            </div>

            {cells.map((cell, i) => (
              <div
                key={cell.label}
                className={`bd-col${cell.isNext ? " is-next" : ""}`}
                style={{ left: 384 + 256 * i }}
              >
                {cell.isNext && <div className="bd-next" />}
                <div className="bd-label">
                  <span>{cell.label}</span>
                </div>
                <div className="bd-time">
                  <span>{cell.time}</span>
                </div>
                <div className="bd-iq">
                  <span>{cell.iqamah}</span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
