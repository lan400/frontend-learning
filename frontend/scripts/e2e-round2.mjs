import { chromium } from 'playwright';

const baseUrl = process.env.E2E_BASE_URL || 'http://127.0.0.1:5173';
const username = `round2_ui_${Date.now()}`;
const password = 'Test@123';
const initialNickname = '二轮联调用户';
const updatedNickname = '二轮头像用户';
const contentTitle = `二轮细化内容 ${Date.now()}`;
const rootCommentBody = '二轮根评论';
const replyBody = '二轮回复评论';
const nestedReplyBody = '二轮回复回复';

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

function readCount(text) {
  const match = text.match(/(\d+)\s*$/);
  return match ? Number(match[1]) : 0;
}

async function main() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();

  page.on('dialog', async (dialog) => {
    await dialog.accept();
  });

  try {
    const result = {
      username,
      headerSyncVerified: false,
      contentRefreshVerified: false,
      replyVerified: false,
      nestedReplyVerified: false,
      likeSyncVerified: false,
      favoriteSyncVerified: false,
      contentUrl: '',
    };

    await page.goto(`${baseUrl}/register`, { waitUntil: 'networkidle' });
    await page.locator('#username').fill(username);
    await page.locator('#nickname').fill(initialNickname);
    await page.locator('#password').fill(password);
    await page.getByRole('button', { name: '注册并登录' }).click();
    await page.waitForURL(/\/me$/, { timeout: 20000 });

    await page.locator('#nickname').fill(updatedNickname);
    await page.locator('#avatarUrl').fill('https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80');
    await page.getByRole('button', { name: '保存资料' }).click();
    await page.locator('.site-user__meta strong').filter({ hasText: updatedNickname }).waitFor({
      timeout: 20000,
    });
    result.headerSyncVerified = true;

    await page.goto(`${baseUrl}/me/editor`, { waitUntil: 'networkidle' });
    await page.locator('#title').fill(contentTitle);
    await page.locator('#summary').fill('用于验证个人中心刷新、评论回复和互动状态同步。');
    await page.locator('#tags').fill('二轮联调,前端');
    await page.locator('#category').selectOption('1');
    await page.locator('#visibility').selectOption('PUBLIC');
    const editor = page.locator('.w-e-text-container [contenteditable="true"]').first();
    await editor.click();
    await page.keyboard.type('二轮联调正文');
    await page.getByRole('button', { name: '发布内容' }).click();
    await page.waitForURL(/\/contents\/\d+/, { timeout: 20000 });
    result.contentUrl = page.url();

    const likeButton = page.locator('.detail-page__actions .button').first();
    const favoriteButton = page.locator('.detail-page__actions .button').nth(1);
    const likeBefore = readCount(await likeButton.innerText());
    await likeButton.click();
    await page.waitForFunction(() => {
      const button = document.querySelector('.detail-page__actions .button');
      return button && button.textContent.includes('取消点赞');
    });
    const likeAfter = readCount(await likeButton.innerText());
    assert(likeAfter === likeBefore + 1, '点赞后计数没有正确增加');
    result.likeSyncVerified = true;

    const favoriteBefore = readCount(await favoriteButton.innerText());
    await favoriteButton.click();
    await page.waitForFunction(() => {
      const button = document.querySelectorAll('.detail-page__actions .button')[1];
      return button && button.textContent.includes('取消收藏');
    });
    const favoriteAfter = readCount(await favoriteButton.innerText());
    assert(favoriteAfter === favoriteBefore + 1, '收藏后计数没有正确增加');
    result.favoriteSyncVerified = true;

    await page.locator('#comment-body').fill(rootCommentBody);
    await page.getByRole('button', { name: '提交评论' }).click();
    const rootComment = page.locator('.comment-thread__item').filter({ hasText: rootCommentBody }).first();
    await rootComment.waitFor({ timeout: 20000 });

    await rootComment.getByRole('button', { name: '回复' }).click();
    await rootComment.locator('textarea').fill(replyBody);
    await rootComment.getByRole('button', { name: '提交回复' }).click();
    const childReply = page.locator('.comment-thread__item--child').filter({ hasText: replyBody }).first();
    await childReply.waitFor({ timeout: 20000 });
    result.replyVerified = true;

    await childReply.getByRole('button', { name: '回复' }).click();
    await childReply.locator('textarea').fill(nestedReplyBody);
    await childReply.getByRole('button', { name: '提交回复' }).click();
    await page
      .locator('.comment-thread__item--child')
      .filter({ hasText: nestedReplyBody })
      .first()
      .waitFor({ timeout: 20000 });
    result.nestedReplyVerified = true;

    await page.goto(`${baseUrl}/me`, { waitUntil: 'networkidle' });
    await page.locator('table tbody tr').filter({ hasText: contentTitle }).first().waitFor({
      timeout: 20000,
    });
    result.contentRefreshVerified = true;

    await page.getByRole('button', { name: '我的收藏' }).click();
    await page.locator('.profile-page__card-grid').filter({ hasText: contentTitle }).waitFor({
      timeout: 20000,
    });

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
