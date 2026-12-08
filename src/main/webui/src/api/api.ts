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
} from '@/assets/types'

const http = axios.create({
  withCredentials: true,
  // dev: Vite (5173) ходит на Quarkus (8080), CORS для этого настроен; prod: тот же origin
  baseURL:
    import.meta.env.VITE_API_BASE_URL ??
    (import.meta.env.DEV ? 'http://localhost:8080/api/v1/task-tracker' : '/api/v1/task-tracker'),
})

// Сессия истекла (cookie с JWT пропал или недействителен): сбрасываем состояние и уходим на вход.
// Роутер подключается лениво: иначе круговая зависимость router -> views -> api.
http.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401) {
      const userStore = useUserStore()
      if (userStore.isAuthenticated) {
        userStore.clearUser()
        const { router } = await import('@/router')
        await router.push('/login')
      }
    }
    return Promise.reject(error)
  },
)

export const login = async (request: LoginRequest) => (await http.post<User>('/users/login', request)).data

export const register = async (request: RegistrationRequest) =>
  (await http.post<User>('/users/register', request)).data

export const updateProfile = async (request: ProfileRequest) => (await http.put<User>('/users/profile', request)).data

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
