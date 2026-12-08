import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import Register from '@/views/Register.vue'
import Login from '@/views/Login.vue'
import TaskTracker from '@/views/TaskTracker.vue'
import UserProfilePanel from '@/views/UserProfilePanel.vue'
import { useUserStore } from '@/assets/store'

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

export const router = createRouter({
  history: createWebHistory('/quinoa'),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isAuthenticated) {
    return '/login'
  }

  if (to.meta.requiresGuest && userStore.isAuthenticated) {
    return '/tasks'
  }

  return true
})
