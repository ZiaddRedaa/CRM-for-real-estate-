import { fileURLToPath } from 'node:url'
import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const repositoryRoot = fileURLToPath(new URL('../', import.meta.url))
  const { GATEWAY_PORT } = loadEnv(mode, repositoryRoot, 'GATEWAY_')

  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api': `http://127.0.0.1:${GATEWAY_PORT || '8080'}`,
      },
    },
  }
})
