import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      "/api": {
        target: "https://fd37-114-10-11-124.ngrok-free.app/api",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ""),
      },
    },
  },
  test: {
    coverage: {reporter: ['text', 'json', 'html']},
    globals: true,
    environment: 'jsdom',
    include: ["tests/**/*.test.{js,jsx,ts,tsx}"],
    setupFiles: './tests/setup.js'
  },
});
