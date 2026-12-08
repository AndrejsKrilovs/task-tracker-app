<template>
  <div class="actions" :class="{ column: mobile }">
    <select v-model="language" class="item-select" :class="{ 'full-width': fullWidth }">
      <option value="en">EN</option>
      <option value="ru">RU</option>
    </select>

    <button
      v-if="canCreateTask && !showCreateForm"
      class="main-btn"
      :class="{ 'full-width': fullWidth }"
      @click="emit('create')"
    >
      Create New Task
    </button>

    <button v-if="viewMode !== 'tasks'" class="main-btn" :class="{ 'full-width': fullWidth }" @click="emit('tasks')">
      Tasks
    </button>

    <button
      v-if="viewMode !== 'profile'"
      class="main-btn"
      :class="{ 'full-width': fullWidth }"
      @click="emit('profile')"
    >
      Profile
    </button>

    <button
      v-if="canManageRoles && viewMode !== 'roles'"
      class="main-btn"
      :class="{ 'full-width': fullWidth }"
      @click="emit('roles')"
    >
      User roles
    </button>

    <button class="main-btn" :class="{ 'full-width': fullWidth }" @click="emit('logout')">Logout</button>
  </div>
</template>

<script setup lang="ts">
import type { ViewMode } from '@/assets/types'

defineProps<{
  canCreateTask: boolean
  showCreateForm: boolean
  viewMode: ViewMode
  canManageRoles?: boolean
  mobile?: boolean
  fullWidth?: boolean
}>()

const emit = defineEmits<{
  create: []
  logout: []
  profile: []
  tasks: []
  roles: []
}>()

const language = defineModel<string>('language')
</script>

<style scoped>
.actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.column {
  flex-direction: column;
}

.full-width {
  width: 100%;
}
</style>
