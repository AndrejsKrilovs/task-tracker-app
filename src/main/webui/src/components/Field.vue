<template>
  <div class="form-group">
    <label>{{ label }}</label>
    <slot />
    <p v-if="error" class="field-error">{{ error }}</p>
  </div>
</template>

<script setup lang="ts">
defineProps<{ label: string; error?: string }>()
</script>

<style scoped lang="scss">
label {
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #2d3748;
}
</style>
