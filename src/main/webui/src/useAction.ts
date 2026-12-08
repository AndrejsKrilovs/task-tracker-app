import { isAxiosError } from 'axios'
import { ref } from 'vue'
import type { FieldErrors } from '@/assets/types'

interface ErrorBody {
  message?: string | Record<string, string>
}

/**
 * Любую ошибку приводит к виду {"поле": "сообщение"}.
 * Ошибки без поля (409, недоступный сервер) лежат под ключом "error".
 * Бэкенд отдаёт валидацию как {"message": {"createTask.request.title": "..."}}, поле - последний сегмент пути.
 */
export const errorsOf = (e: unknown): FieldErrors => {
  if (!isAxiosError<ErrorBody>(e) || !e.response) {
    return { error: 'Server is unavailable. Please try again later' }
  }

  const { status, data } = e.response
  const message = data?.message
  if (typeof message === 'string') return { error: message }
  if (message && typeof message === 'object') {
    return Object.fromEntries(Object.entries(message).map(([path, text]) => [path.split('.').at(-1) ?? path, text]))
  }
  return { error: `Server error (${status})` }
}

/**
 * Общий сценарий отправки формы: busy на время запроса и ошибки сервера по полям.
 * run сама ловит ошибки, поэтому вызывающему код не нужен try/catch.
 */
export const useAction = () => {
  const busy = ref(false)
  const errors = ref<FieldErrors>({})

  const run = async (action: () => Promise<void>) => {
    busy.value = true
    errors.value = {}
    try {
      await action()
    } catch (e) {
      errors.value = errorsOf(e)
    } finally {
      busy.value = false
    }
  }

  return { busy, errors, run }
}
