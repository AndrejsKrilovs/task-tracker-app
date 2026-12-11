import { ref } from 'vue'
import { fetchMe } from '@/api'
import type { User } from '@/types'

/** Текущий пользователь; JWT лежит в HttpOnly-cookie, поэтому состояние берём у сервера. */
export const currentUser = ref<User | null>(null)

export const loadUser = async () => {
  try {
    currentUser.value = await fetchMe()
  } catch {
    currentUser.value = null
  }
  return currentUser.value
}
