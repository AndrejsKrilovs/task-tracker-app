<template>
  <div class="accordion">
    <div class="accordion-header" :style="{ backgroundColor: statusColors[status] }" @click="emit('toggle')">
      <strong>{{ statusDescriptions[status] }}</strong>
      <span>{{ open ? '▲' : '▼' }}</span>
    </div>

    <div v-show="open" class="accordion-body">
      <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>

      <div v-if="tasks.length > 0" class="task-list">
        <TaskCard v-for="task in tasks" :key="task.id" class="task-card" :task="task" @edit="emit('edit', $event)" />
      </div>
      <p v-else-if="!busy && !errors.error" class="subtitle">No tasks in this status.</p>

      <div v-if="totalPages > 1" class="pagination">
        <button :disabled="page === 1" @click="page--">Prev</button>
        <span>Page {{ page }} of {{ totalPages }}</span>
        <button :disabled="page === totalPages" @click="page++">Next</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import Notice from '@/components/Notice.vue'
import TaskCard from '@/tasks/TaskCard.vue'
import { useTaskPage } from '@/tasks/controller'
import { statusColors, statusDescriptions } from '@/tasks/statuses'
import type { Task, TaskStatus } from '@/types'

// раскрытой панелью управляет доска: открыта может быть только одна
const props = defineProps<{ status: TaskStatus; open: boolean }>()
const emit = defineEmits<{ toggle: []; edit: [task: Task] }>()

const { tasks, page, totalPages, busy, errors } = useTaskPage(props)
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

// страница задач занимает один ряд: столько колонок, сколько карточек на странице
.task-list {
  display: grid;
  grid-template-columns: repeat(var(--cards-per-page, 4), minmax(0, 1fr));
  gap: 1rem;
}

// выше по специфичности, чем стили самой карточки: в сетке она растягивается на колонку
.task-list .task-card {
  width: auto;
  min-width: 0;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  margin-top: 1rem;

  button {
    padding: 0.5rem 1rem;
    border: none;
    background-color: #edf2f7;
    cursor: pointer;
    border-radius: 8px;
    font-weight: 500;

    &:disabled {
      background-color: #e2e8f0;
      cursor: not-allowed;
    }
  }
}
</style>
