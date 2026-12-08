import { createRouter, createWebHistory } from 'vue-router'
import UserRegistration from "@/user-registration/UserRegistration.vue";

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/register', component: UserRegistration },
    { path: '/:pathMatch(.*)*', redirect: '/register' }
  ]
})
