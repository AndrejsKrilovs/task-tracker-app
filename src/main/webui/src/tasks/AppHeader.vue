<template>
  <header class="header">
    <div class="welcome-text">Welcome, {{ user }}!</div>
    <button class="main-btn" @click="emit('logout')">Logout</button>
  </header>
</template>

<script setup lang="ts">
defineProps<{ user: string }>()
const emit = defineEmits<{ logout: [] }>()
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
