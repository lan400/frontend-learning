<template>
  <section class="container list-page">
    <div class="list-page__editorial">
      <aside class="list-page__sidebar">
        <div class="list-page__filters card">
          <div class="list-page__filters-head">
            <span class="pill">筛选器</span>
            <h1 class="list-page__title">内容列表</h1>
          </div>

          <div class="field">
            <label>关键词</label>
            <input v-model.trim="filters.keyword" placeholder="搜索标题、摘要、标签或正文..." />
          </div>

          <div class="field">
            <label>分类</label>
            <select v-model="filters.categoryId">
              <option value="">全部分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>

          <div class="list-page__filter-actions">
            <button class="button" type="button" @click="applyFilters">应用筛选</button>
            <button class="button secondary" type="button" @click="resetFilters">重置</button>
          </div>

          <div class="list-page__quick-categories">
            <button
              :class="['list-page__quick-pill', { active: !filters.categoryId }]"
              type="button"
              @click="selectCategory('')"
            >
              全部
            </button>
            <button
              v-for="category in categories"
              :key="category.id"
              :class="['list-page__quick-pill', { active: String(filters.categoryId) === String(category.id) }]"
              type="button"
              @click="selectCategory(category.id)"
            >
              {{ category.name }}
            </button>
          </div>
        </div>
      </aside>

      <main class="list-page__content">
        <div v-if="loading" class="empty-state card">内容加载中...</div>
        <div v-else-if="!items.length" class="empty-state card">没有找到匹配的公开内容。</div>
        <div v-else class="list-page__grid">
          <ContentCard
            v-for="(item, index) in items"
            :key="item.id"
            :class="['list-page__card', `list-page__card--${(index % 6) + 1}`]"
            :item="item"
          />
        </div>
      </main>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import ContentCard from '@/components/ContentCard.vue';
import { getCategories, getPublicContents } from '@/api/site';

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const categories = ref([]);
const items = ref([]);
const filters = reactive({
  keyword: route.query.keyword || '',
  categoryId: route.query.categoryId || '',
});

async function loadCategories() {
  const response = await getCategories();
  categories.value = response.data;
}

async function loadContents() {
  loading.value = true;
  try {
    const response = await getPublicContents({
      keyword: route.query.keyword || undefined,
      categoryId: route.query.categoryId || undefined,
    });
    items.value = response.data.items;
  } catch (error) {
    window.alert(error.message);
  } finally {
    loading.value = false;
  }
}

function applyFilters() {
  router.push({
    name: 'contents',
    query: {
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId || undefined,
    },
  });
}

function resetFilters() {
  filters.keyword = '';
  filters.categoryId = '';
  router.push({ name: 'contents' });
}

function selectCategory(categoryId) {
  filters.categoryId = categoryId ? String(categoryId) : '';
  applyFilters();
}

watch(
  () => route.query,
  async (query) => {
    filters.keyword = query.keyword || '';
    filters.categoryId = query.categoryId || '';
    await loadContents();
  },
);

onMounted(async () => {
  try {
    await loadCategories();
    await loadContents();
  } catch (error) {
    window.alert(error.message);
  }
});
</script>

<style scoped>
.list-page {
  display: grid;
  gap: 24px;
  padding: 36px 0 52px;
}

.list-page__filters,
.list-page__card {
  opacity: 0;
  animation: archive-enter 0.72s cubic-bezier(0.2, 0.8, 0.2, 1) forwards;
}

.list-page__title {
  margin: 16px 0 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(1.6rem, 2.4vw, 2.1rem);
  line-height: 1.14;
}

.list-page__editorial {
  display: grid;
  grid-template-columns: 310px minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.list-page__sidebar {
  position: sticky;
  top: 118px;
  display: grid;
  gap: 18px;
}

.list-page__filters {
  display: grid;
  gap: 18px;
  padding: 24px;
  animation-delay: 0.08s;
}

.list-page__filter-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.list-page__quick-categories {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding-top: 8px;
  border-top: 1px dashed rgba(111, 79, 43, 0.2);
}

.list-page__quick-pill {
  padding: 9px 14px;
  border: 1px solid rgba(111, 79, 43, 0.14);
  border-radius: 999px;
  background: rgba(249, 244, 235, 0.92);
  color: var(--text-soft);
  transition:
    transform 0.22s ease,
    border-color 0.22s ease,
    background 0.22s ease,
    color 0.22s ease;
}

.list-page__quick-pill:hover,
.list-page__quick-pill.active {
  transform: translateY(-1px);
  border-color: rgba(111, 79, 43, 0.28);
  background: linear-gradient(135deg, rgba(190, 158, 104, 0.28), rgba(102, 116, 104, 0.18));
  color: var(--text);
}

.list-page__content {
  display: grid;
  gap: 20px;
}

.list-page__grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 20px;
  align-items: start;
}

.list-page__card {
  height: 100%;
}

.list-page__card--1,
.list-page__card--4 {
  grid-column: span 4;
}

.list-page__card--2,
.list-page__card--3,
.list-page__card--5,
.list-page__card--6 {
  grid-column: span 2;
}

.list-page__card--1 .content-card__cover,
.list-page__card--4 .content-card__cover {
  min-height: 280px;
}

.list-page__grid > :nth-child(1) {
  animation-delay: 0.08s;
}

.list-page__grid > :nth-child(2) {
  animation-delay: 0.16s;
}

.list-page__grid > :nth-child(3) {
  animation-delay: 0.24s;
}

.list-page__grid > :nth-child(4) {
  animation-delay: 0.32s;
}

.list-page__grid > :nth-child(5) {
  animation-delay: 0.4s;
}

.list-page__grid > :nth-child(6) {
  animation-delay: 0.48s;
}

@keyframes archive-enter {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.985);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@media (max-width: 1200px) {
  .list-page__editorial {
    grid-template-columns: 1fr;
  }

  .list-page__sidebar {
    position: static;
  }

  .list-page__grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .list-page__card--1,
  .list-page__card--2,
  .list-page__card--3,
  .list-page__card--4,
  .list-page__card--5,
  .list-page__card--6 {
    grid-column: span 1;
  }
}

@media (max-width: 768px) {
  .list-page {
    padding-top: 24px;
  }

  .list-page__filters {
    padding: 22px;
  }

  .list-page__title {
    font-size: clamp(1.5rem, 7vw, 2rem);
  }

  .list-page__filter-actions,
  .list-page__grid {
    grid-template-columns: 1fr;
  }
}
</style>
