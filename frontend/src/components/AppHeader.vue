<template>
  <header class="site-header">
    <a class="skip-link" href="#main-content">跳到正文</a>
    <div class="container site-header__inner">
      <RouterLink class="site-brand" to="/" @click="closeMenu">
        <span class="site-brand__badge">XS</span>
        <div>
          <strong>小沈的网页</strong>
          <p>生活、影像与日常碎片</p>
        </div>
      </RouterLink>

      <button
        class="site-header__menu-toggle"
        :aria-expanded="isMenuOpen ? 'true' : 'false'"
        aria-controls="site-menu"
        type="button"
        @click="toggleMenu"
      >
        <span class="sr-only">切换导航菜单</span>
        <span></span>
        <span></span>
        <span></span>
      </button>

      <div id="site-menu" :class="['site-header__menu', { 'site-header__menu--open': isMenuOpen }]">
        <nav class="site-nav" aria-label="主导航">
          <RouterLink to="/" @click="closeMenu">首页</RouterLink>
          <RouterLink to="/contents" @click="closeMenu">内容列表</RouterLink>
          <RouterLink v-if="authStore.isLoggedIn" to="/me" @click="closeMenu">个人中心</RouterLink>
          <RouterLink v-if="authStore.isAdmin" to="/admin/contents" @click="closeMenu">后台管理</RouterLink>
        </nav>

        <div class="site-actions">
          <form class="site-search" aria-label="站内搜索" @submit.prevent="submitSearch">
            <label class="sr-only" for="site-search-input">搜索生活记录</label>
            <input
              id="site-search-input"
              v-model.trim="keyword"
              aria-label="搜索生活记录"
              placeholder="搜索生活记录..."
              type="search"
            />
            <button class="sr-only" type="submit">提交搜索</button>
          </form>
          <template v-if="authStore.isLoggedIn">
            <RouterLink class="site-user" to="/me" @click="closeMenu">
              <img
                class="site-user__avatar"
                :src="authStore.user?.avatarUrl || fallbackAvatar"
                :alt="authStore.user?.nickname || authStore.user?.username || '用户头像'"
                decoding="async"
                loading="lazy"
              />
              <div class="site-user__meta">
                <strong>{{ authStore.user?.nickname || authStore.user?.username }}</strong>
                <p>{{ authStore.isAdmin ? '管理员' : '已登录用户' }}</p>
              </div>
            </RouterLink>
            <RouterLink class="button ghost" to="/me/editor" @click="closeMenu">写新内容</RouterLink>
            <button class="button secondary" type="button" @click="logout">退出</button>
          </template>
          <template v-else>
            <RouterLink class="button secondary" to="/login" @click="closeMenu">登录</RouterLink>
            <RouterLink class="button" to="/register" @click="closeMenu">注册</RouterLink>
          </template>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, watch } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const keyword = ref('');
const isMenuOpen = ref(false);
const fallbackAvatar =
  'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=200&q=80';

watch(
  () => route.fullPath,
  () => {
    isMenuOpen.value = false;
  },
);

function toggleMenu() {
  isMenuOpen.value = !isMenuOpen.value;
}

function closeMenu() {
  isMenuOpen.value = false;
}

function submitSearch() {
  router.push({
    name: 'contents',
    query: keyword.value ? { keyword: keyword.value } : {},
  });
  closeMenu();
}

function logout() {
  authStore.logout();
  closeMenu();
  router.push('/');
}
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 20;
  padding: 14px 0 0;
  background: linear-gradient(180deg, rgba(248, 243, 234, 0.84), rgba(248, 243, 234, 0));
}

.site-header__inner {
  position: relative;
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 24px;
  padding: 16px 22px;
  border: 1px solid rgba(111, 79, 43, 0.14);
  border-radius: 36px;
  background:
    linear-gradient(180deg, rgba(250, 246, 239, 0.9), rgba(234, 223, 205, 0.72)),
    rgba(249, 245, 238, 0.7);
  box-shadow: 0 18px 44px rgba(58, 41, 24, 0.14);
  backdrop-filter: blur(20px);
}

.site-header__menu {
  display: contents;
}

.site-header__inner::before {
  content: "";
  position: absolute;
  inset: 8px;
  border-radius: 28px;
  border: 1px solid rgba(96, 72, 45, 0.08);
  pointer-events: none;
}

.site-brand {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  transition: transform 0.22s ease;
}

.site-brand:hover {
  transform: translateY(-1px);
}

.site-brand strong {
  display: block;
  font-family: "Baskerville", "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.18rem;
  letter-spacing: 0.04em;
}

.site-brand p {
  margin: 4px 0 0;
  color: var(--text-soft);
  font-size: 0.9rem;
  letter-spacing: 0.03em;
}

.site-brand__badge {
  display: grid;
  place-items: center;
  width: 58px;
  height: 58px;
  border-radius: 50%;
  border: 1px solid rgba(96, 72, 45, 0.18);
  background:
    radial-gradient(circle at 30% 28%, rgba(255, 255, 255, 0.34), transparent 30%),
    linear-gradient(135deg, #b69664, #7b5b36 58%, #5b513f);
  color: #fbf6ee;
  font-weight: 700;
  letter-spacing: 0.08em;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.24),
    0 16px 34px rgba(58, 41, 24, 0.2);
  animation: brand-bob 4.8s ease-in-out infinite;
}

.site-header__menu-toggle {
  display: none;
}

.site-nav {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 22px;
}

.site-nav a {
  position: relative;
  padding: 10px 14px;
  border-radius: 999px;
  color: var(--text-soft);
  font-weight: 600;
  letter-spacing: 0.03em;
  transition:
    color 0.2s ease,
    background 0.2s ease,
    transform 0.2s ease;
}

.site-nav a:hover {
  color: var(--text);
  background: rgba(241, 232, 216, 0.92);
  transform: translateY(-1px);
}

.site-nav .router-link-active {
  color: var(--text);
  background: linear-gradient(135deg, rgba(194, 160, 106, 0.24), rgba(113, 117, 86, 0.12));
  box-shadow: inset 0 0 0 1px rgba(96, 72, 45, 0.08);
}

.site-actions {
  display: inline-flex;
  align-items: center;
  gap: 14px;
}

.site-user {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 8px 10px 8px 8px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: linear-gradient(180deg, rgba(252, 249, 244, 0.8), rgba(236, 226, 209, 0.68));
  transition:
    transform 0.22s ease,
    border-color 0.22s ease,
    background 0.22s ease;
}

.site-user:hover {
  transform: translateY(-1px);
  border-color: rgba(111, 79, 43, 0.24);
  background: rgba(247, 241, 232, 0.94);
}

.site-user__avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
}

.site-user__meta strong {
  display: block;
  font-size: 0.95rem;
}

.site-user__meta p {
  margin: 3px 0 0;
  color: var(--text-soft);
  font-size: 0.78rem;
}

.site-search input {
  width: 220px;
  padding: 11px 16px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: linear-gradient(180deg, rgba(252, 248, 242, 0.88), rgba(237, 228, 212, 0.72));
  transition:
    width 0.24s ease,
    border-color 0.24s ease,
    box-shadow 0.24s ease,
    background 0.24s ease;
}

.site-search input:focus {
  width: 250px;
  outline: none;
  border-color: rgba(111, 79, 43, 0.34);
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 0 0 4px rgba(140, 104, 60, 0.12);
}

@keyframes brand-bob {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-3px);
  }
}

@media (max-width: 1200px) {
  .site-header__inner {
    grid-template-columns: 1fr;
    justify-items: center;
    border-radius: 30px;
  }

  .site-header__menu {
    display: grid;
    gap: 14px;
    justify-items: center;
  }

  .site-nav,
  .site-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .site-header {
    padding-top: 10px;
  }

  .site-header__inner {
    grid-template-columns: 1fr auto;
    gap: 16px;
    padding: 16px;
    justify-items: stretch;
  }

  .site-header__menu-toggle {
    display: inline-flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 4px;
    width: 48px;
    height: 48px;
    padding: 0;
    border: 1px solid var(--line);
    border-radius: 50%;
    background: rgba(252, 248, 242, 0.86);
    box-shadow: var(--shadow-soft);
  }

  .site-header__menu-toggle span:not(.sr-only) {
    display: block;
    width: 18px;
    height: 2px;
    border-radius: 999px;
    background: var(--text);
  }

  .site-header__menu {
    grid-column: 1 / -1;
    display: none;
    gap: 14px;
    padding-top: 4px;
  }

  .site-header__menu--open {
    display: grid;
  }

  .site-nav,
  .site-actions {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
  }

  .site-nav {
    gap: 10px;
  }

  .site-nav a,
  .site-user,
  .site-actions .button,
  .site-search {
    width: 100%;
  }

  .site-search {
    display: block;
  }

  .site-search input,
  .site-search input:focus {
    width: 100%;
  }

  .site-actions {
    gap: 12px;
  }
}
</style>
