import { useEffect, useRef, useState } from "react";
import { ApiException } from "./api";
import { device, deviceModel, osName } from "./device";
import ServerDialog from "./ServerDialog";
import "./PairingScreen.css";

interface Props {
  /** This screen is the one on stage: run its logic and play its entrance. */
  active: boolean;
  /** It is playing its exit — stay visible for the crossfade, stop polling. */
  exiting: boolean;
  onPaired: () => void;
}

const NOTE_DEFAULT =
  "Go to the screens dashboard and enter this 6-digit PIN";
const NOTE_OFFLINE =
  "Can't reach the dashboard — long-press the footer to change the address";

/** The wireframe: logo, wall-sized PIN, one instruction line, status
   footer. Polls every few seconds, so the moment an admin finishes Link New
   Device this screen swaps itself for the board. */
export default function PairingScreen({ active, exiting, onPaired }: Props) {
  const [offline, setOffline] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [code, setCode] = useState<string | null>(device.code);
  const [dialogOpen, setDialogOpen] = useState(false);

  const busyRef = useRef(false);
  const pairedRef = useRef(onPaired);
  const pressTimer = useRef<number | null>(null);
  const longPressed = useRef(false);

  /* first() and tick() call each other (a 404 during a poll restarts the
     whole registration), so they reach through a ref instead of closing
     over each other's latest render. */
  const fns = useRef<{
    first: () => Promise<void>;
    tick: () => Promise<void>;
  }>({ first: async () => {}, tick: async () => {} });

  async function first(): Promise<void> {
    if (busyRef.current) return;
    busyRef.current = true;
    try {
      if (!device.code) {
        setCode(await device.register());
      }
      setError(null);
      setOffline(false);
    } catch (e) {
      if (e instanceof ApiException) {
        setOffline(e.unreachable);
        setError(e.unreachable ? null : e.message);
      } else {
        setError("Unexpected answer from the dashboard");
      }
      return;
    } finally {
      busyRef.current = false;
    }
    await fns.current.tick();
  }

  async function tick(): Promise<void> {
    if (busyRef.current) return;
    if (!device.code) {
      await fns.current.first();
      return;
    }
    try {
      const status = await device.refreshStatus();
      if (status.isPaired) {
        pairedRef.current();
        return;
      }
      setCode(status.code ?? device.code);
      setOffline(false);
      setError(null);
    } catch (e) {
      if (e instanceof ApiException && e.notRegistered) {
        // The dashboard has no row for us any more — start again cleanly.
        device.reidentify();
        setCode(null);
        await fns.current.first();
        return;
      }
      if (e instanceof ApiException) {
        setOffline(e.unreachable);
        setError(e.unreachable ? null : e.message);
      }
    }
  }

  pairedRef.current = onPaired;
  useEffect(() => {
    fns.current = { first, tick };
  });

  /* First contact when this screen takes the stage, then a poll every few
     seconds while it waits. */
  useEffect(() => {
    if (!active) return;
    setCode(device.code);
    void fns.current.first();
    const timer = window.setInterval(() => {
      void fns.current.tick();
    }, 5000);
    return () => window.clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active]);

  useEffect(() => {
    return () => {
      if (pressTimer.current !== null) window.clearTimeout(pressTimer.current);
    };
  }, []);

  function handlePointerDown(): void {
    longPressed.current = false;
    pressTimer.current = window.setTimeout(() => {
      longPressed.current = true;
      setDialogOpen(true);
    }, 500);
  }

  function handlePointerUp(): void {
    if (pressTimer.current !== null) {
      window.clearTimeout(pressTimer.current);
      pressTimer.current = null;
    }
    if (longPressed.current) return;
    void fns.current.tick();
  }

  function handlePointerCancel(): void {
    if (pressTimer.current !== null) {
      window.clearTimeout(pressTimer.current);
      pressTimer.current = null;
    }
  }

  async function saveServer(url: string): Promise<void> {
    setDialogOpen(false);
    device.setServerUrl(url);
    setCode(device.code);
    await fns.current.first();
  }

  /* The instruction line carries a real problem when there is one —
     swapping in place keeps the escape hatch (long-press the footer) in the
     same spot the user is already reading. */
  const note = error ?? (offline ? NOTE_OFFLINE : NOTE_DEFAULT);
  const noteIsError = error !== null || offline;
  const isOff = offline || error !== null;

  return (
    <div
      className={`screen pairing-screen${active ? " screen-enter" : ""}${
        exiting ? " screen-exit" : ""
      }`}
    >
      <div className="zoom">
        <div className="canvas">
          <img className="pw-anim pw-logo" src="/logo-color.png" alt="" />

          <div
            className={`pw-anim pw-pin${code ? "" : " pw-pin--placeholder"}`}
          >
            {code ?? "------"}
          </div>

          <div className="pw-anim pw-note">
            <span
              className={`pw-note-icon${noteIsError ? " is-error" : ""}`}
              aria-hidden="true"
            />
            <span
              className={`pw-note-text${noteIsError ? " is-error" : ""}`}
            >
              {note}
            </span>
          </div>

          <div
            className="pw-anim pw-footer"
            onPointerDown={handlePointerDown}
            onPointerUp={handlePointerUp}
            onPointerLeave={handlePointerCancel}
            onPointerCancel={handlePointerCancel}
            onContextMenu={(e) => e.preventDefault()}
          >
            <span>Device ID: {device.shortId}</span>
            <span className="pw-sep">|</span>
            <span>Device Model: {deviceModel()}</span>
            <span className="pw-sep">|</span>
            <span>OS {osName()}</span>
            <span className="pw-sep">|</span>
            <span className={`pw-status${isOff ? " is-off" : " is-on"}`}>
              {isOff ? "Offline" : "Online"}
            </span>
          </div>
        </div>
      </div>

      {dialogOpen && (
        <ServerDialog
          brand={device.brand}
          current={device.serverUrl}
          onCancel={() => setDialogOpen(false)}
          onSave={(url) => void saveServer(url)}
        />
      )}
    </div>
  );
}
