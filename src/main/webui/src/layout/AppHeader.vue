<template>
  <header class="header">
    <div class="welcome-text">Welcome, {{ user }}!</div>
    <div class="header-actions">
      <button v-if="canCreateTask && !creating && route.path === '/tasks'" class="main-btn" @click="emit('create')">
        Create task
      </button>
      <button v-if="route.path !== '/tasks'" class="main-btn" @click="emit('tasks')">Tasks</button>
      <button v-if="route.path !== '/profiles'" class="main-btn" @click="emit('profiles')">Profiles</button>
      <button class="main-btn" @click="emit('logout')">Logout</button>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'

defineProps<{ user: string; canCreateTask?: boolean; creating?: boolean }>()
const emit = defineEmits<{ create: []; logout: []; profiles: []; tasks: [] }>()

const route = useRoute()
</script>

<style scoped lang="scss">
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-radius: 12px;
  padding: 1rem 2rem;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  margin-bottom: 2rem;
}

.header-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.welcome-text {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2d3748;
}

@media (max-width: 435px) {
  .header {
    padding: 0.75rem 1rem;
  }
}
</style>
