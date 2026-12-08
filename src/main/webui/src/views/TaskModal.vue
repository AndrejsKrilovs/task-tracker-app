<template>
  <Teleport to="body">
    <div class="modal-overlay">
      <div class="submit-task-form">
        <h2 class="form-title">Submit task</h2>

        <form class="form-content" @submit.prevent="handleSubmit">
          <div class="form-group">
            <label for="title">Title</label>
            <input
              id="title"
              v-model="form.title"
              type="text"
              :disabled="!canAddUpdateTask"
              placeholder="Enter task title"
            />
            <p v-if="fieldError.title" class="field-error">
              {{ fieldError.title }}
            </p>
          </div>

          <div class="form-group">
            <label for="assign_to">Assign to</label>
            <select id="assign_to" v-model="form.assignTo" class="item-select">
              <option value="">Unassigned</option>
              <option
                v-for="availableUser in availableUsersFromApi"
                :key="availableUser.username"
                :value="availableUser.username"
              >
                {{
                  availableUser.name && availableUser.surname
                    ? availableUser.name + ' ' + availableUser.surname
                    : availableUser.username
                }}
              </option>
            </select>
          </div>

          <div v-if="props.task.status" class="form-group">
            <label for="status">Status</label>
            <select id="status" v-model="form.status" class="item-select">
              <option v-for="status in taskStatusesFromApi" :key="status" :value="status">
                {{ status }}
              </option>
            </select>
          </div>

          <div class="form-group">
            <label for="description">Description</label>
            <textarea
              id="description"
              v-model="form.description"
              rows="5"
              :disabled="!canAddUpdateTask"
              placeholder="Enter task details"
            />
          </div>

          <p v-if="fieldError.error" class="field-error">
            {{ fieldError.error }}
          </p>

          <div class="btn-group">
            <button class="main-btn" type="submit">Submit Task</button>
            <button class="main-btn" type="button" @click="emit('cancel')">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { isAxiosError } from 'axios'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { createTask, fetchAvailableUsers, fetchStatusesToChange, updateTask } from '@/api/api'
import { useUserStore } from '@/assets/store'
import type { Task, TaskRequest, TaskStatus, User } from '@/assets/types'
import { useAction } from '@/useAction'

const emit = defineEmits<{ cancel: []; submitted: []; conflict: [] }>()
const props = defineProps<{ task: Partial<Task> }>()

const userStore = useUserStore()
const { errors: fieldError, run } = useAction()
const isUpdate = computed(() => !!props.task.id)

const canAddUpdateTask = computed(
  () => props.task.status !== 'COMPLETED' && (userStore.user?.userPermissions.includes('CAN_CREATE_TASK') ?? false)
)

const taskStatusesFromApi = ref<TaskStatus[]>([])
const availableUsersFromApi = ref<User[]>([])
const normalize = (value: string | undefined) => (value ?? '').trim()

const form = reactive({
  id: undefined as number | undefined,
  title: '',
  status: '' as TaskStatus | '',
  assignTo: '',
  description: ''
})

const fillFormFromTask = (task: Partial<Task>) => {
  fieldError.value = {}
  form.id = task.id
  form.title = task.title ?? ''
  form.status = task.status ?? ''
  form.assignTo = task.assignTo ?? ''
  form.description = task.description ?? ''
}

const loadAvailableUsers = async (status?: TaskStatus | '') => {
  try {
    availableUsersFromApi.value = await fetchAvailableUsers(status || undefined)

    if (form.assignTo && !availableUsersFromApi.value.some((user) => user.username === form.assignTo)) {
      form.assignTo = ''
    }
  } catch (error) {
    console.error('Failed to load available users', error)
  }
}

watch(() => props.task, fillFormFromTask, { immediate: true, deep: true })

watch(
  () => form.status,
  (newStatus, oldStatus) => {
    if (newStatus !== oldStatus) {
      void loadAvailableUsers(newStatus)
    }
  }
)

onMounted(async () => {
  await loadAvailableUsers(props.task.status)
  if (props.task.status) {
    taskStatusesFromApi.value = [props.task.status, ...(await fetchStatusesToChange(props.task.status))]
  }
})

const isUnchanged = () =>
  normalize(props.task.title) === normalize(form.title) &&
  normalize(props.task.status) === normalize(form.status) &&
  normalize(props.task.assignTo) === normalize(form.assignTo) &&
  normalize(props.task.description) === normalize(form.description)

// Автор задаётся только при создании; при обновлении возвращаем исходного автора без изменений
const buildPayload = (): TaskRequest => ({
  id: form.id,
  version: isUpdate.value ? props.task.version : undefined,
  title: normalize(form.title),
  description: normalize(form.description),
  assignTo: form.assignTo,
  status: isUpdate.value ? form.status || undefined : undefined,
  user: isUpdate.value ? props.task.user : userStore.user?.username
})

const handleSubmit = () => {
  if (isUpdate.value && isUnchanged()) {
    emit('cancel')
    return
  }

  void run(async () => {
    let task: Task
    try {
      task = await (isUpdate.value ? updateTask : createTask)(buildPayload())
    } catch (error) {
      // 409: версия задачи устарела (оптимистичная блокировка), кто-то успел изменить её раньше
      if (isUpdate.value && isAxiosError(error) && error.response?.status === 409) {
        fieldError.value = {
          error:
            'This task was changed by someone else. The task list has been reloaded - close this window and open the task again.'
        }
        emit('conflict')
        return
      }
      throw error
    }
    emit('submitted')
    alert(`Task '${task.title}' ${isUpdate.value ? 'updated' : 'created'}`)
    emit('cancel')
  })
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  z-index: 999;
  overflow-y: auto;
}

.submit-task-form {
  background: #fff;
  padding: 2rem;
  border-radius: 14px;
  width: 100%;
  max-width: 500px;
  max-height: calc(100dvh - 2rem);
  box-sizing: border-box;
  overflow-y: auto;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
}

.item-select {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}

.form-title {
  font-size: 1.6rem;
  font-weight: 600;
  margin-bottom: 1rem;
  text-align: center;
}

.form-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-weight: 500;
  margin-bottom: 0.4rem;
}

.form-group input,
.form-group textarea {
  padding: 0.6rem 0.75rem;
  border: 1px solid #cbd5e0;
  border-radius: 8px;
  font-size: 1rem;
  transition: 0.2s border-color;
}

.form-group input:focus,
.form-group textarea:focus,
.item-select:focus {
  outline: none;
  border-color: #4299e1;
  box-shadow: 0 0 0 2px rgba(66, 153, 225, 0.25);
}

.btn-group {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
}

.btn-group button {
  flex: 1;
  padding: 0.75rem;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  color: white;
  font-weight: 600;
  font-size: 1rem;
  transition: background 0.2s ease;
}

.btn-group button:hover {
  background-color: #3182ce;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 480px) {
  .submit-task-form {
    padding: 1.25rem;
    border-radius: 12px;
    max-width: 95%;
    max-height: calc(100dvh - 1.5rem);
  }

  .form-title {
    font-size: 1.35rem;
    margin-bottom: 0.8rem;
  }

  .form-group label {
    font-size: 0.9rem;
  }

  .form-group input,
  .form-group textarea,
  .item-select {
    font-size: 0.9rem;
    padding: 0.55rem;
  }

  .btn-group button {
    padding: 0.65rem;
    font-size: 0.95rem;
  }
}

@media (max-width: 768px) {
  .submit-task-form {
    padding: 1.6rem;
    max-width: 420px;
  }

  .form-title {
    font-size: 1.45rem;
  }
}

@media (min-width: 1440px) {
  .submit-task-form {
    max-width: 550px;
    padding: 2.2rem;
  }

  .form-title {
    font-size: 1.75rem;
  }
}
</style>
