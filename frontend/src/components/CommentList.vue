<template>
  <section aria-live="polite" class="comment-list">
    <div v-if="!comments.length" class="empty-state panel">还没有评论，等第一条出现。</div>

    <CommentThreadItem
      v-for="comment in comments"
      :key="comment.id"
      :comment="comment"
      :current-user-id="currentUserId"
      :is-admin="isAdmin"
      :logged-in="loggedIn"
      @delete-comment="$emit('delete-comment', $event)"
      @submit-reply="$emit('submit-reply', $event)"
    />
  </section>
</template>

<script setup>
import CommentThreadItem from '@/components/CommentThreadItem.vue';

defineProps({
  comments: {
    type: Array,
    default: () => [],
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
});

defineEmits(['submit-reply', 'delete-comment']);
</script>

<style scoped>
.comment-list {
  display: grid;
  gap: 20px;
  position: relative;
}

.comment-list::before {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  left: 18px;
  width: 1px;
  background: linear-gradient(180deg, rgba(111, 79, 43, 0.2), rgba(111, 79, 43, 0.04));
  pointer-events: none;
}
</style>
