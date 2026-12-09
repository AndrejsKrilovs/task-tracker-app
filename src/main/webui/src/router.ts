import { createRouter, createWebHistory } from 'vue-router'
import TaskBoard from '@/tasks/TaskBoard.vue'
import UserLogin from '@/user-login/UserLogin.vue'
import UserRegistration from '@/user-registration/UserRegistration.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: UserLogin },
    { path: '/tasks', component: TaskBoard },
    { path: '/register', component: UserRegistration },
    { path: '/:pathMatch(.*)*', redirect: '/login' }
  ]
})
