import type { FormField } from '@/types'

export type FieldKey = 'username' | 'password' | 'confirmPassword' | 'email' | 'name' | 'surname'

export const registerFields: FormField<FieldKey>[] = [
  { key: 'username', label: 'Username', autocomplete: 'username', maxlength: 30 },
  { key: 'password', label: 'Password', type: 'password', autocomplete: 'new-password', maxlength: 72 },
  { key: 'confirmPassword', label: 'Confirm password', type: 'password', autocomplete: 'new-password', maxlength: 72 }
]
