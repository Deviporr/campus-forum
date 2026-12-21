<template>
  <footer class="footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <span class="footer-mark">西</span>
        <span>西南大学校园论坛</span>
      </div>
      <p class="footer-copy">© 2026 西南大学校园论坛 · 综合设计期末作业 · Spring Boot + Vue 3</p>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  position: relative;
  z-index: 1;
  border-top: 1px solid rgba(12, 12, 16, 0.06);
  margin-top: 28px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(14px);
}
.footer-inner {
  max-width: 1120px;
  margin: 0 auto;
  padding: 18px 20px 22px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  text-align: center;
}
.footer-brand {
  display: flex;
  align-items: center;
  gap: 7px;
  font-weight: 600;
  font-size: 13px;
  color: var(--gray-600);
}
.footer-mark {
  width: 20px;
  height: 20px;
  border-radius: 6px;
  background: #0b0b0c;
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 800;
}
.footer-copy {
  font-size: 11.5px;
  color: var(--gray-400);
  letter-spacing: 0.02em;
}
</style>