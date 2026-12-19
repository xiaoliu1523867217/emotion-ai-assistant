import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'
import { fileURLToPath, URL } from 'node:url'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// 开发代理目标默认本机 1236；需要指向其他后端（如隔离的验收实例）时用 VITE_PROXY_TARGET 覆盖
const backendTarget = process.env.VITE_PROXY_TARGET || 'http://localhost:1236'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // 后端地址：http://localhost:1236，后端接口自带 /api 前缀，无需 rewrite
    proxy: {
      '/api': {
        target: backendTarget,
        changeOrigin: true,
      },
      // 上传的图片走 /uploads/**，开发环境同样代理到后端，避免硬编码 localhost:1236
      '/uploads': {
        target: backendTarget,
        changeOrigin: true,
      },
    },
  },
})
