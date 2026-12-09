import { createRouter, createWebHistory } from 'vue-router'
import { loadUser } from '@/session'
import TaskBoard from '@/tasks/TaskBoard.vue'
import UserLogin from '@/user-login/UserLogin.vue'
import UserRegistration from '@/user-registration/UserRegistration.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: UserLogin, meta: { guest: true } },
    { path: '/register', component: UserRegistration, meta: { guest: true } },
    { path: '/tasks', component: TaskBoard, meta: { auth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/login' }
  ]
})

router.beforeEach(async (to) => {
  if (!to.meta.auth && !to.meta.guest) return true
  const user = await loadUser()
  if (to.meta.auth && !user) return '/login'
  if (to.meta.guest && user) return '/tasks'
  return true
})
