<template>
  <div class="menu-management">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>菜单管理</h2>
          <p class="header-subtitle">配置系统菜单和权限</p>
        </div>
        <el-button type="primary" class="create-btn" @click="handleCreate">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新增菜单
        </el-button>
      </div>
    </div>

    <!-- Menu Tree Table -->
    <div class="table-container apple-card">
      <el-table
        :data="menuList"
        v-loading="loading"
        stripe
        row-key="id"
        default-expand-all
        class="menu-table"
      >
        <el-table-column prop="permissionName" label="菜单名称" min-width="180">
          <template #default="{ row }">
            <div class="menu-name-cell">
              <span class="menu-name">{{ row.permissionName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="permissionCode" label="权限代码" min-width="160">
          <template #default="{ row }">
            <span class="code-badge">{{ row.permissionCode || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="160">
          <template #default="{ row }">
            <span class="path-text">{{ row.path || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="component" label="组件路径" min-width="180">
          <template #default="{ row }">
            <span class="component-text">{{ row.component || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <span class="icon-text">{{ row.icon || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center">
          <template #default="{ row }">
            <span class="sort-order">{{ row.sortOrder || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <span class="status-badge" :class="row.status === 1 ? 'active' : 'inactive'">
              <span class="status-dot"></span>
              {{ row.status === 1 ? '启用' : '禁用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" class="action-btn" @click="handleEdit(row)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
                编辑
              </el-button>
              <el-button link type="danger" size="small" class="action-btn" @click="handleDelete(row)">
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

    <!-- Menu Form Dialog -->
    <el-dialog v-model="menuDialogVisible" :title="menuForm.id ? '编辑菜单' : '新增菜单'" width="550px" class="apple-dialog">
      <el-form ref="menuFormRef" :model="menuForm" :rules="menuRules" label-position="top" class="menu-form">
        <el-form-item label="菜单名称" prop="permissionName">
          <el-input v-model="menuForm.permissionName" placeholder="请输入菜单名称" class="apple-input" />
        </el-form-item>
        <el-form-item label="权限代码" prop="permissionCode">
          <el-input v-model="menuForm.permissionCode" placeholder="如: system:user:list" class="apple-input" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-select v-model="menuForm.parentId" placeholder="请选择上级菜单" clearable class="apple-select">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="menu in flatMenuList" :key="menu.id" :label="menu.permissionName" :value="menu.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-radio-group v-model="menuForm.permissionType" class="type-radio">
            <el-radio label="menu">
              <span class="radio-label">菜单</span>
            </el-radio>
            <el-radio label="button">
              <span class="radio-label">按钮</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="menuForm.path" placeholder="如: /system/user" class="apple-input" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="menuForm.component" placeholder="如: system/user/index" class="apple-input" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="menuForm.icon" placeholder="请输入图标名称" class="apple-input" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="menuForm.sortOrder" :min="0" :max="999" class="apple-number" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="menuForm.status" class="status-radio">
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
        <el-button @click="menuDialogVisible = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmitMenu" class="submit-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          确定
        </el-button>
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
  menuForm.permissionType = row.permissionType || 'menu'
  menuForm.path = row.path
  menuForm.component = row.component
  menuForm.icon = row.icon
  menuForm.sortOrder = row.sortOrder || 0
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
  padding: var(--spacing-lg);
  animation: fadeIn var(--duration-normal) var(--ease-out);
  min-height: calc(100vh - 64px);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Page Header */
.page-header {
  padding: var(--spacing-xl) var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.header-left h2 {
  font-size: var(--font-size-title);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-xs) 0;
}

.header-subtitle {
  font-size: var(--font-size-caption);
  color: var(--color-text-muted);
  margin: 0;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

/* Table Container */
.table-container {
  padding: 0;
  overflow: hidden;
}

/* Menu Name Cell */
.menu-name-cell {
  display: flex;
  align-items: center;
}

.menu-name {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.code-badge {
  font-family: 'SF Mono', 'Courier New', monospace;
  font-size: var(--font-size-caption);
  font-weight: var(--font-weight-medium);
  color: var(--color-accent);
  padding: var(--spacing-xs) var(--spacing-sm);
  background: var(--color-accent-light);
  border-radius: var(--spacing-xs);
}

.path-text,
.component-text {
  font-size: var(--font-size-caption);
  color: var(--color-text-secondary);
  font-family: 'SF Mono', 'Courier New', monospace;
}

.icon-text {
  font-size: var(--font-size-caption);
  color: var(--color-text-muted);
}

.sort-order {
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-secondary);
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: var(--spacing-sm);
  font-size: var(--font-size-caption);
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
  background: var(--color-fill-tertiary);
}

.status-badge.inactive .status-dot {
  background: var(--color-text-tertiary);
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: var(--spacing-xs);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: all var(--duration-fast) var(--ease-out);
}

.action-btn:hover {
  transform: translateY(-1px);
}

/* Form Styles */
.menu-form :deep(.el-form-item__label) {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.type-radio,
.status-radio {
  display: flex;
  gap: var(--spacing-lg);
}

.radio-label {
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: var(--spacing-sm);
  font-size: var(--font-size-body);
}

.radio-label.active {
  color: var(--color-success);
  background: var(--color-success-light);
}

.radio-label.inactive {
  color: var(--color-text-tertiary);
  background: var(--color-fill-tertiary);
}

/* Apple Number Input */
.apple-number {
  width: 100%;
}

.apple-number :deep(.el-input__wrapper) {
  background: var(--color-fill-secondary) !important;
  border: 1px solid var(--color-border) !important;
  box-shadow: none !important;
}

.apple-number :deep(.el-input__inner) {
  color: var(--color-text) !important;
}

/* Responsive */
@media (max-width: 768px) {
  .menu-management {
    padding: var(--spacing-md);
  }

  .page-header {
    padding: var(--spacing-lg);
  }

  .action-buttons {
    flex-wrap: wrap;
  }
}
</style>
