import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import type { User } from './types'

export const useUserStore = defineStore(
  'user',
  () => {
    const user = ref<User | null>(null)
    // вошедший пользователь определяется наличием данных о нём, отдельный флаг не нужен
    const isAuthenticated = computed(() => user.value !== null)

    const setUser = (value: User) => {
      user.value = value
    }

    const clearUser = () => {
      user.value = null
    }

    return { user, isAuthenticated, setUser, clearUser }
  },
  { persist: { storage: sessionStorage, pick: ['user'] } },
)
