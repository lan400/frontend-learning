<template>
  <section class="container not-found">
    <div class="card not-found__panel">
      <span class="pill">404</span>
      <h1>这条页面没有被找到。</h1>
      <p>可能是链接已经失效，也可能是内容被移走了。你可以先回到首页继续浏览。</p>
      <RouterLink class="button" to="/">回到首页</RouterLink>
    </div>
  </section>
</template>

<script setup>
import { RouterLink } from 'vue-router';
</script>

<style scoped>
.not-found {
  padding: 84px 0;
}

.not-found__panel {
  padding: 46px;
  text-align: center;
}

.not-found__panel h1 {
  margin: 18px 0 12px;
  font-family: "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 3rem;
}

.not-found__panel p {
  margin: 0 auto 24px;
  max-width: 560px;
  color: var(--text-soft);
  line-height: 1.8;
}
</style>
