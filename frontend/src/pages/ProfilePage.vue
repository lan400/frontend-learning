<template>
  <div class="profile-page">
    <section class="card profile-page__intro">
        <div class="profile-page__intro-text">
          <span class="pill">个人中心</span>
          <h1>{{ profile.nickname || authStore.user?.nickname || '我的空间' }}</h1>
          <p>{{ profile.bio || '在这里管理自己的内容、收藏和评论。' }}</p>
          <div class="profile-page__stats">
            <div v-for="item in profileStats" :key="item.label" class="profile-page__stat">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </div>

        <img
          class="profile-page__avatar"
          :src="profile.avatarUrl || fallbackAvatar"
          alt="头像"
        />
    </section>

    <section class="card profile-page__profile">
      <div class="profile-page__section-head">
        <div>
          <span class="pill">资料设置</span>
          <h2 class="section-title">更新个人资料</h2>
        </div>
      </div>
      <form class="form-grid profile-page__profile-form" @submit.prevent="saveProfile">
        <div class="field">
          <label for="nickname">昵称</label>
          <input id="nickname" v-model.trim="profileForm.nickname" maxlength="32" required />
        </div>
        <div class="field">
          <label for="avatarUrl">头像地址</label>
          <input id="avatarUrl" v-model.trim="profileForm.avatarUrl" />
        </div>
        <div class="field profile-page__field--wide">
          <label for="bio">简介</label>
          <textarea id="bio" v-model.trim="profileForm.bio" maxlength="500" />
        </div>
        <button class="button profile-page__submit" type="submit">保存资料</button>
      </form>
    </section>

    <section class="card profile-page__tabs">
      <div class="profile-page__tab-bar">
        <button
          v-for="item in tabItems"
          :key="item.key"
          :class="['profile-page__tab', { active: tab === item.key }]"
          type="button"
          @click="tab = item.key"
        >
          {{ item.label }}
        </button>
      </div>

      <div v-if="tab === 'contents'">
        <div class="profile-page__content-tools panel">
          <div class="field">
            <label for="my-content-keyword">关键词</label>
            <input
              id="my-content-keyword"
              v-model.trim="contentFilters.keyword"
              placeholder="搜索标题或摘要"
            />
          </div>
          <div class="field">
            <label for="my-content-visibility">可见性</label>
            <select id="my-content-visibility" v-model="contentFilters.visibility">
              <option value="">全部状态</option>
              <option value="PUBLIC">公开</option>
              <option value="PRIVATE">私密</option>
              <option value="DRAFT">草稿</option>
            </select>
          </div>
          <div class="profile-page__actions">
            <button class="button" type="button" @click="applyContentFilters">筛选</button>
            <button class="button secondary" type="button" @click="resetContentFilters">重置</button>
          </div>
        </div>

        <div v-if="contentsLoading" class="empty-state panel">内容列表加载中...</div>
        <div v-else-if="myContents.length" class="profile-page__table-wrap panel">
          <table class="table">
            <thead>
              <tr>
                <th>标题</th>
                <th>可见性</th>
                <th>分类</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in myContents" :key="item.id">
                <td>{{ item.title }}</td>
                <td>{{ item.visibilityLabel || item.visibility }}</td>
                <td>{{ item.category?.name || '未分类' }}</td>
                <td>{{ formatDate(item.createdAt) }}</td>
                <td class="profile-page__row-actions">
                  <RouterLink class="button secondary" :to="`/contents/${item.id}`">
                    查看
                  </RouterLink>
                  <RouterLink class="button secondary" :to="`/me/editor/${item.id}`">
                    编辑
                  </RouterLink>
                  <select
                    class="profile-page__visibility-select"
                    :disabled="contentVisibilityLoadingId === item.id"
                    :value="item.visibility"
                    @change="changeContentVisibility(item, $event.target.value)"
                  >
                    <option value="PUBLIC">公开</option>
                    <option value="PRIVATE">私密</option>
                    <option value="DRAFT">草稿</option>
                  </select>
                  <button class="button danger" type="button" @click="removeContent(item.id)">
                    删除
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty-state panel">没有找到匹配的内容。</div>

        <PaginationControls
          v-if="myContentsTotal"
          :page="contentPagination.page"
          :size="contentPagination.size"
          :total="myContentsTotal"
          @change-page="changeContentPage"
          @change-size="changeContentSize"
        />
      </div>

      <div v-else-if="tab === 'favorites'">
        <div v-if="favorites.length" class="profile-page__card-grid">
          <ContentCard v-for="item in favorites" :key="item.id" :item="item" />
        </div>
        <div v-else class="empty-state panel">你还没有收藏任何内容。</div>
      </div>

      <div v-else>
        <div v-if="myComments.length" class="profile-page__table-wrap panel">
          <table class="table">
            <thead>
              <tr>
                <th>评论内容</th>
                <th>所属内容</th>
                <th>时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in myComments" :key="item.id">
                <td>{{ item.body }}</td>
                <td>{{ item.contentTitle }}</td>
                <td>{{ formatDate(item.createdAt) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty-state panel">你还没有发布过评论。</div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import ContentCard from '@/components/ContentCard.vue';
import PaginationControls from '@/components/PaginationControls.vue';
import {
  deleteMyContent,
  getMyComments,
  getMyContents,
  getMyFavorites,
  getProfile,
  updateMyContentVisibility,
  updateProfile,
} from '@/api/site';
import { useAuthStore } from '@/stores/auth';
import { formatDate } from '@/utils/format';
import { emitSiteEvent, patchContentList, subscribeSiteEvent } from '@/utils/siteEvents';

const authStore = useAuthStore();
const fallbackAvatar =
  'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=300&q=80';

const tab = ref('contents');
const tabItems = [
  { key: 'contents', label: '我的内容' },
  { key: 'favorites', label: '我的收藏' },
  { key: 'comments', label: '我的评论' },
];

const profile = reactive({
  nickname: '',
  avatarUrl: '',
  bio: '',
});

const profileForm = reactive({
  nickname: '',
  avatarUrl: '',
  bio: '',
});

const myContents = ref([]);
const favorites = ref([]);
const myComments = ref([]);
const myContentsTotal = ref(0);
const contentsLoading = ref(false);
const contentVisibilityLoadingId = ref(null);
const contentFilters = reactive({
  keyword: '',
  visibility: '',
});
const contentPagination = reactive({
  page: 0,
  size: 10,
});
let unsubscribeSiteEvent = () => {};

const profileStats = computed(() => [
  { label: '内容', value: myContentsTotal.value },
  { label: '收藏', value: favorites.value.length },
  { label: '评论', value: myComments.value.length },
]);

async function loadProfile() {
  const response = await getProfile();
  Object.assign(profile, response.data);
  Object.assign(profileForm, {
    nickname: response.data.nickname || '',
    avatarUrl: response.data.avatarUrl || '',
    bio: response.data.bio || '',
  });
}

async function loadMyContentsList() {
  contentsLoading.value = true;
  try {
    const contentsResponse = await getMyContents({
      keyword: contentFilters.keyword || undefined,
      visibility: contentFilters.visibility || undefined,
      page: contentPagination.page,
      size: contentPagination.size,
    });
    myContents.value = contentsResponse.data.items;
    myContentsTotal.value = contentsResponse.data.total;

    if (!myContents.value.length && myContentsTotal.value > 0 && contentPagination.page > 0) {
      contentPagination.page -= 1;
      await loadMyContentsList();
    }
  } finally {
    contentsLoading.value = false;
  }
}

async function loadFavoritesList() {
  const favoritesResponse = await getMyFavorites();
  favorites.value = favoritesResponse.data;
}

async function loadMyCommentsList() {
  const commentsResponse = await getMyComments();
  myComments.value = commentsResponse.data;
}

async function loadLists() {
  await Promise.all([loadMyContentsList(), loadFavoritesList(), loadMyCommentsList()]);
}

async function refreshActiveTab() {
  if (tab.value === 'contents') {
    await loadMyContentsList();
    return;
  }

  if (tab.value === 'favorites') {
    await loadFavoritesList();
    return;
  }

  await loadMyCommentsList();
}

async function handleSiteEvent(event) {
  if (event.content) {
    patchContentList(myContents.value, event.content);
    patchContentList(favorites.value, event.content);
  }

  if (event.type === 'content-saved' || event.type === 'content-deleted') {
    await loadMyContentsList();
    return;
  }

  if (event.type === 'favorite-changed' && event.actorId === authStore.user?.id) {
    await loadFavoritesList();
    return;
  }

  if (event.type === 'comment-changed' && event.actorId === authStore.user?.id) {
    await loadMyCommentsList();
  }
}

async function saveProfile() {
  try {
    const response = await updateProfile(profileForm);
    Object.assign(profile, response.data);
    authStore.setUser(response.data);
    window.alert('资料已保存');
  } catch (error) {
    window.alert(error.message);
  }
}

async function removeContent(id) {
  if (!window.confirm('确认删除这条内容吗？')) {
    return;
  }
  try {
    await deleteMyContent(id);
    await loadMyContentsList();
    emitSiteEvent({
      type: 'content-deleted',
      actorId: authStore.user?.id ?? null,
      content: { id },
    });
  } catch (error) {
    window.alert(error.message);
  }
}

async function changeContentVisibility(item, nextVisibility) {
  if (!nextVisibility || nextVisibility === item.visibility) {
    return;
  }

  contentVisibilityLoadingId.value = item.id;
  try {
    const response = await updateMyContentVisibility(item.id, nextVisibility);
    Object.assign(item, response.data);
    emitSiteEvent({
      type: 'content-saved',
      actorId: authStore.user?.id ?? null,
      content: response.data,
    });
  } catch (error) {
    window.alert(error.message);
  } finally {
    contentVisibilityLoadingId.value = null;
  }
}

function applyContentFilters() {
  contentPagination.page = 0;
  loadMyContentsList().catch((error) => window.alert(error.message));
}

function resetContentFilters() {
  contentFilters.keyword = '';
  contentFilters.visibility = '';
  contentPagination.page = 0;
  loadMyContentsList().catch((error) => window.alert(error.message));
}

function changeContentPage(page) {
  contentPagination.page = page;
  loadMyContentsList().catch((error) => window.alert(error.message));
}

function changeContentSize(size) {
  contentPagination.size = size;
  contentPagination.page = 0;
  loadMyContentsList().catch((error) => window.alert(error.message));
}

watch(tab, async (nextTab, previousTab) => {
  if (nextTab === previousTab) {
    return;
  }

  try {
    await refreshActiveTab();
  } catch (error) {
    window.alert(error.message);
  }
});

onMounted(async () => {
  try {
    await Promise.all([loadProfile(), loadLists()]);
    unsubscribeSiteEvent = subscribeSiteEvent(async (event) => {
      try {
        await handleSiteEvent(event);
      } catch (error) {
        window.alert(error.message);
      }
    });
  } catch (error) {
    window.alert(error.message);
  }
});

onBeforeUnmount(() => {
  unsubscribeSiteEvent();
});
</script>

<style scoped>
.profile-page {
  display: grid;
  gap: 24px;
}

.profile-page__intro {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 220px;
  gap: 24px;
  align-items: center;
  padding: 34px;
  background:
    linear-gradient(135deg, rgba(249, 244, 235, 0.95), rgba(234, 224, 208, 0.88)),
    var(--paper);
}

.profile-page__intro h1 {
  margin: 18px 0 12px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(2.5rem, 4.4vw, 4rem);
  line-height: 0.98;
}

.profile-page__intro p {
  margin: 0;
  color: var(--text-soft);
  line-height: 1.9;
}

.profile-page__stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.profile-page__stat {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 9px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.66);
  border: 1px solid rgba(111, 79, 43, 0.12);
}

.profile-page__stat span {
  color: var(--text-soft);
  font-size: 0.9rem;
}

.profile-page__stat strong {
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.08rem;
}

.profile-page__profile,
.profile-page__tabs {
  padding: 32px;
}

.profile-page__avatar {
  width: 100%;
  aspect-ratio: 1 / 1.08;
  border-radius: 32px;
  object-fit: cover;
  box-shadow: 0 20px 50px rgba(58, 41, 24, 0.18);
}

.profile-page__section-head {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.profile-page__profile-form {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  align-items: end;
}

.profile-page__field--wide {
  grid-column: 1 / -1;
}

.profile-page__submit {
  justify-self: start;
}

.profile-page__tab-bar {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 26px;
}

.profile-page__tab {
  padding: 13px 18px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: rgba(255, 255, 255, 0.72);
  color: var(--text-soft);
  transition:
    transform 0.22s ease,
    background 0.22s ease,
    border-color 0.22s ease;
}

.profile-page__tab:hover {
  transform: translateY(-2px);
  border-color: rgba(111, 79, 43, 0.16);
}

.profile-page__tab.active {
  background: linear-gradient(135deg, rgba(255, 236, 228, 0.92), rgba(255, 247, 241, 0.92));
  color: var(--accent-strong);
  border-color: rgba(111, 79, 43, 0.16);
  font-weight: 700;
  box-shadow: 0 12px 28px rgba(58, 41, 24, 0.12);
}

.profile-page__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.profile-page__content-tools {
  display: grid;
  grid-template-columns: 1.4fr 220px auto;
  gap: 16px;
  align-items: end;
  margin-bottom: 22px;
  padding: 18px;
}

.profile-page__table-wrap {
  overflow-x: auto;
}

.profile-page__row-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  min-width: 290px;
}

.profile-page__visibility-select {
  min-width: 110px;
}

.profile-page__card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
}

@media (max-width: 768px) {
  .profile-page__intro,
  .profile-page__profile,
  .profile-page__tabs {
    padding: 22px;
  }

  .profile-page__intro {
    grid-template-columns: 1fr;
  }

  .profile-page__section-head {
    flex-direction: column;
    align-items: start;
  }

  .profile-page__profile-form,
  .profile-page__content-tools,
  .profile-page__card-grid {
    grid-template-columns: 1fr;
  }

  .profile-page__submit {
    width: 100%;
    justify-self: stretch;
  }
}
</style>
