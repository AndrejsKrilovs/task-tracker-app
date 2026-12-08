import { reactive, ref } from 'vue'
import { fetchMe, login } from '@/api'
import type { LoginRequest } from '@/types'
import { useAction } from '@/useAction'

export const useLoginForm = () => {
  const form = reactive<LoginRequest>({ username: '', password: '' })
  const notice = ref<string | null>(null)
  const { busy, errors, run } = useAction()

  const submit = () =>
    run(async () => {
      notice.value = null
      await login({ username: form.username, password: form.password })
      form.password = ''
      // JWT лежит в HttpOnly-cookie и JavaScript его не видит: данные пользователя берём у сервера
      const user = await fetchMe()
      notice.value = `Welcome, ${user.name ?? user.username}!`
    })

  return { form, notice, busy, errors, submit }
}
