<template>
  <div class="task-tracker-container">
    <AppHeader
      :user="username"
      :can-create-task="canCreateTask"
      :show-create-form="showTaskModal"
      :view-mode="viewMode"
      v-model:language="language"
      @create="openCreateTask"
      @logout="logout"
      @profile="openProfile"
      @tasks="openTasks"
      @mobileMenu="mobileMenuOpen = $event"
    />

    <main class="main-content" :class="{ 'disabled-content': mobileMenuOpen }">
      <template v-if="viewMode === 'tasks'">
        <h1 class="main-title">Task board</h1>
        <template v-if="availableStatuses.length > 0">
          <TaskStatusPanel
            v-for="status in availableStatuses"
            :key="status"
            :status="status"
            :statusValue="statusDescriptions[status] || status"
            :modal-open-signal="modalOpenSignal"
            @openTask="openModal"
          />
        </template>
        <p v-else class="subtitle">
          No available tasks show for user with undefined role. <br/>
          Please contact Business analyst, Product owner or Scrum master
        </p>
      </template>
      <template v-else>
        <h1 class="main-title">User profile</h1>
        <UserProfilePanel />
      </template>
    </main>
  </div>

  <TaskModal
    v-if="showTaskModal"
    :task="modalTask"
    @cancel="closeModal"
    @submitted="closeModal"
	/>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchStatuses, logout as apiLogout } from '@/api/api'
import { useUserStore } from '@/assets/store'
import type { Task, TaskStatus } from '@/assets/types'
import AppHeader from '@/components/AppHeader.vue'
import TaskModal from './TaskModal.vue'
import TaskStatusPanel from './TaskStatusPanel.vue'
import UserProfilePanel from './UserProfilePanel.vue'

const router = useRouter()
const userStore = useUserStore()
const language = ref('en')
const modalOpenSignal = ref(0)
const mobileMenuOpen = ref(false)
const showTaskModal = ref(false)
const modalTask = ref<Partial<Task>>({})
const availableStatuses = ref<TaskStatus[]>([])
const viewMode = ref<'tasks' | 'profile'>('tasks')

const username = computed(() => {
  const user = userStore.user
  return user ? [user.name, user.surname].filter(Boolean).join(' ') || user.username : 'Guest'
})

const canCreateTask = computed(() => userStore.user?.userPermissions.includes('CAN_CREATE_TASK') ?? false)

const statusDescriptions: Partial<Record<TaskStatus, string>> = {
  READY_FOR_DEVELOPMENT: 'Ready for development tasks',
  IN_DEVELOPMENT: 'Tasks in development progress',
  CODE_REVIEW: 'Waiting for code review approve',
  READY_FOR_TEST: 'Tasks ready for test',
  IN_TESTING: 'Tasks in testing',
  REOPEN: 'Reopened tasks',
  COMPLETED: 'Completed tasks'
}

onMounted(async () => {
  try {
    availableStatuses.value = (await fetchStatuses()).filter((status) => status !== 'UNKNOWN')
  } catch (error) {
    availableStatuses.value = []
    console.error('Failed to load task statuses', error)
  }
})

const logout = async () => {
  await apiLogout()
  userStore.clearUser()
  await router.push('/logout')
}

const openModal = (task: Partial<Task>) => {
  modalTask.value = task
  modalOpenSignal.value++
  showTaskModal.value = true
}

const closeModal = () => {
  modalTask.value = {}
  showTaskModal.value = false
}

const openTasks = () => (viewMode.value = 'tasks')
const openProfile = () => (viewMode.value = 'profile')
const openCreateTask = () => openModal({})
</script>

<style scoped>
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

.disabled-content {
  pointer-events: none;
  user-select: none;
  filter: blur(1px);
  opacity: 0.6;
}
</style>
