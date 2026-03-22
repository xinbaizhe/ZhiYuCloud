<template>
  <div class="menu-management">
    <div class="page-header">
      <h2>菜单管理</h2>
      <el-button type="primary" @click="handleCreate">新增菜单</el-button>
    </div>

    <el-table :data="menuList" v-loading="loading" stripe row-key="id" default-expand-all>
      <el-table-column prop="permissionName" label="菜单名称" />
      <el-table-column prop="permissionCode" label="权限代码" />
      <el-table-column prop="path" label="路由路径" />
      <el-table-column prop="component" label="组件路径" />
      <el-table-column prop="icon" label="图标" width="120">
        <template #default="{ row }">
          <span v-if="row.icon">{{ row.icon }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 菜单表单对话框 -->
    <el-dialog v-model="menuDialogVisible" :title="menuForm.id ? '编辑菜单' : '新增菜单'" width="600px">
      <el-form ref="menuFormRef" :model="menuForm" :rules="menuRules" label-width="100px">
        <el-form-item label="菜单名称" prop="permissionName">
          <el-input v-model="menuForm.permissionName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="权限代码" prop="permissionCode">
          <el-input v-model="menuForm.permissionCode" placeholder="如: system:user:list" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-select v-model="menuForm.parentId" placeholder="请选择上级菜单" clearable>
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="menu in flatMenuList" :key="menu.id" :label="menu.permissionName" :value="menu.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="menuForm.path" placeholder="如: /system/user" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="menuForm.component" placeholder="如: system/user/index" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="menuForm.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="menuForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="menuForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitMenu">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/system'

const menuList = ref([])
const loading = ref(false)
const menuDialogVisible = ref(false)

const menuFormRef = ref()

const menuForm = reactive({
  id: null,
  permissionName: '',
  permissionCode: '',
  parentId: 0,
  permissionType: 'menu',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  status: 1
})

const menuRules = {
  permissionName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  permissionCode: [{ required: true, message: '请输入权限代码', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 将树形结构展平用于上级菜单选择
const flatMenuList = computed(() => {
  const result = []
  function flatten(list) {
    list.forEach(item => {
      result.push(item)
      if (item.children && item.children.length > 0) {
        flatten(item.children)
      }
    })
  }
  flatten(menuList.value)
  return result
})

async function fetchMenus() {
  loading.value = true
  try {
    const res = await getMenuTree()
    if (res.code === 200) {
      menuList.value = res.data
    }
  } catch (e) {
    ElMessage.error(e.message || '获取菜单列表失败')
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  menuForm.id = null
  menuForm.permissionName = ''
  menuForm.permissionCode = ''
  menuForm.parentId = 0
  menuForm.permissionType = 'menu'
  menuForm.path = ''
  menuForm.component = ''
  menuForm.icon = ''
  menuForm.sortOrder = 0
  menuForm.status = 1
  menuDialogVisible.value = true
}

async function handleEdit(row) {
  menuForm.id = row.id
  menuForm.permissionName = row.permissionName
  menuForm.permissionCode = row.permissionCode
  menuForm.parentId = row.parentId
  menuForm.permissionType = row.permissionType
  menuForm.path = row.path
  menuForm.component = row.component
  menuForm.icon = row.icon
  menuForm.sortOrder = row.sortOrder
  menuForm.status = row.status
  menuDialogVisible.value = true
}

async function handleSubmitMenu() {
  const valid = await menuFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (menuForm.id) {
      await updateMenu(menuForm.id, menuForm)
      ElMessage.success('更新成功')
    } else {
      await createMenu(menuForm)
      ElMessage.success('创建成功')
    }
    menuDialogVisible.value = false
    fetchMenus()
  } catch (e) {
    ElMessage.error(e?.message || e?.msg || (e?.code ? `操作失败(${e.code})` : '操作失败'))
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除菜单 "${row.permissionName}" 吗？`, '提示', {
      type: 'warning'
    })
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    fetchMenus()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e?.message || e?.msg || (e?.code ? `删除失败(${e.code})` : '删除失败'))
    }
  }
}

onMounted(() => {
  fetchMenus()
})
</script>

<style scoped>
.menu-management {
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

/* Select dark theme */
:deep(.el-select) {
  width: 100%;
}

:deep(.el-select__wrapper) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  box-shadow: none !important;
  color: #f1f5f9 !important;
}

:deep(.el-select__wrapper:hover) {
  border-color: rgba(20, 184, 166, 0.3) !important;
}

:deep(.el-select__wrapper.is-focused) {
  border-color: #14b8a6 !important;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.1) !important;
}

:deep(.el-select-dropdown) {
  background: rgba(15, 23, 42, 0.95) !important;
  border: 1px solid rgba(20, 184, 166, 0.15) !important;
}

:deep(.el-select-dropdown__item) {
  color: #e2e8f0 !important;
}

:deep(.el-select-dropdown__item:hover) {
  background: rgba(20, 184, 166, 0.1) !important;
}

:deep(.el-select-dropdown__item.is-selected) {
  color: #14b8a6 !important;
}

/* Input number dark theme */
:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-input-number .el-input__wrapper) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  box-shadow: none !important;
}

:deep(.el-input-number__decrease, .el-input-number__increase) {
  background: rgba(30, 41, 59, 0.6) !important;
  border-color: rgba(51, 65, 85, 0.5) !important;
  color: #94a3b8 !important;
}

:deep(.el-input-number__decrease:hover, .el-input-number__increase:hover) {
  color: #14b8a6 !important;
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

:deep(.el-button--danger.is-link) {
  color: #ef4444 !important;
}
</style>
