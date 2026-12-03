import { useEffect, useRef } from "react";
import "./ServerDialog.css";

interface Props {
  brand: string;
  current: string;
  onCancel: () => void;
  onSave: (url: string) => void;
}

function rgba(hex: string, alpha: number): string {
  const m = /^#([0-9a-f]{6})$/i.exec(hex);
  if (!m) return `rgba(15, 74, 54, ${alpha})`;
  const n = Number.parseInt(m[1], 16);
  return `rgba(${(n >> 16) & 255}, ${(n >> 8) & 255}, ${n & 255}, ${alpha})`;
}

/** "Dashboard address" — where this screen should reach the dashboard. */
export default function ServerDialog({ brand, current, onCancel, onSave }: Props) {
  const inputRef = useRef<HTMLInputElement>(null);
  const cancelRef = useRef(onCancel);
  cancelRef.current = onCancel;

  useEffect(() => {
    const input = inputRef.current;
    if (input) {
      input.focus();
      input.select();
    }
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") cancelRef.current();
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, []);

  return (
    <div
      className="sd-overlay"
      onPointerDown={(e) => {
        if (e.target === e.currentTarget) onCancel();
      }}
    >
      <form
        className="sd-dialog"
        style={
          {
            "--brand-btn": brand,
            "--focus": rgba(brand, 0.5),
          } as React.CSSProperties
        }
        onSubmit={(e) => {
          e.preventDefault();
          onSave(inputRef.current?.value ?? "");
        }}
      >
        <h2 className="sd-title">Dashboard address</h2>
        <p className="sd-sub">Where this screen should reach the dashboard.</p>
        <input
          ref={inputRef}
          className="sd-input"
          type="text"
          defaultValue={current}
          placeholder="http://192.168.1.20:3000"
          spellCheck={false}
          autoComplete="off"
        />
        <div className="sd-actions">
          <button
            type="button"
            className="sd-button sd-button--ghost"
            onClick={onCancel}
          >
            Cancel
          </button>
          <button type="submit" className="sd-button sd-button--filled">
            Save
          </button>
        </div>
      </form>
    </div>
  );
}
