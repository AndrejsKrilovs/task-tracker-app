import type { FormField } from '@/types'

export type LoginFieldKey = 'username' | 'password'

export const loginFields: FormField<LoginFieldKey>[] = [
  { key: 'username', label: 'Username', autocomplete: 'username', maxlength: 30 },
  { key: 'password', label: 'Password', type: 'password', autocomplete: 'current-password', maxlength: 10 }
]
