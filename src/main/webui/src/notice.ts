import { ref } from 'vue'

/** Сообщение об успехе, общее для страниц: показывается в PageLayout и сама скрывается. */
export const notice = ref('')

let timer: ReturnType<typeof setTimeout> | undefined

export const showNotice = (text: string) => {
  notice.value = text
  clearTimeout(timer)
  timer = setTimeout(() => (notice.value = ''), 4000)
}
