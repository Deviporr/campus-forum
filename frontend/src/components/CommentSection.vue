<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listComments, addComment, deleteComment } from '@/api/post'
import { useUserStore } from '@/stores/user'
import { formatTime } from '@/utils/format'
import { initialOf, avatarStyle } from '@/utils/ui'

const props = defineProps({
  postId: { type: [Number, String], required: true },
})

const router = useRouter()
const userStore = useUserStore()

const comments = ref([])
const content = ref('')
const submitting = ref(false)

async function load() {
  comments.value = await listComments(props.postId)
}

async function submit() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  if (!content.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await addComment(props.postId, { content: content.value.trim() })
    content.value = ''
    ElMessage.success('评论成功')
    await load()
  } finally {
    submitting.value = false
  }
}

async function onDelete(c) {
  try {
    await ElMessageBox.confirm('确定删除该评论吗？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteComment(c.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="comment-section">
    <div class="section-head">
      <h3 class="section-title">评论</h3>
      <span class="count-chip">{{ comments.length }}</span>
    </div>

    <div class="comment-input">
      <el-input
        v-model="content"
        type="textarea"
        :rows="3"
        maxlength="1000"
        show-word-limit
        :placeholder="userStore.isLoggedIn ? '写下你的评论…' : '登录后参与评论'"
      />
      <div class="input-actions">
        <span class="input-tip">{{ userStore.isLoggedIn ? '友善交流，理性发言' : '登录后即可参与讨论' }}</span>
        <el-button type="primary" round :loading="submitting" @click="submit">发表评论</el-button>
      </div>
    </div>

    <div v-if="comments.length === 0" class="empty">
      <el-empty description="还没有评论，来说两句吧" :image-size="70" />
    </div>

    <div v-for="c in comments" :key="c.id" class="comment-item">
      <div class="avatar-circle sm" :style="avatarStyle(c.authorNickname)">{{ initialOf(c.authorNickname) }}</div>
      <div class="comment-main">
        <div class="comment-head">
          <span class="comment-author">{{ c.authorNickname }}</span>
          <span class="comment-time">{{ formatTime(c.createdAt) }}</span>
          <el-button v-if="c.editable" size="small" text @click="onDelete(c)">删除</el-button>
        </div>
        <div class="comment-body">{{ c.content }}</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.section-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}
.section-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.005em;
}
.count-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 20px;
  padding: 0 7px;
  border-radius: 999px;
  background: rgba(12, 12, 16, 0.05);
  color: var(--gray-600);
  font-size: 11.5px;
  font-weight: 650;
  font-variant-numeric: tabular-nums;
}
.comment-input {
  margin-bottom: 8px;
}
.input-actions {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.input-tip {
  font-size: 12px;
  color: var(--gray-400);
}
.empty {
  padding: 6px 0 12px;
}
.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px 0;
  border-top: 1px solid rgba(12, 12, 16, 0.06);
}
.comment-main {
  flex: 1;
  min-width: 0;
}
.comment-head {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 22px;
}
.comment-author {
  font-weight: 600;
  font-size: 13.5px;
  color: var(--ink);
}
.comment-time {
  color: var(--gray-400);
  font-size: 11.5px;
  font-variant-numeric: tabular-nums;
}
.comment-head .el-button {
  margin-left: auto;
  height: 22px;
}
.comment-body {
  margin-top: 4px;
  font-size: 13.5px;
  line-height: 1.7;
  color: var(--gray-700);
  white-space: pre-wrap;
  word-break: break-word;
}
</style>