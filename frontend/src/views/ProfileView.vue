<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateProfile, changePassword } from '@/api/auth'
import { initialOf, avatarStyle } from '@/utils/ui'
import PostList from '@/components/PostList.vue'

const userStore = useUserStore()

const activeTab = ref('profile')
const profileForm = ref({ nickname: '', email: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const profileLoading = ref(false)
const pwdLoading = ref(false)

const displayName = computed(() => userStore.user?.nickname || userStore.user?.username || '用户')

function init() {
  profileForm.value.nickname = userStore.user?.nickname || ''
  profileForm.value.email = userStore.user?.email || ''
}

async function saveProfile() {
  profileLoading.value = true
  try {
    const user = await updateProfile({
      nickname: profileForm.value.nickname,
      email: profileForm.value.email || null,
    })
    userStore.setUser(user)
    ElMessage.success('资料已保存')
  } finally {
    profileLoading.value = false
  }
}

async function savePassword() {
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword,
    })
    ElMessage.success('密码已修改，请重新登录')
    userStore.logout()
    window.location.href = '/login'
  } finally {
    pwdLoading.value = false
  }
}

watch(() => userStore.user, init, { immediate: true })
</script>

<template>
  <div class="profile-page">
    <!-- 个人资料横幅：毛玻璃浅色面板 -->
    <section class="profile-banner">
      <div class="profile-main">
        <div class="banner-avatar" :style="avatarStyle(displayName)">{{ initialOf(displayName) }}</div>
        <div class="profile-meta">
          <h2 class="profile-name">
            {{ displayName }}
            <span v-if="userStore.isAdmin" class="role-chip">ADMIN</span>
          </h2>
          <p class="profile-handle">
            <span>@{{ userStore.user?.username }}</span>
            <span v-if="userStore.user?.email" class="sep">·</span>
            <span v-if="userStore.user?.email">{{ userStore.user.email }}</span>
          </p>
        </div>
      </div>
    </section>

    <div class="profile-body surface">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="资料设置" name="profile">
          <div class="pane">
            <div class="pane-block">
              <h3 class="pane-title">基本资料</h3>
              <el-form label-width="72px" class="pane-form">
                <el-form-item label="用户名">
                  <el-input :model-value="userStore.user?.username" disabled />
                </el-form-item>
                <el-form-item label="昵称">
                  <el-input v-model="profileForm.nickname" maxlength="30" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="profileForm.email" placeholder="选填" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" round :loading="profileLoading" @click="saveProfile">保存</el-button>
                </el-form-item>
              </el-form>
            </div>

            <div class="pane-block">
              <h3 class="pane-title">修改密码</h3>
              <el-form label-width="72px" class="pane-form">
                <el-form-item label="原密码">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" round :loading="pwdLoading" @click="savePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="我的帖子" name="myposts">
          <div class="pane pane-list">
            <PostList :mine="true" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  max-width: 760px;
  margin: 0 auto;
}
.profile-banner {
  position: relative;
  overflow: hidden;
  border-radius: var(--radius-lg);
  padding: 20px 22px;
  margin-bottom: 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.68) 60%, rgba(246, 247, 250, 0.82) 100%);
  border: 1px solid var(--glass-border);
  backdrop-filter: var(--blur);
  -webkit-backdrop-filter: var(--blur);
  box-shadow: var(--shadow-sm), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  color: var(--ink);
}
.profile-main {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
}
.banner-avatar {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 21px;
  font-weight: 700;
  flex-shrink: 0;
  border: 1.5px solid rgba(255, 255, 255, 0.85);
  box-shadow: 0 10px 24px -14px rgba(16, 16, 24, 0.5);
}
.profile-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.01em;
}
.role-chip {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.04em;
  padding: 2px 8px;
  border-radius: 999px;
  background: #0b0b0c;
  color: #ffffff;
}
.profile-handle {
  margin-top: 3px;
  font-size: 12.5px;
  color: var(--gray-500);
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.profile-handle .sep {
  opacity: 0.5;
}
.profile-body {
  padding: 6px 20px 20px;
  border-radius: var(--radius-lg);
}
.profile-body :deep(.el-tabs__header) {
  margin-bottom: 16px;
}
.pane-block {
  padding: 2px 0 6px;
}
.pane-block + .pane-block {
  margin-top: 8px;
  padding-top: 18px;
  border-top: 1px solid rgba(12, 12, 16, 0.07);
}
.pane-title {
  font-size: 14px;
  font-weight: 650;
  color: var(--ink);
  margin-bottom: 12px;
}
.pane-form {
  max-width: 480px;
}
.pane-list :deep(.feed) {
  background: rgba(255, 255, 255, 0.5);
  box-shadow: none;
}

@media (max-width: 700px) {
  .profile-banner {
    padding: 16px 14px;
    border-radius: 16px;
  }
  .profile-body {
    padding: 4px 14px 16px;
  }
}
</style>