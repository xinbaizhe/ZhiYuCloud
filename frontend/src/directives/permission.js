import { useAuthStore } from '../stores/auth'

/**
 * 权限指令 v-permission
 * 用法:
 *   <el-button v-permission="['system:user:list']">用户列表</el-button>
 *   <el-button v-permission="['system:user:create']">新增用户</el-button>
 *
 * 支持多个权限（满足其一即可）
 *   <el-button v-permission="['system:user:create', 'system:user:update']">操作</el-button>
 */
export function setupPermissionDirective(app) {
  app.directive('permission', {
    mounted(el, binding) {
      const authStore = useAuthStore()
      const userPermissions = authStore.userInfo?.permissions || []

      // 如果用户没有任何权限（未登录或管理员等），默认允许
      if (userPermissions.length === 0) {
        return
      }

      const requiredPermissions = binding.value

      // 如果没有传入权限要求，默认显示
      if (!requiredPermissions || !Array.isArray(requiredPermissions) || requiredPermissions.length === 0) {
        return
      }

      // 检查是否满足权限要求（满足其一即可）
      const hasPermission = requiredPermissions.some(perm => userPermissions.includes(perm))

      if (!hasPermission) {
        // 隐藏元素
        if (el.style.display !== 'none') {
          el.dataset.originalDisplay = el.style.display || ''
        }
        el.style.display = 'none'
      }
    },
    updated(el, binding) {
      const authStore = useAuthStore()
      const userPermissions = authStore.userInfo?.permissions || []

      if (userPermissions.length === 0) {
        el.style.display = el.dataset.originalDisplay || ''
        return
      }

      const requiredPermissions = binding.value

      if (!requiredPermissions || !Array.isArray(requiredPermissions) || requiredPermissions.length === 0) {
        el.style.display = el.dataset.originalDisplay || ''
        return
      }

      const hasPermission = requiredPermissions.some(perm => userPermissions.includes(perm))

      if (!hasPermission) {
        if (el.style.display !== 'none') {
          el.dataset.originalDisplay = el.style.display || ''
        }
        el.style.display = 'none'
      } else {
        el.style.display = el.dataset.originalDisplay || ''
      }
    }
  })
}

export default setupPermissionDirective