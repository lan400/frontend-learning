<template>
  <section class="auth-page container">
    <div class="auth-page__panel card">
      <div class="auth-page__intro">
        <span class="pill">公开注册</span>
        <h1>注册一个账号，开始整理你的生活片段。</h1>
        <p>注册后即可发布图文视频混排内容，设置公开、私密或草稿状态，并在个人中心进行统一管理。</p>
      </div>
      <form class="form-grid" @submit.prevent="submitForm">
        <div class="field">
          <label for="username">用户名</label>
          <input id="username" v-model.trim="form.username" maxlength="32" required />
        </div>
        <div class="field">
          <label for="nickname">昵称</label>
          <input id="nickname" v-model.trim="form.nickname" maxlength="32" required />
        </div>
        <div class="field">
          <label for="password">密码</label>
          <input id="password" v-model="form.password" minlength="6" required type="password" />
        </div>
        <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
        <button class="button" :disabled="loading" type="submit">
          {{ loading ? '注册中...' : '注册并登录' }}
        </button>
        <RouterLink class="button secondary" to="/login">已有账号，去登录</RouterLink>
      </form>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const router = useRouter();

const loading = ref(false);
const errorMessage = ref('');
const form = reactive({
  username: '',
  nickname: '',
  password: '',
});

async function submitForm() {
  loading.value = true;
  errorMessage.value = '';
  try {
    await authStore.register(form);
    router.push('/me');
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

