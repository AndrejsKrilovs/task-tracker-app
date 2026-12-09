<template>
  <FormModal
    title="Submit task"
    submit-label="Submit Task"
    :submit-disabled="busy"
    @submit="submit"
    @cancel="emit('cancel')"
  >
    <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>

    <Field label="Title" :error="errors.title">
      <input v-model="form.title" name="title" type="text" maxlength="100" placeholder="Enter task title" />
    </Field>

    <Field v-if="task?.status" label="Status" :error="errors.status">
      <select v-model="form.status" name="status" class="item-select"></select>
    </Field>

    <Field label="Assign to" :error="errors.assignedTo">
      <select v-model="form.assignedTo" name="assignedTo" class="item-select">
        <option value="">Unassigned</option>
        <option v-for="assignee in assignees" :key="assignee.username" :value="assignee.username">
          {{ [assignee.name, assignee.surname].filter(Boolean).join(' ') || assignee.username }}
        </option>
      </select>
    </Field>

    <Field label="Description" :error="errors.description">
      <textarea
        v-model="form.description"
        name="description"
        rows="5"
        maxlength="5000"
        placeholder="Enter task details"
      />
    </Field>
  </FormModal>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { createTask, fetchAssignees } from '@/api'
import Field from '@/components/Field.vue'
import FormModal from '@/components/FormModal.vue'
import Notice from '@/components/Notice.vue'
import type { Assignee, TaskStatus } from '@/types'
import { useAction } from '@/useAction'

const props = defineProps<{ task?: { status?: TaskStatus } }>()
const emit = defineEmits<{ cancel: []; created: [] }>()
const form = reactive({
  title: '',
  status: (props.task?.status ?? '') as TaskStatus | '',
  assignedTo: '',
  description: ''
})

const { busy, errors, run } = useAction()

// новая задача всегда создаётся в READY_FOR_DEVELOPMENT
const status = computed<TaskStatus>(() => form.status || 'READY_FOR_DEVELOPMENT')
const assignees = ref<Assignee[]>([])

// исполнители зависят от статуса: при его смене список и выбор обновляются
watch(
  status,
  async (value) => {
    await run(async () => {
      assignees.value = await fetchAssignees(value)
    })
    if (!assignees.value.some((assignee) => assignee.username === form.assignedTo)) form.assignedTo = ''
  },
  { immediate: true }
)

const submit = () =>
  run(async () => {
    if (!form.title.trim()) {
      errors.value = { title: 'Title is required' }
      return
    }
    await createTask({
      title: form.title.trim(),
      description: form.description.trim() || undefined,
      assignedTo: form.assignedTo || undefined
    })
    emit('created')
  })
</script>
