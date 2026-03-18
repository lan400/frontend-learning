import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { fileURLToPath, URL } from 'node:url';

const devHost = process.env.VITE_DEV_HOST || '0.0.0.0';
const devPort = Number(process.env.VITE_DEV_PORT || 5173);
const apiTarget = process.env.VITE_API_TARGET || 'http://localhost:8080';

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules') && !id.includes('/src/')) {
            return;
          }

          if (id.includes('@wangeditor')) {
            return 'editor-vendor';
          }

          if (id.includes('node_modules')) {
            if (id.includes('/vue/') || id.includes('vue-router') || id.includes('pinia')) {
              return 'vue-vendor';
            }
            return 'app-vendor';
          }

          if (id.includes('/src/pages/Admin')) {
            return 'admin-pages';
          }

          if (id.includes('/src/layouts/DashboardLayout')) {
            return 'dashboard-shell';
          }

          if (id.includes('/src/pages/EditorPage') || id.includes('/src/components/RichTextEditor')) {
            return 'editor-pages';
          }
        },
      },
    },
  },
  server: {
    host: devHost,
    port: devPort,
    proxy: {
      '/api': {
        target: apiTarget,
        changeOrigin: true,
      },
      '/uploads': {
        target: apiTarget,
        changeOrigin: true,
      },
    },
  },
});
