<template>
  <PageLayout title="User profiles">
    <section class="roles-panel">
      <Notice v-if="loadErrors.error" type="error">{{ loadErrors.error }}</Notice>
      <p v-if="loading" class="subtitle">Loading users...</p>

      <div v-else-if="users && users.length > 0" class="user-list">
        <UserCard v-for="user in users" :key="user.username" :user="user" />
      </div>
      <p v-else-if="users && !loadErrors.error" class="subtitle">No users found.</p>
    </section>
  </PageLayout>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import Notice from '@/components/Notice.vue'
import PageLayout from '@/layout/PageLayout.vue'
import { useUserProfiles } from '@/profiles/controller'
import UserCard from '@/profiles/UserCard.vue'

const { users, loading, loadErrors, loadUsers } = useUserProfiles()

onMounted(loadUsers)
</script>

<style scoped lang="scss">
.roles-panel {
  overflow-x: auto;
}

.user-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 0.5rem;
}
</style>
