import { defineConfig } from '@playwright/test'
import path from 'node:path'

// 浏览器安装到项目目录，避免沙箱限制导致的 EPERM
process.env.PLAYWRIGHT_BROWSERS_PATH =
  process.env.PLAYWRIGHT_BROWSERS_PATH || path.resolve(process.cwd(), '.playwright-browsers')

export default defineConfig({
  testDir: './e2e',
  timeout: 40000,
  expect: { timeout: 10000 },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: 'http://localhost:5173',
    headless: true,
    viewport: { width: 1440, height: 900 },
    actionTimeout: 12000,
    navigationTimeout: 20000,
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure'
  },
  projects: [{ name: 'msedge', use: { browserName: 'chromium', channel: 'msedge' } }]
})
