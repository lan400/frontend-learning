import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import { fetchMe, login, register } from '@/api/site';
import type { AuthPayload, UserProfile } from '@/types/site';

const TOKEN_KEY = 'xiaoshen-token';
const USER_KEY = 'xiaoshen-user';

function parseStoredUser() {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw) as UserProfile;
  } catch {
    localStorage.removeItem(USER_KEY);
    return null;
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '');
  const user = ref<UserProfile | null>(parseStoredUser());

  const isLoggedIn = computed(() => Boolean(token.value));
  const isAdmin = computed(() => user.value?.role === 'ADMIN');

  function persistUser(nextUser: UserProfile | null) {
    user.value = nextUser;
    if (nextUser) {
      localStorage.setItem(USER_KEY, JSON.stringify(nextUser));
      return;
    }

    localStorage.removeItem(USER_KEY);
  }

  function persistAuth(payload: AuthPayload) {
    token.value = payload.token;
    localStorage.setItem(TOKEN_KEY, payload.token);
    persistUser(payload.user);
  }

  async function loginAction(credentials: { username: string; password: string }) {
    const response = await login(credentials);
    persistAuth(response.data);
    return response.data;
  }

  async function registerAction(payload: { username: string; nickname: string; password: string }) {
    const response = await register(payload);
    persistAuth(response.data);
    return response.data;
  }

  async function fetchMeAction() {
    if (!token.value) {
      return null;
    }
    const response = await fetchMe();
    persistUser(response.data);
    return response.data;
  }

  function setUser(nextUser: UserProfile | null) {
    persistUser(nextUser);
  }

  function logout() {
    token.value = '';
    localStorage.removeItem(TOKEN_KEY);
    persistUser(null);
  }

  return {
    token,
    user,
    isAdmin,
    isLoggedIn,
    login: loginAction,
    register: registerAction,
    fetchMe: fetchMeAction,
    setUser,
    logout,
  };
});
