import { shallowRef } from 'vue'

// 所有确认操作共用一个弹窗队列，取消保持 Promise 拒绝语义。
export const activeConfirmation = shallowRef(null)
const queue = []
export function confirmDialog(message, title = '操作确认', options = {}) {
  return new Promise((resolve, reject) => {
    queue.push({ message, title, options, resolve, reject })
    if (!activeConfirmation.value) activeConfirmation.value = queue.shift()
  })
}
export function settleConfirmation(confirmed) {
  const current = activeConfirmation.value
  if (!current) return
  activeConfirmation.value = null
  if (confirmed) current.resolve('confirm')
  else current.reject('cancel')
  queueMicrotask(() => { activeConfirmation.value = queue.shift() || null })
}
