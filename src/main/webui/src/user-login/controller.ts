import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import { sessionExpired } from '@/session'
import type { LoginRequest } from '@/types'
import { useAction } from '@/useAction'

export const useLoginForm = () => {
  const form = reactive<LoginRequest>({ username: '', password: '' })
  const router = useRouter()
  const { busy, errors, run } = useAction()

  const submit = () =>
    run(async () => {
      sessionExpired.value = false
      await login({ username: form.username, password: form.password })
      form.password = ''
      await router.push('/tasks')
    })

  return { form, busy, errors, submit, sessionExpired }
}
