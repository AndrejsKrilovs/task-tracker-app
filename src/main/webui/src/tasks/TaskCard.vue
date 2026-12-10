<template>
  <InfoCard :title="task.title" :rows="rows" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import InfoCard from '@/components/InfoCard.vue'
import { formatDate } from '@/format'
import type { Task } from '@/types'

const props = defineProps<{ task: Task }>()

// подписи и порядок как в JSON ответа /tasks; пустые значения карточка не показывает
const rows = computed(() => [
  { label: 'Created by', value: props.task.createdBy },
  { label: 'Assigned to', value: props.task.assignedTo },
  { label: 'Created', value: formatDate(props.task.createdAt) },
  { label: 'Updated', value: formatDate(props.task.updatedAt) },
  { label: 'Description', value: props.task.description?.trim() ? '...' : undefined }
])
</script>
