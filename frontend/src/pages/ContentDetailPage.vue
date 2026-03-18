<template>
  <section v-if="detail" class="container detail-page">
    <article class="detail-page__story">
      <header class="detail-page__hero card">
        <div class="detail-page__hero-media">
          <img
            v-if="detail.coverImage"
            class="detail-page__cover"
            :src="detail.coverImage"
            :alt="detail.title"
            decoding="async"
          />
          <div v-else class="detail-page__cover detail-page__cover--fallback"></div>
          <div class="detail-page__hero-stamp panel">
            <span>Editorial Story</span>
            <strong>{{ formatDate(detail.publishedAt || detail.createdAt, 'YYYY.MM.DD') }}</strong>
          </div>
        </div>

        <div class="detail-page__hero-body">
          <div class="detail-page__eyebrow">
            <span class="badge">{{ detail.category?.name || '未分类' }}</span>
            <span class="pill">{{ detail.visibilityLabel || detail.visibility }}</span>
          </div>

          <h1>{{ detail.title }}</h1>
          <p v-if="detail.summary" class="detail-page__summary">{{ detail.summary }}</p>

          <div class="detail-page__meta">
            <span>作者 {{ detail.authorNickname }}</span>
            <span>发布时间 {{ formatDate(detail.publishedAt || detail.createdAt) }}</span>
            <span>浏览 {{ detail.viewCount }}</span>
            <span>评论 {{ detail.commentCount }}</span>
          </div>

          <div v-if="isRestrictedView" class="panel detail-page__visibility-tip">
            当前内容状态为“{{ detail.visibilityLabel || detail.visibility }}”，仅作者或管理员可查看与编辑。
          </div>
        </div>
      </header>

      <div class="detail-page__editorial">
        <aside class="detail-page__rail">
          <div class="detail-page__rail-card panel">
            <span class="pill">阅读侧栏</span>

            <div class="detail-page__rail-block">
              <span class="detail-page__rail-label">作者</span>
              <strong>{{ detail.authorNickname }}</strong>
              <p>{{ formatDate(detail.publishedAt || detail.createdAt, 'YYYY年MM月DD日 HH:mm') }}</p>
            </div>

            <div class="detail-page__rail-stats">
              <span>浏览 {{ detail.viewCount }}</span>
              <span>点赞 {{ detail.likeCount }}</span>
              <span>收藏 {{ detail.favoriteCount }}</span>
              <span>评论 {{ detail.commentCount }}</span>
            </div>

            <div v-if="detail.tags?.length" class="detail-page__tags">
              <span v-for="tag in detail.tags" :key="tag.id || tag" class="badge">
                # {{ tag.name || tag }}
              </span>
            </div>

            <div class="detail-page__actions">
              <button class="button" :disabled="likeLoading" type="button" @click="toggleLikeAction">
                {{ likeLoading ? '处理中...' : detail.liked ? '取消点赞' : '点赞' }} ·
                {{ detail.likeCount }}
              </button>
              <button
                class="button secondary"
                :disabled="favoriteLoading"
                type="button"
                @click="toggleFavoriteAction"
              >
                {{ favoriteLoading ? '处理中...' : detail.favorited ? '取消收藏' : '收藏' }} ·
                {{ detail.favoriteCount }}
              </button>
            </div>
          </div>
        </aside>

        <div class="detail-page__main">
          <section class="detail-page__lede panel">
            <span class="pill">导读</span>
            <p>{{ detail.summary || truncateText(detail.plainText, 180) }}</p>
          </section>

          <section class="detail-page__body card">
            <div class="detail-page__body-shell">
              <div class="detail-page__body-mark">
                <span>正文</span>
                <strong>Story</strong>
              </div>
              <div class="content-html detail-page__content" v-html="detail.htmlContent"></div>
            </div>
          </section>

          <section v-if="detail.mediaFiles?.length" class="detail-page__media card">
            <div class="detail-page__section-head">
              <div>
                <span class="pill">附件影像</span>
                <h2 class="section-title">正文之外的图片与视频切片</h2>
              </div>
              <p class="muted">上传到这条内容里的图片和视频会统一陈列在这里。</p>
            </div>

            <div class="detail-page__media-grid">
              <article
                v-for="media in detail.mediaFiles"
                :key="media.id"
                class="detail-media-card panel"
              >
                <img
                  v-if="media.type === 'IMAGE'"
                  :src="media.url"
                  :alt="media.originalName || media.fileName"
                  decoding="async"
                  loading="lazy"
                />
                <video v-else controls preload="metadata" :src="media.url"></video>
                <div class="detail-media-card__meta">
                  <strong>{{ media.originalName || media.fileName }}</strong>
                  <span>{{ media.type === 'VIDEO' ? '视频附件' : '图片附件' }}</span>
                </div>
              </article>
            </div>
          </section>

          <section class="detail-page__comments card">
            <div class="detail-page__section-head">
              <div>
                <span class="pill">评论区</span>
                <h2 class="section-title">一起留下回应</h2>
              </div>
              <p class="muted">像给杂志边栏写批注一样，留下一句你的感受。</p>
            </div>

            <form v-if="authStore.isLoggedIn" class="form-grid detail-page__comment-form" @submit.prevent="submitComment">
              <div class="field">
                <label for="comment-body">发表评论</label>
                <textarea
                  id="comment-body"
                  v-model.trim="commentBody"
                  placeholder="写下你的想法..."
                />
              </div>
              <button class="button" :disabled="commentLoading" type="submit">
                {{ commentLoading ? '提交中...' : '提交评论' }}
              </button>
            </form>
            <div v-else class="panel detail-page__login-tip">
              游客可以查看评论，登录后才能发表评论、点赞和收藏。
            </div>

            <CommentList
              :comments="detail.comments || []"
              :current-user-id="authStore.user?.id"
              :is-admin="authStore.isAdmin"
              :logged-in="authStore.isLoggedIn"
              @submit-reply="submitReply"
              @delete-comment="removeComment"
            />
          </section>
        </div>
      </div>
    </article>
  </section>

  <div v-else class="container empty-state card detail-page__loading">内容加载中...</div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import CommentList from '@/components/CommentList.vue';
import {
  createComment,
  deleteComment,
  favoriteContent,
  getContentDetail,
  getMyContent,
  likeContent,
  unfavoriteContent,
  unlikeContent,
} from '@/api/site';
import { useAuthStore } from '@/stores/auth';
import { formatDate, truncateText } from '@/utils/format';
import { emitSiteEvent, toContentSnapshot } from '@/utils/siteEvents';

const route = useRoute();
const authStore = useAuthStore();

const detail = ref(null);
const commentBody = ref('');
const likeLoading = ref(false);
const favoriteLoading = ref(false);
const commentLoading = ref(false);
const detailSource = ref('public');
const isRestrictedView = computed(
  () => detail.value && (detailSource.value === 'owner' || detail.value.visibility !== 'PUBLIC'),
);

function notifyDetailChange(type, extra = {}) {
  if (!detail.value) {
    return;
  }

  emitSiteEvent({
    type,
    actorId: authStore.user?.id ?? null,
    content: toContentSnapshot(detail.value),
    ...extra,
  });
}

async function loadDetail() {
  detail.value = null;
  detailSource.value = 'public';
  try {
    const response = await getContentDetail(route.params.id);
    detail.value = response.data;
    detailSource.value = 'public';
  } catch (error) {
    if (!authStore.isLoggedIn) {
      window.alert(error.message);
      return;
    }

    try {
      const response = await getMyContent(route.params.id);
      detail.value = response.data;
      detailSource.value = 'owner';
    } catch (innerError) {
      window.alert(innerError.message);
    }
  }
}

async function submitComment() {
  if (!commentBody.value || commentLoading.value) {
    return;
  }

  commentLoading.value = true;
  try {
    await createComment({
      contentId: Number(route.params.id),
      body: commentBody.value,
    });
    commentBody.value = '';
    await loadDetail();
    notifyDetailChange('comment-changed');
  } catch (error) {
    window.alert(error.message);
  } finally {
    commentLoading.value = false;
  }
}

async function submitReply(payload) {
  if (commentLoading.value) {
    return;
  }

  commentLoading.value = true;
  try {
    await createComment({
      contentId: Number(route.params.id),
      parentId: payload.parentId,
      body: payload.body,
    });
    await loadDetail();
    notifyDetailChange('comment-changed');
  } catch (error) {
    window.alert(error.message);
  } finally {
    commentLoading.value = false;
  }
}

async function removeComment(commentId) {
  if (!window.confirm('确认删除这条评论吗？')) {
    return;
  }

  commentLoading.value = true;
  try {
    await deleteComment(commentId);
    await loadDetail();
    notifyDetailChange('comment-changed');
  } catch (error) {
    window.alert(error.message);
  } finally {
    commentLoading.value = false;
  }
}

async function toggleLikeAction() {
  if (!detail.value) {
    return;
  }

  if (!authStore.isLoggedIn) {
    window.alert('请先登录');
    return;
  }

  if (likeLoading.value) {
    return;
  }

  const previousLiked = detail.value.liked;
  const previousCount = detail.value.likeCount ?? 0;
  const nextLiked = !previousLiked;

  detail.value.liked = nextLiked;
  detail.value.likeCount = Math.max(0, previousCount + (nextLiked ? 1 : -1));
  likeLoading.value = true;
  try {
    if (nextLiked) {
      await likeContent(detail.value.id);
    } else {
      await unlikeContent(detail.value.id);
    }
    notifyDetailChange('content-updated', { action: 'like' });
  } catch (error) {
    detail.value.liked = previousLiked;
    detail.value.likeCount = previousCount;
    window.alert(error.message);
  } finally {
    likeLoading.value = false;
  }
}

async function toggleFavoriteAction() {
  if (!detail.value) {
    return;
  }

  if (!authStore.isLoggedIn) {
    window.alert('请先登录');
    return;
  }

  if (favoriteLoading.value) {
    return;
  }

  const previousFavorited = detail.value.favorited;
  const previousCount = detail.value.favoriteCount ?? 0;
  const nextFavorited = !previousFavorited;

  detail.value.favorited = nextFavorited;
  detail.value.favoriteCount = Math.max(0, previousCount + (nextFavorited ? 1 : -1));
  favoriteLoading.value = true;
  try {
    if (nextFavorited) {
      await favoriteContent(detail.value.id);
    } else {
      await unfavoriteContent(detail.value.id);
    }
    notifyDetailChange('favorite-changed', { action: 'favorite' });
  } catch (error) {
    detail.value.favorited = previousFavorited;
    detail.value.favoriteCount = previousCount;
    window.alert(error.message);
  } finally {
    favoriteLoading.value = false;
  }
}

onMounted(loadDetail);

watch(
  () => route.params.id,
  async () => {
    await loadDetail();
  },
);
</script>

<style scoped>
.detail-page {
  padding: 40px 0 56px;
}

.detail-page__story {
  display: grid;
  gap: 28px;
}

.detail-page__hero {
  display: grid;
  grid-template-columns: 1.12fr 1fr;
  gap: 0;
  overflow: hidden;
  min-height: 520px;
}

.detail-page__hero-media {
  position: relative;
  min-height: 100%;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(190, 158, 104, 0.6), rgba(102, 116, 104, 0.4));
}

.detail-page__cover {
  width: 100%;
  height: 100%;
  min-height: 520px;
  object-fit: cover;
}

.detail-page__cover--fallback {
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.34), transparent 28%),
    linear-gradient(160deg, rgba(190, 158, 104, 0.84), rgba(140, 104, 60, 0.62), rgba(102, 116, 104, 0.56));
}

.detail-page__hero-stamp {
  position: absolute;
  left: 24px;
  bottom: 24px;
  padding: 14px 16px;
  background: rgba(250, 246, 239, 0.76);
  backdrop-filter: blur(16px);
}

.detail-page__hero-stamp span,
.detail-page__hero-stamp strong {
  display: block;
}

.detail-page__hero-stamp span {
  color: var(--text-soft);
  font-size: 0.8rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.detail-page__hero-stamp strong {
  margin-top: 8px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
}

.detail-page__hero-body {
  display: grid;
  align-content: center;
  gap: 18px;
  padding: 46px;
}

.detail-page__eyebrow {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.detail-page__hero-body h1 {
  margin: 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.9rem, 4.1vw, 4.6rem);
  line-height: 0.98;
}

.detail-page__summary {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.9;
  font-size: 1.06rem;
}

.detail-page__meta,
.detail-page__tags,
.detail-page__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.detail-page__meta span,
.detail-page__rail-stats span {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(246, 238, 225, 0.78);
  border: 1px solid rgba(111, 79, 43, 0.12);
  color: var(--text-soft);
}

.detail-page__visibility-tip {
  padding: 18px 20px;
}

.detail-page__editorial {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.detail-page__rail {
  position: sticky;
  top: 118px;
}

.detail-page__rail-card {
  display: grid;
  gap: 18px;
  padding: 20px;
}

.detail-page__rail-block strong {
  display: block;
  margin-top: 8px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.3rem;
}

.detail-page__rail-label {
  color: var(--text-soft);
  font-size: 0.84rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.detail-page__rail-block p {
  margin: 10px 0 0;
  color: var(--text-soft);
  line-height: 1.7;
}

.detail-page__rail-stats {
  display: grid;
  gap: 10px;
}

.detail-page__main {
  display: grid;
  gap: 24px;
}

.detail-page__lede {
  padding: 24px 26px;
}

.detail-page__lede p {
  margin: 14px 0 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.6rem;
  line-height: 1.45;
  color: #6f4f49;
}

.detail-page__body,
.detail-page__media,
.detail-page__comments {
  padding: 34px;
}

.detail-page__media,
.detail-page__comments {
  content-visibility: auto;
  contain-intrinsic-size: 560px;
}

.detail-page__body-shell {
  display: grid;
  grid-template-columns: 120px minmax(0, 1fr);
  gap: 26px;
}

.detail-page__body-mark {
  position: sticky;
  top: 124px;
  align-self: start;
  display: grid;
  gap: 8px;
  padding-top: 10px;
}

.detail-page__body-mark span {
  color: var(--text-soft);
  font-size: 0.84rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.detail-page__body-mark strong {
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 2rem;
  color: rgba(77, 52, 47, 0.46);
}

.detail-page__content {
  max-width: 720px;
  font-size: 1.08rem;
}

.detail-page__content :deep(p:first-of-type:first-letter) {
  float: left;
  margin: 0.08em 0.16em 0 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 4.8rem;
  line-height: 0.8;
  color: var(--accent-strong);
}

.detail-page__content :deep(h2),
.detail-page__content :deep(h3) {
  margin-top: 1.8em;
}

.detail-page__section-head {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 20px;
}

.detail-page__section-head p {
  margin: 0;
  max-width: 320px;
  line-height: 1.75;
}

.detail-page__media-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.detail-media-card {
  overflow: hidden;
}

.detail-media-card img,
.detail-media-card video {
  width: 100%;
  aspect-ratio: 16 / 10;
  object-fit: cover;
  background: rgba(255, 255, 255, 0.72);
}

.detail-media-card__meta {
  display: grid;
  gap: 8px;
  padding: 14px 16px;
}

.detail-media-card__meta strong,
.detail-media-card__meta span {
  word-break: break-all;
}

.detail-media-card__meta span {
  color: var(--text-soft);
  font-size: 0.9rem;
}

.detail-page__comment-form,
.detail-page__login-tip {
  margin-bottom: 20px;
}

.detail-page__login-tip {
  padding: 20px;
}

.detail-page__loading {
  margin-top: 40px;
}

@media (max-width: 1100px) {
  .detail-page__hero,
  .detail-page__editorial {
    grid-template-columns: 1fr;
  }

  .detail-page__rail {
    position: static;
  }
}

@media (max-width: 768px) {
  .detail-page {
    padding-top: 28px;
  }

  .detail-page__hero-body,
  .detail-page__body,
  .detail-page__media,
  .detail-page__comments {
    padding: 22px;
  }

  .detail-page__cover,
  .detail-page__cover--fallback {
    min-height: 300px;
  }

  .detail-page__body-shell {
    grid-template-columns: 1fr;
  }

  .detail-page__body-mark {
    position: static;
    grid-auto-flow: column;
    justify-content: start;
    align-items: center;
  }

  .detail-page__section-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .detail-page__media-grid {
    grid-template-columns: 1fr;
  }
}
</style>
