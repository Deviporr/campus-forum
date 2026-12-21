<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createPost, updatePost, getPost } from '@/api/post'
import { listCategories } from '@/api/category'
import { uploadImage } from '@/api/upload'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const categories = ref([])
const form = ref({ title: '', content: '', categoryId: null, images: [] })
const submitting = ref(false)
const uploading = ref(false)

async function load() {
  categories.value = await listCategories()
  if (isEdit.value) {
    const post = await getPost(route.params.id)
    form.value = {
      title: post.title,
      content: post.content,
      categoryId: post.categoryId,
      images: post.images || [],
    }
  }
}

async function doUpload(options) {
  if (form.value.images.length >= 9) {
    ElMessage.warning('最多上传 9 张图片')
    return
  }
  uploading.value = true
  try {
    const data = await uploadImage(options.file)
    form.value.images.push(data.url)
    ElMessage.success('图片上传成功')
  } catch (e) {
    ElMessage.error('图片上传失败')
  } finally {
    uploading.value = false
  }
}

function removeImage(idx) {
  form.value.images.splice(idx, 1)
}

async function submit() {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  if (!form.value.categoryId) {
    ElMessage.warning('请选择板块')
    return
  }
  submitting.value = true
  try {
    const payload = {
      title: form.value.title,
      content: form.value.content,
      categoryId: form.value.categoryId,
      images: form.value.images,
    }
    if (isEdit.value) {
      await updatePost(route.params.id, payload)
      ElMessage.success('已更新')
      router.push(`/post/${route.params.id}`)
    } else {
      const post = await createPost(payload)
      ElMessage.success('发布成功')
      router.push(`/post/${post.id}`)
    }
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="editor-page">
    <div class="page-head">
      <span class="eyebrow">{{ isEdit ? 'EDIT POST' : 'NEW POST' }}</span>
      <h1>{{ isEdit ? '编辑帖子' : '发布新帖' }}</h1>
      <p>{{ isEdit ? '修改后保存，帖子内容会立即更新。' : '分享你的想法、经验或新鲜事，让更多西大人看到。' }}</p>
    </div>

    <div class="editor-card surface">
      <el-form label-position="top" class="editor-form">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="起一个吸引人的标题" size="large" />
        </el-form-item>

        <el-form-item label="板块">
          <el-select v-model="form.categoryId" placeholder="请选择板块" size="large" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="写下你想说的…" resize="vertical" />
        </el-form-item>

        <el-form-item label="图片">
          <div class="image-field">
            <div class="image-uploader">
              <div v-for="(img, idx) in form.images" :key="idx" class="image-item">
                <el-image
                  :src="img"
                  fit="cover"
                  class="image-thumb"
                  :preview-src-list="form.images"
                  :initial-index="idx"
                  preview-teleported
                />
                <div class="image-remove" @click="removeImage(idx)">×</div>
              </div>
              <el-upload
                v-if="form.images.length < 9"
                :show-file-list="false"
                :http-request="doUpload"
                accept="image/*"
              >
                <div class="upload-btn">
                  <el-icon v-if="!uploading"><Plus /></el-icon>
                  <span>{{ uploading ? '上传中' : '上传图片' }}</span>
                </div>
              </el-upload>
            </div>
            <div class="upload-tip">支持 jpg / png / gif / webp，单张不超过 10MB，最多 9 张</div>
          </div>
        </el-form-item>

        <div class="editor-actions">
          <el-button type="primary" size="large" round :loading="submitting" @click="submit">
            {{ isEdit ? '保存修改' : '发布帖子' }}
          </el-button>
          <el-button size="large" round @click="router.back()">取消</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.editor-page {
  max-width: 720px;
  margin: 0 auto;
}
.editor-card {
  padding: 22px 24px 20px;
  border-radius: var(--radius-lg);
}
.editor-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--gray-600);
  font-size: 13px;
  padding-bottom: 5px;
}
.editor-form :deep(.el-form-item) {
  margin-bottom: 16px;
}
.image-field {
  width: 100%;
}
.image-uploader {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.image-item {
  position: relative;
  width: 88px;
  height: 88px;
}
.image-thumb {
  width: 100%;
  height: 100%;
  border-radius: 11px;
  display: block;
  border: 1px solid rgba(12, 12, 16, 0.1);
}
.image-remove {
  position: absolute;
  top: -6px;
  right: -6px;
  width: 20px;
  height: 20px;
  background: #0b0b0c;
  color: #ffffff;
  border: 2px solid #ffffff;
  border-radius: 50%;
  text-align: center;
  line-height: 15px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 700;
  transition: transform 0.2s var(--ease);
}
.image-remove:hover {
  transform: scale(1.1);
}
.upload-btn {
  width: 88px;
  height: 88px;
  border: 1px dashed rgba(12, 12, 16, 0.2);
  border-radius: 11px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  color: var(--gray-500);
  font-size: 11.5px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.5);
  transition: border-color 0.2s, color 0.2s, background-color 0.2s;
}
.upload-btn .el-icon {
  font-size: 16px;
}
.upload-btn:hover {
  border-color: rgba(12, 12, 16, 0.45);
  color: var(--ink);
  background: rgba(255, 255, 255, 0.95);
}
.upload-tip {
  margin-top: 8px;
  font-size: 11.5px;
  color: var(--gray-400);
  line-height: 1.5;
}
.editor-actions {
  display: flex;
  gap: 8px;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid rgba(12, 12, 16, 0.07);
}

@media (max-width: 700px) {
  .editor-card {
    padding: 16px 14px;
    border-radius: 16px;
  }
}
</style>