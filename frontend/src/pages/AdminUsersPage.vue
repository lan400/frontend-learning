<template>
  <div class="admin-list-page">
    <section class="card admin-list-page__section">
      <div class="admin-list-page__section-head">
        <h1 class="admin-list-page__title">用户管理</h1>
        <span class="admin-list-page__count">{{ loading ? '加载中…' : `${pagination.total} 位用户` }}</span>
      </div>

      <div class="admin-list-page__filters panel">
        <div class="field">
          <label for="admin-user-keyword">关键词</label>
          <input
            id="admin-user-keyword"
            v-model.trim="filters.keyword"
            placeholder="搜索用户名或昵称"
          />
        </div>
        <div class="field">
          <label for="admin-user-role">角色</label>
          <select id="admin-user-role" v-model="filters.role">
            <option value="">全部角色</option>
            <option value="USER">普通用户</option>
            <option value="ADMIN">管理员</option>
          </select>
        </div>
        <div class="field">
          <label for="admin-user-status">状态</label>
          <select id="admin-user-status" v-model="filters.status">
            <option value="">全部状态</option>
            <option value="ACTIVE">正常</option>
            <option value="BLOCKED">封禁</option>
          </select>
        </div>
        <div class="admin-list-page__actions">
          <button class="button" type="button" @click="applyFilters">筛选</button>
          <button class="button secondary" type="button" @click="resetFilters">重置</button>
        </div>
      </div>

      <div v-if="loading" class="empty-state panel">用户数据加载中...</div>
      <div v-else-if="users.length" class="admin-list-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>用户名</th>
              <th>昵称</th>
              <th>角色</th>
              <th>状态</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>{{ user.username }}</td>
              <td>{{ user.nickname }}</td>
              <td>{{ user.role }}</td>
              <td>{{ user.status }}</td>
              <td>{{ formatDate(user.createdAt) }}</td>
              <td class="admin-list-page__row-actions">
                <button
                  class="button secondary"
                  :disabled="isCurrentAdmin(user)"
                  type="button"
                  @click="toggleStatus(user)"
                >
                  {{ isCurrentAdmin(user) ? '当前账号' : user.status === 'ACTIVE' ? '封禁' : '解封' }}
                </button>
                <button
                  class="button secondary"
                  :disabled="isCurrentAdmin(user)"
                  type="button"
                  @click="toggleRole(user)"
                >
                  {{ isCurrentAdmin(user) ? '当前账号' : user.role === 'ADMIN' ? '设为用户' : '设为管理员' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">没有找到匹配的用户。</div>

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
import { getAdminUsers, updateAdminUserRole, updateAdminUserStatus } from '@/api/site';
import { useAuthStore } from '@/stores/auth';
import { formatDate } from '@/utils/format';

const authStore = useAuthStore();
const users = ref([]);
const loading = ref(false);
const filters = reactive({
  keyword: '',
  role: '',
  status: '',
});
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
});

async function loadUsers() {
  loading.value = true;
  try {
    const response = await getAdminUsers({
      keyword: filters.keyword || undefined,
      role: filters.role || undefined,
      status: filters.status || undefined,
      page: pagination.page,
      size: pagination.size,
    });
    users.value = response.data.items;
    pagination.total = response.data.total;
  } finally {
    loading.value = false;
  }
}

async function toggleStatus(user) {
  try {
    const nextStatus = user.status === 'ACTIVE' ? 'BLOCKED' : 'ACTIVE';
    await updateAdminUserStatus(user.id, nextStatus);
    await loadUsers();
  } catch (error) {
    window.alert(error.message);
  }
}

async function toggleRole(user) {
  try {
    const nextRole = user.role === 'ADMIN' ? 'USER' : 'ADMIN';
    await updateAdminUserRole(user.id, nextRole);
    await loadUsers();
  } catch (error) {
    window.alert(error.message);
  }
}

function isCurrentAdmin(user) {
  return user.id === authStore.user?.id;
}

function applyFilters() {
  pagination.page = 0;
  loadUsers().catch((error) => window.alert(error.message));
}

function resetFilters() {
  filters.keyword = '';
  filters.role = '';
  filters.status = '';
  pagination.page = 0;
  loadUsers().catch((error) => window.alert(error.message));
}

function changePage(page) {
  pagination.page = page;
  loadUsers().catch((error) => window.alert(error.message));
}

function changeSize(size) {
  pagination.size = size;
  pagination.page = 0;
  loadUsers().catch((error) => window.alert(error.message));
}

onMounted(async () => {
  try {
    await loadUsers();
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
  grid-template-columns: 1.4fr 200px 200px auto;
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
  min-width: 240px;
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
