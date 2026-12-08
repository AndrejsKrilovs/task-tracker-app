import axios from 'axios'
import { useUserStore } from '@/assets/store'
import type {
  LoginRequest,
  ProfileRequest,
  RegistrationRequest,
  Task,
  TaskList,
  TaskRequest,
  TaskStatus,
  User,
  UserRole
} from '@/assets/types'

export const http = axios.create({
  withCredentials: true,
  // dev: Vite (5173) ходит на Quarkus (8080), CORS для этого настроен; prod: тот же origin
  baseURL:
    import.meta.env.VITE_API_BASE_URL ??
    (import.meta.env.DEV ? 'http://localhost:8080/api/v1/task-tracker' : '/api/v1/task-tracker')
})

// 401 от этих запросов не означает «сессия истекла»: логин с неверным паролем (форма сама покажет ошибку),
// /users/me обрабатывает вызывающий код (роутер), иначе получим двойную обработку и циклы редиректа.
const SESSION_EXEMPT_URLS = ['/users/login', '/users/me']

export const isSessionExempt = (url: string | undefined) =>
  url !== undefined && SESSION_EXEMPT_URLS.some((exempt) => url.split('?')[0]?.endsWith(exempt))

// Сессия истекла (cookie с JWT пропал или недействителен): сбрасываем состояние и уходим на вход.
// Роутер подключается лениво: иначе круговая зависимость router -> views -> api.
http.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401 && !isSessionExempt(error.config?.url)) {
      const userStore = useUserStore()
      if (userStore.isAuthenticated) {
        userStore.clearUser()
        const { router } = await import('@/router')
        await router.push('/login')
      }
    }
    return Promise.reject(error)
  }
)

export const login = async (request: LoginRequest) => (await http.post<User>('/users/login', request)).data

export const register = async (request: RegistrationRequest) => (await http.post<User>('/users/register', request)).data

export const updateProfile = async (request: ProfileRequest) => (await http.put<User>('/users/profile', request)).data

export const fetchMe = async () => (await http.get<User>('/users/me')).data

export const logout = () => http.get('/users/logout')

export const fetchStatuses = async () => (await http.get<{ statuses: TaskStatus[] }>('/tasks/statuses')).data.statuses

export const fetchStatusesToChange = async (previous: TaskStatus) =>
  (await http.get<{ statuses: TaskStatus[] }>(`/tasks/statusesToChange/${previous}`)).data.statuses

export const fetchTasks = async (status: TaskStatus, offset: number, limit: number) =>
  (await http.get<TaskList>(`/tasks/${status}`, { params: { offset, limit } })).data

export const fetchAvailableUsers = async (taskStatus?: TaskStatus) =>
  (await http.get<{ users: User[] }>('/tasks/availableUsersToTask', { params: { taskStatus } })).data.users

export const createTask = async (request: TaskRequest) => (await http.post<Task>('/tasks/create', request)).data

export const updateTask = async (request: TaskRequest) => (await http.put<Task>('/tasks/update', request)).data

export const fetchUsers = async () => (await http.get<{ users: User[] }>('/users')).data.users

export const updateUserRole = async (username: string, role: UserRole) =>
  (await http.put<User>(`/users/${encodeURIComponent(username)}/role`, { role })).data
