<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getPost, deletePost, toggleLike } from '@/api/post'
import { useUserStore } from '@/stores/user'
import { formatTime } from '@/utils/format'
import { initialOf, avatarStyle } from '@/utils/ui'
import CommentSection from '@/components/CommentSection.vue'

const props = defineProps({
  id: { type: [String, Number], required: true },
})

const router = useRouter()
const userStore = useUserStore()

const post = ref(null)
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    post.value = await getPost(props.id)
  } finally {
    loading.value = false
  }
}

async function onLike() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  const res = await toggleLike(post.value.id)
  post.value.likeCount = res.likeCount
  post.value.liked = res.liked
}

async function onDelete() {
  try {
    await ElMessageBox.confirm('确定删除该帖子吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deletePost(post.value.id)
  ElMessage.success('已删除')
  router.push('/')
}

onMounted(load)
</script>

<template>
  <div class="detail-page">
    <button class="back-btn" @click="router.back()">
      <el-icon><ArrowLeft /></el-icon>
      <span>返回</span>
    </button>

    <div v-loading="loading" class="detail-wrap">
      <template v-if="post">
        <article class="detail-card surface">
          <header class="detail-header">
            <div class="detail-top">
              <span class="cat-pill">{{ post.categoryName }}</span>
              <div v-if="post.editable" class="detail-actions">
                <button class="ghost-btn" @click="router.push(`/edit/${post.id}`)">编辑</button>
                <button class="ghost-btn" @click="onDelete">删除</button>
              </div>
            </div>

            <h1 class="detail-title">{{ post.title }}</h1>

            <div class="detail-author">
              <div class="avatar-circle lg" :style="avatarStyle(post.authorNickname)">
                {{ initialOf(post.authorNickname) }}
              </div>
              <div class="author-info">
                <span class="author-name">{{ post.authorNickname }}</span>
                <span class="author-meta">发布于 {{ formatTime(post.createdAt) }} · 浏览 {{ post.viewCount }}</span>
              </div>
            </div>
          </header>

          <div class="detail-rule"></div>

          <div class="detail-content">{{ post.content }}</div>

          <div v-if="post.images && post.images.length" class="post-images">
            <el-image
              v-for="(img, idx) in post.images"
              :key="idx"
              :src="img"
              fit="cover"
              class="post-image"
              :preview-src-list="post.images"
              :initial-index="idx"
              preview-teleported
            />
          </div>

          <footer class="detail-footer">
            <button class="like-btn" :class="{ liked: post.liked }" @click="onLike">
              <svg class="heart" viewBox="0 0 24 24" width="16" height="16" aria-hidden="true">
                <path
                  d="M12 20.4l-1.35-1.23C5.4 14.36 2 11.28 2 7.5 2 4.42 4.42 2 7.5 2c1.74 0 3.41.81 4.5 2.09C13.09 2.81 14.76 2 16.5 2 19.58 2 22 4.42 22 7.5c0 3.78-3.4 6.86-8.65 11.67L12 20.4z"
                />
              </svg>
              <span>{{ post.liked ? '已赞' : '点赞' }}</span>
              <b>{{ post.likeCount }}</b>
            </button>
          </footer>
        </article>

        <section class="detail-card comments-card surface">
          <CommentSection :post-id="post.id" />
        </section>
      </template>
    </div>
  </div>
</template>

<style scoped>
.detail-page {
  max-width: 760px;
  margin: 0 auto;
}
.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 12px;
  padding: 6px 13px 6px 10px;
  border: 1px solid rgba(12, 12, 16, 0.1);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(12px);
  color: var(--gray-600);
  font-size: 13px;
  font-weight: 550;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}
.back-btn:hover {
  color: var(--ink);
  border-color: rgba(12, 12, 16, 0.22);
  background: #ffffff;
}
.detail-wrap {
  min-height: 180px;
}
.detail-card {
  padding: 24px 26px 20px;
  border-radius: var(--radius-lg);
  position: relative;
}
.detail-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.detail-actions {
  display: flex;
  gap: 6px;
}
.ghost-btn {
  padding: 4px 12px;
  border: 1px solid rgba(12, 12, 16, 0.14);
  border-radius: 999px;
  background: transparent;
  font-size: 12px;
  font-weight: 550;
  color: var(--gray-600);
  cursor: pointer;
  transition: all 0.2s;
}
.ghost-btn:hover {
  background: #0b0b0c;
  border-color: #0b0b0c;
  color: #ffffff;
}
.detail-title {
  margin: 12px 0 14px;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.35;
  letter-spacing: -0.01em;
  color: var(--ink);
}
.detail-author {
  display: flex;
  align-items: center;
  gap: 10px;
}
.author-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.author-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--ink);
}
.author-meta {
  font-size: 12px;
  color: var(--gray-400);
  font-variant-numeric: tabular-nums;
}
.detail-rule {
  height: 1px;
  margin: 16px 0 15px;
  background: rgba(12, 12, 16, 0.07);
}
.detail-content {
  font-size: 14.5px;
  line-height: 1.85;
  color: var(--gray-800);
  white-space: pre-wrap;
  word-break: break-word;
  letter-spacing: 0.01em;
}
.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}
.post-image {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  cursor: zoom-in;
  display: block;
  border: 1px solid rgba(12, 12, 16, 0.08);
  box-shadow: 0 10px 24px -18px rgba(16, 16, 24, 0.5);
  transition: transform 0.3s var(--ease), border-color 0.3s, box-shadow 0.3s;
}
.post-image:hover {
  transform: translateY(-2px);
  border-color: rgba(12, 12, 16, 0.2);
  box-shadow: 0 16px 30px -20px rgba(16, 16, 24, 0.55);
}
.detail-footer {
  margin-top: 18px;
  padding-top: 14px;
  border-top: 1px solid rgba(12, 12, 16, 0.07);
  display: flex;
  align-items: center;
}
.like-btn {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 36px;
  padding: 0 16px;
  border-radius: 999px;
  border: 1px solid rgba(12, 12, 16, 0.14);
  background: rgba(255, 255, 255, 0.7);
  color: var(--gray-600);
  font-size: 13.5px;
  font-weight: 550;
  cursor: pointer;
  transition: all 0.22s var(--ease);
}
.like-btn .heart {
  fill: none;
  stroke: currentColor;
  stroke-width: 1.8;
  stroke-linejoin: round;
  transition: fill 0.2s, stroke 0.2s;
}
.like-btn b {
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
.like-btn:hover {
  border-color: rgba(12, 12, 16, 0.3);
  color: var(--ink);
  background: #ffffff;
}
.like-btn.liked {
  background: #0b0b0c;
  border-color: #0b0b0c;
  color: #ffffff;
  box-shadow: 0 8px 20px -12px rgba(11, 11, 12, 0.55);
}
.like-btn.liked .heart {
  fill: #ffffff;
  stroke: #ffffff;
  animation: heartPop 0.35s var(--ease);
}
.comments-card {
  margin-top: 12px;
  padding: 20px 26px 18px;
}

@media (max-width: 700px) {
  .detail-card {
    padding: 18px 16px 16px;
    border-radius: 16px;
  }
  .detail-title {
    font-size: 19px;
  }
  .post-image {
    width: 96px;
    height: 96px;
  }
  .comments-card {
    padding: 16px 16px 14px;
  }
}
</style>