import { fileURLToPath } from 'node:url'
import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// Исходники фронтенда лежат в src, а конфигурация - в корне каталога webui.
export default defineConfig({
  root: 'src',
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    // в разработке запросы к API уходят на Quarkus, поэтому CORS не нужен
    // ключ со слэшем: иначе префикс '/api' перехватит и файл исходников /api.ts
    proxy: {
      '/api/': 'http://localhost:8080'
    }
  },
  build: {
    // Quinoa берёт собранную статику из dist (quarkus.quinoa.build-dir)
    outDir: fileURLToPath(new URL('./dist', import.meta.url)),
    emptyOutDir: true,
    minify: true,
    cssMinify: true
  }
})
