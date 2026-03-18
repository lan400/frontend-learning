<template>
  <div class="admin-list-page">
    <section class="card admin-list-page__section">
      <div class="admin-list-page__section-head">
        <h1 class="admin-list-page__title">评论管理</h1>
        <span class="admin-list-page__count">{{ loading ? '加载中…' : `${pagination.total} 条评论` }}</span>
      </div>

      <div class="admin-list-page__filters panel">
        <div class="field">
          <label for="admin-comment-keyword">关键词</label>
          <input
            id="admin-comment-keyword"
            v-model.trim="filters.keyword"
            placeholder="搜索评论、内容或用户"
          />
        </div>
        <div class="field">
          <label for="admin-comment-status">状态</label>
          <select id="admin-comment-status" v-model="filters.status">
            <option value="">全部状态</option>
            <option value="APPROVED">已显示</option>
            <option value="HIDDEN">已隐藏</option>
          </select>
        </div>
        <div class="admin-list-page__actions">
          <button class="button" type="button" @click="applyFilters">筛选</button>
          <button class="button secondary" type="button" @click="resetFilters">重置</button>
        </div>
      </div>

      <div v-if="loading" class="empty-state panel">评论数据加载中...</div>
      <div v-else-if="comments.length" class="admin-list-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>用户</th>
              <th>内容</th>
              <th>评论</th>
              <th>状态</th>
              <th>时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in comments" :key="item.id">
              <td>{{ item.authorNickname }}</td>
              <td>{{ item.contentTitle }}</td>
              <td>{{ item.body }}</td>
              <td>{{ item.status }}</td>
              <td>{{ formatDate(item.createdAt) }}</td>
              <td class="admin-list-page__row-actions">
                <button
                  class="button secondary"
                  type="button"
                  @click="toggleStatus(item)"
                >
                  {{ item.status === 'APPROVED' ? '隐藏' : '恢复' }}
                </button>
                <button class="button danger" type="button" @click="removeComment(item.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">没有找到匹配的评论。</div>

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
  deleteAdminComment,
  getAdminComments,
  updateAdminCommentStatus,
} from '@/api/site';
import { formatDate } from '@/utils/format';

const comments = ref([]);
const loading = ref(false);
const filters = reactive({
  keyword: '',
  status: '',
});
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
});

async function loadData() {
  loading.value = true;
  try {
    const response = await getAdminComments({
      keyword: filters.keyword || undefined,
      status: filters.status || undefined,
      page: pagination.page,
      size: pagination.size,
    });
    comments.value = response.data.items;
    pagination.total = response.data.total;
  } finally {
    loading.value = false;
  }
}

async function toggleStatus(comment) {
  try {
    const nextStatus = comment.status === 'APPROVED' ? 'HIDDEN' : 'APPROVED';
    await updateAdminCommentStatus(comment.id, nextStatus);
    await loadData();
  } catch (error) {
    window.alert(error.message);
  }
}

async function removeComment(id) {
  if (!window.confirm('确认删除这条评论吗？')) {
    return;
  }
  try {
    await deleteAdminComment(id);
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
  filters.status = '';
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
.admin-list-page {
  display: grid;
  gap: 24px;
}

.admin-list-page__filters {
  display: grid;
  grid-template-columns: 1.4fr 200px auto;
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
