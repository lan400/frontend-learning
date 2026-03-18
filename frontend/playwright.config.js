import { defineConfig } from 'playwright/test';
import {
  backendBaseUrl,
  backendPort,
  backendRoot,
  datasourcePassword,
  datasourceUrl,
  datasourceUsername,
  frontendBaseUrl,
  frontendPort,
  frontendRoot,
  uploadDir,
} from './scripts/e2e-env.mjs';

const reuseExistingServer = process.env.E2E_REUSE_SERVER !== '0';

export default defineConfig({
  testDir: './tests/e2e',
  fullyParallel: false,
  timeout: 120000,
  expect: {
    timeout: 10000,
  },
  reporter: [
    ['line'],
    ['html', { open: 'never', outputFolder: './playwright-report' }],
  ],
  retries: process.env.CI ? 1 : 0,
  use: {
    baseURL: frontendBaseUrl,
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'retain-on-failure',
  },
  webServer: [
    {
      command: 'mvn -q spring-boot:run',
      cwd: backendRoot,
      url: `${backendBaseUrl}/api/public/home`,
      timeout: 180000,
      reuseExistingServer,
      env: {
        ...process.env,
        SERVER_PORT: String(backendPort),
        APP_UPLOAD_DIR: uploadDir,
        SPRING_DATASOURCE_URL: datasourceUrl,
        SPRING_DATASOURCE_USERNAME: datasourceUsername,
        SPRING_DATASOURCE_PASSWORD: datasourcePassword,
      },
    },
    {
      command: `npm run dev -- --host 127.0.0.1 --port ${frontendPort}`,
      cwd: frontendRoot,
      url: frontendBaseUrl,
      timeout: 120000,
      reuseExistingServer,
      env: {
        ...process.env,
        VITE_DEV_HOST: '127.0.0.1',
        VITE_DEV_PORT: String(frontendPort),
        VITE_API_TARGET: backendBaseUrl,
      },
    },
  ],
});
