export type FieldKey = 'username' | 'password' | 'confirmPassword' | 'email' | 'name' | 'surname'

export interface FieldConfig {
  key: FieldKey
  label: string
  type?: 'text' | 'password' | 'email'
  autocomplete: string
  maxlength: number
}

export const registerFields: FieldConfig[] = [
  { key: 'username', label: 'Username', autocomplete: 'username', maxlength: 30 },
  { key: 'password', label: 'Password', type: 'password', autocomplete: 'new-password', maxlength: 10 },
  { key: 'confirmPassword', label: 'Confirm password', type: 'password', autocomplete: 'new-password', maxlength: 10 }
]
