<template>
  <div class="task-tracker-container">
    <AppHeader
      :user="username"
      :can-create-task="canCreateTask"
      :show-create-form="showTaskModal"
      :view-mode="viewMode"
      :can-manage-roles="canManageRoles"
      v-model:language="language"
      @create="openCreateTask"
      @logout="logout"
      @profile="openProfile"
      @tasks="openTasks"
      @roles="openRoles"
      @mobileMenu="mobileMenuOpen = $event"
    />

    <main class="main-content" :class="{ 'disabled-content': mobileMenuOpen }">
      <template v-if="viewMode === 'roles'">
        <h1 class="main-title">User roles</h1>
        <UserRolesPanel />
      </template>
      <template v-else-if="viewMode === 'tasks'">
        <h1 class="main-title">Task board</h1>
        <NoRolePanel v-if="hasNoRole" />
        <template v-else-if="availableStatuses.length > 0">
          <TaskStatusPanel
            v-for="status in availableStatuses"
            :key="status"
            :status="status"
            :statusValue="statusDescriptions[status] || status"
            :modal-open-signal="modalOpenSignal"
            :reload-signal="reloadSignal"
            @openTask="openModal"
          />
        </template>
        <p v-else class="subtitle">No tasks are available for your role.</p>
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
    @conflict="reloadSignal++"
  />
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchStatuses, logout as apiLogout } from '@/api/api'
import { useUserStore } from '@/assets/store'
import type { Task, TaskStatus, ViewMode } from '@/assets/types'
import AppHeader from '@/components/AppHeader.vue'
import NoRolePanel from './NoRolePanel.vue'
import TaskModal from './TaskModal.vue'
import TaskStatusPanel from './TaskStatusPanel.vue'
import UserProfilePanel from './UserProfilePanel.vue'
import UserRolesPanel from './UserRolesPanel.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const language = ref('en')
const modalOpenSignal = ref(0)
const reloadSignal = ref(0)
const mobileMenuOpen = ref(false)
const showTaskModal = ref(false)
const modalTask = ref<Partial<Task>>({})
const availableStatuses = ref<TaskStatus[]>([])
const profileOpen = ref(false)
// панель «User roles» привязана к маршруту /roles, профиль и доска задач живут на /tasks
const viewMode = computed<ViewMode>(() =>
  route.meta.view === 'roles' ? 'roles' : profileOpen.value ? 'profile' : 'tasks'
)

const username = computed(() => {
  const user = userStore.user
  return user ? [user.name, user.surname].filter(Boolean).join(' ') || user.username : 'Guest'
})

const hasNoRole = computed(() => userStore.user?.role === 'UNKNOWN')

const canManageRoles = computed(() => userStore.user?.userPermissions.includes('CAN_CHANGE_PROFILE_ROLE') ?? false)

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
  if (hasNoRole.value) return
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

const openTasks = async () => {
  profileOpen.value = false
  if (route.meta.view) await router.push('/tasks')
}
const openProfile = async () => {
  profileOpen.value = true
  if (route.meta.view) await router.push('/tasks')
}
const openRoles = async () => {
  profileOpen.value = false
  await router.push('/roles')
}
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
