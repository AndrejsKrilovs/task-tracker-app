import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { createTask, fetchAssignees, fetchTasks, updateTask } from '@/api'
import { showNotice } from '@/notice'
import { currentUser } from '@/session'
import { statusDescriptions } from '@/tasks/statuses'
import type { Assignee, Task, TaskStatus } from '@/types'
import { useAction } from '@/useAction'

const NEW_TASK_STATUS: TaskStatus = 'READY_FOR_DEVELOPMENT'

/** Состояние доски: открыта только одна панель, при входе - верхняя. */
export const useTaskBoard = () => {
  const creating = ref(false)
  const editing = ref<Task | null>(null)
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

  const edit = (task: Task) => {
    editing.value = task
    openStatus.value = null
  }

  const closeModal = () => {
    creating.value = false
    editing.value = null
  }

  // раскрываем панель статуса сохранённой задачи: она перечитает список
  const onSaved = (status: TaskStatus, title: string) => {
    const before = editing.value?.status
    const action = !before ? 'created' : before === status ? 'changed' : `moved to "${statusDescriptions[status]}"`
    showNotice(`Task "${title}" ${action}`)
    closeModal()
    openStatus.value = currentUser.value?.availableStatuses.includes(status) ? status : null
  }

  return { user: currentUser, creating, editing, openStatus, toggle, openModal, edit, closeModal, onSaved }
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
    if (page.value === 1) load().then()
    else page.value = 1
  }

  onMounted(() => window.addEventListener('resize', onResize))
  onUnmounted(() => window.removeEventListener('resize', onResize))

  return { tasks, page, totalPages, busy, errors }
}

/** Форма задачи (создание или правка): исполнители зависят от статуса. */
export const useTaskForm = (task: Task | undefined, onSaved: (status: TaskStatus, title: string) => void) => {
  const form = reactive({
    title: task?.title ?? '',
    status: (task?.status ?? '') as TaskStatus | '',
    assignedTo: task?.assignedTo?.username ?? '',
    description: task?.description ?? ''
  })
  const assignees = ref<Assignee[]>([])
  // статус можно оставить или перевести в один из следующих
  // из статуса без следующих (COMPLETED) задачу уже не меняют
  const locked = !!task && !task.nextStatuses?.length
  const statusOptions = task ? [task.status, ...(task.nextStatuses ?? [])] : []
  const { busy, errors, run } = useAction()

  // название меняют только роли, создающие задачи; описание и исполнителя - любая роль с доступом
  const canEditTitle = !!currentUser.value?.canCreateTask
  // текущий исполнитель остаётся в списке, даже если он больше не подходит по роли
  const options = computed(() => {
    const current = task?.assignedTo
    return current && !assignees.value.some((item) => item.username === current.username)
      ? [current, ...assignees.value]
      : assignees.value
  })

  const status = computed<TaskStatus>(() => form.status || NEW_TASK_STATUS)

  watch(
    status,
    async (value) => {
      await run(async () => {
        assignees.value = await fetchAssignees(value)
      })
      if (!options.value.some((assignee) => assignee.username === form.assignedTo)) form.assignedTo = ''
    },
    { immediate: true }
  )

  const submit = () =>
    run(async () => {
      if (locked) return
      if (canEditTitle && !form.title.trim()) {
        errors.value = { title: 'Title is required' }
        return
      }
      const content = {
        title: canEditTitle ? form.title.trim() : undefined,
        description: form.description.trim() || undefined,
        assignedTo: form.assignedTo || undefined
      }
      if (task)
        await updateTask(task.id, {
          ...content,
          currentStatus: task.status,
          version: task.version,
          status: status.value
        })
      else await createTask({ ...content, title: form.title.trim() })
      onSaved(status.value, form.title.trim())
    })

  return { form, options, statusOptions, canEditTitle, locked, busy, errors, submit }
}
