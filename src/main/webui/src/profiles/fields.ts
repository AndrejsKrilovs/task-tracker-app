import type { FormField } from '@/types'

export type FieldKey = 'name' | 'surname' | 'email'

/** Поля формы редактирования; разметка рисуется по этому описанию. */
export const userFields: FormField<FieldKey>[] = [
  { key: 'name', label: 'Name', autocomplete: 'given-name', maxlength: 50 },
  { key: 'surname', label: 'Surname', autocomplete: 'family-name', maxlength: 50 },
  { key: 'email', label: 'Email', type: 'email', autocomplete: 'email', maxlength: 100 }
]
