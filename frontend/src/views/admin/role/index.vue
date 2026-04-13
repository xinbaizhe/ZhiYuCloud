<template>
  <div class="role-management">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>角色管理</h2>
          <p class="header-subtitle">管理系统角色和权限配置</p>
        </div>
        <el-button type="primary" class="create-btn" @click="handleCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新增角色
        </el-button>
      </div>
    </div>

    <!-- Roles Table -->
    <div class="table-container apple-card">
      <el-table :data="roleList" v-loading="loading" stripe class="roles-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleCode" label="角色代码">
          <template #default="{ row }">
            <div class="role-code-cell">
              <span class="code-text">{{ row.roleCode }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="roleName" label="角色名称">
          <template #default="{ row }">
            <div class="role-name-cell">
              <div class="role-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </div>
              <span class="name-text">{{ row.roleName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述">
          <template #default="{ row }">
            <span class="description-text">{{ row.description || '-' }}</span>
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
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" class="action-btn" @click="handleEdit(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
                编辑
              </el-button>
              <el-button link type="warning" size="small" class="action-btn" @click="handleAssignPermissions(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                分配权限
              </el-button>
              <el-button
                link
                type="danger"
                size="small"
                class="action-btn"
                @click="handleDelete(row)"
                :disabled="row.roleCode === 'admin'"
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

    <!-- Role Form Dialog -->
    <el-dialog v-model="roleDialogVisible" :title="roleForm.id ? '编辑角色' : '新增角色'" width="500px" class="apple-dialog">
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-position="top" class="role-form">
        <el-form-item label="角色代码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" :disabled="!!roleForm.id" placeholder="如: editor" class="apple-input" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="如: 编辑员" class="apple-input" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" placeholder="请输入描述" class="apple-input" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status" class="status-radio">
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
        <el-button @click="roleDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitRole" class="submit-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- Assign Permissions Dialog -->
    <el-dialog v-model="permissionDialogVisible" title="分配权限" width="600px" class="apple-dialog">
      <div class="permission-tree">
        <el-tree
          ref="permissionTreeRef"
          :data="menuTree"
          :props="{ label: 'permissionName', children: 'children' }"
          node-key="id"
          :default-expand-all="true"
          show-checkbox
          check-strictly
        />
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitPermissions" class="submit-btn">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole, getMenuTree, getRoleById, assignRolePermissions } from '@/api/system'

const roleList = ref([])
const menuTree = ref([])
const loading = ref(false)
const roleDialogVisible = ref(false)
const permissionDialogVisible = ref(false)

const roleFormRef = ref()
const permissionTreeRef = ref()

const roleForm = reactive({
  id: null,
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})

const currentRoleId = ref(null)

const roleRules = {
  roleCode: [{ required: true, message: '请输入角色代码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

async function fetchRoles() {
  loading.value = true
  try {
    const res = await getRoleList()
    if (res.code === 200) {
      roleList.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '获取角色列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchMenuTree() {
  try {
    const res = await getMenuTree()
    if (res.code === 200) {
      menuTree.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '获取菜单树失败')
  }
}

function handleCreate() {
  roleForm.id = null
  roleForm.roleCode = ''
  roleForm.roleName = ''
  roleForm.description = ''
  roleForm.status = 1
  roleDialogVisible.value = true
}

async function handleEdit(row) {
  roleForm.id = row.id
  roleForm.roleCode = row.roleCode
  roleForm.roleName = row.roleName
  roleForm.description = row.description
  roleForm.status = row.status
  roleDialogVisible.value = true
}

async function handleSubmitRole() {
  const valid = await roleFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (roleForm.id) {
      await updateRole(roleForm.id, roleForm)
      ElMessage.success('更新成功')
    } else {
      await createRole(roleForm)
      ElMessage.success('创建成功')
    }
    roleDialogVisible.value = false
    fetchRoles()
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `操作失败(${e.code})` : '操作失败'))
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除角色 "${row.roleName}" 吗？`, '提示', {
      type: 'warning'
    })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    fetchRoles()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e?.message || e?.msg || (e?.code ? `删除失败(${e.code})` : '删除失败'))
    }
  }
}

async function handleAssignPermissions(row) {
  currentRoleId.value = row.id
  try {
    const res = await getRoleById(row.id)
    if (res.code === 200 && res.data) {
      permissionTreeRef.value?.setCheckedKeys(res.data.permissionIds || [], false)
    }
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `获取角色详情失败(${e.code})` : '获取角色详情失败'))
  }
  permissionDialogVisible.value = true
}

async function handleSubmitPermissions() {
  const checkedKeys = permissionTreeRef.value?.getCheckedKeys() || []
  const halfCheckedKeys = permissionTreeRef.value?.getHalfCheckedKeys() || []
  const allKeys = [...checkedKeys, ...halfCheckedKeys]

  try {
    await assignRolePermissions(currentRoleId.value, allKeys)
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `分配失败(${e.code})` : '分配失败'))
  }
}

onMounted(() => {
  fetchRoles()
  fetchMenuTree()
})
</script>

<style scoped>
.role-management {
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
  color: var(--color-text-muted);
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

/* Role Code Cell */
.role-code-cell {
  display: flex;
  align-items: center;
}

.code-text {
  font-family: var(--font-mono);
  font-size: var(--font-size-footnote);
  font-weight: var(--font-weight-medium);
  color: var(--color-accent);
  padding: var(--spacing-1) var(--spacing-3);
  background: var(--color-accent-light);
  border-radius: var(--radius-medium);
}

/* Role Name Cell */
.role-name-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.role-icon {
  width: 36px;
  height: 36px;
  background: var(--color-info-light);
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-info);
}

.role-icon svg {
  width: 18px;
  height: 18px;
}

.name-text {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.description-text {
  color: var(--color-text-secondary);
  font-size: var(--font-size-footnote);
}

.time-cell {
  font-size: var(--font-size-micro);
  color: var(--color-text-muted);
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-1);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-medium);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-badge.active {
  color: var(--color-success);
  background: var(--color-success-light);
}

.status-badge.active .status-dot {
  background: var(--color-success);
}

.status-badge.inactive {
  color: var(--color-text-tertiary);
  background: var(--color-surface);
}

.status-badge.inactive .status-dot {
  background: var(--color-text-tertiary);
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
  transition: all var(--transition-fast);
}

.action-btn:hover {
  transform: translateY(-1px);
}

/* Form Styles */
.role-form :deep(.el-form-item__label) {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.status-radio {
  display: flex;
  gap: var(--spacing-5);
}

.radio-label {
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-medium);
  font-size: var(--font-size-footnote);
}

.radio-label.active {
  color: var(--color-success);
  background: var(--color-success-light);
}

.radio-label.inactive {
  color: var(--color-text-tertiary);
  background: var(--color-surface);
}

/* Permission Tree */
.permission-tree {
  max-height: 400px;
  overflow-y: auto;
  padding: var(--spacing-3);
  background: var(--color-surface);
  border-radius: var(--radius-large);
  border: 1px solid var(--color-border-subtle);
}

/* Responsive */
@media (max-width: 768px) {
  .role-management {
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
