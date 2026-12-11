import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import type { FieldKey } from '@/user-registration/fields'
import { register } from '@/api'
import { useAction } from '@/useAction'

const emptyForm = (): Record<FieldKey, string> => ({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  name: '',
  surname: ''
})

const orUndefined = (value: string) => value.trim() || undefined

export const useRegisterForm = () => {
  const form = reactive(emptyForm())
  const router = useRouter()
  const { busy, errors, run } = useAction()

  const submit = () =>
    run(async () => {
      if (form.password !== form.confirmPassword) {
        errors.value = { confirmPassword: 'Passwords do not match' }
        return
      }

      await register({
        username: form.username,
        password: form.password,
        email: orUndefined(form.email),
        name: orUndefined(form.name),
        surname: orUndefined(form.surname)
      })
      await router.push('/login')
    })

  return { form, busy, errors, submit }
}
