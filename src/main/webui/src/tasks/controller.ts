import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { createTask, fetchAssignees, fetchTasks } from '@/api'
import { showNotice } from '@/notice'
import { currentUser } from '@/session'
import type { Assignee, Task, TaskStatus } from '@/types'
import { useAction } from '@/useAction'

const NEW_TASK_STATUS: TaskStatus = 'READY_FOR_DEVELOPMENT'

/** Состояние доски: открыта только одна панель, при входе - верхняя. */
export const useTaskBoard = () => {
  const creating = ref(false)
  const openStatus = ref<TaskStatus | null>(null)

  watch(
    () => currentUser.value?.availableStatuses[0],
    (first) => (openStatus.value = first ?? null),
    { immediate: true }
  )

  const toggle = (status: TaskStatus) => (openStatus.value = openStatus.value === status ? null : status)

  const openModal = () => {
    creating.value = true
    openStatus.value = null
  }

  // новая задача всегда в READY_FOR_DEVELOPMENT: раскрываем эту панель, она перечитает список
  const onCreated = () => {
    creating.value = false
    openStatus.value = currentUser.value?.availableStatuses.includes(NEW_TASK_STATUS) ? NEW_TASK_STATUS : null
    showNotice('Task created')
  }

  return { user: currentUser, creating, openStatus, toggle, openModal, onCreated }
}

const readPageSize = () =>
  Number.parseInt(getComputedStyle(document.documentElement).getPropertyValue('--cards-per-page')) || 5

/** Страница задач статуса: читается при раскрытии панели, размер зависит от ширины окна. */
export const useTaskPage = (props: { status: TaskStatus; open: boolean }) => {
  const pageSize = ref(readPageSize())
  const page = ref(1)
  const tasks = ref<Task[]>([])
  const total = ref(0)
  const { busy, errors, run } = useAction()

  const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

  const load = () =>
    run(async () => {
      const result = await fetchTasks(props.status, (page.value - 1) * pageSize.value, pageSize.value)
      tasks.value = result.tasks
      total.value = result.tasksCount
    })

  watch(
    () => props.open,
    (open) => {
      if (open) return load()
      tasks.value = []
      page.value = 1
    },
    { immediate: true }
  )

  watch(page, () => props.open && load())

  // при смене размера страницы возвращаемся на первую
  const onResize = () => {
    const size = readPageSize()
    if (size === pageSize.value) return
    pageSize.value = size
    if (!props.open) return
    if (page.value === 1) load()
    else page.value = 1
  }

  onMounted(() => window.addEventListener('resize', onResize))
  onUnmounted(() => window.removeEventListener('resize', onResize))

  return { tasks, page, totalPages, busy, errors }
}

export const assigneeLabel = (assignee: Assignee) =>
  [assignee.name, assignee.surname].filter(Boolean).join(' ') || assignee.username

/** Форма новой задачи: исполнители зависят от статуса. */
export const useTaskForm = (initialStatus: TaskStatus | undefined, onCreated: () => void) => {
  const form = reactive({
    title: '',
    status: (initialStatus ?? '') as TaskStatus | '',
    assignedTo: '',
    description: ''
  })
  const assignees = ref<Assignee[]>([])
  const { busy, errors, run } = useAction()

  const status = computed<TaskStatus>(() => form.status || NEW_TASK_STATUS)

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
      onCreated()
    })

  return { form, assignees, busy, errors, submit }
}
