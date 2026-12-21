<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Postcard } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()

const form = ref({ username: '', password: '', confirmPassword: '', nickname: '', email: '' })
const loading = ref(false)

async function submit() {
  if (!form.value.username || !form.value.password || !form.value.nickname) {
    ElMessage.warning('请填写用户名、密码和昵称')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await register({
      username: form.value.username,
      password: form.value.password,
      nickname: form.value.nickname,
      email: form.value.email || null,
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 错误提示已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-glow" aria-hidden="true"></div>

    <div class="auth-card">
      <div class="auth-brand">
        <span class="auth-mark">西</span>
        <span class="auth-wordmark">西南大学校园论坛</span>
      </div>
      <h1 class="auth-title">创建账号</h1>
      <p class="auth-sub">加入西南大学校园论坛，和同学们一起交流</p>

      <el-form @submit.prevent="submit" class="auth-form">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名（3-20位）" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.nickname" placeholder="昵称" size="large" :prefix-icon="Postcard" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.email" placeholder="邮箱（选填）" size="large" :prefix-icon="Message" />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="密码（6-32位）"
            size="large"
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="确认密码"
            size="large"
            :prefix-icon="Lock"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-button type="primary" class="submit-btn" size="large" round :loading="loading" @click="submit">
          注册
        </el-button>
        <div class="switch-tip">
          已有账号？<router-link to="/login">去登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  position: relative;
  display: flex;
  justify-content: center;
  padding: 30px 16px 16px;
}
.auth-glow {
  position: absolute;
  top: 10px;
  left: 50%;
  width: 520px;
  height: 520px;
  margin-left: -260px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(12, 12, 16, 0.05), transparent 64%);
  filter: blur(30px);
  pointer-events: none;
  z-index: 0;
}
.auth-card {
  position: relative;
  z-index: 1;
  width: 372px;
  max-width: 100%;
  padding: 24px 26px 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.74);
  backdrop-filter: blur(24px) saturate(140%);
  -webkit-backdrop-filter: blur(24px) saturate(140%);
  border: 1px solid rgba(12, 12, 16, 0.07);
  box-shadow: var(--shadow-lg), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  overflow: hidden;
}
.auth-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 14px;
}
.auth-mark {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #0b0b0c;
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 14px;
  box-shadow: 0 4px 12px -6px rgba(11, 11, 12, 0.5);
}
.auth-wordmark {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--gray-600);
}
.auth-title {
  text-align: center;
  font-size: 20px;
  font-weight: 750;
  letter-spacing: -0.01em;
  color: var(--ink);
  margin-bottom: 4px;
}
.auth-sub {
  text-align: center;
  font-size: 12.5px;
  color: var(--gray-500);
  margin-bottom: 16px;
}
.auth-form :deep(.el-form-item) {
  margin-bottom: 10px;
}
.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 14.5px;
  margin-top: 2px;
}
.switch-tip {
  margin-top: 12px;
  font-size: 12.5px;
  color: var(--gray-500);
  text-align: center;
}
.switch-tip a {
  color: var(--ink);
  font-weight: 600;
  text-underline-offset: 3px;
  text-decoration: underline;
  text-decoration-color: rgba(12, 12, 16, 0.28);
  transition: text-decoration-color 0.2s;
}
.switch-tip a:hover {
  text-decoration-color: #0b0b0c;
}
</style>