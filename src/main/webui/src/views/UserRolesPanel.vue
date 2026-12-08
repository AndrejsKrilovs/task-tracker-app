<template>
  <section class="roles-panel">
    <div v-if="loadErrors.error" class="error-message">{{ loadErrors.error }}</div>
    <div v-if="saveErrors.error" class="error-message">{{ saveErrors.error }}</div>
    <p v-if="loading" class="subtitle">Loading users...</p>

    <table v-else-if="users && users.length > 0" class="roles-table">
      <thead>
        <tr>
          <th>User</th>
          <th>Email</th>
          <th>Role</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in users" :key="user.username">
          <td>{{ displayName(user) }}</td>
          <td>{{ user.email ?? '' }}</td>
          <td>
            <select
              class="item-select"
              :aria-label="`Role of ${user.username}`"
              :value="user.role"
              :disabled="isCurrentUser(user) || saving"
              :title="isCurrentUser(user) ? 'You cannot change your own role' : undefined"
              @change="onRoleChange(user, $event)"
            >
              <option v-for="(label, value) in roleOptions" :key="value" :value="value">
                {{ label }}
              </option>
            </select>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else-if="users && !loadErrors.error" class="subtitle">No users found.</p>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { fetchUsers, updateUserRole } from '@/api/api'
import { useUserStore } from '@/assets/store'
import type { User, UserRole } from '@/assets/types'
import { useAction } from '@/useAction'

const roleOptions: Record<UserRole, string> = {
  UNKNOWN: 'No role',
  PRODUCT_OWNER: 'Product Owner',
  BUSINESS_ANALYST: 'Business Analyst',
  SCRUM_MASTER: 'Scrum Master',
  SOFTWARE_DEVELOPER: 'Software Developer',
  QA_SPECIALIST: 'QA Specialist'
}

const userStore = useUserStore()
const { errors: loadErrors, busy: loading, run: load } = useAction()
const { errors: saveErrors, busy: saving, run: save } = useAction()
const users = ref<User[] | null>(null)

const isCurrentUser = (user: User) => user.username === userStore.user?.username
const displayName = (user: User) => [user.name, user.surname].filter(Boolean).join(' ') || user.username

const loadUsers = () =>
  load(async () => {
    users.value = await fetchUsers()
  })

const onRoleChange = (user: User, event: Event) => {
  const select = event.target as HTMLSelectElement
  const role = select.value as UserRole
  void save(async () => {
    try {
      const updated = await updateUserRole(user.username, role)
      users.value = (users.value ?? []).map((item) => (item.username === updated.username ? updated : item))
    } catch (error) {
      // Возвращаем select к роли, которая реально сохранена на сервере
      select.value = user.role
      throw error
    }
  })
}

onMounted(loadUsers)
</script>

<style scoped>
.roles-panel {
  overflow-x: auto;
}

.roles-table {
  width: 100%;
  border-collapse: collapse;
}

.roles-table th,
.roles-table td {
  text-align: left;
  padding: 0.6rem 0.75rem;
  border-bottom: 1px solid #e2e8f0;
}

.error-message {
  background-color: #fed7d7;
  color: #c53030;
  padding: 0.75rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-weight: 500;
  box-shadow: 0 0 0 1px #feb2b2;
}
</style>
