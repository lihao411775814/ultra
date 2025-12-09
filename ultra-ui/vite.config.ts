import path from 'path'
import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react-swc'
import tailwindcss from '@tailwindcss/vite'
import { tanstackRouter } from '@tanstack/router-plugin/vite'
import { viteMockServe } from 'vite-plugin-mock'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())
  const proxyTarget = env.VITE_PROXY_TARGET || 'http://localhost:8080'
  const enableMock = env.VITE_ENABLE_MOCK !== 'false'

  return {
    plugins: [
      tanstackRouter({
        target: 'react',
        autoCodeSplitting: true,
      }),
      react(),
      tailwindcss(),
      // Mock 插件，仅在开发环境启用
      viteMockServe({
        mockPath: 'mock',
        enable: enableMock,
        logger: true,
      }),
    ],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, './src'),
      },
    },
    server: {
      host: true, // 允许局域网访问
      port: 5173,
      proxy: {
        '/api': {
          target: proxyTarget, // Spring Boot 后端地址
          changeOrigin: true,
          rewrite: (pathStr) => pathStr.replace(/^\/api/, ''), // 去掉 /api 前缀再发给后端
        },
      },
    },
  }
})
