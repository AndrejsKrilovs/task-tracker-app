import axios from 'axios'
import type { LoginRequest, RegistrationRequest, User } from '@/types'

// dev: Vite проксирует /api на Quarkus; prod: тот же origin
export const http = axios.create({ baseURL: '/api/v1/task-tracker' })

export const register = async (request: RegistrationRequest) => (await http.post<User>('/users/register', request)).data

export const fetchMe = async () => (await http.get<User>('/users/me')).data

export const login = (request: LoginRequest) => http.post('/users/login', request)

export const logout = () => http.post('/users/logout')

export const fetchUsers = async () => (await http.get<User[]>('/users')).data
