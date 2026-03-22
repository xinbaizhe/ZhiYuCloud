<template>
  <div class="role-management">
    <div class="page-header">
      <h2>角色管理</h2>
      <el-button type="primary" @click="handleCreate">新增角色</el-button>
    </div>

    <el-table :data="roleList" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="roleCode" label="角色代码" />
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleAssignPermissions(row)">分配权限</el-button>
          <el-button link type="danger" @click="handleDelete(row)" :disabled="row.roleCode === 'admin'">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 角色表单对话框 -->
    <el-dialog v-model="roleDialogVisible" :title="roleForm.id ? '编辑角色' : '新增角色'" width="500px">
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="100px">
        <el-form-item label="角色代码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" :disabled="!!roleForm.id" placeholder="如: editor" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="如: 编辑员" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRole">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限对话框 -->
    <el-dialog v-model="permissionDialogVisible" title="分配权限" width="600px">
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
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPermissions">确定</el-button>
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
  // 获取角色详情以加载当前权限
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
  padding: 20px;
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
}

.page-header h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #f1f5f9;
}

/* Table dark theme */
:deep(.el-table) {
  background: rgba(15, 23, 42, 0.4) !important;
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-table__inner-wrapper) {
  background: transparent !important;
}

:deep(.el-table__header-wrapper) {
  background: rgba(20, 184, 166, 0.08) !important;
}

:deep(.el-table th.el-table__cell) {
  background: rgba(20, 184, 166, 0.08) !important;
  color: #94a3b8 !important;
  font-weight: 600 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.03) !important;
}

:deep(.el-table td.el-table__cell) {
  background: transparent !important;
  color: #e2e8f0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.03) !important;
}

:deep(.el-table__body tr) {
  background: transparent !important;
}

:deep(.el-table__body tr:hover > td.el-table__cell) {
  background: rgba(20, 184, 166, 0.05) !important;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(15, 23, 42, 0.3) !important;
}

:deep(.el-table__empty-block) {
  background: rgba(15, 23, 42, 0.4) !important;
}

:deep(.el-table__empty-text) {
  color: #64748b !important;
}

/* Dialog dark theme */
:deep(.el-dialog) {
  background: rgba(15, 23, 42, 0.95) !important;
  border: 1px solid rgba(20, 184, 166, 0.15) !important;
  border-radius: 16px !important;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.05) !important;
}

:deep(.el-dialog__title) {
  color: #f1f5f9 !important;
}

:deep(.el-dialog__body) {
  color: #e2e8f0 !important;
  padding: 24px !important;
}

/* Form dark theme */
:deep(.el-form-item__label) {
  color: #94a3b8 !important;
}

:deep(.el-input__wrapper) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  box-shadow: none !important;
}

:deep(.el-input__inner) {
  color: #f1f5f9 !important;
}

:deep(.el-input__wrapper:hover) {
  border-color: rgba(20, 184, 166, 0.3) !important;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #14b8a6 !important;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.1) !important;
}

:deep(.el-textarea__inner) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  color: #f1f5f9 !important;
  box-shadow: none !important;
}

:deep(.el-textarea__inner:hover) {
  border-color: rgba(20, 184, 166, 0.3) !important;
}

:deep(.el-textarea__inner:focus) {
  border-color: #14b8a6 !important;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.1) !important;
}

/* Radio dark theme */
:deep(.el-radio__inner) {
  background: rgba(30, 41, 59, 0.6) !important;
  border-color: rgba(51, 65, 85, 0.5) !important;
}

:deep(.el-radio__input.is-checked .el-radio__inner) {
  background: #14b8a6 !important;
  border-color: #14b8a6 !important;
}

:deep(.el-radio__label) {
  color: #e2e8f0 !important;
}

/* Tag dark theme */
:deep(.el-tag) {
  background: rgba(30, 41, 59, 0.6) !important;
  border-color: rgba(51, 65, 85, 0.5) !important;
  color: #94a3b8 !important;
}

:deep(.el-tag--success) {
  background: rgba(34, 197, 94, 0.1) !important;
  border-color: rgba(34, 197, 94, 0.2) !important;
  color: #22c55e !important;
}

:deep(.el-tag--danger) {
  background: rgba(239, 68, 68, 0.1) !important;
  border-color: rgba(239, 68, 68, 0.2) !important;
  color: #ef4444 !important;
}

/* Button link dark theme */
:deep(.el-button--primary.is-link) {
  color: #14b8a6 !important;
}

:deep(.el-button--warning.is-link) {
  color: #f97316 !important;
}

:deep(.el-button--danger.is-link) {
  color: #ef4444 !important;
}

/* Permission tree */
.permission-tree {
  max-height: 400px;
  overflow-y: auto;
  padding: 8px;
  background: rgba(15, 23, 42, 0.4);
  border-radius: 8px;
}

:deep(.el-tree) {
  background: transparent !important;
  color: #e2e8f0 !important;
}

:deep(.el-tree-node__content) {
  padding: 8px 12px !important;
  margin: 2px 0 !important;
  border-radius: 6px !important;
  transition: all 0.2s ease !important;
}

:deep(.el-tree-node__content:hover) {
  background: rgba(20, 184, 166, 0.1) !important;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background: rgba(20, 184, 166, 0.15) !important;
}

:deep(.el-checkbox) {
  margin-right: 8px !important;
}

:deep(.el-checkbox__inner) {
  background: rgba(30, 41, 59, 0.6) !important;
  border-color: rgba(51, 65, 85, 0.5) !important;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: #14b8a6 !important;
  border-color: #14b8a6 !important;
}

:deep(.el-checkbox__label) {
  color: #e2e8f0 !important;
}
</style>
