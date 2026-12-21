<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { initialOf, avatarStyle } from '@/utils/ui'

const router = useRouter()
const userStore = useUserStore()

const nickname = computed(() => userStore.user?.nickname || '用户')

function handleCommand(cmd) {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'admin') router.push('/admin')
  else if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}
</script>

<template>
  <header class="top-nav">
    <div class="nav-inner">
      <div class="brand" @click="router.push('/')">
        <span class="brand-mark">西</span>
        <span class="brand-text">
          <span class="brand-name">西南大学校园论坛</span>
          <span class="brand-sub">SOUTHWEST UNIVERSITY · CAMPUS FORUM</span>
        </span>
      </div>

      <div class="nav-actions">
        <template v-if="!userStore.isLoggedIn">
          <button class="nav-ghost" @click="router.push('/login')">登录</button>
          <button class="nav-cta" @click="router.push('/register')">注册</button>
        </template>
        <template v-else>
          <button class="nav-cta" @click="router.push('/new')">
            <el-icon><Plus /></el-icon>
            <span>发帖</span>
          </button>
          <span class="nav-divider"></span>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-chip">
              <span class="avatar-circle sm" :style="avatarStyle(nickname)">{{ initialOf(nickname) }}</span>
              <span class="nickname">{{ nickname }}</span>
              <el-tag v-if="userStore.isAdmin" size="small" class="role-tag">ADMIN</el-tag>
              <el-icon class="chev"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin">后台管理</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </header>
</template>

<style scoped>
.top-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(250, 250, 252, 0.76);
  backdrop-filter: blur(20px) saturate(160%);
  -webkit-backdrop-filter: blur(20px) saturate(160%);
  border-bottom: 1px solid rgba(12, 12, 16, 0.07);
}
.nav-inner {
  max-width: 1120px;
  margin: 0 auto;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 20px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  user-select: none;
  min-width: 0;
}
.brand-mark {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #0b0b0c;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #ffffff;
  font-weight: 800;
  font-size: 15px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px -6px rgba(11, 11, 12, 0.55);
}
.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
  min-width: 0;
}
.brand-name {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.01em;
  color: var(--ink);
  white-space: nowrap;
}
.brand-sub {
  font-size: 9px;
  letter-spacing: 0.15em;
  color: var(--gray-400);
  font-weight: 600;
  margin-top: 2px;
  white-space: nowrap;
}
.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
.nav-ghost {
  background: transparent;
  border: none;
  padding: 7px 13px;
  border-radius: 999px;
  font-size: 13.5px;
  font-weight: 550;
  color: var(--gray-700);
  cursor: pointer;
  transition: background-color 0.2s, color 0.2s;
}
.nav-ghost:hover {
  background: var(--hover);
  color: var(--ink);
}
.nav-cta {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 34px;
  padding: 0 15px;
  border: none;
  border-radius: 999px;
  background: #0b0b0c;
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s, transform 0.2s var(--ease), box-shadow 0.2s;
}
.nav-cta:hover {
  background: #2b2b31;
  box-shadow: 0 8px 20px -10px rgba(11, 11, 12, 0.6);
}
.nav-cta:active {
  transform: scale(0.97);
}
.nav-divider {
  width: 1px;
  height: 18px;
  background: rgba(12, 12, 16, 0.12);
  margin: 0 2px;
}
.user-chip {
  display: flex;
  align-items: center;
  gap: 7px;
  cursor: pointer;
  outline: none;
  padding: 3px 8px 3px 3px;
  border-radius: 999px;
  border: 1px solid transparent;
  transition: background-color 0.2s, border-color 0.2s;
}
.user-chip:hover {
  background: var(--hover);
  border-color: rgba(12, 12, 16, 0.07);
}
.nickname {
  font-size: 13.5px;
  font-weight: 550;
  color: var(--ink-soft);
}
.chev {
  font-size: 11px;
  color: var(--gray-400);
}
.role-tag {
  background: #0b0b0c;
  color: #ffffff;
  border-color: #0b0b0c;
  font-weight: 700;
  font-size: 10px;
  letter-spacing: 0.04em;
  height: 18px;
  padding: 0 6px;
}

@media (max-width: 760px) {
  .brand-sub {
    display: none;
  }
  .brand-name {
    font-size: 15px;
  }
  .nav-inner {
    padding: 0 14px;
  }
}
@media (max-width: 520px) {
  .nickname {
    display: none;
  }
}
</style>