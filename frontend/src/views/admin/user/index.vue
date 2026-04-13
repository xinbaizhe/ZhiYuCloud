<template>
  <div class="user-management">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>用户管理</h2>
          <p class="header-subtitle">管理系统用户账户和权限</p>
        </div>
        <el-button type="primary" class="create-btn" @click="handleCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新增用户
        </el-button>
      </div>
    </div>

    <!-- Users Table -->
    <div class="table-container apple-card">
      <el-table
        :data="userList"
        v-loading="loading"
        stripe
        class="users-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar">{{ row.username?.charAt(0).toUpperCase() }}</div>
              <span class="username">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱">
          <template #default="{ row }">
            <span class="email-cell">{{ row.email || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号">
          <template #default="{ row }">
            <span class="phone-cell">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <span class="status-badge" :class="row.status === 1 ? 'active' : 'inactive'">
              <span class="status-dot"></span>
              {{ row.status === 1 ? '启用' : '禁用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            <span class="time-cell">{{ formatDate(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" class="action-btn" @click="handleEdit(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
                编辑
              </el-button>
              <el-button link type="warning" size="small" class="action-btn" @click="handleResetPassword(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                重置密码
              </el-button>
              <el-button link type="info" size="small" class="action-btn" @click="handleAssignRoles(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                分配角色
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                class="action-btn"
                @click="handleDelete(row)"
                :disabled="row.username === 'admin'"
              >
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                </svg>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- User Form Dialog -->
    <el-dialog v-model="userDialogVisible" :title="userForm.id ? '编辑用户' : '新增用户'" width="500px" class="apple-dialog">
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-position="top" class="user-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" :disabled="!!userForm.id" placeholder="请输入用户名" class="apple-input" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" class="apple-input" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" class="apple-input" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" class="apple-input" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status" class="status-radio">
            <el-radio :label="1">
              <span class="radio-label active">启用</span>
            </el-radio>
            <el-radio :label="0">
              <span class="radio-label inactive">禁用</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitUser" class="submit-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- Reset Password Dialog -->
    <el-dialog v-model="passwordDialogVisible" title="重置密码" width="400px" class="apple-dialog">
      <el-form ref="passwordFormRef" :model="passwordForm" label-position="top" class="password-form">
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password class="apple-input" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitPassword" class="submit-btn">确定</el-button>
      </template>
    </el-dialog>

    <!-- Assign Roles Dialog -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px" class="apple-dialog">
      <div class="roles-container">
        <el-checkbox-group v-model="selectedRoleIds" class="role-group">
          <el-checkbox v-for="role in roleList" :key="role.id" :label="role.id" class="role-checkbox">
            <div class="role-item">
              <div class="role-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <div class="role-info">
                <span class="role-name">{{ role.roleName }}</span>
                <span class="role-code">{{ role.roleCode }}</span>
              </div>
            </div>
          </el-checkbox>
        </el-checkbox-group>
      </div>
      <template #footer>
        <el-button @click="roleDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitRoles" class="submit-btn">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, getUserById, createUser, updateUser, deleteUser, resetUserPassword, assignUserRoles, getRoleList } from '@/api/system'

const userList = ref([])
const roleList = ref([])
const loading = ref(false)
const userDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const roleDialogVisible = ref(false)

const userFormRef = ref()
const passwordFormRef = ref()

const userForm = reactive({
  id: null,
  username: '',
  nickname: '',
  email: '',
  phone: '',
  status: 1
})

const passwordForm = reactive({
  userId: null,
  newPassword: ''
})

const selectedRoleIds = ref([])
const currentUserId = ref(null)

const userRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

async function fetchUsers() {
  loading.value = true
  try {
    const res = await getUserList()
    if (res.code === 200) {
      userList.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '获取用户列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchRoles() {
  try {
    const res = await getRoleList()
    if (res.code === 200) {
      roleList.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '获取角色列表失败')
  }
}

function handleCreate() {
  userForm.id = null
  userForm.username = ''
  userForm.nickname = ''
  userForm.email = ''
  userForm.phone = ''
  userForm.status = 1
  userDialogVisible.value = true
}

async function handleEdit(row) {
  userForm.id = row.id
  userForm.username = row.username
  userForm.nickname = row.nickname
  userForm.email = row.email
  userForm.phone = row.phone
  userForm.status = row.status
  userDialogVisible.value = true
}

async function handleSubmitUser() {
  const valid = await userFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (userForm.id) {
      await updateUser(userForm.id, userForm)
      ElMessage.success('更新成功')
    } else {
      await createUser(userForm)
      ElMessage.success('创建成功')
    }
    userDialogVisible.value = false
    fetchUsers()
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `操作失败(${e.code})` : '操作失败'))
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户 "${row.username}" 吗？`, '提示', {
      type: 'warning'
    })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e?.message || e?.msg || (e?.code ? `删除失败(${e.code})` : '删除失败'))
    }
  }
}

function handleResetPassword(row) {
  passwordForm.userId = row.id
  passwordForm.newPassword = ''
  passwordDialogVisible.value = true
}

async function handleSubmitPassword() {
  if (!passwordForm.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  try {
    await resetUserPassword(passwordForm.userId, passwordForm.newPassword)
    ElMessage.success('密码重置成功')
    passwordDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `重置失败(${e.code})` : '重置失败'))
  }
}

async function handleAssignRoles(row) {
  currentUserId.value = row.id
  const userDetailRes = await getUserById(row.id)
  selectedRoleIds.value = userDetailRes.data?.roleIds || []
  roleDialogVisible.value = true
}

async function handleSubmitRoles() {
  try {
    await assignUserRoles(currentUserId.value, selectedRoleIds.value)
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '分配失败')
  }
}

onMounted(() => {
  fetchUsers()
  fetchRoles()
})
</script>

<style scoped>
.user-management {
  padding: var(--spacing-5);
  animation: fadeIn var(--transition-slow);
  min-height: calc(100vh - 64px);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Page Header */
.page-header {
  padding: var(--spacing-6) var(--spacing-7);
  margin-bottom: var(--spacing-5);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.header-left h2 {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-1) 0;
}

.header-subtitle {
  font-size: var(--font-size-footnote);
  color: var(--color-text-secondary);
  margin: 0;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Table Container */
.table-container {
  padding: 0;
  overflow: hidden;
}

/* User Cell */
.user-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.user-avatar {
  width: var(--spacing-9);
  height: var(--spacing-9);
  background: var(--color-accent);
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  color: white;
}

.username {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.email-cell,
.phone-cell {
  color: var(--color-text-secondary);
  font-size: var(--font-size-footnote);
}

.time-cell {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-1-5);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-small);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: var(--radius-full);
}

.status-badge.active {
  color: var(--color-success);
  background: var(--color-success-light);
}

.status-badge.active .status-dot {
  background: var(--color-success);
}

.status-badge.inactive {
  color: var(--color-text-secondary);
  background: rgba(100, 116, 139, 0.15);
}

.status-badge.inactive .status-dot {
  background: var(--color-text-secondary);
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: var(--spacing-1);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  transition: var(--transition-fast);
}

.action-btn:hover {
  transform: translateY(-1px);
}

/* Form Styles */
.user-form :deep(.el-form-item__label),
.password-form :deep(.el-form-item__label) {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.status-radio {
  display: flex;
  gap: var(--spacing-5);
}

.radio-label {
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-small);
  font-size: var(--font-size-footnote);
}

.radio-label.active {
  color: var(--color-success);
  background: var(--color-success-light);
}

.radio-label.inactive {
  color: var(--color-text-secondary);
  background: rgba(100, 116, 139, 0.15);
}

/* Roles Container */
.roles-container {
  padding: var(--spacing-2) 0;
}

.role-group {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-3);
}

.role-checkbox {
  margin-right: 0 !important;
  padding: 0 !important;
  background: transparent !important;
  border: none !important;
}

.role-checkbox :deep(.el-checkbox__input) {
  display: none;
}

.role-checkbox :deep(.el-checkbox__label) {
  padding-left: 0 !important;
  width: 100%;
}

.role-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-4) var(--spacing-5);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-large);
  cursor: pointer;
  transition: var(--transition-normal);
}

.role-checkbox:hover .role-item {
  background: var(--color-accent-light);
  border-color: var(--color-accent);
}

.role-checkbox.is-checked .role-item {
  background: var(--color-accent-light);
  border-color: var(--color-accent);
}

.role-icon {
  width: var(--spacing-10);
  height: var(--spacing-10);
  background: var(--color-accent-light);
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-accent);
}

.role-icon svg {
  width: 20px;
  height: 20px;
}

.role-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.role-name {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.role-code {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Responsive */
@media (max-width: 768px) {
  .user-management {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .action-buttons {
    flex-wrap: wrap;
  }
}
</style>
