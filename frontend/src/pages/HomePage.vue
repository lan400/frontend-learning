<template>
  <div class="home-page">
    <section class="container home-stage">
      <article class="home-stage__lead card">
        <span class="pill">生活记录站</span>
        <h1>浏览公开内容，管理个人记录。</h1>
        <p>
          公开内容可以直接浏览；登录后可以发布、整理自己的文字、图片和视频记录，也可以参与评论互动。
        </p>
        <div class="home-stage__actions">
          <RouterLink class="button" to="/contents">浏览内容</RouterLink>
          <RouterLink class="button secondary" to="/register">注册账号</RouterLink>
        </div>
        <div class="home-stage__ribbon">
          <span>文字笔记</span>
          <span>照片排版</span>
          <span>视频切片</span>
          <span>个人档案</span>
        </div>
      </article>

      <article class="home-stage__portrait card">
        <div class="home-stage__portrait-image">
          <img
            :src="home.owner?.avatarUrl || fallbackAvatar"
            alt="关于我"
            decoding="async"
            loading="lazy"
          />
        </div>
        <div class="home-stage__portrait-body">
          <span class="pill">主理人手记</span>
          <h2>{{ home.owner?.nickname || '小沈' }}</h2>
          <p>
            {{ home.owner?.bio || '这里会放站长的自我介绍、生活偏好和正在记录的方向。' }}
          </p>
          <div class="home-stage__portrait-tags">
            <span class="badge">日常拾光</span>
            <span class="badge">旅途剪影</span>
            <span class="badge">影像收藏</span>
          </div>
        </div>
      </article>

      <article class="home-stage__stats card">
        <div v-for="stat in statCards" :key="stat.label" class="home-stage__stat panel">
          <span>{{ stat.label }}</span>
          <strong>{{ stat.value }}</strong>
        </div>
      </article>
    </section>

    <section v-if="leadStory" class="container home-editorial">
      <div class="home-section-head home-section-head--editorial">
        <div>
          <span class="pill">编辑精选</span>
          <h2 class="section-title">精选内容</h2>
        </div>
        <RouterLink class="button secondary" to="/contents">打开全部内容</RouterLink>
      </div>

      <div class="home-editorial__grid">
        <RouterLink
          class="home-editorial__lead card"
          :style="storyCoverStyle(leadStory, 0)"
          :to="`/contents/${leadStory.id}`"
        >
          <div class="home-editorial__lead-shell">
            <div class="home-editorial__lead-meta">
              <span class="badge">{{ leadStory.category?.name || '未分类' }}</span>
              <span>{{ formatDate(leadStory.publishedAt || leadStory.createdAt, 'YYYY.MM.DD') }}</span>
            </div>
            <div class="home-editorial__lead-body">
              <span class="pill">本期主篇</span>
              <h3>{{ leadStory.title }}</h3>
              <p>{{ truncateText(leadStory.summary || leadStory.plainText, 150) }}</p>
              <div class="home-editorial__lead-footer">
                <span v-for="tag in storyTags(leadStory)" :key="tag" class="home-editorial__tag">
                  # {{ tag }}
                </span>
              </div>
            </div>
          </div>
        </RouterLink>

        <div class="home-editorial__rail">
          <RouterLink
            v-for="(item, index) in railStories"
            :key="item.id"
            class="home-editorial__mini panel"
            :to="`/contents/${item.id}`"
          >
            <div class="home-editorial__mini-cover" :style="storyCoverStyle(item, index + 1)"></div>
            <div class="home-editorial__mini-body">
              <span class="home-editorial__mini-date">
                {{ formatDate(item.publishedAt || item.createdAt, 'MM.DD') }}
              </span>
              <strong>{{ item.title }}</strong>
              <p>{{ truncateText(item.summary || item.plainText, 72) }}</p>
            </div>
          </RouterLink>
        </div>
      </div>
    </section>

    <section v-if="journalStories.length" class="container home-journal">
      <div class="home-section-head">
        <div>
          <span class="pill">期刊拼贴</span>
          <h2 class="section-title">最近公开内容</h2>
        </div>
      </div>

      <div class="home-journal__grid">
        <RouterLink
          v-for="(item, index) in journalStories"
          :key="item.id"
          :class="['home-journal__item', `home-journal__item--${index + 1}`, 'card']"
          :to="`/contents/${item.id}`"
        >
          <div class="home-journal__item-cover" :style="storyCoverStyle(item, index + 4)"></div>
          <div class="home-journal__item-body">
            <div class="home-journal__item-meta">
              <span>{{ item.authorNickname || '小沈' }}</span>
              <span>{{ formatDate(item.publishedAt || item.createdAt, 'YYYY.MM.DD') }}</span>
            </div>
            <strong>{{ item.title }}</strong>
            <p>{{ truncateText(item.summary || item.plainText, index === 0 ? 140 : 90) }}</p>
            <div class="home-journal__item-stats">
              <span>浏览 {{ item.viewCount ?? 0 }}</span>
              <span>点赞 {{ item.likeCount ?? 0 }}</span>
              <span>评论 {{ item.commentCount ?? 0 }}</span>
            </div>
          </div>
        </RouterLink>
      </div>
    </section>

    <section class="container home-categories">
      <div class="home-section-head">
        <div>
          <span class="pill">分类入口</span>
          <h2 class="section-title">按分类浏览</h2>
        </div>
      </div>
      <div class="home-categories__grid">
        <RouterLink
          v-for="(category, index) in home.categories || []"
          :key="category.id"
          :class="['home-categories__item', `home-categories__item--${index % 4}`]"
          :to="{ name: 'contents', query: { categoryId: category.id } }"
        >
          <span class="home-categories__index">0{{ index + 1 }}</span>
          <strong>{{ category.name }}</strong>
          <p>{{ category.description || '慢慢收纳一类生活内容。' }}</p>
          <span class="home-categories__link">进入分类</span>
        </RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue';
import { RouterLink } from 'vue-router';
import { getHomeData } from '@/api/site';
import { formatDate, joinTags, truncateText } from '@/utils/format';

const fallbackAvatar =
  'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80';

const home = reactive({
  owner: null,
  stats: null,
  categories: [],
  latest: [],
  featured: [],
});

const storyGradients = [
  'linear-gradient(135deg, rgba(190, 158, 104, 0.68), rgba(102, 116, 104, 0.54))',
  'linear-gradient(135deg, rgba(140, 104, 60, 0.7), rgba(190, 158, 104, 0.52))',
  'linear-gradient(135deg, rgba(121, 132, 91, 0.64), rgba(102, 116, 104, 0.5))',
  'linear-gradient(135deg, rgba(241, 178, 168, 0.72), rgba(255, 226, 186, 0.56))',
  'linear-gradient(135deg, rgba(255, 208, 188, 0.72), rgba(190, 226, 227, 0.48))',
  'linear-gradient(135deg, rgba(255, 220, 203, 0.78), rgba(182, 211, 186, 0.5))',
];

const statCards = computed(() => [
  { label: '公开内容', value: home.stats?.contentCount ?? 0 },
  { label: '累计评论', value: home.stats?.commentCount ?? 0 },
  { label: '分类数量', value: home.stats?.categoryCount ?? 0 },
]);

const uniqueStories = computed(() => {
  const map = new Map();
  [...(home.featured || []), ...(home.latest || [])].forEach((item) => {
    if (item && !map.has(item.id)) {
      map.set(item.id, item);
    }
  });
  return [...map.values()];
});

const leadStory = computed(() => uniqueStories.value[0] || null);
const railStories = computed(() => uniqueStories.value.slice(1, 4));
const journalStories = computed(() => uniqueStories.value.slice(4, 8));

function storyCoverStyle(item, index = 0) {
  if (item?.coverImage) {
    return {
      backgroundImage: `linear-gradient(180deg, rgba(77, 52, 47, 0.12), rgba(77, 52, 47, 0.42)), url(${item.coverImage})`,
    };
  }

  return {
    backgroundImage: storyGradients[index % storyGradients.length],
  };
}

function storyTags(item) {
  return joinTags(item?.tags || [])
    .split(' / ')
    .filter(Boolean)
    .slice(0, 3);
}

async function loadHome() {
  try {
    const response = await getHomeData();
    Object.assign(home, response.data);
  } catch (error) {
    window.alert(error.message);
  }
}

onMounted(loadHome);
</script>

<style scoped>
.home-page {
  display: grid;
  gap: 48px;
  padding: 34px 0 8px;
}

.home-editorial,
.home-journal,
.home-categories {
  content-visibility: auto;
  contain-intrinsic-size: 720px;
}

.home-stage {
  display: grid;
  grid-template-columns: 1.45fr 0.9fr 0.72fr;
  gap: 22px;
}

.home-stage__lead,
.home-stage__portrait,
.home-stage__stats,
.home-editorial__lead,
.home-editorial__mini,
.home-journal__item,
.home-categories__item {
  opacity: 0;
  animation: editorial-enter 0.82s cubic-bezier(0.2, 0.8, 0.2, 1) forwards;
}

.home-stage__lead {
  padding: 42px;
  animation-delay: 0.04s;
}

.home-stage__lead h1 {
  margin: 22px 0 18px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2rem, 3.2vw, 3rem);
  line-height: 1.08;
  max-width: 12ch;
}

.home-stage__lead p {
  max-width: 560px;
  margin: 0;
  color: var(--text-soft);
  line-height: 1.8;
  font-size: 1rem;
}

.home-stage__actions {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 28px;
}

.home-stage__ribbon {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 34px;
  padding-top: 22px;
  border-top: 1px dashed rgba(111, 79, 43, 0.22);
}

.home-stage__ribbon span {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 247, 241, 0.86);
  border: 1px solid rgba(111, 79, 43, 0.14);
  color: var(--text-soft);
}

.home-stage__portrait {
  display: grid;
  overflow: hidden;
  animation-delay: 0.16s;
}

.home-stage__portrait-image {
  position: relative;
  min-height: 340px;
}

.home-stage__portrait-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.home-stage__portrait-body {
  display: grid;
  gap: 14px;
  padding: 24px;
}

.home-stage__portrait-body h2 {
  margin: 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 2rem;
}

.home-stage__portrait-body p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.85;
}

.home-stage__portrait-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.home-stage__stats {
  display: grid;
  gap: 14px;
  padding: 16px;
  animation-delay: 0.24s;
}

.home-stage__stat {
  min-height: 126px;
  padding: 18px;
  display: grid;
  align-content: end;
  background:
    radial-gradient(circle at top right, rgba(190, 158, 104, 0.24), transparent 40%),
    rgba(255, 250, 246, 0.82);
}

.home-stage__stat span {
  color: var(--text-soft);
}

.home-stage__stat strong {
  margin-top: 12px;
  font-size: 2.2rem;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
}

.home-section-head {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.home-section-head--editorial {
  margin-bottom: 24px;
}

.home-editorial__grid {
  display: grid;
  grid-template-columns: 1.35fr 0.9fr;
  gap: 22px;
}

.home-editorial__lead {
  min-height: 520px;
  padding: 28px;
  background-size: cover;
  background-position: center;
  color: white;
  animation-delay: 0.08s;
}

.home-editorial__lead-shell {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.home-editorial__lead-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  color: rgba(255, 255, 255, 0.84);
}

.home-editorial__lead-body {
  max-width: 70%;
}

.home-editorial__lead-body h3 {
  margin: 18px 0 14px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.2rem, 3vw, 3.3rem);
  line-height: 1.03;
}

.home-editorial__lead-body p {
  margin: 0;
  color: rgba(255, 255, 255, 0.84);
  line-height: 1.85;
  font-size: 1rem;
}

.home-editorial__lead-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.home-editorial__tag {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
}

.home-editorial__rail {
  display: grid;
  gap: 18px;
}

.home-editorial__mini {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 16px;
  padding: 14px;
}

.home-editorial__rail .home-editorial__mini:nth-child(1) {
  animation-delay: 0.18s;
}

.home-editorial__rail .home-editorial__mini:nth-child(2) {
  animation-delay: 0.26s;
}

.home-editorial__rail .home-editorial__mini:nth-child(3) {
  animation-delay: 0.34s;
}

.home-editorial__mini-cover {
  min-height: 132px;
  border-radius: 22px;
  background-size: cover;
  background-position: center;
}

.home-editorial__mini-body {
  display: grid;
  align-content: center;
  gap: 10px;
}

.home-editorial__mini-date {
  color: var(--text-soft);
  font-size: 0.85rem;
  letter-spacing: 0.08em;
}

.home-editorial__mini-body strong {
  font-size: 1.18rem;
  line-height: 1.35;
}

.home-editorial__mini-body p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.7;
}

.home-journal__grid {
  display: grid;
  grid-template-columns: 1.15fr 1fr 0.92fr;
  grid-template-rows: repeat(2, minmax(220px, auto));
  gap: 20px;
}

.home-journal__item {
  display: grid;
  overflow: hidden;
  min-height: 220px;
}

.home-journal__item--1 {
  grid-column: 1 / 3;
  grid-row: 1 / 2;
  animation-delay: 0.08s;
}

.home-journal__item--2 {
  grid-column: 3 / 4;
  grid-row: 1 / 2;
  animation-delay: 0.18s;
}

.home-journal__item--3 {
  grid-column: 1 / 2;
  grid-row: 2 / 3;
  animation-delay: 0.28s;
}

.home-journal__item--4 {
  grid-column: 2 / 4;
  grid-row: 2 / 3;
  animation-delay: 0.38s;
}

.home-journal__item-cover {
  min-height: 180px;
  background-size: cover;
  background-position: center;
  transition: transform 0.36s ease;
}

.home-journal__item:hover .home-journal__item-cover {
  transform: scale(1.05);
}

.home-journal__item-body {
  display: grid;
  gap: 12px;
  padding: 22px;
}

.home-journal__item-body strong {
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.55rem;
  line-height: 1.16;
}

.home-journal__item-meta,
.home-journal__item-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: var(--text-soft);
  font-size: 0.9rem;
}

.home-journal__item-body p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.8;
}

.home-journal__item-stats span {
  padding: 7px 10px;
  border-radius: 999px;
  background: rgba(246, 238, 225, 0.84);
  border: 1px solid rgba(111, 79, 43, 0.12);
}

.home-categories__grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.home-categories__item {
  position: relative;
  min-height: 220px;
  padding: 24px;
  border-radius: 30px;
  border: 1px solid rgba(111, 79, 43, 0.12);
  overflow: hidden;
  display: grid;
  align-content: end;
  gap: 12px;
  color: var(--text);
}

.home-categories__item::before {
  content: "";
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.44), transparent 32%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.04), rgba(255, 255, 255, 0.16));
  pointer-events: none;
}

.home-categories__item--0 {
  background: linear-gradient(160deg, rgba(255, 216, 201, 0.94), rgba(255, 241, 230, 0.86));
  animation-delay: 0.08s;
}

.home-categories__item--1 {
  background: linear-gradient(160deg, rgba(255, 234, 195, 0.92), rgba(255, 248, 233, 0.88));
  animation-delay: 0.16s;
}

.home-categories__item--2 {
  background: linear-gradient(160deg, rgba(206, 229, 225, 0.9), rgba(243, 251, 250, 0.88));
  animation-delay: 0.24s;
}

.home-categories__item--3 {
  background: linear-gradient(160deg, rgba(219, 228, 205, 0.88), rgba(249, 252, 244, 0.88));
  animation-delay: 0.32s;
}

.home-categories__index {
  position: absolute;
  top: 20px;
  right: 22px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 2rem;
  color: rgba(77, 52, 47, 0.22);
}

.home-categories__item strong,
.home-categories__item p,
.home-categories__link {
  position: relative;
  z-index: 1;
}

.home-categories__item strong {
  font-size: 1.32rem;
}

.home-categories__item p {
  margin: 0;
  color: rgba(77, 52, 47, 0.72);
  line-height: 1.8;
}

.home-categories__link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  font-weight: 700;
  color: rgba(77, 52, 47, 0.84);
}

@keyframes editorial-enter {
  from {
    opacity: 0;
    transform: translateY(24px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 1200px) {
  .home-stage {
    grid-template-columns: 1.2fr 0.9fr;
  }

  .home-stage__stats {
    grid-column: auto;
  }

  .home-editorial__lead-body {
    max-width: 82%;
  }

  .home-categories__grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 960px) {
  .home-stage,
  .home-editorial__grid,
  .home-journal__grid {
    grid-template-columns: 1fr;
  }

  .home-journal__grid {
    grid-template-rows: none;
  }

  .home-journal__item--1,
  .home-journal__item--2,
  .home-journal__item--3,
  .home-journal__item--4 {
    grid-column: auto;
    grid-row: auto;
  }

  .home-editorial__lead {
    min-height: 420px;
  }

  .home-editorial__lead-body {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .home-page {
    gap: 36px;
    padding-top: 24px;
  }

  .home-stage__lead,
  .home-stage__portrait-body,
  .home-stage__stats,
  .home-editorial__lead,
  .home-journal__item-body,
  .home-categories__item {
    padding-left: 20px;
    padding-right: 20px;
  }

  .home-stage__lead {
    padding-top: 28px;
    padding-bottom: 28px;
  }

  .home-stage__lead h1 {
    max-width: none;
    font-size: clamp(1.9rem, 8vw, 2.6rem);
  }

  .home-editorial__mini {
    grid-template-columns: 1fr;
  }

  .home-categories__grid {
    grid-template-columns: 1fr;
  }

  .home-section-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
