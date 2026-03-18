import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

export const frontendRoot = path.resolve(__dirname, '..');
export const backendRoot = path.resolve(frontendRoot, '..', 'backend');

export const frontendPort = Number(process.env.E2E_FRONTEND_PORT || 15173);
export const backendPort = Number(process.env.E2E_BACKEND_PORT || 18080);

export const frontendBaseUrl =
  process.env.E2E_FRONTEND_BASE_URL || `http://127.0.0.1:${frontendPort}`;
export const backendBaseUrl =
  process.env.E2E_BACKEND_BASE_URL || `http://127.0.0.1:${backendPort}`;
export const backendApiBaseUrl =
  process.env.E2E_BACKEND_API_BASE_URL || `${backendBaseUrl}/api`;

export const datasourceUrl =
  process.env.SPRING_DATASOURCE_URL ||
  'jdbc:mysql://127.0.0.1:3306/xiaoshen_site?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true';
export const datasourceUsername = process.env.SPRING_DATASOURCE_USERNAME || 'xiaoshen';
export const datasourcePassword = process.env.SPRING_DATASOURCE_PASSWORD || 'xiaoshen123';

export const uploadDir = process.env.APP_UPLOAD_DIR || path.resolve(backendRoot, 'uploads');

export const adminUsername = process.env.E2E_ADMIN_USERNAME || 'admin';
export const adminPassword = process.env.E2E_ADMIN_PASSWORD || 'Admin@123';
