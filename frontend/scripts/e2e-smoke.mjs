import { chromium } from 'playwright';

const baseUrl = process.env.E2E_BASE_URL || 'http://127.0.0.1:5173';
const username = `ui_test_${Date.now()}`;
const password = 'Test@123';
const nickname = '页面联调用户';
const contentTitle = `页面联调内容 ${Date.now()}`;
const commentBody = '这是一条通过页面提交的联调评论。';

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

async function waitForUrl(page, matcher, message) {
  await page.waitForURL(matcher, { timeout: 20000 });
  assert(matcher.test ? matcher.test(page.url()) : page.url().includes(matcher), message);
}

async function fillRichText(page, text) {
  const editor = page.locator('.w-e-text-container [contenteditable="true"]').first();
  await editor.click();
  await page.keyboard.press(process.platform === 'darwin' ? 'Meta+A' : 'Control+A');
  await page.keyboard.type(text);
}

async function main() {
  const browser = await chromium.launch({ headless: true });
  const context = await browser.newContext();
  const page = await context.newPage();
  page.on('dialog', async (dialog) => {
    await dialog.accept();
  });

  try {
    const result = {
      username,
      protectedRedirectVerified: false,
      registrationVerified: false,
      contentCreationVerified: false,
      commentVerified: false,
      loginRedirectVerified: false,
      contentUrl: '',
    };

    await page.goto(`${baseUrl}/me/editor`, { waitUntil: 'networkidle' });
    await waitForUrl(page, /\/login/, '未登录访问受保护页面时没有跳转到登录页');
    result.protectedRedirectVerified = true;

    await page.goto(`${baseUrl}/register`, { waitUntil: 'networkidle' });
    await page.locator('#username').fill(username);
    await page.locator('#nickname').fill(nickname);
    await page.locator('#password').fill(password);
    await page.getByRole('button', { name: '注册并登录' }).click();
    await waitForUrl(page, /\/me$/, '注册后没有跳转到个人中心');
    await page.waitForLoadState('networkidle');
    await page.locator('h1').filter({ hasText: nickname }).waitFor({ timeout: 20000 });
    result.registrationVerified = true;

    await page.goto(`${baseUrl}/me/editor`, { waitUntil: 'networkidle' });
    await page.locator('#title').fill(contentTitle);
    await page.locator('#summary').fill('通过浏览器自动化验证个人中心发布页。');
    await page.locator('#tags').fill('页面联调,自动化');
    await page.locator('#category').selectOption('1');
    await page.locator('#visibility').selectOption('PUBLIC');
    await fillRichText(page, '这里是通过前端页面输入并提交的正文内容。');
    await page.getByRole('button', { name: '发布内容' }).click();
    await page.waitForURL(/\/contents\/\d+/, { timeout: 20000 });
    await page.waitForLoadState('networkidle');
    await page.getByRole('heading', { name: contentTitle }).waitFor({ timeout: 20000 });
    result.contentCreationVerified = true;
    result.contentUrl = page.url();

    await page.locator('#comment-body').fill(commentBody);
    await page.getByRole('button', { name: '提交评论' }).click();
    await page.locator('.comment-thread__item').filter({ hasText: commentBody }).first().waitFor({
      timeout: 20000,
    });
    result.commentVerified = true;

    await page.getByRole('button', { name: '退出' }).click();
    await page.waitForLoadState('networkidle');
    await page.goto(`${baseUrl}/me/editor`, { waitUntil: 'networkidle' });
    await waitForUrl(page, /\/login/, '退出后访问个人中心没有回到登录页');
    await page.locator('#username').fill(username);
    await page.locator('#password').fill(password);
    await page.getByRole('button', { name: '登录' }).click();
    await waitForUrl(page, /\/me\/editor$/, '登录后没有回到原始受保护页面');
    result.loginRedirectVerified = true;

    console.log(JSON.stringify(result, null, 2));
  } finally {
    await context.close();
    await browser.close();
  }
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
