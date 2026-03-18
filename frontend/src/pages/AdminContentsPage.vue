<template>
  <div class="admin-list-page">
    <section class="card admin-list-page__section">
      <div class="admin-list-page__section-head">
        <h1 class="admin-list-page__title">内容管理</h1>
        <span class="admin-list-page__count">{{ loading ? '加载中…' : `${pagination.total} 条内容` }}</span>
      </div>

      <div class="admin-list-page__filters panel">
        <div class="field">
          <label for="admin-content-keyword">关键词</label>
          <input
            id="admin-content-keyword"
            v-model.trim="filters.keyword"
            placeholder="搜索标题、摘要或标签"
          />
        </div>
        <div class="field">
          <label for="admin-content-visibility">可见性</label>
          <select id="admin-content-visibility" v-model="filters.visibility">
            <option value="">全部状态</option>
            <option value="PUBLIC">公开</option>
            <option value="PRIVATE">私密</option>
            <option value="DRAFT">草稿</option>
          </select>
        </div>
        <div class="field">
          <label for="admin-content-category">分类</label>
          <select id="admin-content-category" v-model="filters.categoryId">
            <option value="">全部分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>
        <div class="admin-list-page__actions">
          <button class="button" type="button" @click="applyFilters">筛选</button>
          <button class="button secondary" type="button" @click="resetFilters">重置</button>
        </div>
      </div>

      <div v-if="loading" class="empty-state panel">内容数据加载中...</div>
      <div v-else-if="items.length" class="admin-list-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>标题</th>
              <th>作者</th>
              <th>分类</th>
              <th>可见性</th>
              <th>时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in items" :key="item.id">
              <td>{{ item.title }}</td>
              <td>{{ item.authorNickname }}</td>
              <td>{{ item.category?.name || '未分类' }}</td>
              <td>{{ item.visibility }}</td>
              <td>{{ formatDate(item.createdAt) }}</td>
              <td class="admin-list-page__row-actions">
                <RouterLink class="button secondary" :to="`/contents/${item.id}`">查看</RouterLink>
                <button class="button danger" type="button" @click="removeContent(item.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">没有找到匹配的内容。</div>

      <PaginationControls
        v-if="pagination.total"
        :page="pagination.page"
        :size="pagination.size"
        :total="pagination.total"
        @change-page="changePage"
        @change-size="changeSize"
      />
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import PaginationControls from '@/components/PaginationControls.vue';
import { RouterLink } from 'vue-router';
import { deleteAdminContent, getAdminCategories, getAdminContents } from '@/api/site';
import { formatDate } from '@/utils/format';

const items = ref([]);
const categories = ref([]);
const loading = ref(false);
const filters = reactive({
  keyword: '',
  visibility: '',
  categoryId: '',
});
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
});

async function loadCategories() {
  const response = await getAdminCategories({ page: 0, size: 100 });
  categories.value = response.data.items;
}

async function loadData() {
  loading.value = true;
  try {
    const response = await getAdminContents({
      keyword: filters.keyword || undefined,
      visibility: filters.visibility || undefined,
      categoryId: filters.categoryId || undefined,
      page: pagination.page,
      size: pagination.size,
    });
    items.value = response.data.items;
    pagination.total = response.data.total;
  } finally {
    loading.value = false;
  }
}

async function removeContent(id) {
  if (!window.confirm('确认删除这条内容吗？')) {
    return;
  }
  try {
    await deleteAdminContent(id);
    await loadData();
  } catch (error) {
    window.alert(error.message);
  }
}

function applyFilters() {
  pagination.page = 0;
  loadData().catch((error) => window.alert(error.message));
}

function resetFilters() {
  filters.keyword = '';
  filters.visibility = '';
  filters.categoryId = '';
  pagination.page = 0;
  loadData().catch((error) => window.alert(error.message));
}

function changePage(page) {
  pagination.page = page;
  loadData().catch((error) => window.alert(error.message));
}

function changeSize(size) {
  pagination.size = size;
  pagination.page = 0;
  loadData().catch((error) => window.alert(error.message));
}

onMounted(async () => {
  try {
    await Promise.all([loadCategories(), loadData()]);
  } catch (error) {
    window.alert(error.message);
  }
});
</script>

<style scoped>
.admin-list-page {
  display: grid;
  gap: 24px;
}

.admin-list-page__filters {
  display: grid;
  grid-template-columns: 1.4fr 180px 220px auto;
  gap: 16px;
  align-items: end;
  margin-bottom: 22px;
  padding: 18px;
}

.admin-list-page__section {
  padding: 32px;
}

.admin-list-page__title {
  margin: 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.1rem, 3.2vw, 2.8rem);
  line-height: 1.02;
}

.admin-list-page__section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.admin-list-page__count {
  color: var(--text-soft);
  font-size: 0.94rem;
}

.admin-list-page__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.admin-list-page__table-wrap {
  overflow-x: auto;
}

.admin-list-page__row-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  min-width: 170px;
}

@media (max-width: 768px) {
  .admin-list-page__section {
    padding: 22px;
  }

  .admin-list-page__section-head {
    flex-direction: column;
    align-items: start;
  }

  .admin-list-page__filters {
    grid-template-columns: 1fr;
  }
}
</style>
