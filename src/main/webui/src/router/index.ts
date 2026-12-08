import { isAxiosError } from 'axios'
import { createRouter, createWebHistory, type RouterHistory, type RouteRecordRaw } from 'vue-router'
import Register from '@/views/Register.vue'
import Login from '@/views/Login.vue'
import TaskTracker from '@/views/TaskTracker.vue'
import UserProfilePanel from '@/views/UserProfilePanel.vue'
import { fetchMe } from '@/api/api'
import { useUserStore } from '@/assets/store'
import type { UserPermission } from '@/assets/types'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    requiresGuest?: boolean
    /** Маршрут доступен только пользователям с этим правом. */
    requiresPermission?: UserPermission
    /** Какую панель показывает TaskTracker для этого маршрута. */
    view?: 'roles'
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { requiresGuest: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresGuest: true }
  },
  {
    path: '/tasks',
    name: 'Tasks',
    component: TaskTracker,
    meta: { requiresAuth: true }
  },
  {
    path: '/roles',
    name: 'UserRoles',
    component: TaskTracker,
    meta: { requiresAuth: true, requiresPermission: 'CAN_CHANGE_PROFILE_ROLE', view: 'roles' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: UserProfilePanel,
    meta: { requiresAuth: true }
  },
  {
    path: '/logout',
    name: 'Logout',
    redirect: '/login'
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

export const createAppRouter = (history: RouterHistory = createWebHistory('/quinoa')) => {
  const appRouter = createRouter({ history, routes })
  // Данные пользователя в sessionStorage могут устареть (роль изменили): один раз за запуск сверяем их с сервером.
  let sessionChecked = false

  const refreshUser = async () => {
    const userStore = useUserStore()
    try {
      userStore.setUser(await fetchMe())
    } catch (error) {
      // 401 - сессии нет; редирект на /login сделает проверка ниже (интерцептор для /users/me его не делает).
      // Остальные ошибки (сервер недоступен) не должны разлогинивать пользователя.
      if (isAxiosError(error) && error.response?.status === 401) {
        userStore.clearUser()
      }
    }
  }

  appRouter.beforeEach(async (to) => {
    const userStore = useUserStore()

    if (!sessionChecked) {
      sessionChecked = true
      if (userStore.isAuthenticated) {
        await refreshUser()
      }
    }

    if (to.meta.requiresAuth && !userStore.isAuthenticated) {
      return '/login'
    }

    if (to.meta.requiresGuest && userStore.isAuthenticated) {
      return '/tasks'
    }

    const permission = to.meta.requiresPermission
    if (permission && !userStore.user?.userPermissions.includes(permission)) {
      return '/tasks'
    }

    return true
  })

  return appRouter
}

export const router = createAppRouter()
