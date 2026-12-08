import { reactive, ref } from 'vue'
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
  const notice = ref<string | null>(null)
  const { busy, errors, run } = useAction()

  const submit = () =>
    run(async () => {
      notice.value = null
      if (form.password !== form.confirmPassword) {
        errors.value = { confirmPassword: 'Passwords do not match' }
        return
      }

      const user = await register({
        username: form.username,
        password: form.password,
        email: orUndefined(form.email),
        name: orUndefined(form.name),
        surname: orUndefined(form.surname)
      })
      Object.assign(form, emptyForm())
      notice.value = `User '${user.username}' registered. A product owner must assign you a role before you can work with tasks.`
    })

  return { form, notice, busy, errors, submit }
}
