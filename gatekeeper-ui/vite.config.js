import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  // In development, /api calls are forwarded to Spring Boot
  server: { port: 5173, proxy: { "/api": "http://localhost:8081" } },
});
