<template>
  <section class="auth-page container">
    <div class="auth-page__panel card">
      <div class="auth-page__intro">
        <span class="pill">欢迎回来</span>
        <h1>登录后继续记录今天。</h1>
        <p>登录后可以发布内容、点赞收藏、参与评论，也可以进入个人中心管理自己的记录。</p>
      </div>
      <form class="form-grid" @submit.prevent="submitForm">
        <div class="field">
          <label for="username">用户名</label>
          <input id="username" v-model.trim="form.username" required />
        </div>
        <div class="field">
          <label for="password">密码</label>
          <input id="password" v-model="form.password" required type="password" />
        </div>
        <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
        <button class="button" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '登录' }}
        </button>
        <RouterLink class="button secondary" to="/register">没有账号，去注册</RouterLink>
      </form>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();

const loading = ref(false);
const errorMessage = ref('');
const form = reactive({
  username: '',
  password: '',
});

async function submitForm() {
  loading.value = true;
  errorMessage.value = '';
  try {
    await authStore.login(form);
    router.push(route.query.redirect || (authStore.isAdmin ? '/admin/contents' : '/me'));
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.auth-page {
  padding: 72px 0;
}

.auth-page__panel {
  display: grid;
  grid-template-columns: 1fr 420px;
  gap: 34px;
  padding: 38px;
}

.auth-page__intro h1 {
  margin: 18px 0 14px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 3rem;
}

.auth-page__intro p {
  color: var(--text-soft);
  line-height: 1.9;
}
</style>
