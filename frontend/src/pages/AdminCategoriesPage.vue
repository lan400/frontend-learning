<template>
  <div class="admin-page">
    <section class="card admin-page__section">
      <div class="admin-page__section-head">
        <h1 class="admin-page__title">分类管理</h1>
      </div>

      <form class="admin-category-form form-grid" @submit.prevent="submitForm">
        <div class="field">
          <label for="name">分类名</label>
          <input id="name" v-model.trim="form.name" maxlength="50" required />
        </div>
        <div class="field">
          <label for="description">描述</label>
          <input id="description" v-model.trim="form.description" maxlength="200" />
        </div>
        <div class="field">
          <label for="sortOrder">排序</label>
          <input id="sortOrder" v-model.number="form.sortOrder" min="0" type="number" />
        </div>
        <div class="field">
          <label for="enabled">状态</label>
          <select id="enabled" v-model="form.enabled">
            <option :value="true">启用</option>
            <option :value="false">禁用</option>
          </select>
        </div>
        <div class="admin-page__actions">
          <button class="button" type="submit">
            {{ editingId ? '保存修改' : '新增分类' }}
          </button>
          <button class="button secondary" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </section>

    <section class="card admin-page__section">
      <div class="admin-page__section-head">
        <h2 class="section-title">分类列表</h2>
        <span class="admin-page__count">{{ pagination.total }} 个分类</span>
      </div>

      <div class="admin-page__filters panel">
        <div class="field">
          <label for="admin-category-keyword">关键词</label>
          <input
            id="admin-category-keyword"
            v-model.trim="filters.keyword"
            placeholder="搜索分类名或描述"
          />
        </div>
        <div class="field">
          <label for="admin-category-enabled">状态</label>
          <select id="admin-category-enabled" v-model="filters.enabled">
            <option value="">全部状态</option>
            <option value="true">启用</option>
            <option value="false">禁用</option>
          </select>
        </div>
        <div class="admin-page__actions">
          <button class="button" type="button" @click="applyFilters">筛选</button>
          <button class="button secondary" type="button" @click="resetFilters">重置</button>
        </div>
      </div>

      <div v-if="categories.length" class="admin-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>分类名</th>
              <th>描述</th>
              <th>排序</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in categories" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.description }}</td>
              <td>{{ item.sortOrder }}</td>
              <td>{{ item.enabled ? '启用' : '禁用' }}</td>
              <td class="admin-page__actions">
                <button class="button secondary" type="button" @click="editCategory(item)">
                  编辑
                </button>
                <button class="button danger" type="button" @click="removeCategory(item.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">没有找到匹配的分类。</div>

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
import {
  createAdminCategory,
  deleteAdminCategory,
  getAdminCategories,
  updateAdminCategory,
} from '@/api/site';

const categories = ref([]);
const editingId = ref(null);
const filters = reactive({
  keyword: '',
  enabled: '',
});
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
});

const form = reactive({
  name: '',
  description: '',
  sortOrder: 0,
  enabled: true,
});

async function loadData() {
  const response = await getAdminCategories({
    keyword: filters.keyword || undefined,
    enabled: filters.enabled === '' ? undefined : filters.enabled === 'true',
    page: pagination.page,
    size: pagination.size,
  });
  categories.value = response.data.items;
  pagination.total = response.data.total;
}

function editCategory(item) {
  editingId.value = item.id;
  Object.assign(form, {
    name: item.name,
    description: item.description,
    sortOrder: item.sortOrder,
    enabled: item.enabled,
  });
}

function resetForm() {
  editingId.value = null;
  Object.assign(form, {
    name: '',
    description: '',
    sortOrder: 0,
    enabled: true,
  });
}

async function submitForm() {
  try {
    if (editingId.value) {
      await updateAdminCategory(editingId.value, form);
    } else {
      await createAdminCategory(form);
    }
    resetForm();
    pagination.page = 0;
    await loadData();
  } catch (error) {
    window.alert(error.message);
  }
}

async function removeCategory(id) {
  if (!window.confirm('确认删除这个分类吗？')) {
    return;
  }
  try {
    await deleteAdminCategory(id);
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
  filters.enabled = '';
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
    await loadData();
  } catch (error) {
    window.alert(error.message);
  }
});
</script>

<style scoped>
.admin-page {
  display: grid;
  gap: 24px;
}

.admin-page__title {
  margin: 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.1rem, 3.2vw, 2.8rem);
  line-height: 1.02;
}

.admin-page__section {
  padding: 30px;
}

.admin-page__section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.admin-page__count {
  color: var(--text-soft);
  font-size: 0.94rem;
}

.admin-page__filters {
  display: grid;
  grid-template-columns: 1.4fr 180px auto;
  gap: 16px;
  align-items: end;
  margin-bottom: 22px;
  padding: 18px;
}

.admin-category-form {
  grid-template-columns: repeat(2, 1fr);
}

.admin-page__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.admin-page__table-wrap {
  overflow-x: auto;
}

@media (max-width: 768px) {
  .admin-page__section {
    padding: 22px;
  }

  .admin-page__section-head {
    flex-direction: column;
    align-items: start;
  }

  .admin-category-form,
  .admin-page__filters {
    grid-template-columns: 1fr;
  }
}
</style>
