<template>
  <div class="editor-shell panel">
    <Toolbar
      class="editor-shell__toolbar"
      :editor="editorRef"
      :default-config="toolbarConfig"
      mode="default"
    />
    <Editor
      v-model="htmlValue"
      class="editor-shell__content"
      :default-config="editorConfig"
      mode="default"
      @on-created="handleCreated"
    />
  </div>
</template>

<script setup lang="ts">
import '@wangeditor/editor/dist/css/style.css';

import { onBeforeUnmount, ref, shallowRef, watch } from 'vue';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import { uploadMedia } from '@/api/site';
import type { MediaFile, MediaType } from '@/types/site';
import { validateUploadFile } from '@/utils/upload';

const props = withDefaults(
  defineProps<{
    modelValue?: string;
  }>(),
  {
    modelValue: '',
  },
);

const emit = defineEmits<{
  'update:modelValue': [value: string];
  'media-uploaded': [value: MediaFile];
}>();

const editorRef = shallowRef();
const htmlValue = ref(props.modelValue);

watch(
  () => props.modelValue,
  (value) => {
    if (value !== htmlValue.value) {
      htmlValue.value = value;
    }
  },
);

watch(htmlValue, (value) => {
  emit('update:modelValue', value);
});

const toolbarConfig = {};

async function uploadEditorMedia(file: File, type: MediaType) {
  const validationMessage = validateUploadFile(file, type);
  if (validationMessage) {
    throw new Error(validationMessage);
  }

  const formData = new FormData();
  formData.append('file', file);
  formData.append('type', type);

  const response = await uploadMedia(formData);
  return response.data;
}

const editorConfig = {
  placeholder: '把今天的文字、图片和影像记录下来...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file: File, insertFn: (url: string, alt: string, href: string) => void) {
        try {
          const result = await uploadEditorMedia(file, 'IMAGE');
          insertFn(result.url, result.originalName || result.fileName || '', result.originalName || '');
          emit('media-uploaded', result);
        } catch (error) {
          window.alert((error as Error).message);
          throw error;
        }
      },
    },
    uploadVideo: {
      async customUpload(file: File, insertFn: (url: string, poster: string) => void) {
        try {
          const result = await uploadEditorMedia(file, 'VIDEO');
          insertFn(result.url, '');
          emit('media-uploaded', result);
        } catch (error) {
          window.alert((error as Error).message);
          throw error;
        }
      },
    },
  },
};

function handleCreated(editor: unknown) {
  editorRef.value = editor;
}

onBeforeUnmount(() => {
  const editor = editorRef.value as { destroy?: () => void } | undefined;
  if (editor?.destroy) {
    editor.destroy();
  }
});
</script>

<style scoped>
.editor-shell {
  overflow: hidden;
}

.editor-shell__toolbar {
  border-bottom: 1px solid var(--line);
}

.editor-shell__content {
  min-height: 420px;
  background: white;
}
</style>
