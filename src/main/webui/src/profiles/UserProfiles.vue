<template>
  <PageLayout title="User profiles">
    <section class="roles-panel">
      <Notice v-if="loadErrors.error" type="error">{{ loadErrors.error }}</Notice>
      <p v-if="loading" class="subtitle">Loading users...</p>

      <div v-else-if="users && users.length > 0" class="user-list">
        <UserCard v-for="user in users" :key="user.username" :user="user" @edit="editing = $event" />
      </div>
      <p v-else-if="users && !loadErrors.error" class="subtitle">No users found.</p>
    </section>

    <UserModal v-if="editing" :user="editing" @cancel="editing = null" @saved="onSaved" />
  </PageLayout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import Notice from '@/components/Notice.vue'
import PageLayout from '@/layout/PageLayout.vue'
import { useUserProfiles } from '@/profiles/controller'
import UserCard from '@/profiles/UserCard.vue'
import UserModal from '@/profiles/UserModal.vue'
import type { User } from '@/types'

const { users, loading, loadErrors, loadUsers, replaceUser } = useUserProfiles()
const editing = ref<User | null>(null)

const onSaved = (updated: User) => {
  replaceUser(updated)
  editing.value = null
}

onMounted(loadUsers)
</script>

<style scoped lang="scss">
.roles-panel {
  overflow-x: auto;
}

.user-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}
</style>
