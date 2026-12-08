/** Роль пользователя: значения enum UserRole на бэкенде. */
export type UserRole = 'PRODUCT_OWNER' | 'BUSINESS_ANALYST' | 'SCRUM_MASTER' | 'SOFTWARE_DEVELOPER' | 'QA_SPECIALIST'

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
