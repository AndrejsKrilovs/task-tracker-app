/** Статус задачи: значения enum TaskStatus на бэкенде. */
export type TaskStatus =
  | 'READY_FOR_DEVELOPMENT'
  | 'IN_DEVELOPMENT'
  | 'CODE_REVIEW'
  | 'READY_FOR_TEST'
  | 'IN_TESTING'
  | 'REOPEN'
  | 'COMPLETED'
  | 'UNKNOWN'

/** Роль пользователя: значения enum UserRole на бэкенде. */
export type UserRole =
  | 'PRODUCT_OWNER'
  | 'BUSINESS_ANALYST'
  | 'SCRUM_MASTER'
  | 'SOFTWARE_DEVELOPER'
  | 'QA_SPECIALIST'
  | 'UNKNOWN'

/** Права пользователя: значения enum UserPermissions на бэкенде. */
export type UserPermission = 'CAN_CREATE_TASK' | 'CAN_UPDATE_TASK' | 'CAN_REMOVE_TASK' | 'CAN_CHANGE_PROFILE_ROLE'

/** Ответ бэкенда: задача. user - автор задачи, assignTo - исполнитель. */
export interface Task {
  id: number
  title: string
  description?: string
  status?: TaskStatus
  createdAt?: string
  modifiedAt?: string
  user: string
  assignTo?: string
}

/** Ответ GET /tasks/{status}. */
export interface TaskList {
  tasks: Task[]
  tasksCount: number
}

/** Тело POST /tasks/create и PUT /tasks/update. */
export interface TaskRequest {
  id?: number
  title: string
  description: string
  status?: TaskStatus
  user?: string
  assignTo: string
}

/** Ответ бэкенда: пользователь. */
export interface User {
  username: string
  email?: string
  role: UserRole
  createdAt: string
  lastVisitAt?: string
  userPermissions: UserPermission[]
  name?: string
  surname?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegistrationRequest {
  username: string
  password: string
  email?: string
  role?: UserRole
}

export interface ProfileRequest {
  username: string
  name: string
  surname: string
  email?: string
  role?: UserRole
  password?: string
}

/** Ошибки формы по полям: {"поле": "сообщение"}. Ошибки без поля лежат под ключом "error". */
export type FieldErrors = Record<string, string>
