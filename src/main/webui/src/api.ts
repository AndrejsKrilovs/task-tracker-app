import axios from 'axios'
import type { RegistrationRequest, User } from '@/types'

// dev: Vite проксирует /api на Quarkus; prod: тот же origin
const http = axios.create({ baseURL: '/api/v1/task-tracker' })

export const register = async (request: RegistrationRequest) => (await http.post<User>('/users/register', request)).data
