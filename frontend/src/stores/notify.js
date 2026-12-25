import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useNotifyStore = defineStore('notify', () => {
  const show = ref(false)
  const message = ref('')
  const color = ref('success')

  function trigger(msg, tone = 'success') {
    message.value = msg
    color.value = tone
    show.value = true
  }

  const success = (msg) => trigger(msg, 'success')
  const error = (err) => {
    const msg =
      typeof err === 'string'
        ? err
        : err?.response?.data?.message || err?.message || 'An unexpected error occurred'
    trigger(msg, 'error')
  }
  const info = (msg) => trigger(msg, 'info')

  return { show, message, color, success, error, info }
})
