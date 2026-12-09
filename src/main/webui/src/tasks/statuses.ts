import type { TaskStatus } from '@/types'

export const statusDescriptions: Record<TaskStatus, string> = {
  READY_FOR_DEVELOPMENT: 'Ready for development tasks',
  IN_DEVELOPMENT: 'Tasks in development progress',
  CODE_REVIEW: 'Waiting for code review approve',
  READY_FOR_TEST: 'Tasks ready for test',
  IN_TESTING: 'Tasks in testing',
  REOPEN: 'Reopened tasks',
  COMPLETED: 'Completed tasks'
}

export const statusColors: Record<TaskStatus, string> = {
  READY_FOR_DEVELOPMENT: '#edf2ff',
  IN_DEVELOPMENT: '#e6fffa',
  CODE_REVIEW: '#fff5f5',
  READY_FOR_TEST: '#faf089',
  IN_TESTING: '#f0fff4',
  REOPEN: '#fef2f2',
  COMPLETED: '#c6f6d5'
}
