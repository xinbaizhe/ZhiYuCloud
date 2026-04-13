import { ref, readonly } from 'vue'

// Global toast state
const toasts = ref([])
let toastId = 0

/**
 * Toast notification composable
 * @returns {Object} Toast API
 */
export function useToast() {
  /**
   * Add a new toast notification
   * @param {Object} options - Toast options
   * @param {string} options.type - Toast type: success, error, warning, info
   * @param {string} options.title - Optional title
   * @param {string} options.message - Toast message
   * @param {number} options.duration - Duration in ms (0 for persistent)
   */
  function addToast({ type = 'info', title = '', message, duration = 4000 }) {
    const id = ++toastId
    toasts.value.push({ id, type, title, message })

    if (duration > 0) {
      setTimeout(() => {
        removeToast(id)
      }, duration)
    }

    return id
  }

  /**
   * Remove a toast by id
   * @param {number} id - Toast id
   */
  function removeToast(id) {
    const index = toasts.value.findIndex(t => t.id === id)
    if (index > -1) {
      toasts.value.splice(index, 1)
    }
  }

  /**
   * Show a success toast
   * @param {string} message - Toast message
   * @param {string} title - Optional title
   */
  function success(message, title = '') {
    return addToast({ type: 'success', message, title })
  }

  /**
   * Show an error toast
   * @param {string} message - Toast message
   * @param {string} title - Optional title
   */
  function error(message, title = '') {
    return addToast({ type: 'error', message, title, duration: 6000 })
  }

  /**
   * Show a warning toast
   * @param {string} message - Toast message
   * @param {string} title - Optional title
   */
  function warning(message, title = '') {
    return addToast({ type: 'warning', message, title })
  }

  /**
   * Show an info toast
   * @param {string} message - Toast message
   * @param {string} title - Optional title
   */
  function info(message, title = '') {
    return addToast({ type: 'info', message, title })
  }

  /**
   * Clear all toasts
   */
  function clearAll() {
    toasts.value = []
  }

  return {
    toasts: readonly(toasts),
    addToast,
    removeToast,
    success,
    error,
    warning,
    info,
    clearAll
  }
}

/**
 * Promise-based toast for async operations
 */
export function toastPromise(promise, { successMsg = '操作成功', errorMsg = '操作失败' } = {}) {
  return promise
    .then((data) => {
      success(successMsg)
      return data
    })
    .catch((err) => {
      error(errorMsg + (err.message ? ': ' + err.message : ''))
      throw err
    })
}

export default useToast
