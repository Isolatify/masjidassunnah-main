import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

/* The screen app talks to the dashboard API. In dev every /api call is
   proxied to the admin dev server so the app stays same-origin (no CORS
   involved); in production the base comes from VITE_API_BASE or the
   runtime override in localStorage (long-press the pairing footer). */
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5199,
    proxy: {
      "/api": "http://localhost:3000",
    },
  },
  preview: {
    port: 5199,
  },
});
