<template>
  <div :class="type === 'error' ? 'error-message' : 'success-message'" :role="type === 'error' ? 'alert' : 'status'">
    <slot />
  </div>
</template>

<script setup lang="ts">
defineProps<{ type: 'ok' | 'error' }>()
</script>

<style scoped lang="scss">
.success-message {
  background-color: #c6f6d5;
  color: #276749;
  padding: 0.75rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-weight: 500;
  text-align: center;
  box-shadow: 0 0 0 1px #9ae6b4;
}
</style>
