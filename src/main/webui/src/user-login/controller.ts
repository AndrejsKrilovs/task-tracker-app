import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api'
import type { LoginRequest } from '@/types'
import { useAction } from '@/useAction'

export const useLoginForm = () => {
  const form = reactive<LoginRequest>({ username: '', password: '' })
  const router = useRouter()
  const { busy, errors, run } = useAction()

  const submit = () =>
    run(async () => {
      await login({ username: form.username, password: form.password })
      form.password = ''
      await router.push('/tasks')
    })

  return { form, busy, errors, submit }
}
