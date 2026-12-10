/** Дата и время в локали браузера; пустое значение остаётся пустым. */
export const formatDate = (value?: string) => (value ? new Date(value).toLocaleString() : '')
