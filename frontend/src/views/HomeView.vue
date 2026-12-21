<script setup>
import { ref } from 'vue'
import { Search, Close } from '@element-plus/icons-vue'
import CategorySidebar from '@/components/CategorySidebar.vue'
import PostList from '@/components/PostList.vue'

const activeCategory = ref(null)
const keywordInput = ref('')
const keyword = ref('')

const hotTopics = ['期末', '食堂', '图书馆', 'Spring Boot', '考研']

function doSearch() {
  keyword.value = keywordInput.value.trim()
}

function clearSearch() {
  keywordInput.value = ''
  keyword.value = ''
}

function searchTopic(t) {
  keywordInput.value = t
  keyword.value = t
}
</script>

<template>
  <div class="home">
    <!-- 顶部 Hero：毛玻璃面板，左标题右搜索 -->
    <section class="hero">
      <div class="hero-grid-bg"></div>

      <div class="hero-content">
        <div class="hero-lead">
          <span class="hero-eyebrow">SOUTHWEST UNIVERSITY · CAMPUS FORUM</span>
          <h1 class="hero-title">西南大学校园论坛</h1>
          <p class="hero-desc">在这里，交换观点，分享日常，遇见志同道合的人。</p>
        </div>

        <div class="hero-tools">
          <div class="hero-search">
            <el-icon class="hero-search-icon"><Search /></el-icon>
            <input
              v-model="keywordInput"
              class="hero-search-input"
              type="text"
              placeholder="搜索帖子标题或内容…"
              @keyup.enter="doSearch"
            />
            <button v-if="keywordInput" class="hero-search-clear" title="清空" @click="clearSearch">
              <el-icon><Close /></el-icon>
            </button>
            <button class="hero-search-btn" @click="doSearch">搜索</button>
          </div>

          <div class="hero-topics">
            <span class="hero-topics-label">大家都在搜</span>
            <button v-for="t in hotTopics" :key="t" class="hero-topic" @click="searchTopic(t)">{{ t }}</button>
          </div>
        </div>
      </div>
    </section>

    <div class="home-grid">
      <aside class="home-side">
        <CategorySidebar :active="activeCategory" @select="(id) => (activeCategory = id)" />
      </aside>

      <section class="home-feed">
        <PostList :category-id="activeCategory" :keyword="keyword" />
      </section>

      <aside class="home-aside">
        <div class="side-card">
          <h3 class="side-card-title">热门话题</h3>
          <ol class="trend-list">
            <li v-for="(t, i) in hotTopics" :key="t" class="trend-item" @click="searchTopic(t)">
              <span class="trend-rank">{{ String(i + 1).padStart(2, '0') }}</span>
              <div class="trend-main">
                <span class="trend-name"># {{ t }}</span>
                <span class="trend-meta">校园热议</span>
              </div>
            </li>
          </ol>
        </div>

        <div class="side-card about-card">
          <div class="about-brand">
            <span class="about-mark">西</span>
            <div>
              <b>西南大学校园论坛</b>
              <small>SWU CAMPUS FORUM</small>
            </div>
          </div>
          <p class="about-text">一个属于西大人的交流社区：学习交流、校园生活、二手信息、技术讨论，畅所欲言。</p>
          <div class="about-tags">
            <span>#学习交流</span>
            <span>#校园生活</span>
            <span>#技术讨论</span>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
/* ---------------------------------- Hero ---------------------------------- */
.hero {
  position: relative;
  overflow: hidden;
  border-radius: var(--radius-lg);
  padding: 26px 28px 22px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.94) 0%, rgba(255, 255, 255, 0.66) 55%, rgba(248, 249, 252, 0.8) 100%);
  border: 1px solid var(--glass-border);
  backdrop-filter: var(--blur);
  -webkit-backdrop-filter: var(--blur);
  box-shadow: var(--shadow-sm), var(--glass-highlight);
  color: var(--ink);
}
.hero-grid-bg {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(12, 12, 16, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(12, 12, 16, 0.035) 1px, transparent 1px);
  background-size: 36px 36px;
  -webkit-mask-image: radial-gradient(70% 120% at 100% 0%, #000 0%, transparent 72%);
  mask-image: radial-gradient(70% 120% at 100% 0%, #000 0%, transparent 72%);
  pointer-events: none;
}
.hero-content {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 420px;
  gap: 24px;
  align-items: center;
}
.hero-eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  border: 1px solid rgba(12, 12, 16, 0.09);
  background: rgba(12, 12, 16, 0.03);
  font-size: 9.5px;
  font-weight: 650;
  letter-spacing: 0.18em;
  color: var(--gray-500);
}
.hero-title {
  margin: 12px 0 8px;
  font-size: clamp(24px, 3vw, 32px);
  font-weight: 750;
  line-height: 1.2;
  letter-spacing: 0.005em;
  background: linear-gradient(180deg, #14141a 20%, #55555f 125%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: transparent;
  width: fit-content;
}
.hero-desc {
  font-size: 13.5px;
  letter-spacing: 0.01em;
  color: var(--gray-500);
}

/* 搜索框 */
.hero-search {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 44px;
  padding: 0 5px 0 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(12, 12, 16, 0.1);
  transition: border-color 0.2s, box-shadow 0.2s;
}
.hero-search:focus-within {
  border-color: rgba(11, 11, 12, 0.5);
  box-shadow: 0 0 0 3px rgba(11, 11, 12, 0.06);
}
.hero-search-icon {
  font-size: 16px;
  color: var(--gray-400);
  flex-shrink: 0;
}
.hero-search-input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ink);
  font-size: 13.5px;
  letter-spacing: 0.01em;
}
.hero-search-input::placeholder {
  color: var(--gray-400);
}
.hero-search-clear {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: none;
  background: rgba(12, 12, 16, 0.05);
  color: var(--gray-500);
  cursor: pointer;
  transition: background-color 0.2s, color 0.2s;
}
.hero-search-clear:hover {
  background: rgba(12, 12, 16, 0.1);
  color: var(--ink);
}
.hero-search-btn {
  height: 32px;
  padding: 0 16px;
  border: none;
  border-radius: 999px;
  background: #0b0b0c;
  color: #ffffff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s, transform 0.2s var(--ease);
  flex-shrink: 0;
}
.hero-search-btn:hover {
  background: #2b2b31;
}
.hero-search-btn:active {
  transform: scale(0.97);
}

.hero-topics {
  margin-top: 12px;
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--gray-400);
}
.hero-topics-label {
  margin-right: 2px;
  letter-spacing: 0.02em;
  white-space: nowrap;
  font-size: 11.5px;
}
.hero-topic {
  padding: 4px 9px;
  border-radius: 999px;
  border: 1px solid rgba(12, 12, 16, 0.09);
  background: rgba(255, 255, 255, 0.7);
  color: var(--gray-600);
  font-size: 11.5px;
  white-space: nowrap;
  cursor: pointer;
  transition: background-color 0.2s, color 0.2s, border-color 0.2s;
}
.hero-topic:hover {
  background: #0b0b0c;
  border-color: #0b0b0c;
  color: #ffffff;
}

/* --------------------------------- 三栏布局 -------------------------------- */
.home-grid {
  display: grid;
  grid-template-columns: 200px minmax(0, 1fr) 264px;
  gap: 16px;
  align-items: start;
}
.home-side {
  position: sticky;
  top: 72px;
}
.home-aside {
  position: sticky;
  top: 72px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.side-card {
  background: var(--glass);
  border: 1px solid var(--glass-border);
  border-radius: 16px;
  padding: 14px;
  backdrop-filter: var(--blur);
  -webkit-backdrop-filter: var(--blur);
  box-shadow: var(--shadow-sm), var(--glass-highlight);
}
.side-card-title {
  font-size: 13.5px;
  font-weight: 650;
  color: var(--ink);
  letter-spacing: -0.005em;
  margin-bottom: 4px;
}
.trend-list {
  list-style: none;
}
.trend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 7px 6px;
  margin: 0 -6px;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.2s;
}
.trend-item:hover {
  background: var(--hover);
}
.trend-rank {
  width: 20px;
  font-size: 12px;
  font-weight: 700;
  color: var(--gray-300);
  font-variant-numeric: tabular-nums;
}
.trend-item:nth-child(-n + 3) .trend-rank {
  color: var(--ink);
}
.trend-main {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}
.trend-name {
  font-size: 13px;
  font-weight: 550;
  color: var(--ink-soft);
}
.trend-meta {
  font-size: 11px;
  color: var(--gray-400);
}
.about-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 10px;
}
.about-mark {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #0b0b0c;
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 14px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px -6px rgba(11, 11, 12, 0.5);
}
.about-brand b {
  display: block;
  font-size: 13px;
  color: var(--ink);
}
.about-brand small {
  display: block;
  font-size: 9px;
  letter-spacing: 0.14em;
  color: var(--gray-400);
  font-weight: 600;
  margin-top: 1px;
}
.about-text {
  font-size: 12px;
  line-height: 1.7;
  color: var(--gray-600);
  margin-bottom: 10px;
}
.about-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}
.about-tags span {
  font-size: 11px;
  color: var(--gray-600);
  background: rgba(12, 12, 16, 0.04);
  border: 1px solid rgba(12, 12, 16, 0.06);
  padding: 3px 8px;
  border-radius: 999px;
}

@media (max-width: 1020px) {
  .hero-content {
    grid-template-columns: minmax(0, 1fr) 300px;
    gap: 20px;
  }
  .home-grid {
    grid-template-columns: 184px minmax(0, 1fr);
  }
  .home-aside {
    display: none;
  }
}
@media (max-width: 820px) {
  .hero {
    padding: 22px 20px 20px;
    margin-bottom: 14px;
  }
  .hero-content {
    grid-template-columns: minmax(0, 1fr);
    gap: 16px;
  }
  .hero-search {
    height: 42px;
  }
  .hero-topics {
    flex-wrap: wrap;
    gap: 6px;
  }
  .home-grid {
    grid-template-columns: minmax(0, 1fr);
    gap: 12px;
  }
  .home-side {
    position: static;
  }
}
</style>