import { isAxiosError } from 'axios'
import { createRouter, createWebHistory } from 'vue-router'
import { http } from '@/api'
import { currentUser, loadUser, sessionExpired } from '@/session'
import UserProfiles from '@/profiles/UserProfiles.vue'
import TaskBoard from '@/tasks/TaskBoard.vue'
import UserLogin from '@/user-login/UserLogin.vue'
import UserRegistration from '@/user-registration/UserRegistration.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: UserLogin, meta: { guest: true } },
    { path: '/register', component: UserRegistration, meta: { guest: true } },
    { path: '/tasks', component: TaskBoard, meta: { auth: true } },
    { path: '/profiles', component: UserProfiles, meta: { auth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/login' }
  ]
})

router.beforeEach(async (to) => {
  if (!to.meta.auth && !to.meta.guest) return true

  const user = currentUser.value ?? (await loadUser())
  if (to.meta.auth && !user) return '/login'
  if (to.meta.guest && user) return '/tasks'
  return true
})

const handledLocally = ['/users/login', '/users/me']
http.interceptors.response.use(undefined, async (error: unknown) => {
  if (isAxiosError(error) && error.response?.status === 401 && !handledLocally.includes(error.config?.url ?? '')) {
    sessionExpired.value = !!currentUser.value
    currentUser.value = null
    await router.push('/login')
  }
  throw error
})
