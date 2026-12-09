<template>
  <div class="accordion">
    <div class="accordion-header" :style="{ backgroundColor: statusColors[status] }" @click="isOpen = !isOpen">
      <strong>{{ statusDescriptions[status] }}</strong>
      <span>{{ isOpen ? '▲' : '▼' }}</span>
    </div>

    <div v-show="isOpen" class="accordion-body">
      <p class="subtitle">No tasks in this status.</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { TaskStatus } from '@/types'
import { statusColors, statusDescriptions } from '@/tasks/statuses'

const props = defineProps<{ status: TaskStatus; collapseSignal?: number }>()
const isOpen = ref(false)

watch(
  () => props.collapseSignal,
  () => (isOpen.value = false)
)
</script>

<style scoped lang="scss">
.accordion {
  border: 1px solid #cbd5e0;
  border-radius: 8px;
  margin-bottom: 1rem;
  background: #f9fafb;
}

.accordion-header {
  font-weight: 600;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e2e8f0;
  color: #2d3748;
  padding: 0.75rem 1rem;
}

.accordion-body {
  padding: 1rem;
  background: white;
}
</style>
