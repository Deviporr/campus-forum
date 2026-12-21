import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发环境：/api 和 /uploads（帖子图片）代理到后端 Spring Boot
// 后端端口默认 8080；如需临时指向其它端口，启动前设置环境变量 CAMPUS_API
const backend = process.env.CAMPUS_API || 'http://localhost:8080'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // 监听所有网卡：localhost / 127.0.0.1 / 局域网 IP 都能访问
    host: true,
    port: 5173,
    proxy: {
      '/api': {
        target: backend,
        changeOrigin: true,
      },
      '/uploads': {
        target: backend,
        changeOrigin: true,
      },
    },
  },
})
