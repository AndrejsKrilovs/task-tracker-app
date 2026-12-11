<template>
  <div class="task-tracker-container">
    <AppHeader
      :user="displayName"
      :can-create-task="!!user?.canCreateTask"
      :creating="creating"
      @create="emit('create')"
      @tasks="router.push('/tasks')"
      @profiles="router.push('/profiles')"
      @logout="onLogout"
    />

    <main class="main-content">
      <h1 class="main-title">{{ title }}</h1>
      <Notice v-if="notice" type="ok">{{ notice }}</Notice>
      <slot />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { logout } from '@/api'
import Notice from '@/components/Notice.vue'
import AppHeader from '@/layout/AppHeader.vue'
import { notice } from '@/notice'
import { currentUser as user } from '@/session'

defineProps<{ title: string; creating?: boolean }>()
const emit = defineEmits<{ create: [] }>()

const router = useRouter()

const displayName = computed(() =>
  user.value ? [user.value.name, user.value.surname].filter(Boolean).join(' ') || user.value.username : 'Guest'
)

const onLogout = async () => {
  try {
    await logout()
  } finally {
    // токен мог уже истечь (401): на логин уходим в любом случае
    user.value = null
    await router.push('/login')
  }
}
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
