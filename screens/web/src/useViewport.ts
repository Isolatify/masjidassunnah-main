/* The window's size and the scale that fits the fixed 1920×1080 design
   canvas into it — the same contain-fit the reference app did with
   FittedBox, so every proportion is identical on a phone, a kiosk TV or a
   panel that isn't exactly 16:9. */

import { useEffect, useState } from "react";

export interface Viewport {
  w: number;
  h: number;
  /** min(w / 1920, h / 1080) */
  s: number;
}

function measure(): Viewport {
  const w = window.innerWidth;
  const h = window.innerHeight;
  return { w, h, s: Math.min(w / 1920, h / 1080) };
}

export function useViewport(): Viewport {
  const [v, setV] = useState<Viewport>(measure);

  useEffect(() => {
    const onResize = () => setV(measure());
    window.addEventListener("resize", onResize);
    return () => window.removeEventListener("resize", onResize);
  }, []);

  return v;
}
