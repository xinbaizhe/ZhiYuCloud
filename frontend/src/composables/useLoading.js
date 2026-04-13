import { ref, reactive, isRef, isReactive } from 'vue'

/**
 * Loading state composable
 * @param {Object} options - Configuration options
 * @param {boolean} options.immediate - Start with loading true
 * @param {Function} options.handler - Async function to execute
 * @param {Function} options.onSuccess - Success callback
 * @param {Function} options.onError - Error callback
 */
export function useLoading(options = {}) {
  const {
    immediate = false,
    handler = null,
    onSuccess = null,
    onError = null
  } = options

  const loading = ref(immediate)
  const error = ref(null)
  const data = ref(null)

  /**
   * Execute an async operation with loading state
   * @param {Function} asyncHandler - The async function to execute
   * @returns {Promise<any>} - The result of the async operation
   */
  async function execute(asyncHandler) {
    const fn = asyncHandler || handler
    if (!fn) {
      console.warn('useLoading: No handler provided')
      return null
    }

    loading.value = true
    error.value = null

    try {
      const result = await fn()
      data.value = result

      if (onSuccess) {
        onSuccess(result)
      }

      return result
    } catch (e) {
      error.value = e

      if (onError) {
        onError(e)
      }

      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * Reset loading state
   */
  function reset() {
    loading.value = false
    error.value = null
    data.value = null
  }

  /**
   * Set loading state manually
   * @param {boolean} value - Loading state
   */
  function setLoading(value) {
    loading.value = value
  }

  return {
    loading,
    error,
    data,
    execute,
    reset,
    setLoading
  }
}

/**
 * Create multiple loading states for parallel operations
 * @param {Object} handlers - Object with handler functions
 * @returns {Object} - Loading states and execute function
 */
export function useLoadingMultiple(handlers) {
  const loadingStates = reactive({})
  const results = reactive({})
  const errors = reactive({})

  Object.keys(handlers).forEach(key => {
    loadingStates[key] = ref(false)
    errors[key] = ref(null)
  })

  async function executeAll() {
    const keys = Object.keys(handlers)

    // Set all to loading
    keys.forEach(key => {
      loadingStates[key].value = true
      errors[key].value = null
    })

    // Execute all handlers in parallel
    const promises = keys.map(async (key) => {
      try {
        const result = await handlers[key]()
        results[key] = result
        return result
      } catch (e) {
        errors[key].value = e
        throw e
      } finally {
        loadingStates[key].value = false
      }
    })

    await Promise.allSettled(promises)
  }

  async function execute(key) {
    if (!handlers[key]) {
      console.warn(`useLoadingMultiple: No handler for key "${key}"`)
      return null
    }

    loadingStates[key].value = true
    errors[key].value = null

    try {
      const result = await handlers[key]()
      results[key] = result
      return result
    } catch (e) {
      errors[key].value = e
      throw e
    } finally {
      loadingStates[key].value = false
    }
  }

  return {
    loadingStates,
    results,
    errors,
    executeAll,
    execute
  }
}

export default useLoading
