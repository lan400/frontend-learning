<template>
  <footer class="site-footer">
    <div class="container site-footer__inner">
      <div class="site-footer__lead">
        <span class="site-footer__eyebrow">站点说明</span>
        <h3>小沈的网页</h3>
        <p>把文字、影像和生活痕迹安静地留在这里。</p>
      </div>
      <div class="site-footer__meta">
        <span>公开内容展示</span>
        <span>个人中心管理</span>
        <span>后台统一维护</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  margin-top: 80px;
  padding: 28px 0 40px;
}

.site-footer__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 24px 4px 0;
  border-top: 1px solid rgba(111, 79, 43, 0.18);
}

.site-footer__eyebrow {
  display: inline-flex;
  align-items: center;
  margin-bottom: 10px;
  color: var(--text-soft);
  font-size: 0.8rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.site-footer h3 {
  margin: 0 0 10px;
  font-family: "Baskerville", "Palatino Linotype", "Book Antiqua", Georgia, serif;
  font-size: 1.5rem;
}

.site-footer p,
.site-footer__meta span {
  color: var(--text-soft);
}

.site-footer__meta {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 12px;
}

.site-footer__meta span {
  position: relative;
  padding-left: 14px;
  font-size: 0.94rem;
}

.site-footer__meta span::before {
  content: "•";
  position: absolute;
  left: 0;
  color: rgba(111, 79, 43, 0.45);
}

@media (max-width: 768px) {
  .site-footer__inner {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
