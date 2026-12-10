<template>
  <FormModal
    :title="task ? 'Edit task' : 'Submit task'"
    :submit-label="task ? 'Save' : 'Submit Task'"
    :submit-disabled="busy"
    :hide-submit="locked"
    @submit="submit"
    @cancel="emit('cancel')"
  >
    <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>

    <Field label="Title" :error="errors.title">
      <input
        v-model="form.title"
        name="title"
        type="text"
        maxlength="100"
        placeholder="Enter task title"
        :disabled="locked || !canEditTitle"
      />
    </Field>

    <Field v-if="task" label="Status" :error="errors.status">
      <select v-model="form.status" name="status" class="item-select" :disabled="locked">
        <option v-for="value in statusOptions" :key="value" :value="value">
          {{ statusDescriptions[value] }}
        </option>
      </select>
    </Field>

    <Field label="Assign to" :error="errors.assignedTo">
      <select v-model="form.assignedTo" name="assignedTo" class="item-select" :disabled="locked">
        <option value="">Unassigned</option>
        <option v-for="assignee in options" :key="assignee.username" :value="assignee.username">
          {{ assigneeLabel(assignee) }}
        </option>
      </select>
    </Field>

    <Field label="Description" :error="errors.description">
      <textarea
        v-model="form.description"
        name="description"
        rows="5"
        maxlength="5000"
        :disabled="locked"
        placeholder="Enter task details"
      />
    </Field>
  </FormModal>
</template>

<script setup lang="ts">
import Field from '@/components/Field.vue'
import FormModal from '@/components/FormModal.vue'
import Notice from '@/components/Notice.vue'
import { assigneeLabel } from '@/format'
import { useTaskForm } from '@/tasks/controller'
import { statusDescriptions } from '@/tasks/statuses'
import type { Task, TaskStatus } from '@/types'

const props = defineProps<{ task?: Task }>()
const emit = defineEmits<{ cancel: []; saved: [status: TaskStatus, title: string] }>()

const { form, options, statusOptions, canEditTitle, locked, busy, errors, submit } = useTaskForm(
  props.task,
  (status, title) => emit('saved', status, title)
)
</script>
