import { useEffect, useRef, useState } from "react";
import BoardScreen from "./BoardScreen";
import { dateKey } from "./boardData";
import { device, PREVIEW } from "./device";
import PairingScreen from "./PairingScreen";
import { refreshTimings } from "./timings";

type View = "pairing" | "board";

/** One stage, two screens: the active one runs, and for one crossfade the
   outgoing one stays mounted on top while it fades and eases back. Timing
   lives here so no screen ever has to know how the swap is built. */
export default function App() {
  const [view, setView] = useState<View>(
    PREVIEW || device.isPaired ? "board" : "pairing",
  );
  const [prev, setPrev] = useState<View | null>(null);
  const viewRef = useRef(view);
  const timerRef = useRef<number | null>(null);

  /* Warm the board's week of times before anyone could possibly pair, so
     the transition never lands on an empty board. */
  useEffect(() => {
    void refreshTimings(device.serverUrl, dateKey(new Date()));
  }, []);

  useEffect(() => {
    return () => {
      if (timerRef.current !== null) window.clearTimeout(timerRef.current);
    };
  }, []);

  function switchTo(next: View): void {
    if (viewRef.current === next) return;
    const from = viewRef.current;
    viewRef.current = next;
    setPrev(from);
    setView(next);
    if (timerRef.current !== null) window.clearTimeout(timerRef.current);
    timerRef.current = window.setTimeout(() => setPrev(null), 720);
  }

  const pairing = (
    <PairingScreen
      active={view === "pairing"}
      exiting={prev === "pairing"}
      onPaired={() => switchTo("board")}
    />
  );
  const board = (
    <BoardScreen
      active={view === "board"}
      exiting={prev === "board"}
      onUnpaired={() => switchTo("pairing")}
    />
  );

  const transitioning = prev !== null && prev !== view;

  /* Stable order: entering screen first (beneath), the outgoing one last
     (on top, fading out). Both are keyed by identity inside the fragment,
     so the incoming screen keeps its instance across the swap. */
  return (
    <>
      {view === "board" ? board : pairing}
      {transitioning ? (view === "board" ? pairing : board) : null}
    </>
  );
}
