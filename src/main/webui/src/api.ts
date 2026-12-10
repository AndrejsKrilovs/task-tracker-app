import axios from 'axios'
import type {
  Assignee,
  LoginRequest,
  RegistrationRequest,
  TaskCreateRequest,
  TaskUpdateRequest,
  TaskList,
  TaskStatus,
  User,
  UserUpdateRequest
} from '@/types'

// dev: Vite проксирует /api на Quarkus; prod: тот же origin
export const http = axios.create({ baseURL: '/api/v1/task-tracker' })

export const register = async (request: RegistrationRequest) => (await http.post<User>('/users/register', request)).data

export const fetchMe = async () => (await http.get<User>('/users/me')).data

export const login = (request: LoginRequest) => http.post('/users/login', request)

export const logout = () => http.post('/users/logout')

export const fetchUsers = async () => (await http.get<User[]>('/users')).data

export const updateUser = (username: string, request: UserUpdateRequest) =>
  http.patch(`/users/${encodeURIComponent(username)}`, request)

export const deleteUser = (username: string) => http.delete(`/users/${encodeURIComponent(username)}`)

export const createTask = (request: TaskCreateRequest) => http.post('/tasks', request)

export const updateTask = (id: number, request: TaskUpdateRequest) => http.put(`/tasks/${id}`, request)

export const fetchAssignees = async (status: TaskStatus) =>
  (await http.get<Assignee[]>('/tasks/assignees', { params: { status } })).data

export const fetchTasks = async (status: TaskStatus, offset: number, limit: number) =>
  (await http.get<TaskList>('/tasks', { params: { status, offset, limit } })).data
