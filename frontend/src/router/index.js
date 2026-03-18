import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/PublicLayout.vue'),
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/pages/HomePage.vue'),
      },
      {
        path: 'login',
        name: 'login',
        component: () => import('@/pages/LoginPage.vue'),
      },
      {
        path: 'register',
        name: 'register',
        component: () => import('@/pages/RegisterPage.vue'),
      },
      {
        path: 'contents',
        name: 'contents',
        component: () => import('@/pages/ContentListPage.vue'),
      },
      {
        path: 'contents/:id',
        name: 'content-detail',
        component: () => import('@/pages/ContentDetailPage.vue'),
      },
    ],
  },
  {
    path: '/me',
    component: () => import('@/layouts/DashboardLayout.vue'),
    meta: { requiresAuth: true, section: 'user' },
    children: [
      {
        path: '',
        name: 'profile',
        component: () => import('@/pages/ProfilePage.vue'),
      },
      {
        path: 'editor',
        name: 'content-create',
        component: () => import('@/pages/EditorPage.vue'),
      },
      {
        path: 'editor/:id',
        name: 'content-edit',
        component: () => import('@/pages/EditorPage.vue'),
      },
    ],
  },
  {
    path: '/admin',
    component: () => import('@/layouts/DashboardLayout.vue'),
    meta: { requiresAuth: true, adminOnly: true, section: 'admin' },
    children: [
      {
        path: '',
        redirect: { name: 'admin-contents' },
      },
      {
        path: 'users',
        name: 'admin-users',
        component: () => import('@/pages/AdminUsersPage.vue'),
      },
      {
        path: 'contents',
        name: 'admin-contents',
        component: () => import('@/pages/AdminContentsPage.vue'),
      },
      {
        path: 'comments',
        name: 'admin-comments',
        component: () => import('@/pages/AdminCommentsPage.vue'),
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('@/pages/AdminCategoriesPage.vue'),
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/pages/NotFoundPage.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 };
  },
});

router.beforeEach(async (to) => {
  const authStore = useAuthStore();

  if (authStore.token && !authStore.user) {
    try {
      await authStore.fetchMe();
    } catch (error) {
      authStore.logout();
    }
  }

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }

  if (to.meta.adminOnly && !authStore.isAdmin) {
    return { name: 'home' };
  }

  return true;
});

export default router;
