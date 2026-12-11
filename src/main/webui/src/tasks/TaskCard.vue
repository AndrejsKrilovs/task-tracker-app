<template>
  <InfoCard :title="task.title" :rows="rows" @open="emit('edit', task)" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import InfoCard from '@/components/InfoCard.vue'
import { assigneeLabel, formatDate, preview } from '@/format'
import type { Task } from '@/types'

const props = defineProps<{ task: Task }>()
const emit = defineEmits<{ edit: [task: Task] }>()

// подписи и порядок как в JSON ответа /tasks; пустые значения карточка показывает как «-»
const rows = computed(() => [
  { label: 'Created by', value: props.task.createdBy },
  { label: 'Assigned to', value: props.task.assignedTo && assigneeLabel(props.task.assignedTo) },
  { label: 'Created', value: formatDate(props.task.createdAt) },
  { label: 'Updated', value: formatDate(props.task.updatedAt) },
  { label: 'Description', value: preview(props.task.description) }
])
</script>
