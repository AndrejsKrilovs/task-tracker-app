<template>
  <div class="task-tracker-container">
    <AppHeader :user="displayName" @logout="onLogout" />

    <main class="main-content">
      <h1 class="main-title">Task board</h1>
      <template v-if="user">
        <NoRolePanel v-if="!user.role" />
        <TaskStatusPanel v-for="status in user.availableStatuses" :key="status" :status="status" />
      </template>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchMe, logout } from '@/api'
import type { User } from '@/types'
import AppHeader from '@/tasks/AppHeader.vue'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'

const router = useRouter()
const user = ref<User | null>(null)

const displayName = computed(() =>
  user.value ? [user.value.name, user.value.surname].filter(Boolean).join(' ') || user.value.username : 'Guest'
)

const onLogout = async () => {
  try {
    await logout()
  } finally {
    // токен мог уже истечь (401): на логин уходим в любом случае
    await router.push('/login')
  }
}

onMounted(async () => {
  try {
    user.value = await fetchMe()
  } catch {
    await router.push('/login')
  }
})
</script>

<style scoped lang="scss">
.task-tracker-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: linear-gradient(145deg, #f0f4f8, #d9e2ec);
  padding: 1rem;
  font-family: 'Segoe UI', sans-serif;
}

.main-content {
  background: white;
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  flex-grow: 1;
}

.main-title {
  font-size: 2rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 0.5rem;
}
</style>
