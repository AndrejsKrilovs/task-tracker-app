import { ref } from 'vue'
import { fetchUsers } from '@/api'
import type { User } from '@/types'
import { useAction } from '@/useAction'

export const useUserProfiles = () => {
  const users = ref<User[] | null>(null)
  const { busy: loading, errors: loadErrors, run: load } = useAction()

  const loadUsers = () =>
    load(async () => {
      users.value = await fetchUsers()
    })

  return { users, loading, loadErrors, loadUsers }
}
