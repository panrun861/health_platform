import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig(({ command, mode }) => {
  // 判断是开发环境还是生产环境
  const isProduction = mode === 'production'
  
  return {
    // 根据环境设置base
    // 此时主要生效的是静态资源和路由的前缀（路由如果没有从环境变量里面获取默认使用）参考：history: isProd ? createWebHashHistory() : createWebHistory(),
    // 生产环境: 对应主 Nginx 配置的 /health-platform/ 路径
    // 开发环境: 可以设置为 '/' 简化开发，或保持一致
    base: isProduction ? '/health-platform/' : '/',
    
    plugins: [
      vue(),
      vueDevTools(),
    ],
    
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      },
    },
    
    server: {
      open: {
        app: {
          name: 'code',
          arguments: ['--new-window']
        }
      },
      // 更新代理配置，匹配 Nginx 配置
      proxy: {
        '/health-platform/api/user-service/': {
          target: 'http://172.18.144.9:20281',
          changeOrigin: true,
          configure: (proxy, options) => {
            proxy.on('error', (err, req, res) => {
              console.log('代理请求错误:', err);
            });
            proxy.on('proxyReq', (proxyReq, req, res) => {
              console.log('发送代理请求:', req.method, req.url);
            });
            proxy.on('proxyRes', (proxyRes, req, res) => {
              console.log('收到代理响应:', proxyRes.statusCode, req.url);
            });
          }
        },
        '/health-platform/api/file-service/': {
          target: 'http://172.18.144.9:20281',
          changeOrigin: true,
          // rewrite: (path) => path.replace(/^\/health-platform/, '')
        }
      }
    },
    
    build: {
      // 其他构建配置保持不变
      outDir: 'dist',
      assetsDir: 'assets',
      assetsInlineLimit: 4096,
      cssCodeSplit: true,
      sourcemap: false,
      write: true,
      emptyOutDir: true,
    }
  }
})