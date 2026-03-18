<template>
  <article class="content-card card">
    <div class="content-card__cover">
      <img
        v-if="item.coverImage"
        class="content-card__cover-image"
        :alt="item.title"
        :src="item.coverImage"
        decoding="async"
        loading="lazy"
      />
      <div v-else class="content-card__cover-fallback"></div>
      <div class="content-card__cover-overlay">
        <span class="badge">{{ item.category?.name || '未分类' }}</span>
        <span class="pill">{{ item.visibilityLabel || item.visibility }}</span>
      </div>
    </div>
    <div class="content-card__body">
      <div class="content-card__meta">
        <span>{{ item.authorNickname || item.author?.nickname || '小沈' }}</span>
        <span>{{ formatDate(item.publishedAt || item.createdAt, 'YYYY.MM.DD') }}</span>
      </div>
      <RouterLink class="content-card__title" :to="`/contents/${item.id}`">
        {{ item.title }}
      </RouterLink>
      <p class="content-card__summary">
        {{ truncateText(item.summary || item.plainText, 120) }}
      </p>
      <div class="content-card__stats">
        <span>浏览 {{ item.viewCount ?? 0 }}</span>
        <span>点赞 {{ item.likeCount ?? 0 }}</span>
        <span>收藏 {{ item.favoriteCount ?? 0 }}</span>
        <span>评论 {{ item.commentCount ?? 0 }}</span>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router';
import { formatDate, truncateText } from '@/utils/format';
import type { ContentListItem } from '@/types/site';

defineProps<{
  item: ContentListItem;
}>();
</script>

<style scoped>
.content-card {
  overflow: hidden;
  border-radius: var(--radius-xl);
}

.content-card__cover {
  position: relative;
  min-height: 220px;
  padding: 20px;
  overflow: hidden;
}

.content-card__cover-image,
.content-card__cover-fallback {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  transition: transform 0.34s ease;
}

.content-card__cover-image {
  object-fit: cover;
}

.content-card__cover-fallback {
  background: linear-gradient(135deg, rgba(194, 160, 106, 0.56), rgba(111, 117, 86, 0.5));
}

.content-card__cover::after {
  content: "";
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.08), rgba(52, 39, 25, 0.16)),
    radial-gradient(circle at top right, rgba(249, 242, 232, 0.28), transparent 28%);
  pointer-events: none;
}

.content-card__cover-overlay {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.content-card__body {
  padding: 24px;
}

.content-card:hover .content-card__cover-image,
.content-card:hover .content-card__cover-fallback {
  transform: scale(1.04);
}

.content-card__meta,
.content-card__stats {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  color: var(--text-soft);
  font-size: 0.92rem;
}

.content-card__title {
  display: block;
  margin: 16px 0 12px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.45rem;
  font-weight: 700;
  transition:
    color 0.22s ease,
    transform 0.22s ease;
}

.content-card:hover .content-card__title {
  color: var(--accent-strong);
  transform: translateX(2px);
}

.content-card__summary {
  margin: 0 0 18px;
  color: var(--text-soft);
  line-height: 1.8;
}

.content-card__stats span {
  padding: 7px 10px;
  border-radius: 999px;
  background: rgba(245, 236, 222, 0.78);
  border: 1px solid rgba(111, 79, 43, 0.12);
}
</style>
