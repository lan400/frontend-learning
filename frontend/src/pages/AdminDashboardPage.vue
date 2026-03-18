<template>
  <div class="admin-page">
    <section class="card admin-page__hero">
      <h1>后台概览</h1>
      <p>查看站点统计和最近动态。</p>
    </section>

    <section class="admin-page__stats">
      <div class="card admin-page__stat admin-page__stat--warm">
        <span>用户总数</span>
        <strong>{{ stats.userCount ?? 0 }}</strong>
      </div>
      <div class="card admin-page__stat admin-page__stat--peach">
        <span>内容总数</span>
        <strong>{{ stats.contentCount ?? 0 }}</strong>
      </div>
      <div class="card admin-page__stat admin-page__stat--leaf">
        <span>评论总数</span>
        <strong>{{ stats.commentCount ?? 0 }}</strong>
      </div>
      <div class="card admin-page__stat admin-page__stat--sky">
        <span>最近 7 天发布</span>
        <strong>{{ stats.recentPublishCount ?? 0 }}</strong>
      </div>
    </section>

    <section class="card admin-page__section">
      <div class="admin-page__section-head">
        <h2 class="section-title">新发布内容</h2>
      </div>
      <div v-if="recentContents.length" class="admin-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>标题</th>
              <th>作者</th>
              <th>分类</th>
              <th>时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in recentContents" :key="item.id">
              <td>{{ item.title }}</td>
              <td>{{ item.authorNickname }}</td>
              <td>{{ item.category?.name || '未分类' }}</td>
              <td>{{ formatDate(item.createdAt) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">暂无数据。</div>
    </section>

    <section class="card admin-page__section">
      <div class="admin-page__section-head">
        <h2 class="section-title">评论动态</h2>
      </div>
      <div v-if="recentComments.length" class="admin-page__table-wrap panel">
        <table class="table">
          <thead>
            <tr>
              <th>用户</th>
              <th>内容</th>
              <th>评论</th>
              <th>时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in recentComments" :key="item.id">
              <td>{{ item.authorNickname }}</td>
              <td>{{ item.contentTitle }}</td>
              <td>{{ item.body }}</td>
              <td>{{ formatDate(item.createdAt) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state panel">暂无数据。</div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { getAdminDashboard } from '@/api/site';
import { formatDate } from '@/utils/format';

const stats = reactive({});
const recentContents = ref([]);
const recentComments = ref([]);

async function loadData() {
  try {
    const response = await getAdminDashboard();
    Object.assign(stats, response.data.stats);
    recentContents.value = response.data.recentContents || [];
    recentComments.value = response.data.recentComments || [];
  } catch (error) {
    window.alert(error.message);
  }
}

onMounted(loadData);
</script>

<style scoped>
.admin-page {
  display: grid;
  gap: 24px;
}

.admin-page__hero {
  padding: 34px;
  background:
    linear-gradient(135deg, rgba(249, 244, 235, 0.95), rgba(233, 223, 205, 0.88)),
    var(--paper);
}

.admin-page__hero h1 {
  margin: 0 0 10px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.2rem, 3.4vw, 3rem);
  line-height: 1.02;
}

.admin-page__hero p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.7;
}

.admin-page__stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.admin-page__stat {
  padding: 24px;
  background: linear-gradient(180deg, rgba(255, 252, 250, 0.94), rgba(245, 235, 221, 0.88));
}

.admin-page__stat--warm {
  background:
    radial-gradient(circle at top right, rgba(190, 158, 104, 0.3), transparent 38%),
    linear-gradient(180deg, rgba(255, 252, 250, 0.94), rgba(245, 235, 221, 0.88));
}

.admin-page__stat--peach {
  background:
    radial-gradient(circle at top right, rgba(140, 104, 60, 0.24), transparent 38%),
    linear-gradient(180deg, rgba(255, 252, 250, 0.94), rgba(245, 235, 221, 0.88));
}

.admin-page__stat--leaf {
  background:
    radial-gradient(circle at top right, rgba(121, 132, 91, 0.26), transparent 38%),
    linear-gradient(180deg, rgba(255, 252, 250, 0.94), rgba(245, 235, 221, 0.88));
}

.admin-page__stat--sky {
  background:
    radial-gradient(circle at top right, rgba(102, 116, 104, 0.28), transparent 38%),
    linear-gradient(180deg, rgba(255, 252, 250, 0.94), rgba(245, 235, 221, 0.88));
}

.admin-page__stat span {
  color: var(--text-soft);
}

.admin-page__stat strong {
  display: block;
  margin-top: 12px;
  font-size: 2.4rem;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
}

.admin-page__section {
  padding: 30px;
}

.admin-page__section-head {
  margin-bottom: 20px;
}

.admin-page__table-wrap {
  overflow-x: auto;
}

@media (max-width: 1080px) {
  .admin-page__stats {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .admin-page__hero,
  .admin-page__section {
    padding: 22px;
  }
}
</style>
