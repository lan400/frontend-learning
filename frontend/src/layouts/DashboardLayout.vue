<template>
  <div class="page-shell page-shell--dashboard">
    <AppHeader />
    <main id="main-content" class="dashboard" tabindex="-1">
      <div class="container dashboard__inner">
        <aside class="dashboard__nav card">
          <div class="dashboard__nav-head">
            <span class="pill">{{ sectionLabel }}</span>
            <h2>{{ authStore.user?.nickname || defaultName }}</h2>
            <p>{{ sectionDescription }}</p>
          </div>

          <nav class="dashboard__links" :aria-label="`${sectionLabel}导航`">
            <RouterLink v-for="item in links" :key="item.to" :to="item.to">
              {{ item.label }}
            </RouterLink>
          </nav>
        </aside>
        <section class="dashboard__content">
          <RouterView />
        </section>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRoute, RouterLink, RouterView } from 'vue-router';
import AppHeader from '@/components/AppHeader.vue';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const authStore = useAuthStore();

const isAdminSection = computed(() =>
  route.matched.some((item) => item.meta.section === 'admin'),
);

const sectionLabel = computed(() => (isAdminSection.value ? '后台管理' : '个人中心'));
const defaultName = computed(() => (isAdminSection.value ? '编辑部后台' : '我的空间'));
const sectionDescription = computed(() =>
  isAdminSection.value
    ? '从这里进入用户、内容、评论和分类管理。'
    : '从这里管理资料、内容和发布。',
);

const links = computed(() => {
  if (isAdminSection.value) {
    return [
      { label: '用户管理', to: '/admin/users' },
      { label: '内容管理', to: '/admin/contents' },
      { label: '评论管理', to: '/admin/comments' },
      { label: '分类管理', to: '/admin/categories' },
    ];
  }

  return [
    { label: '资料与内容', to: '/me' },
    { label: '发布内容', to: '/me/editor' },
  ];
});
</script>

<style scoped>
.dashboard {
  padding: 34px 0 64px;
}

.dashboard__inner {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: 26px;
  align-items: start;
}

.dashboard__nav {
  position: sticky;
  top: 108px;
  display: grid;
  gap: 16px;
  padding: 24px;
  align-self: start;
  background:
    linear-gradient(180deg, rgba(255, 252, 249, 0.92), rgba(245, 235, 221, 0.9)),
    var(--paper);
}

.dashboard__nav-head h2 {
  margin: 16px 0 10px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.8rem;
  line-height: 1.1;
}

.dashboard__nav-head p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.7;
}

.dashboard__links {
  display: grid;
  gap: 10px;
}

.dashboard__links a {
  display: block;
  padding: 13px 16px;
  border-radius: 18px;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.48);
  color: var(--text);
  font-weight: 600;
  transition:
    border-color 0.24s ease,
    background 0.24s ease,
    box-shadow 0.24s ease;
}

.dashboard__links a:hover {
  border-color: rgba(111, 79, 43, 0.18);
  background: rgba(251, 247, 240, 0.84);
}

.dashboard__links .router-link-active {
  border-color: rgba(111, 79, 43, 0.18);
  background: linear-gradient(135deg, rgba(244, 234, 219, 0.96), rgba(250, 246, 239, 0.9));
  box-shadow: 0 12px 28px rgba(58, 41, 24, 0.1);
  color: var(--accent-strong);
}

.dashboard__content {
  min-width: 0;
}

@media (max-width: 1080px) {
  .dashboard__inner {
    grid-template-columns: 1fr;
  }

  .dashboard__nav {
    position: static;
  }
}

@media (max-width: 768px) {
  .dashboard {
    padding: 24px 0 48px;
  }

  .dashboard__nav {
    padding: 22px;
  }
}
</style>
