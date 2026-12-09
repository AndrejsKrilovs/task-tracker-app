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
      <select v-model="form.assignedTo" name="assignedTo" class="item-select"></select>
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
import { reactive } from 'vue'
import { createTask } from '@/api'
import Field from '@/components/Field.vue'
import FormModal from '@/components/FormModal.vue'
import Notice from '@/components/Notice.vue'
import { useAction } from '@/useAction'

const props = defineProps<{ task?: { status?: string } }>()
const emit = defineEmits<{ cancel: []; created: [] }>()
const form = reactive({ title: '', status: props.task?.status ?? '', assignedTo: '', description: '' })

const { busy, errors, run } = useAction()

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
