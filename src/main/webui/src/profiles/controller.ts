import { computed, reactive, ref } from 'vue'
import { deleteUser, fetchUsers, updateUser } from '@/api'
import type { User, UserRole, UserUpdateRequest } from '@/types'
import { useAction } from '@/useAction'

export const useUserProfiles = () => {
  const users = ref<User[] | null>(null)
  const { busy: loading, errors: loadErrors, run: load } = useAction()

  const loadUsers = () =>
    load(async () => {
      users.value = await fetchUsers()
    })

  const { errors: removeErrors, run: remove } = useAction()

  const removeUser = (user: User) =>
    remove(async () => {
      await deleteUser(user.username)
      users.value = (users.value ?? []).filter((item) => item.username !== user.username)
    })

  const replaceUser = (updated: User) => {
    users.value = (users.value ?? []).map((item) => (item.username === updated.username ? updated : item))
  }

  return { users, loading, loadErrors, removeErrors, loadUsers, replaceUser, removeUser }
}

const orUndefined = (value: string) => value.trim() || undefined

/** Форма редактирования: на сервер уходят только изменённые поля. */
export const useUserForm = (user: User, onSaved: (updated: User) => void) => {
  const initial = {
    role: user.role ?? '',
    email: user.email ?? '',
    name: user.name ?? '',
    surname: user.surname ?? ''
  }
  const form = reactive({ ...initial })
  const { busy, errors, run } = useAction()

  const changes = computed((): UserUpdateRequest =>
    Object.fromEntries(Object.entries(form).filter(([key, value]) => value !== initial[key as keyof typeof initial]))
  )
  const isChanged = computed(() => Object.keys(changes.value).length > 0)

  const submit = () =>
    run(async () => {
      const sent = changes.value
      await updateUser(user.username, sent)
      onSaved({
        ...user,
        ...(sent.role !== undefined && { role: (sent.role || null) as UserRole | null }),
        ...(sent.email !== undefined && { email: orUndefined(sent.email) }),
        ...(sent.name !== undefined && { name: orUndefined(sent.name) }),
        ...(sent.surname !== undefined && { surname: orUndefined(sent.surname) })
      })
    })

  return { form, busy, errors, isChanged, submit }
}
