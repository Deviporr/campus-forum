<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, ChatRound } from '@element-plus/icons-vue'
import { listPosts, toggleLike, deletePost, myPosts } from '@/api/post'
import { useUserStore } from '@/stores/user'
import { formatRelative } from '@/utils/format'
import { initialOf, avatarStyle } from '@/utils/ui'

const props = defineProps({
  categoryId: { type: Number, default: null },
  keyword: { type: String, default: '' },
  mine: { type: Boolean, default: false },
})
const emit = defineEmits(['deleted'])

const router = useRouter()
const userStore = useUserStore()

const posts = ref([])
const total = ref(0)
const page = ref(0)
const size = ref(10)
const sort = ref('latest')
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value, sort: sort.value }
    if (props.categoryId) params.categoryId = props.categoryId
    if (props.keyword) params.keyword = props.keyword
    const data = props.mine ? await myPosts(params) : await listPosts(params)
    posts.value = data.content
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function switchSort(val) {
  if (sort.value === val) return
  sort.value = val
  page.value = 0
  load()
}

function changePage(p) {
  page.value = p - 1
  load()
}

async function onLike(post) {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  const res = await toggleLike(post.id)
  post.likeCount = res.likeCount
  post.liked = res.liked
}

async function onDelete(post) {
  try {
    await ElMessageBox.confirm(`确定删除帖子「${post.title}」吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deletePost(post.id)
  ElMessage.success('已删除')
  emit('deleted')
  load()
}

watch(
  () => [props.categoryId, props.keyword],
  () => {
    page.value = 0
    load()
  },
)

onMounted(load)
</script>

<template>
  <div class="feed">
    <!-- 列表顶栏：X 风格下划线 Tab -->
    <div class="feed-head">
      <div v-if="!mine" class="feed-tabs">
        <button class="feed-tab" :class="{ active: sort === 'latest' }" @click="switchSort('latest')">最新</button>
        <button class="feed-tab" :class="{ active: sort === 'hot' }" @click="switchSort('hot')">热门</button>
      </div>
      <div v-else class="feed-title">我的帖子</div>
      <div class="feed-count">{{ total }} 条帖子</div>
    </div>

    <el-skeleton :loading="loading" animated :rows="6">
      <template #default>
        <div v-if="posts.length === 0" class="feed-empty">
          <el-empty description="暂无帖子" :image-size="80" />
        </div>

        <article v-for="p in posts" :key="p.id" class="post">
          <div class="avatar-circle" :style="avatarStyle(p.authorNickname)">{{ initialOf(p.authorNickname) }}</div>

          <div class="post-main">
            <div class="post-body" @click="router.push(`/post/${p.id}`)">
              <div class="post-meta">
                <span class="author">{{ p.authorNickname }}</span>
                <span class="dot">·</span>
                <span class="time">{{ formatRelative(p.createdAt) }}</span>
                <span class="cat-pill">{{ p.categoryName }}</span>
              </div>

              <div class="post-row">
                <div class="post-text">
                  <h3 class="post-title">{{ p.title }}</h3>
                  <p class="post-excerpt">{{ p.excerpt }}</p>
                </div>
                <div v-if="p.coverImage" class="post-thumb">
                  <el-image :src="p.coverImage" fit="cover" class="post-cover" />
                </div>
              </div>
            </div>

            <div class="post-actions">
              <button class="action" title="浏览" @click="router.push(`/post/${p.id}`)">
                <el-icon><View /></el-icon>
                <span>{{ p.viewCount }}</span>
              </button>
              <button class="action" title="评论" @click="router.push(`/post/${p.id}`)">
                <el-icon><ChatRound /></el-icon>
                <span>{{ p.commentCount }}</span>
              </button>

              <button
                v-if="!mine"
                class="action like"
                :class="{ liked: p.liked }"
                :title="p.liked ? '取消点赞' : '点赞'"
                @click="onLike(p)"
              >
                <svg class="heart" viewBox="0 0 24 24" width="15" height="15" aria-hidden="true">
                  <path
                    d="M12 20.4l-1.35-1.23C5.4 14.36 2 11.28 2 7.5 2 4.42 4.42 2 7.5 2c1.74 0 3.41.81 4.5 2.09C13.09 2.81 14.76 2 16.5 2 19.58 2 22 4.42 22 7.5c0 3.78-3.4 6.86-8.65 11.67L12 20.4z"
                  />
                </svg>
                <span>{{ p.likeCount }}</span>
              </button>
              <span v-else class="action static">
                <svg class="heart" viewBox="0 0 24 24" width="15" height="15" aria-hidden="true">
                  <path
                    d="M12 20.4l-1.35-1.23C5.4 14.36 2 11.28 2 7.5 2 4.42 4.42 2 7.5 2c1.74 0 3.41.81 4.5 2.09C13.09 2.81 14.76 2 16.5 2 19.58 2 22 4.42 22 7.5c0 3.78-3.4 6.86-8.65 11.67L12 20.4z"
                  />
                </svg>
                <span>{{ p.likeCount }}</span>
              </span>

              <span class="spacer"></span>
              <template v-if="mine">
                <button class="mini-link" @click="router.push(`/edit/${p.id}`)">编辑</button>
                <button class="mini-link danger" @click="onDelete(p)">删除</button>
              </template>
            </div>
          </div>
        </article>

        <div v-if="total > size" class="feed-pager">
          <el-pagination
            layout="prev, pager, next"
            :total="total"
            :page-size="size"
            :current-page="page + 1"
            @current-change="changePage"
          />
        </div>
      </template>
    </el-skeleton>
  </div>
</template>

<style scoped>
.feed {
  background: var(--glass);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-lg);
  backdrop-filter: var(--blur);
  -webkit-backdrop-filter: var(--blur);
  box-shadow: var(--shadow-sm), var(--glass-highlight);
  overflow: hidden;
}
.feed-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 46px;
  padding: 0 16px;
  border-bottom: 1px solid var(--hairline);
  background: rgba(255, 255, 255, 0.4);
}
.feed-tabs {
  display: flex;
  align-items: stretch;
  height: 100%;
  gap: 2px;
  margin-left: -10px;
}
.feed-tab {
  position: relative;
  height: 100%;
  padding: 0 14px;
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 550;
  color: var(--gray-500);
  cursor: pointer;
  transition: color 0.2s, background-color 0.2s;
}
.feed-tab:hover {
  color: var(--ink);
  background: var(--hover);
}
.feed-tab.active {
  color: var(--ink);
  font-weight: 650;
}
.feed-tab.active::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 7px;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  border-radius: 999px;
  background: #0b0b0c;
}
.feed-title {
  font-size: 14px;
  font-weight: 650;
  color: var(--ink);
}
.feed-count {
  font-size: 12px;
  color: var(--gray-400);
  font-variant-numeric: tabular-nums;
}
.feed-empty {
  padding: 30px 0 44px;
}

/* 帖子条目：X 时间线风格 */
.post {
  display: flex;
  gap: 10px;
  padding: 13px 16px 9px;
  border-bottom: 1px solid rgba(12, 12, 16, 0.055);
  transition: background-color 0.2s;
}
.post:last-of-type {
  border-bottom: none;
}
.post:hover {
  background: rgba(12, 12, 16, 0.022);
}
.post-main {
  flex: 1;
  min-width: 0;
}
.post-body {
  cursor: pointer;
}
.post-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 12.5px;
  color: var(--gray-400);
  min-height: 18px;
}
.post-meta .author {
  color: var(--ink);
  font-weight: 600;
  font-size: 13.5px;
}
.post-meta .dot {
  color: var(--gray-300);
  margin: 0 -1px;
}
.post-meta .time {
  font-variant-numeric: tabular-nums;
}
.post-meta .cat-pill {
  margin-left: 2px;
}
.post-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}
.post-text {
  flex: 1;
  min-width: 0;
}
.post-title {
  margin: 5px 0 3px;
  font-size: 15.5px;
  font-weight: 600;
  line-height: 1.45;
  letter-spacing: -0.005em;
  color: var(--ink);
  transition: color 0.2s;
}
.post-body:hover .post-title {
  text-decoration: underline;
  text-decoration-thickness: 1px;
  text-underline-offset: 4px;
  text-decoration-color: rgba(12, 12, 16, 0.3);
}
.post-excerpt {
  color: var(--gray-600);
  font-size: 13.5px;
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}
.post-thumb {
  width: 76px;
  height: 76px;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid rgba(12, 12, 16, 0.07);
  flex-shrink: 0;
  background: var(--gray-100);
  box-shadow: 0 6px 16px -12px rgba(16, 16, 24, 0.45);
}
.post-cover {
  width: 100%;
  height: 100%;
  display: block;
  transition: transform 0.5s var(--ease);
}
.post:hover .post-cover {
  transform: scale(1.04);
}
.post-actions {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-top: 6px;
  margin-left: -8px;
}
.action {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 8px;
  border: none;
  background: transparent;
  border-radius: 999px;
  color: var(--gray-400);
  font-size: 12.5px;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
  transition: background-color 0.2s, color 0.2s;
}
.action .el-icon {
  font-size: 15px;
}
.action:hover {
  background: var(--hover);
  color: var(--ink);
}
.action.static {
  cursor: default;
}
.action.static:hover {
  background: transparent;
  color: var(--gray-400);
}
.action .heart {
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linejoin: round;
  transition: fill 0.2s, stroke 0.2s;
}
.action.like.liked {
  color: var(--ink);
  font-weight: 650;
}
.action.like.liked .heart {
  fill: #0b0b0c;
  stroke: #0b0b0c;
  animation: heartPop 0.35s var(--ease);
}
.spacer {
  flex: 1;
}
.mini-link {
  padding: 4px 11px;
  border: 1px solid rgba(12, 12, 16, 0.13);
  background: transparent;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 550;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
}
.mini-link:hover {
  color: #ffffff;
  background: #0b0b0c;
  border-color: #0b0b0c;
}
.feed-pager {
  display: flex;
  justify-content: center;
  padding: 14px 0 16px;
  border-top: 1px solid rgba(12, 12, 16, 0.05);
}

@media (max-width: 560px) {
  .post {
    padding: 12px 12px 8px;
    gap: 9px;
  }
  .feed-head {
    padding: 0 12px;
  }
  .post-thumb {
    width: 66px;
    height: 66px;
  }
  .avatar-circle {
    width: 32px;
    height: 32px;
    font-size: 13px;
  }
}
</style>