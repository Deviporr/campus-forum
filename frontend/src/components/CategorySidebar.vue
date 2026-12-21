<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { listCategories } from '@/api/category'
import { useUserStore } from '@/stores/user'
import {
  Grid,
  Reading,
  School,
  ShoppingBag,
  Monitor,
  ChatLineSquare,
  Plus,
} from '@element-plus/icons-vue'

const props = defineProps({
  active: { type: Number, default: null },
})
const emit = defineEmits(['select'])

const router = useRouter()
const userStore = useUserStore()
const categories = ref([])

const ICON_RULES = [
  { keys: ['学习', '课程', '考研', '考试'], icon: Reading },
  { keys: ['校园', '生活', '活动'], icon: School },
  { keys: ['二手', '交易', '跳蚤', '闲置'], icon: ShoppingBag },
  { keys: ['技术', '编程', '开发', '代码'], icon: Monitor },
]
function iconFor(name = '') {
  const hit = ICON_RULES.find((r) => r.keys.some((k) => name.includes(k)))
  return hit ? hit.icon : ChatLineSquare
}

async function load() {
  categories.value = await listCategories()
}

function onSelect(key) {
  emit('select', key === 'all' ? null : Number(key))
}

const postLabel = computed(() => (userStore.isLoggedIn ? '发布新帖' : '登录 / 注册'))
function goPost() {
  router.push(userStore.isLoggedIn ? '/new' : '/login')
}

onMounted(load)
</script>

<template>
  <nav class="side-nav">
    <div class="side-title">板块</div>
    <button class="side-item" :class="{ active: props.active == null }" @click="onSelect('all')">
      <el-icon><Grid /></el-icon>
      <span>全部</span>
    </button>
    <button
      v-for="c in categories"
      :key="c.id"
      class="side-item"
      :class="{ active: props.active === c.id }"
      :title="c.description"
      @click="onSelect(String(c.id))"
    >
      <el-icon><component :is="iconFor(c.name)" /></el-icon>
      <span>{{ c.name }}</span>
    </button>

    <button class="side-post-btn" @click="goPost">
      <el-icon v-if="userStore.isLoggedIn"><Plus /></el-icon>
      <span>{{ postLabel }}</span>
    </button>
  </nav>
</template>

<style scoped>
.side-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
  background: var(--glass);
  border: 1px solid var(--glass-border);
  border-radius: 16px;
  padding: 10px 8px;
  backdrop-filter: var(--blur);
  -webkit-backdrop-filter: var(--blur);
  box-shadow: var(--shadow-sm), var(--glass-highlight);
}
.side-title {
  font-size: 10.5px;
  letter-spacing: 0.18em;
  color: var(--gray-400);
  font-weight: 700;
  padding: 5px 10px 7px;
}
.side-item {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 8px 11px;
  border: none;
  background: transparent;
  border-radius: 999px;
  font-size: 13.5px;
  font-weight: 550;
  color: var(--gray-700);
  cursor: pointer;
  text-align: left;
  transition: background-color 0.2s, color 0.2s;
}
.side-item .el-icon {
  font-size: 16px;
  flex-shrink: 0;
}
.side-item:hover {
  background: var(--hover);
  color: var(--ink);
}
.side-item.active {
  background: #0b0b0c;
  color: #ffffff;
  font-weight: 600;
  box-shadow: 0 6px 16px -8px rgba(11, 11, 12, 0.55);
}
.side-post-btn {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  width: 100%;
  height: 38px;
  border: none;
  border-radius: 999px;
  background: #0b0b0c;
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s, transform 0.2s var(--ease), box-shadow 0.2s;
}
.side-post-btn:hover {
  background: #2b2b31;
  box-shadow: 0 8px 20px -10px rgba(11, 11, 12, 0.55);
}
.side-post-btn:active {
  transform: scale(0.97);
}

@media (max-width: 820px) {
  .side-nav {
    flex-direction: row;
    align-items: center;
    overflow-x: auto;
    padding: 8px;
    gap: 4px;
    border-radius: 14px;
    scrollbar-width: none;
  }
  .side-nav::-webkit-scrollbar {
    display: none;
  }
  .side-title,
  .side-post-btn {
    display: none;
  }
  .side-item {
    width: auto;
    white-space: nowrap;
    padding: 7px 13px;
    font-size: 13px;
  }
}
</style>