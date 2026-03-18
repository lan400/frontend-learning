import { test, expect } from 'playwright/test';
import {
  acceptNextDialog,
  ADMIN_PASSWORD,
  ADMIN_USERNAME,
  api,
  apiOk,
  createRunId,
  loginByApi,
  registerByApi,
  setAuthStorage,
  tinyMp4,
  tinyPng,
} from './support/e2e-helpers.js';

const RUN_ID = createRunId();

const state = {
  runId: RUN_ID,
  user: {
    username: `user_${RUN_ID}`,
    nickname: `用户${RUN_ID.slice(-6)}`,
    password: 'User@123',
    token: '',
    id: null,
  },
  user2: {
    username: `user2_${RUN_ID}`,
    nickname: `配角${RUN_ID.slice(-6)}`,
    password: 'User@123',
    token: '',
    id: null,
  },
  admin: {
    token: '',
    id: null,
  },
  category: {
    id: null,
    name: `分类-${RUN_ID}`,
  },
  content: {
    publicId: null,
    title: `端到端内容 ${RUN_ID}`,
    draftId: null,
    draftTitle: `端到端草稿 ${RUN_ID}`,
  },
  comments: {
    rootId: null,
    replyId: null,
  },
  media: {
    coverId: null,
    imageId: null,
    videoId: null,
    detachedImageId: null,
    detachedVideoId: null,
  },
};

test.describe.configure({ mode: 'serial' });

test.afterAll(async ({ request }) => {
  if (!state.admin.token) {
    try {
      const adminAuth = await loginByApi(request, ADMIN_USERNAME, ADMIN_PASSWORD);
      state.admin.token = adminAuth.token;
    } catch (error) {
      return;
    }
  }

  if (state.content.publicId) {
    await api(request, 'DELETE', `/admin/contents/${state.content.publicId}`, {
      token: state.admin.token,
    });
  }

  if (state.content.draftId) {
    await api(request, 'DELETE', `/admin/contents/${state.content.draftId}`, {
      token: state.admin.token,
    });
  }

  const mediaIds = [
    state.media.coverId,
    state.media.imageId,
    state.media.videoId,
    state.media.detachedImageId,
    state.media.detachedVideoId,
  ].filter(Boolean);

  if (state.user.token) {
    for (const mediaId of new Set(mediaIds)) {
      await api(request, 'DELETE', `/media/${mediaId}`, {
        token: state.user.token,
      });
    }
  }

  if (state.category.id) {
    await api(request, 'DELETE', `/admin/categories/${state.category.id}`, {
      token: state.admin.token,
    });
  }
});

test('公开区页面、搜索与未登录路由守卫', async ({ page }) => {
  await page.goto('/');
  await expect(
    page.getByRole('heading', { name: '浏览公开内容，管理个人记录。' }),
  ).toBeVisible();
  await expect(page.getByRole('link', { name: '首页' })).toBeVisible();
  await expect(page.getByRole('link', { name: '内容列表' })).toBeVisible();

  await page.getByPlaceholder('搜索生活记录...').fill('联调');
  await page.getByPlaceholder('搜索生活记录...').press('Enter');
  await expect(page).toHaveURL(/\/contents\?keyword=/);
  await expect(page.getByRole('heading', { name: '内容列表' })).toBeVisible();

  await page.goto('/me');
  await expect(page).toHaveURL(/\/login/);
  await expect(page.getByRole('heading', { name: '登录后继续记录今天。' })).toBeVisible();

  await page.goto('/admin');
  await expect(page).toHaveURL(/\/login/);

  await page.goto('/__missing__');
  await expect(page.getByRole('heading', { name: '这条页面没有被找到。' })).toBeVisible();
});

test('注册、登录、个人资料、前台发布与互动链路', async ({ page }) => {
  await page.goto('/register');
  await page.getByLabel('用户名').fill(state.user.username);
  await page.getByLabel('昵称').fill(state.user.nickname);
  await page.getByLabel('密码').fill(state.user.password);
  await page.getByRole('button', { name: '注册并登录' }).click();
  await expect(page).toHaveURL(/\/me$/);
  await expect(page.getByRole('heading', { name: state.user.nickname, level: 1 })).toBeVisible();

  const nextNickname = `${state.user.nickname}-已更新`;
  const profileAlert = acceptNextDialog(page);
  await page.getByLabel('昵称').fill(nextNickname);
  await page.getByLabel('头像地址').fill('https://example.com/avatar.png');
  await page.getByLabel('简介').fill(`简介-${state.runId}`);
  await page.getByRole('button', { name: '保存资料' }).click();
  await expect(await profileAlert).toContain('资料已保存');
  await expect(page.getByRole('heading', { name: nextNickname, level: 1 })).toBeVisible();
  state.user.nickname = nextNickname;

  await page.getByRole('link', { name: '发布内容' }).click();
  await expect(page).toHaveURL(/\/me\/editor$/);
  await page.getByLabel('标题').fill(state.content.title);
  await page.getByLabel('摘要').fill(`摘要-${state.runId}`);
  await page.getByLabel('标签').fill(`端到端,联调,${state.runId}`);
  await page.getByLabel('分类').selectOption({ index: 1 });
  await page.getByLabel('可见性').selectOption('PUBLIC');

  const coverInput = page.locator('.field').filter({ hasText: '封面图' }).locator('input[type="file"]').first();
  await coverInput.setInputFiles({
    name: 'cover.png',
    mimeType: 'image/png',
    buffer: tinyPng,
  });
  await expect(page.locator('img[alt="封面预览"]')).toBeVisible();

  await page.locator('#attachment-image-upload').setInputFiles({
    name: 'attachment.png',
    mimeType: 'image/png',
    buffer: tinyPng,
  });
  await page.locator('#attachment-video-upload').setInputFiles({
    name: 'attachment.mp4',
    mimeType: 'video/mp4',
    buffer: tinyMp4,
  });
  await expect(page.getByText('attachment.png')).toBeVisible();
  await expect(page.getByText('attachment.mp4')).toBeVisible();

  const editor = page.locator('.editor-shell__content [contenteditable="true"]').first();
  await editor.click();
  await editor.fill(`端到端正文 ${state.runId}`);

  const publishAlert = acceptNextDialog(page);
  await page.getByRole('button', { name: '发布内容' }).click();
  await expect(await publishAlert).toContain('公开内容已保存');
  await expect(page).toHaveURL(/\/contents\/\d+$/);
  state.content.publicId = Number(page.url().match(/\/contents\/(\d+)$/)[1]);
  await expect(page.getByRole('heading', { name: state.content.title })).toBeVisible();
  await expect(page.locator('video')).toHaveCount(1);
  await expect(page.locator('.detail-page__media-grid img')).toHaveCount(2);

  await page.getByRole('button', { name: /点赞/ }).click();
  await expect(page.getByRole('button', { name: /取消点赞 · 1/ })).toBeVisible();
  await page.getByRole('button', { name: /收藏/ }).click();
  await expect(page.getByRole('button', { name: /取消收藏 · 1/ })).toBeVisible();

  await page.getByLabel('发表评论').fill(`评论-${state.runId}`);
  await page.getByRole('button', { name: '提交评论' }).click();
  await expect(page.getByText(`评论-${state.runId}`)).toBeVisible();

  await page.getByRole('button', { name: '回复' }).first().click();
  await page.getByPlaceholder(/回复/).fill(`回复-${state.runId}`);
  await page.getByRole('button', { name: '提交回复' }).click();
  await expect(page.getByText(`回复-${state.runId}`)).toBeVisible();

  await page.goto('/me');
  await expect(page.getByText(state.content.title)).toBeVisible();
  await page.getByRole('button', { name: '我的收藏' }).click();
  await expect(page.getByText(state.content.title)).toBeVisible();
  await page.getByRole('button', { name: '我的评论' }).click();
  await expect(page.getByText(`评论-${state.runId}`)).toBeVisible();

  await page.getByRole('button', { name: '退出' }).click();
  await expect(page.getByRole('link', { name: '登录' })).toBeVisible();

  await page.goto('/login');
  await page.getByLabel('用户名').fill(state.user.username);
  await page.getByLabel('密码').fill(state.user.password);
  await page.getByRole('button', { name: '登录' }).click();
  await expect(page).toHaveURL(/\/me$/);
});

test('接口功能覆盖：权限、状态流转、后台管理与异常场景', async ({ request }) => {
  const adminAuth = await loginByApi(request, ADMIN_USERNAME, ADMIN_PASSWORD);
  state.admin.token = adminAuth.token;
  state.admin.id = adminAuth.user.id;

  const user2Auth = await registerByApi(
    request,
    state.user2.username,
    state.user2.nickname,
    state.user2.password,
  );
  state.user2.token = user2Auth.token;
  state.user2.id = user2Auth.user.id;

  const user1Auth = await loginByApi(request, state.user.username, state.user.password);
  state.user.token = user1Auth.token;
  state.user.id = user1Auth.user.id;

  let body = await apiOk(request, 'GET', '/public/home');
  expect(body.data.latest.length).toBeGreaterThan(0);

  body = await apiOk(request, 'GET', '/public/contents', {
    params: { keyword: state.content.title },
  });
  expect(body.data.items.some((item) => item.id === state.content.publicId)).toBeTruthy();

  body = await apiOk(request, 'GET', `/public/contents/${state.content.publicId}`, {
    token: state.user.token,
  });
  expect(body.data.id).toBe(state.content.publicId);
  expect(body.data.liked).toBeTruthy();
  expect(body.data.favorited).toBeTruthy();
  expect(body.data.comments.some((item) => item.body === `评论-${state.runId}`)).toBeTruthy();
  state.comments.rootId = body.data.comments.find((item) => item.body === `评论-${state.runId}`).id;
  state.comments.replyId = body.data.comments
    .flatMap((item) => item.replies || [])
    .find((item) => item.body === `回复-${state.runId}`).id;
  state.media.coverId = body.data.mediaFiles.find((item) => item.originalName === 'cover.png')?.id || null;
  state.media.imageId = body.data.mediaFiles.find((item) => item.originalName === 'attachment.png')?.id || null;
  state.media.videoId = body.data.mediaFiles.find((item) => item.originalName === 'attachment.mp4')?.id || null;

  body = await apiOk(request, 'GET', '/user/favorites', { token: state.user.token });
  expect(body.data.some((item) => item.id === state.content.publicId)).toBeTruthy();

  body = await apiOk(request, 'GET', '/user/comments', { token: state.user.token });
  expect(body.data.some((item) => item.body === `评论-${state.runId}`)).toBeTruthy();

  body = await apiOk(request, 'POST', '/user/contents', {
    token: state.user2.token,
    headers: { 'Content-Type': 'application/json' },
    data: {
      title: state.content.draftTitle,
      summary: '草稿摘要',
      htmlContent: `<p>草稿正文 ${state.runId}</p>`,
      visibility: 'DRAFT',
      tagNames: ['草稿', state.runId],
    },
  });
  state.content.draftId = body.data.id;

  let draftPublic = await api(request, 'GET', `/public/contents/${state.content.draftId}`);
  expect(draftPublic.response.status()).toBe(404);

  const ownDraft = await apiOk(request, 'GET', `/user/contents/${state.content.draftId}`, {
    token: state.user2.token,
  });
  expect(ownDraft.data.id).toBe(state.content.draftId);

  let interactionForbidden = await api(request, 'POST', `/interactions/contents/${state.content.draftId}/like`, {
    token: state.user.token,
  });
  expect(interactionForbidden.response.status()).toBe(403);

  await apiOk(request, 'PUT', `/user/contents/${state.content.draftId}/visibility`, {
    token: state.user2.token,
    headers: { 'Content-Type': 'application/json' },
    data: { visibility: 'PRIVATE' },
  });
  draftPublic = await api(request, 'GET', `/public/contents/${state.content.draftId}`);
  expect(draftPublic.response.status()).toBe(404);

  let commentForbidden = await api(request, 'POST', '/comments', {
    token: state.user.token,
    headers: { 'Content-Type': 'application/json' },
    data: {
      contentId: state.content.draftId,
      body: '不该成功的评论',
    },
  });
  expect(commentForbidden.response.status()).toBe(403);

  await apiOk(request, 'PUT', `/user/contents/${state.content.draftId}/visibility`, {
    token: state.user2.token,
    headers: { 'Content-Type': 'application/json' },
    data: { visibility: 'PUBLIC' },
  });
  draftPublic = await apiOk(request, 'GET', `/public/contents/${state.content.draftId}`);
  expect(draftPublic.data.id).toBe(state.content.draftId);

  body = await apiOk(request, 'GET', '/admin/users', {
    token: state.admin.token,
    params: { keyword: state.user2.username },
  });
  expect(body.data.items.some((item) => item.id === state.user2.id)).toBeTruthy();

  await apiOk(request, 'PUT', `/admin/users/${state.user2.id}/status`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { status: 'BLOCKED' },
  });
  let blockedLogin = await api(request, 'POST', '/auth/login', {
    headers: { 'Content-Type': 'application/json' },
    data: {
      username: state.user2.username,
      password: state.user2.password,
    },
  });
  expect(blockedLogin.response.status()).toBe(403);

  await apiOk(request, 'PUT', `/admin/users/${state.user2.id}/status`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { status: 'ACTIVE' },
  });
  await loginByApi(request, state.user2.username, state.user2.password);

  await apiOk(request, 'PUT', `/admin/users/${state.user2.id}/role`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { role: 'ADMIN' },
  });
  const promotedAuth = await loginByApi(request, state.user2.username, state.user2.password);
  expect(promotedAuth.user.role).toBe('ADMIN');
  body = await apiOk(request, 'GET', '/admin/dashboard', { token: promotedAuth.token });
  expect(body.data.stats.userCount).toBeGreaterThan(0);

  await apiOk(request, 'PUT', `/admin/users/${state.user2.id}/role`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { role: 'USER' },
  });

  body = await apiOk(request, 'POST', '/admin/categories', {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: {
      name: state.category.name,
      description: `描述-${state.runId}`,
      sortOrder: 88,
      enabled: true,
    },
  });
  state.category.id = body.data.id;

  body = await apiOk(request, 'GET', '/public/categories');
  expect(body.data.some((item) => item.id === state.category.id)).toBeTruthy();

  body = await apiOk(request, 'PUT', `/admin/categories/${state.category.id}`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: {
      name: state.category.name,
      description: `已禁用-${state.runId}`,
      sortOrder: 89,
      enabled: false,
    },
  });
  expect(body.data.enabled).toBeFalsy();

  body = await apiOk(request, 'GET', '/public/categories');
  expect(body.data.some((item) => item.id === state.category.id)).toBeFalsy();

  body = await apiOk(request, 'GET', '/admin/contents', {
    token: state.admin.token,
    params: { keyword: state.content.title },
  });
  expect(body.data.items.some((item) => item.id === state.content.publicId)).toBeTruthy();

  body = await apiOk(request, 'GET', '/admin/comments', {
    token: state.admin.token,
    params: { keyword: state.runId },
  });
  expect(body.data.items.some((item) => item.id === state.comments.rootId)).toBeTruthy();

  await apiOk(request, 'PUT', `/admin/comments/${state.comments.rootId}/status`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { status: 'HIDDEN' },
  });
  body = await apiOk(request, 'GET', `/public/contents/${state.content.publicId}`);
  expect(body.data.comments.some((item) => item.id === state.comments.rootId)).toBeFalsy();
  expect(body.data.commentCount).toBe(0);

  await apiOk(request, 'PUT', `/admin/comments/${state.comments.rootId}/status`, {
    token: state.admin.token,
    headers: { 'Content-Type': 'application/json' },
    data: { status: 'APPROVED' },
  });
  body = await apiOk(request, 'GET', `/public/contents/${state.content.publicId}`);
  expect(body.data.comments.some((item) => item.id === state.comments.rootId)).toBeTruthy();
  expect(body.data.commentCount).toBeGreaterThan(0);

  await apiOk(request, 'DELETE', `/comments/${state.comments.replyId}`, {
    token: state.user.token,
  });
  body = await apiOk(request, 'GET', `/public/contents/${state.content.publicId}`);
  expect(
    body.data.comments.flatMap((item) => item.replies || []).some((item) => item.id === state.comments.replyId),
  ).toBeFalsy();

  body = await apiOk(request, 'POST', '/media/upload', {
    token: state.user.token,
    multipart: {
      file: {
        name: 'detached.png',
        mimeType: 'image/png',
        buffer: tinyPng,
      },
      type: 'IMAGE',
    },
  });
  state.media.detachedImageId = body.data.id;

  body = await apiOk(request, 'POST', '/media/upload', {
    token: state.user.token,
    multipart: {
      file: {
        name: 'detached.mp4',
        mimeType: 'video/mp4',
        buffer: tinyMp4,
      },
      type: 'VIDEO',
    },
  });
  state.media.detachedVideoId = body.data.id;

  await apiOk(request, 'DELETE', `/media/${state.media.detachedImageId}`, {
    token: state.user.token,
  });
  await apiOk(request, 'DELETE', `/media/${state.media.detachedVideoId}`, {
    token: state.user.token,
  });

  const badUpload = await api(request, 'POST', '/media/upload', {
    token: state.user.token,
    multipart: {
      file: {
        name: 'bad.txt',
        mimeType: 'text/plain',
        buffer: Buffer.from('bad'),
      },
      type: 'IMAGE',
    },
  });
  expect(badUpload.response.status()).toBe(400);

  const unauthorizedAdmin = await api(request, 'GET', '/admin/dashboard', {
    token: state.user.token,
  });
  expect(unauthorizedAdmin.response.status()).toBe(403);
});

test('后台页面联调与关键视图展示', async ({ page, request }) => {
  const adminAuth = await loginByApi(request, ADMIN_USERNAME, ADMIN_PASSWORD);
  await setAuthStorage(page, adminAuth);

  await page.goto('/admin');
  await expect(page).toHaveURL(/\/admin\/contents$/);
  await expect(page.getByRole('heading', { name: '内容管理' })).toBeVisible();

  await page.getByRole('link', { name: '用户管理' }).click();
  await expect(page).toHaveURL(/\/admin\/users$/);
  await page.getByLabel('关键词').fill(state.user2.username);
  await page.getByRole('button', { name: '筛选' }).click();
  await expect(page.getByText(state.user2.username)).toBeVisible();

  await page.getByRole('link', { name: '内容管理' }).click();
  await expect(page).toHaveURL(/\/admin\/contents$/);
  await page.getByLabel('关键词').fill(state.content.title);
  await page.getByRole('button', { name: '筛选' }).click();
  await expect(page.getByText(state.content.title)).toBeVisible();

  await page.getByRole('link', { name: '评论管理' }).click();
  await expect(page).toHaveURL(/\/admin\/comments$/);
  await page.getByLabel('关键词').fill(state.runId);
  await page.getByRole('button', { name: '筛选' }).click();
  await expect(page.getByText(`评论-${state.runId}`)).toBeVisible();

  await page.getByRole('link', { name: '分类管理' }).click();
  await expect(page).toHaveURL(/\/admin\/categories$/);
  await page.getByLabel('关键词').fill(state.category.name);
  await page.getByRole('button', { name: '筛选' }).click();
  await expect(page.getByText(state.category.name)).toBeVisible();
});
