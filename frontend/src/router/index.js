import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue')
      },
      {
        path: 'dashboard',
        redirect: '/'
      },
      {
        path: 'crawler',
        name: 'Crawler',
        component: () => import('../views/crawler/index.vue')
      },
      {
        path: 'crawler/config',
        name: 'CrawlerConfig',
        component: () => import('../views/crawler/index.vue')
      },
      {
        path: 'sentiment',
        name: 'Sentiment',
        component: () => import('../views/sentiment/index.vue')
      },
      {
        path: 'sentiment/list',
        name: 'SentimentList',
        component: () => import('../views/sentiment/index.vue')
      },
      {
        path: 'sentiment/detail',
        name: 'SentimentDetail',
        component: () => import('../views/sentiment/index.vue')
      },
      {
        path: 'alert',
        name: 'Alert',
        component: () => import('../views/alert/index.vue')
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('../views/report/index.vue')
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('../views/settings/index.vue')
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: () => import('../views/settings/index.vue')
      },
      // 系统管理
      {
        path: 'system',
        name: 'System',
        redirect: '/system/user',
        children: [
          {
            path: 'user',
            name: 'UserManagement',
            component: () => import('../views/admin/user/index.vue')
          },
          {
            path: 'role',
            name: 'RoleManagement',
            component: () => import('../views/admin/role/index.vue')
          },
          {
            path: 'menu',
            name: 'MenuManagement',
            component: () => import('../views/admin/menu/index.vue')
          },
          {
            path: 'log',
            name: 'LogManagement',
            component: () => import('../views/admin/log/index.vue')
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth !== false && !authStore.token) {
    next('/login')
  } else if (to.path === '/login' && authStore.token) {
    next('/')
  } else {
    next()
  }
})

export default router
