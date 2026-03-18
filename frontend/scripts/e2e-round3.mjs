import { chromium } from 'playwright';

const baseUrl = process.env.E2E_BASE_URL || 'http://127.0.0.1:5173';
const adminUsername = 'admin';
const adminPassword = 'Admin@123';
const username = `round3_ui_${Date.now()}`;
const password = 'Test@123';
const nickname = '三轮联调用户';
const contentTitle = `三轮搜索内容 ${Date.now()}`;
const searchKeyword = `搜索片段${Date.now()}`;
const commentBody = `三轮评论 ${Date.now()}`;
const categoryName = `联调分类${Date.now()}`;
const categoryUpdatedName = `${categoryName}-改`;

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

async function fillEditor(page, text) {
  const editor = page.locator('.w-e-text-container [contenteditable="true"]').first();
  await editor.click();
  await page.keyboard.press(process.platform === 'darwin' ? 'Meta+A' : 'Control+A');
  await page.keyboard.type(text);
}

async function login(page, targetUsername, targetPassword) {
  await page.goto(`${baseUrl}/login`, { waitUntil: 'networkidle' });
  await page.locator('#username').fill(targetUsername);
  await page.locator('#password').fill(targetPassword);
  await page.getByRole('button', { name: '登录' }).click();
}

async function main() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();

  page.on('dialog', async (dialog) => {
    await dialog.accept();
  });

  const svgImage = Buffer.from(
    `<svg xmlns="http://www.w3.org/2000/svg" width="320" height="220" viewBox="0 0 320 220">
      <rect width="320" height="220" rx="28" fill="#f3e7cc"/>
      <circle cx="86" cy="76" r="34" fill="#8a9a5b"/>
      <rect x="36" y="128" width="248" height="36" rx="18" fill="#d8b67a"/>
      <text x="40" y="202" font-size="22" fill="#3f3528">xiaoshen round3 image</text>
    </svg>`,
    'utf8',
  );
  const fakeVideo = Buffer.from('round3 video fixture', 'utf8');

  try {
    const result = {
      username,
      mediaUploadVerified: false,
      mediaDeleteVerified: false,
      mediaDisplayVerified: false,
      searchVerified: false,
      categoryFilterVerified: false,
      adminUserStatusVerified: false,
      adminUserRoleVerified: false,
      adminCommentModerationVerified: false,
      adminCategoryCrudVerified: false,
      adminContentDeleteVerified: false,
      contentUrl: '',
    };

    await page.goto(`${baseUrl}/register`, { waitUntil: 'networkidle' });
    await page.locator('#username').fill(username);
    await page.locator('#nickname').fill(nickname);
    await page.locator('#password').fill(password);
    await page.getByRole('button', { name: '注册并登录' }).click();
    await page.waitForURL(/\/me$/, { timeout: 20000 });

    await page.goto(`${baseUrl}/me/editor`, { waitUntil: 'networkidle' });
    await page.locator('#attachment-image-upload').setInputFiles({
      name: 'round3-image.svg',
      mimeType: 'image/svg+xml',
      buffer: svgImage,
    });
    await page.locator('#attachment-video-upload').setInputFiles({
      name: 'round3-video.mp4',
      mimeType: 'video/mp4',
      buffer: fakeVideo,
    });

    await page.waitForFunction(() => document.querySelectorAll('.editor-media-card').length === 2, null, {
      timeout: 20000,
    });
    result.mediaUploadVerified = true;

    const imageCard = page.locator('.editor-media-card').filter({ hasText: 'round3-image.svg' }).first();
    await imageCard.getByRole('button', { name: '删除媒体' }).click();
    await page.waitForFunction(() => document.querySelectorAll('.editor-media-card').length === 1, null, {
      timeout: 20000,
    });
    await page
      .locator('.editor-media-card')
      .filter({ hasText: 'round3-image.svg' })
      .first()
      .waitFor({ state: 'detached', timeout: 20000 });
    result.mediaDeleteVerified = true;

    await page.locator('#title').fill(contentTitle);
    await page.locator('#summary').fill(`用于验证搜索筛选、后台管理、上传展示删除。${searchKeyword}`);
    await page.locator('#tags').fill(`三轮联调,${searchKeyword}`);
    await page.locator('#category').selectOption('1');
    await page.locator('#visibility').selectOption('PUBLIC');
    await fillEditor(page, `这是一段用于搜索联调的正文，关键字：${searchKeyword}`);
    await page.getByRole('button', { name: '发布内容' }).click();
    await page.waitForURL(/\/contents\/\d+/, { timeout: 20000 });
    result.contentUrl = page.url();

    const mediaCards = page.locator('.detail-media-card');
    await mediaCards.first().waitFor({ timeout: 20000 });
    assert((await mediaCards.count()) === 1, '详情页附件展示数量不正确');
    await page.locator('.detail-media-card video').first().waitFor({ timeout: 20000 });
    result.mediaDisplayVerified = true;

    await page.locator('#comment-body').fill(commentBody);
    await page.getByRole('button', { name: '提交评论' }).click();
    await page.locator('.comment-thread__item').filter({ hasText: commentBody }).first().waitFor({
      timeout: 20000,
    });

    await page.locator('.site-search input').fill(searchKeyword);
    await page.locator('.site-search input').press('Enter');
    await page.waitForURL(new RegExp(`/contents\\?keyword=${encodeURIComponent(searchKeyword)}`), {
      timeout: 20000,
    });
    await page.locator('.content-card').filter({ hasText: contentTitle }).first().waitFor({
      timeout: 20000,
    });
    result.searchVerified = true;

    await page.locator('.list-page__filters select').selectOption('1');
    await page.getByRole('button', { name: '筛选' }).click();
    await page.waitForURL(/categoryId=1/, { timeout: 20000 });
    await page.locator('.content-card').filter({ hasText: contentTitle }).first().waitFor({
      timeout: 20000,
    });
    result.categoryFilterVerified = true;

    await page.getByRole('button', { name: '退出' }).click();
    await login(page, adminUsername, adminPassword);
    await page.waitForURL(/\/admin$/, { timeout: 20000 });

    await page.goto(`${baseUrl}/admin/users`, { waitUntil: 'networkidle' });
    const userRow = page.locator('tbody tr').filter({ hasText: username }).first();
    await userRow.waitFor({ timeout: 20000 });
    await userRow.getByRole('button', { name: '封禁' }).click();
    await page.waitForFunction(
      (name) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(name) && row.textContent.includes('BLOCKED'));
      },
      username,
      { timeout: 20000 },
    );

    await page.getByRole('button', { name: '退出' }).click();
    await login(page, username, password);
    await page.locator('.error-text').filter({ hasText: '账号已被封禁' }).waitFor({ timeout: 20000 });

    await login(page, adminUsername, adminPassword);
    await page.waitForURL(/\/admin$/, { timeout: 20000 });
    await page.goto(`${baseUrl}/admin/users`, { waitUntil: 'networkidle' });
    const blockedRow = page.locator('tbody tr').filter({ hasText: username }).first();
    await blockedRow.getByRole('button', { name: '解封' }).click();
    await page.waitForFunction(
      (name) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(name) && row.textContent.includes('ACTIVE'));
      },
      username,
      { timeout: 20000 },
    );
    result.adminUserStatusVerified = true;

    const activeRow = page.locator('tbody tr').filter({ hasText: username }).first();
    await activeRow.getByRole('button', { name: '设为管理员' }).click();
    await page.waitForFunction(
      (name) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(name) && row.textContent.includes('ADMIN'));
      },
      username,
      { timeout: 20000 },
    );
    const adminRow = page.locator('tbody tr').filter({ hasText: username }).first();
    await adminRow.getByRole('button', { name: '设为用户' }).click();
    await page.waitForFunction(
      (name) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(name) && row.textContent.includes('USER'));
      },
      username,
      { timeout: 20000 },
    );
    result.adminUserRoleVerified = true;

    await page.goto(`${baseUrl}/admin/comments`, { waitUntil: 'networkidle' });
    const commentRow = page.locator('tbody tr').filter({ hasText: commentBody }).first();
    await commentRow.waitFor({ timeout: 20000 });
    await commentRow.getByRole('button', { name: '隐藏' }).click();
    await page.waitForFunction(
      (body) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(body) && row.textContent.includes('HIDDEN'));
      },
      commentBody,
      { timeout: 20000 },
    );
    await page.goto(result.contentUrl, { waitUntil: 'networkidle' });
    assert(!(await page.locator('.comment-thread__item').filter({ hasText: commentBody }).count()), '隐藏评论后前台仍可见');

    await page.goto(`${baseUrl}/admin/comments`, { waitUntil: 'networkidle' });
    const hiddenCommentRow = page.locator('tbody tr').filter({ hasText: commentBody }).first();
    await hiddenCommentRow.getByRole('button', { name: '恢复' }).click();
    await page.waitForFunction(
      (body) => {
        const rows = [...document.querySelectorAll('tbody tr')];
        return rows.some((row) => row.textContent.includes(body) && row.textContent.includes('APPROVED'));
      },
      commentBody,
      { timeout: 20000 },
    );
    await page.goto(result.contentUrl, { waitUntil: 'networkidle' });
    await page.locator('.comment-thread__item').filter({ hasText: commentBody }).first().waitFor({
      timeout: 20000,
    });
    await page.goto(`${baseUrl}/admin/comments`, { waitUntil: 'networkidle' });
    const restoredCommentRow = page.locator('tbody tr').filter({ hasText: commentBody }).first();
    await restoredCommentRow.getByRole('button', { name: '删除' }).click();
    await restoredCommentRow.waitFor({ state: 'detached', timeout: 20000 });
    result.adminCommentModerationVerified = true;

    await page.goto(`${baseUrl}/admin/categories`, { waitUntil: 'networkidle' });
    await page.locator('#name').fill(categoryName);
    await page.locator('#description').fill('第三轮联调分类');
    await page.locator('#sortOrder').fill('99');
    await page.getByRole('button', { name: '新增分类' }).click();
    await page.locator('tbody tr').filter({ hasText: categoryName }).first().waitFor({ timeout: 20000 });

    const categoryRow = page.locator('tbody tr').filter({ hasText: categoryName }).first();
    await categoryRow.getByRole('button', { name: '编辑' }).click();
    await page.locator('#name').fill(categoryUpdatedName);
    await page.locator('#description').fill('第三轮联调分类-已修改');
    await page.getByRole('button', { name: '保存修改' }).click();
    await page.locator('tbody tr').filter({ hasText: categoryUpdatedName }).first().waitFor({
      timeout: 20000,
    });
    const updatedCategoryRow = page.locator('tbody tr').filter({ hasText: categoryUpdatedName }).first();
    await updatedCategoryRow.getByRole('button', { name: '删除' }).click();
    await updatedCategoryRow.waitFor({ state: 'detached', timeout: 20000 });
    result.adminCategoryCrudVerified = true;

    await page.goto(`${baseUrl}/admin/contents`, { waitUntil: 'networkidle' });
    const contentRow = page.locator('tbody tr').filter({ hasText: contentTitle }).first();
    await contentRow.waitFor({ timeout: 20000 });
    await contentRow.getByRole('button', { name: '删除' }).click();
    await contentRow.waitFor({ state: 'detached', timeout: 20000 });
    await page.goto(`${baseUrl}/contents?keyword=${encodeURIComponent(searchKeyword)}`, {
      waitUntil: 'networkidle',
    });
    await page.locator('.empty-state').filter({ hasText: '没有找到匹配的公开内容。' }).waitFor({
      timeout: 20000,
    });
    result.adminContentDeleteVerified = true;

    console.log(JSON.stringify(result, null, 2));
  } finally {
    await page.close();
    await browser.close();
  }
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
