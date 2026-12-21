<script setup>
import TopNavBar from '@/components/TopNavBar.vue'
import FooterSection from '@/components/FooterSection.vue'
</script>

<template>
  <div class="app">
    <!-- 背景氛围层：浅灰底 + 柔和白光晕（静态） -->
    <div class="bg-aura" aria-hidden="true"></div>
    <TopNavBar />
    <main class="app-main">
      <router-view />
    </main>
    <FooterSection />
  </div>
</template>

<style scoped>
.bg-aura {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  background:
    radial-gradient(900px 520px at 10% -12%, rgba(255, 255, 255, 0.95), transparent 62%),
    radial-gradient(820px 480px at 100% 2%, rgba(206, 212, 224, 0.5), transparent 64%),
    radial-gradient(760px 440px at 50% 110%, rgba(255, 255, 255, 0.9), transparent 64%),
    linear-gradient(180deg, #f8f8fa 0%, #f3f3f6 46%, #eeeef2 100%);
}
</style>