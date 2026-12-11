/** Роль пользователя: значения enum UserRole на бэкенде. */
export type UserRole = 'PRODUCT_OWNER' | 'BUSINESS_ANALYST' | 'SCRUM_MASTER' | 'SOFTWARE_DEVELOPER' | 'QA_SPECIALIST'

/** Статус задачи: значения enum TaskStatus на бэкенде. */
export type TaskStatus =
  | 'READY_FOR_DEVELOPMENT'
  | 'IN_DEVELOPMENT'
  | 'CODE_REVIEW'
  | 'READY_FOR_TEST'
  | 'IN_TESTING'
  | 'REOPEN'
  | 'COMPLETED'

/** Тело POST /users/register. Длины совпадают с бэкендом. */
export interface RegistrationRequest {
  username: string
  password: string
  email?: string
  name?: string
  surname?: string
}

/** Ответ бэкенда: пользователь. role пуста, пока владелец продукта не назначит роль. */
export interface User {
  username: string
  email?: string
  role: UserRole | null
  name?: string
  surname?: string
  createdAt?: string
  lastLoginAt?: string
  /** Статусы задач, с которыми работает роль; пусто, пока роль не назначена. */
  availableStatuses: TaskStatus[]
  /** Роль видит и редактирует всех пользователей; остальные - только себя. */
  canManageUsers: boolean
  /** Роль создаёт задачи. */
  canCreateTask: boolean
}

/** Тело ошибки бэкенда (ExceptionResponse). message - строка или {"поле": "сообщение"} для валидации. */
export interface ExceptionResponse {
  status: string
  timestamp: string
  path: string
  message: string | Record<string, string>
}

/** Ошибки формы по полям: {"поле": "сообщение"}. Ошибки без поля лежат под ключом "error". */
export type FieldErrors = Record<string, string>

/** Описание поля формы: по нему рисуется разметка, чтобы не повторять её для каждого поля. */
export interface FormField<K extends string> {
  key: K
  label: string
  type?: 'text' | 'password' | 'email'
  autocomplete: string
  maxlength: number
}

export interface LoginRequest {
  username: string
  password: string
}

/** Тело PATCH /users/{username}: только изменённые поля, пустая строка очищает значение. */
export type UserUpdateRequest = Partial<Record<'role' | 'email' | 'name' | 'surname', string>>

/** Тело POST /tasks. */
export interface TaskCreateRequest {
  title: string
  description?: string
  assignedTo?: string
}

/** Тело PUT /tasks/{id}: пустые поля не меняются, title применяется только для ролей, создающих задачи. */
export interface TaskUpdateRequest {
  currentStatus: TaskStatus
  status: TaskStatus
  /** Версия задачи, которую прочитал клиент: изменённая другим пользователем задача отклоняется (409). */
  version: number
  title?: string
  description?: string
  assignedTo?: string
}

/** Пользователь, которого можно назначить исполнителем задачи. */
export interface Assignee {
  username: string
  name?: string
  surname?: string
}

/** Задача из списка. */
export interface Task {
  id: number
  title: string
  description?: string
  status: TaskStatus
  createdBy: string
  assignedTo?: Assignee
  createdAt?: string
  updatedAt?: string
  version: number
  nextStatuses?: TaskStatus[]
}

/** Страница задач статуса и общее число задач в нём. */
export interface TaskList {
  tasks: Task[]
  tasksCount: number
}
