import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import path from "path";
import { fileURLToPath } from "url";

const rootDir = path.dirname(fileURLToPath(import.meta.url));

export default defineConfig({
  root: path.resolve(rootDir, "frontend/attendance"),
  plugins: [vue()],
  resolve: {
    alias: {
      "@": path.resolve(rootDir, "frontend/src")
    }
  },
  server: {
    port: 5174,
    host: true,
    proxy: {
      "/api": {
        target: "http://localhost:3000",
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: path.resolve(rootDir, "dist/attendance"),
    emptyOutDir: true
  }
});
