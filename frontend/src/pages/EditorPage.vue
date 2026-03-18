<template>
  <div class="editor-page">
    <section class="card editor-page__form">
      <div class="editor-page__form-head">
        <div>
          <span class="pill">{{ isEdit ? '编辑内容' : '发布内容' }}</span>
          <h1 class="editor-page__title">{{ isEdit ? '编辑内容' : '发布内容' }}</h1>
        </div>
        <p class="muted">支持富文本、图片、多个视频上传。单个视频最大 50MB。</p>
      </div>

      <form class="form-grid editor-page__form-grid" @submit.prevent="submitContent">
        <div class="field">
          <label for="title">标题</label>
          <input id="title" v-model.trim="form.title" maxlength="120" required />
        </div>

        <div class="editor-page__grid">
          <div class="field">
            <label for="summary">摘要</label>
            <textarea id="summary" v-model.trim="form.summary" maxlength="300" />
          </div>
          <div class="field">
            <label for="tags">标签</label>
            <input id="tags" v-model.trim="tagInput" placeholder="多个标签用逗号分隔" />
          </div>
        </div>

        <div class="editor-page__grid editor-page__grid--small">
          <div class="field">
            <label for="category">分类</label>
            <select id="category" v-model="form.categoryId">
              <option value="">请选择分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>
          <div class="field">
            <label for="visibility">可见性</label>
            <select id="visibility" v-model="form.visibility">
              <option value="PUBLIC">公开</option>
              <option value="PRIVATE">私密</option>
              <option value="DRAFT">草稿</option>
            </select>
          </div>
        </div>

        <div class="field">
          <label>封面图</label>
          <div class="editor-page__cover-stage panel">
            <div class="editor-page__cover-tools">
              <input v-model.trim="form.coverImage" placeholder="可直接填写封面图片地址" />
              <input accept="image/*" type="file" @change="uploadCover" />
            </div>
            <img
              v-if="form.coverImage"
              class="editor-page__cover-preview"
              :src="form.coverImage"
              alt="封面预览"
            />
          </div>
          <p v-if="coverUploadMessage" class="error-text">{{ coverUploadMessage }}</p>
        </div>

        <div class="field">
          <label>正文</label>
          <Suspense>
            <template #default>
              <RichTextEditorAsync v-model="form.htmlContent" @media-uploaded="addMediaItem" />
            </template>
            <template #fallback>
              <div class="panel editor-page__editor-skeleton" aria-live="polite" role="status">
                <strong>编辑器加载中</strong>
                <p class="muted">首次进入会按需加载富文本编辑能力与上传工具。</p>
              </div>
            </template>
          </Suspense>
        </div>

        <div class="field">
          <label>图片与视频附件</label>
          <div class="editor-page__media-shell panel">
            <div class="editor-page__media-tools">
              <div class="field">
                <label for="attachment-image-upload">上传图片附件</label>
                <input
                  id="attachment-image-upload"
                  accept="image/*"
                  multiple
                  type="file"
                  @change="uploadAttachments($event, 'IMAGE')"
                />
              </div>
              <div class="field">
                <label for="attachment-video-upload">上传视频附件</label>
                <input
                  id="attachment-video-upload"
                  accept="video/*"
                  multiple
                  type="file"
                  @change="uploadAttachments($event, 'VIDEO')"
                />
              </div>
            </div>
            <p class="muted editor-page__media-tip">
              {{ attachmentUploading ? `正在上传${attachmentUploading === 'VIDEO' ? '视频' : '图片'}...` : '上传后的媒体会作为附件展示在详情页，也可以在这里直接删除。单个视频不超过 50MB。' }}
            </p>
          </div>
          <p v-if="attachmentErrorMessage" class="error-text">{{ attachmentErrorMessage }}</p>
          <div v-if="mediaItems.length" class="editor-page__media-grid">
            <article v-for="media in mediaItems" :key="media.id" class="editor-media-card panel">
              <div class="editor-media-card__preview">
                <img
                  v-if="media.type === 'IMAGE'"
                  :src="media.url"
                  :alt="media.originalName || media.fileName"
                  decoding="async"
                  loading="lazy"
                />
                <video v-else controls preload="metadata" :src="media.url"></video>
              </div>
              <div class="editor-media-card__body">
                <strong>{{ media.originalName || media.fileName }}</strong>
                <p class="muted">
                  {{ media.type === 'VIDEO' ? '视频附件' : '图片附件' }} ·
                  {{ formatFileSize(media.fileSize) }}
                </p>
                <button
                  class="button secondary"
                  type="button"
                  @click="removeMediaItem(media)"
                >
                  删除媒体
                </button>
              </div>
            </article>
          </div>
        </div>

        <div class="editor-page__actions">
          <button class="button" :disabled="loading" type="submit">
            {{ loading ? '保存中...' : isEdit ? '保存修改' : '发布内容' }}
          </button>
        </div>
      </form>
    </section>
  </div>
</template>

<script setup>
import { computed, defineAsyncComponent, onMounted, reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  createContent,
  deleteMedia,
  getCategories,
  getMyContent,
  updateContent,
  uploadMedia,
} from '@/api/site';
import { emitSiteEvent, toContentSnapshot } from '@/utils/siteEvents';
import { formatFileSize } from '@/utils/format';
import { validateUploadFile } from '@/utils/upload';

const RichTextEditorAsync = defineAsyncComponent(() => import('@/components/RichTextEditor.vue'));

const route = useRoute();
const router = useRouter();
const isEdit = computed(() => Boolean(route.params.id));
const loading = ref(false);
const categories = ref([]);
const mediaIds = ref([]);
const mediaItems = ref([]);
const tagInput = ref('');
const attachmentUploading = ref('');
const coverUploadMessage = ref('');
const attachmentErrorMessage = ref('');

const form = reactive({
  title: '',
  summary: '',
  htmlContent: '',
  coverImage: '',
  categoryId: '',
  visibility: 'PUBLIC',
});

function normalizeMediaItem(item) {
  if (!item) {
    return null;
  }

  return {
    ...item,
    type: (item.type || 'IMAGE').toUpperCase(),
  };
}

function addMediaItem(item) {
  const media = normalizeMediaItem(item);
  if (!media) {
    return;
  }

  const existingIndex = mediaItems.value.findIndex((entry) => entry.id === media.id);
  if (existingIndex >= 0) {
    mediaItems.value.splice(existingIndex, 1, media);
  } else {
    mediaItems.value.push(media);
  }

  if (!mediaIds.value.includes(media.id)) {
    mediaIds.value.push(media.id);
  }
}

async function loadCategories() {
  const response = await getCategories();
  categories.value = response.data;
}

async function loadContent() {
  if (!isEdit.value) {
    return;
  }

  const response = await getMyContent(route.params.id);
  const data = response.data;
  Object.assign(form, {
    title: data.title,
    summary: data.summary,
    htmlContent: data.htmlContent,
    coverImage: data.coverImage,
    categoryId: data.category?.id || '',
    visibility: data.visibility,
  });
  tagInput.value = (data.tags || []).map((item) => item.name || item).join(',');
  mediaItems.value = (data.mediaFiles || []).map(normalizeMediaItem);
  mediaIds.value = mediaItems.value.map((item) => item.id);
}

async function uploadCover(event) {
  const file = event.target.files?.[0];
  if (!file) {
    return;
  }

  const validationMessage = validateUploadFile(file, 'IMAGE');
  if (validationMessage) {
    coverUploadMessage.value = validationMessage;
    window.alert(validationMessage);
    event.target.value = '';
    return;
  }

  try {
    coverUploadMessage.value = '';
    const formData = new FormData();
    formData.append('file', file);
    formData.append('type', 'IMAGE');
    const response = await uploadMedia(formData);
    form.coverImage = response.data.url;
    addMediaItem(response.data);
  } catch (error) {
    window.alert(error.message);
  } finally {
    event.target.value = '';
  }
}

async function uploadAttachments(event, type) {
  const files = Array.from(event.target.files || []);
  if (!files.length) {
    return;
  }

  attachmentUploading.value = type;
  attachmentErrorMessage.value = '';
  try {
    const invalidMessages = [];
    for (const file of files) {
      const validationMessage = validateUploadFile(file, type);
      if (validationMessage) {
        invalidMessages.push(`${file.name}：${validationMessage}`);
        continue;
      }
      const formData = new FormData();
      formData.append('file', file);
      formData.append('type', type);
      const response = await uploadMedia(formData);
      addMediaItem(response.data);
    }

    if (invalidMessages.length) {
      attachmentErrorMessage.value = invalidMessages.join('；');
      window.alert(attachmentErrorMessage.value);
    }
  } catch (error) {
    attachmentErrorMessage.value = error.message;
    window.alert(error.message);
  } finally {
    attachmentUploading.value = '';
    event.target.value = '';
  }
}

function removeMediaReference(media) {
  if (form.coverImage === media.url) {
    form.coverImage = '';
  }

  if (!form.htmlContent || !form.htmlContent.includes(media.url)) {
    return;
  }

  const escapedUrl = media.url.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  const patterns = [
    new RegExp(`<img[^>]*src=["']${escapedUrl}["'][^>]*>`, 'gi'),
    new RegExp(`<source[^>]*src=["']${escapedUrl}["'][^>]*>`, 'gi'),
    new RegExp(`<video[^>]*src=["']${escapedUrl}["'][\\s\\S]*?<\\/video>`, 'gi'),
    new RegExp(`<video[^>]*>[\\s\\S]*?<source[^>]*src=["']${escapedUrl}["'][^>]*>[\\s\\S]*?<\\/video>`, 'gi'),
  ];

  let nextHtml = form.htmlContent;
  patterns.forEach((pattern) => {
    nextHtml = nextHtml.replace(pattern, '');
  });
  nextHtml = nextHtml.replace(/<p>\s*(?:&nbsp;|\s|<br\s*\/?>)*<\/p>/gi, '');
  form.htmlContent = nextHtml;
}

async function removeMediaItem(media) {
  const referenced = form.coverImage === media.url || form.htmlContent.includes(media.url);
  const confirmed = window.confirm(
    referenced
      ? '这个媒体已被正文或封面引用，删除后会同时移除相关引用。确认继续吗？'
      : '确认删除这个媒体文件吗？',
  );
  if (!confirmed) {
    return;
  }

  try {
    await deleteMedia(media.id);
    removeMediaReference(media);
    mediaItems.value = mediaItems.value.filter((item) => item.id !== media.id);
    mediaIds.value = mediaIds.value.filter((id) => id !== media.id);
  } catch (error) {
    window.alert(error.message);
  }
}

async function submitContent() {
  if (!form.htmlContent) {
    window.alert('正文不能为空');
    return;
  }

  loading.value = true;
  try {
    const payload = {
      ...form,
      categoryId: form.categoryId || null,
      mediaIds: [...new Set(mediaIds.value)],
      tagNames: tagInput.value
        .split(',')
        .map((item) => item.trim())
        .filter(Boolean),
    };

    const response = isEdit.value
      ? await updateContent(route.params.id, payload)
      : await createContent(payload);

    emitSiteEvent({
      type: 'content-saved',
      content: toContentSnapshot(response.data),
    });
    const visibilityLabel =
      form.visibility === 'DRAFT' ? '草稿' : form.visibility === 'PRIVATE' ? '私密内容' : '公开内容';
    window.alert(isEdit.value ? `内容已更新为${visibilityLabel}` : `${visibilityLabel}已保存`);
    router.push(`/contents/${response.data.id}`);
  } catch (error) {
    window.alert(error.message);
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  try {
    await Promise.all([loadCategories(), loadContent()]);
  } catch (error) {
    window.alert(error.message);
  }
});
</script>

<style scoped>
.editor-page {
  display: grid;
  gap: 20px;
}

.editor-page__form {
  padding: 32px;
}

.editor-page__form-head {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.editor-page__title {
  margin: 12px 0 0;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: clamp(1.8rem, 3vw, 2.4rem);
  line-height: 1.08;
}

.editor-page__form-grid {
  gap: 20px;
}

.editor-page__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.editor-page__grid--small {
  grid-template-columns: 1fr 240px;
}

.editor-page__cover-stage,
.editor-page__media-shell {
  padding: 18px;
}

.editor-page__editor-skeleton {
  display: grid;
  gap: 10px;
  min-height: 280px;
  padding: 24px;
  align-content: center;
}

.editor-page__media-tools {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
}

.editor-page__media-tip {
  margin: 14px 0 0;
}

.editor-page__media-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 16px;
}

.editor-media-card {
  overflow: hidden;
}

.editor-media-card__preview {
  aspect-ratio: 16 / 10;
  background: rgba(255, 255, 255, 0.7);
}

.editor-media-card__preview img,
.editor-media-card__preview video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.editor-media-card__body {
  display: grid;
  gap: 10px;
  padding: 16px;
}

.editor-media-card__body strong {
  word-break: break-all;
}

.editor-page__cover-tools {
  display: grid;
  gap: 12px;
}

.editor-page__cover-preview {
  width: min(320px, 100%);
  margin-top: 16px;
  border-radius: 26px;
  box-shadow: 0 18px 44px rgba(58, 41, 24, 0.18);
}

.editor-page__actions {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .editor-page__form {
    padding: 22px;
  }

  .editor-page__form-head {
    flex-direction: column;
    align-items: start;
  }

  .editor-page__grid,
  .editor-page__grid--small,
  .editor-page__media-tools,
  .editor-page__media-grid {
    grid-template-columns: 1fr;
  }

  .editor-page__actions .button {
    width: 100%;
  }
}
</style>
