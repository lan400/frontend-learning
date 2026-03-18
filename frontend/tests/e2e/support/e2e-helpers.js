import { Buffer } from 'node:buffer';
import { expect } from 'playwright/test';
import {
  adminPassword,
  adminUsername,
  backendApiBaseUrl,
} from '../../../scripts/e2e-env.mjs';

export const ADMIN_USERNAME = adminUsername;
export const ADMIN_PASSWORD = adminPassword;

export const tinyPng = Buffer.from(
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO2p8K8AAAAASUVORK5CYII=',
  'base64',
);

export const tinyMp4 = Buffer.from('not-a-real-mp4-but-valid-for-upload-check');

export function createRunId() {
  return `e2e${Date.now()}${Math.random().toString(36).slice(2, 8)}`;
}

export async function api(request, method, path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (options.token) {
    headers.Authorization = `Bearer ${options.token}`;
  }

  const response = await request.fetch(`${backendApiBaseUrl}${path}`, {
    method,
    headers,
    data: options.data,
    params: options.params,
    multipart: options.multipart,
    failOnStatusCode: false,
  });

  let body = null;
  const contentType = response.headers()['content-type'] || '';
  if (contentType.includes('application/json')) {
    body = await response.json();
  } else {
    body = await response.text();
  }

  return { response, body };
}

export async function apiOk(request, method, path, options = {}) {
  const { response, body } = await api(request, method, path, options);
  expect(response.status(), `${method} ${path} => ${JSON.stringify(body)}`).toBeGreaterThanOrEqual(200);
  expect(response.status(), `${method} ${path} => ${JSON.stringify(body)}`).toBeLessThan(300);
  if (body && typeof body === 'object' && 'success' in body) {
    expect(body.success, `${method} ${path} returned failure payload`).toBeTruthy();
  }
  return body;
}

export async function loginByApi(request, username, password) {
  const body = await apiOk(request, 'POST', '/auth/login', {
    headers: { 'Content-Type': 'application/json' },
    data: { username, password },
  });
  return body.data;
}

export async function registerByApi(request, username, nickname, password) {
  const body = await apiOk(request, 'POST', '/auth/register', {
    headers: { 'Content-Type': 'application/json' },
    data: { username, nickname, password },
  });
  return body.data;
}

export async function setAuthStorage(page, authPayload) {
  await page.addInitScript((payload) => {
    localStorage.setItem('xiaoshen-token', payload.token);
    localStorage.setItem('xiaoshen-user', JSON.stringify(payload.user));
  }, authPayload);
}

export function acceptNextDialog(page) {
  return new Promise((resolve) => {
    page.once('dialog', async (dialog) => {
      const message = dialog.message();
      await dialog.accept();
      resolve(message);
    });
  });
}
