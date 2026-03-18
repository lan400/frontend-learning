<template>
  <article class="comment-thread__item panel" :class="{ 'comment-thread__item--child': depth > 0 }">
    <header class="comment-thread__header">
      <div>
        <strong>{{ comment.authorNickname }}</strong>
        <p class="muted">{{ formatDate(comment.createdAt) }}</p>
      </div>
      <div class="comment-thread__actions">
        <button v-if="loggedIn" class="button secondary" type="button" @click="toggleReply">
          {{ replyOpen ? '收起回复' : '回复' }}
        </button>
        <button
          v-if="canDelete(comment)"
          class="button secondary"
          type="button"
          @click="$emit('delete-comment', comment.id)"
        >
          删除
        </button>
      </div>
    </header>

    <p class="comment-thread__content">
      <span v-if="comment.replyToNickname" class="muted">
        回复 {{ comment.replyToNickname }}：
      </span>
      {{ comment.body }}
    </p>

    <form v-if="replyOpen" class="comment-thread__reply form-grid" @submit.prevent="submitReply">
      <textarea
        v-model.trim="replyBody"
        :aria-label="`回复 ${comment.authorNickname}`"
        :placeholder="`回复 ${comment.authorNickname}...`"
      />
      <div class="comment-thread__actions">
        <button class="button" type="submit">提交回复</button>
        <button class="button secondary" type="button" @click="cancelReply">取消</button>
      </div>
    </form>

    <div v-if="comment.replies?.length" class="comment-thread__children">
      <CommentThreadItem
        v-for="reply in comment.replies"
        :key="reply.id"
        :comment="reply"
        :current-user-id="currentUserId"
        :depth="depth + 1"
        :is-admin="isAdmin"
        :logged-in="loggedIn"
        @delete-comment="$emit('delete-comment', $event)"
        @submit-reply="$emit('submit-reply', $event)"
      />
    </div>
  </article>
</template>

<script setup>
import { ref } from 'vue';
import { formatDate } from '@/utils/format';

defineOptions({
  name: 'CommentThreadItem',
});

const props = defineProps({
  comment: {
    type: Object,
    required: true,
  },
  loggedIn: {
    type: Boolean,
    default: false,
  },
  currentUserId: {
    type: Number,
    default: null,
  },
  isAdmin: {
    type: Boolean,
    default: false,
  },
  depth: {
    type: Number,
    default: 0,
  },
});

const emit = defineEmits(['submit-reply', 'delete-comment']);

const replyOpen = ref(false);
const replyBody = ref('');

function toggleReply() {
  replyOpen.value = !replyOpen.value;
  if (!replyOpen.value) {
    replyBody.value = '';
  }
}

function cancelReply() {
  replyOpen.value = false;
  replyBody.value = '';
}

function submitReply() {
  if (!replyBody.value) {
    window.alert('回复内容不能为空');
    return;
  }

  emit('submit-reply', {
    parentId: props.comment.id,
    body: replyBody.value,
  });
  cancelReply();
}

function canDelete(comment) {
  return props.isAdmin || comment.authorId === props.currentUserId;
}
</script>

<style scoped>
.comment-thread__item {
  position: relative;
  padding: 22px 22px 22px 28px;
  border-radius: 24px;
  animation: comment-enter 0.45s ease both;
}

.comment-thread__item::before {
  content: "";
  position: absolute;
  top: 22px;
  left: -2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--accent), var(--accent-warm));
  box-shadow: 0 0 0 6px rgba(140, 104, 60, 0.08);
}

.comment-thread__item--child {
  margin-left: 18px;
  background: rgba(255, 250, 247, 0.76);
}

.comment-thread__header {
  display: flex;
  align-items: start;
  justify-content: space-between;
  gap: 16px;
}

.comment-thread__header p {
  margin: 4px 0 0;
}

.comment-thread__header strong {
  font-size: 1.04rem;
}

.comment-thread__actions {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 10px;
}

.comment-thread__content {
  margin: 16px 0 0;
  line-height: 1.9;
  color: var(--text);
}

.comment-thread__reply {
  margin-top: 18px;
  padding: 16px;
  border-radius: 20px;
  background: rgba(255, 247, 242, 0.84);
  border: 1px solid rgba(111, 79, 43, 0.12);
}

.comment-thread__children {
  margin-top: 18px;
  display: grid;
  gap: 12px;
}

@keyframes comment-enter {
  from {
    opacity: 0;
    transform: translateY(14px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .comment-thread__item {
    padding: 18px 18px 18px 24px;
  }

  .comment-thread__header {
    flex-direction: column;
  }

  .comment-thread__item--child {
    margin-left: 10px;
  }
}
</style>
