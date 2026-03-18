<template>
  <div v-if="totalPages > 0" class="pagination-controls panel">
    <div class="pagination-controls__summary">
      <strong>第 {{ currentPage + 1 }} / {{ totalPages }} 页</strong>
      <span class="muted">共 {{ total }} 条</span>
    </div>

    <div class="pagination-controls__actions">
      <label class="pagination-controls__size">
        <span class="muted">每页</span>
        <select :value="size" @change="handleSizeChange">
          <option v-for="option in sizeOptions" :key="option" :value="option">
            {{ option }}
          </option>
        </select>
      </label>

      <button class="button secondary" :disabled="disabled || currentPage <= 0" type="button" @click="$emit('change-page', 0)">
        首页
      </button>
      <button
        class="button secondary"
        :disabled="disabled || currentPage <= 0"
        type="button"
        @click="$emit('change-page', currentPage - 1)"
      >
        上一页
      </button>
      <button
        class="button secondary"
        :disabled="disabled || currentPage >= totalPages - 1"
        type="button"
        @click="$emit('change-page', currentPage + 1)"
      >
        下一页
      </button>
      <button
        class="button secondary"
        :disabled="disabled || currentPage >= totalPages - 1"
        type="button"
        @click="$emit('change-page', totalPages - 1)"
      >
        末页
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  total: {
    type: Number,
    default: 0,
  },
  page: {
    type: Number,
    default: 0,
  },
  size: {
    type: Number,
    default: 10,
  },
  sizeOptions: {
    type: Array,
    default: () => [10, 20, 50],
  },
  disabled: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(['change-page', 'change-size']);

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.size) || 1));
const currentPage = computed(() => Math.min(props.page, totalPages.value - 1));

function handleSizeChange(event) {
  const nextSize = Number(event.target.value);
  if (!Number.isNaN(nextSize)) {
    emit('change-size', nextSize);
  }
}
</script>

<style scoped>
.pagination-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 18px;
}

.pagination-controls__summary {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination-controls__actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.pagination-controls__size {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.pagination-controls__size select {
  min-width: 76px;
}
</style>
