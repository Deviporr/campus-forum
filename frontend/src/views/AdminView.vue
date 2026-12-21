<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsers, setUserStatus, setUserRole, deleteUser } from '@/api/admin'
import { listCategories, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { useUserStore } from '@/stores/user'
import { formatTime } from '@/utils/format'

const userStore = useUserStore()

// 用户管理
const users = ref([])
const userTotal = ref(0)
const userPage = ref(0)
const userSize = ref(10)
const userKeyword = ref('')
const userLoading = ref(false)

async function loadUsers() {
  userLoading.value = true
  try {
    const data = await listUsers({
      page: userPage.value,
      size: userSize.value,
      keyword: userKeyword.value || undefined,
    })
    users.value = data.content
    userTotal.value = data.total
  } finally {
    userLoading.value = false
  }
}

function searchUsers() {
  userPage.value = 0
  loadUsers()
}

function changeUserPage(p) {
  userPage.value = p - 1
  loadUsers()
}

async function onToggleStatus(u) {
  const target = !u.enabled
  try {
    await ElMessageBox.confirm(`确定${target ? '启用' : '禁用'}用户「${u.username}」吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  const updated = await setUserStatus(u.id, target)
  Object.assign(u, updated)
  ElMessage.success('操作成功')
}

async function onToggleRole(u) {
  const target = u.role === 'ADMIN' ? 'USER' : 'ADMIN'
  try {
    await ElMessageBox.confirm(`确定将「${u.username}」的角色改为 ${target} 吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  const updated = await setUserRole(u.id, target)
  Object.assign(u, updated)
  ElMessage.success('操作成功')
}

async function onDeleteUser(u) {
  try {
    await ElMessageBox.confirm(`确定删除用户「${u.username}」及其全部帖子/评论吗？此操作不可恢复！`, '警告', { type: 'error' })
  } catch (e) {
    return
  }
  await deleteUser(u.id)
  ElMessage.success('已删除')
  loadUsers()
}

// 板块管理
const categories = ref([])
const catDialog = ref(false)
const catForm = ref({ id: null, name: '', description: '', sortOrder: 0 })

async function loadCategories() {
  categories.value = await listCategories()
}

function openCatDialog(cat) {
  if (cat) {
    catForm.value = { id: cat.id, name: cat.name, description: cat.description, sortOrder: cat.sortOrder }
  } else {
    catForm.value = { id: null, name: '', description: '', sortOrder: 0 }
  }
  catDialog.value = true
}

async function saveCategory() {
  if (!catForm.value.name.trim()) {
    ElMessage.warning('请输入板块名称')
    return
  }
  if (catForm.value.id) {
    await updateCategory(catForm.value.id, {
      name: catForm.value.name,
      description: catForm.value.description,
      sortOrder: catForm.value.sortOrder,
    })
  } else {
    await createCategory({
      name: catForm.value.name,
      description: catForm.value.description,
      sortOrder: catForm.value.sortOrder,
    })
  }
  ElMessage.success('已保存')
  catDialog.value = false
  loadCategories()
}

async function onDeleteCategory(cat) {
  try {
    await ElMessageBox.confirm(`确定删除板块「${cat.name}」吗？`, '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  await deleteCategory(cat.id)
  ElMessage.success('已删除')
  loadCategories()
}

onMounted(() => {
  loadUsers()
  loadCategories()
})
</script>

<template>
  <div class="admin-page">
    <div class="page-head">
      <span class="eyebrow">ADMIN CONSOLE</span>
      <h1>后台管理</h1>
      <p>管理社区用户与板块配置</p>
    </div>

    <el-tabs>
      <el-tab-pane label="用户管理">
        <el-card>
          <div class="toolbar">
            <el-input
              v-model="userKeyword"
              placeholder="搜索用户名/昵称"
              clearable
              style="width: 260px"
              @keyup.enter="searchUsers"
              @clear="searchUsers"
            />
            <el-button type="primary" @click="searchUsers">搜索</el-button>
          </div>
          <el-table v-loading="userLoading" :data="users" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'" size="small">{{ row.role }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'danger'" size="small">{{ row.enabled ? '正常' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="注册时间" width="170">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="{ row }">
                <el-button size="small" text type="primary" @click="onToggleRole(row)">
                  {{ row.role === 'ADMIN' ? '降为用户' : '设为管理' }}
                </el-button>
                <el-button size="small" text :type="row.enabled ? 'danger' : 'success'" @click="onToggleStatus(row)">
                  {{ row.enabled ? '禁用' : '启用' }}
                </el-button>
                <el-button
                  size="small"
                  text
                  type="danger"
                  :disabled="row.id === userStore.user?.id"
                  @click="onDeleteUser(row)"
                >删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-if="userTotal > userSize"
            class="pagination"
            layout="prev, pager, next, total"
            :total="userTotal"
            :page-size="userSize"
            :current-page="userPage + 1"
            @current-change="changeUserPage"
          />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="板块管理">
        <el-card>
          <div class="toolbar">
            <el-button type="primary" @click="openCatDialog(null)">新增板块</el-button>
          </div>
          <el-table :data="categories" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="名称" width="180" />
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button size="small" text type="primary" @click="openCatDialog(row)">编辑</el-button>
                <el-button size="small" text type="danger" @click="onDeleteCategory(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="catDialog" :title="catForm.id ? '编辑板块' : '新增板块'" width="480px">
      <el-form label-width="70px">
        <el-form-item label="名称">
          <el-input v-model="catForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="catForm.description" maxlength="200" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="catForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.pagination {
  margin-top: 14px;
  justify-content: center;
}
.admin-page :deep(.el-card__body) {
  padding: 16px;
}
.admin-page :deep(.el-tabs__header) {
  margin-bottom: 14px;
}
</style>
