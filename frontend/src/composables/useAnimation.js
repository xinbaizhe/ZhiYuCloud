/**
 * 动画组合式函数
 * 提供统一的动画控制和交互反馈
 */
import { ref, onMounted, onUnmounted } from 'vue'

/**
 * 打字机效果
 * @param {string} text - 要显示的文字
 * @param {number} speed - 每字符间隔(ms)
 * @param {function} onComplete - 完成回调
 */
export function useTypewriter(text, speed = 50, onComplete) {
  const displayText = ref('')
  const isTyping = ref(false)
  let timeoutId = null

  function start() {
    if (!text.value) return
    isTyping.value = true
    displayText.value = ''
    let index = 0

    function type() {
      if (index < text.value.length) {
        displayText.value += text.value.charAt(index)
        index++
        timeoutId = setTimeout(type, speed)
      } else {
        isTyping.value = false
        onComplete?.()
      }
    }

    type()
  }

  function stop() {
    if (timeoutId) {
      clearTimeout(timeoutId)
      timeoutId = null
    }
    isTyping.value = false
  }

  function reset() {
    stop()
    displayText.value = ''
  }

  onUnmounted(stop)

  return {
    displayText,
    isTyping,
    start,
    stop,
    reset
  }
}

/**
 * 计数器动画
 * @param {number} from - 起始值
 * @param {number} to - 目标值
 * @param {number} duration - 动画时长(ms)
 */
export function useCountUp(from = 0, to = 0, duration = 1000) {
  const current = ref(from)
  const isAnimating = ref(false)
  let startTime = null
  let animationFrame = null

  function animate(timestamp) {
    if (!startTime) startTime = timestamp
    const progress = Math.min((timestamp - startTime) / duration, 1)

    // 使用 easeOutExpo 缓动
    const easeProgress = progress === 1 ? 1 : 1 - Math.pow(2, -10 * progress)
    current.value = Math.round(from + (to - from) * easeProgress)

    if (progress < 1) {
      animationFrame = requestAnimationFrame(animate)
    } else {
      isAnimating.value = false
    }
  }

  function start(fromVal, toVal) {
    if (animationFrame) {
      cancelAnimationFrame(animationFrame)
    }

    from = fromVal ?? from
    to = toVal ?? to
    current.value = from
    isAnimating.value = true
    startTime = null

    animationFrame = requestAnimationFrame(animate)
  }

  function stop() {
    if (animationFrame) {
      cancelAnimationFrame(animationFrame)
      animationFrame = null
    }
    isAnimating.value = false
  }

  onUnmounted(stop)

  return {
    current,
    isAnimating,
    start,
    stop
  }
}

/**
 * 鼠标轨迹效果
 */
export function useMouseTrail(elementRef) {
  const trail = ref([])
  const maxTrail = 10
  let animationFrame = null

  function handleMouseMove(e) {
    if (!elementRef.value?.contains(e.target)) return

    trail.value.push({
      x: e.clientX,
      y: e.clientY,
      opacity: 1
    })

    if (trail.value.length > maxTrail) {
      trail.value.shift()
    }

    // 淡出效果
    trail.value.forEach((point, i) => {
      point.opacity = (i + 1) / trail.value.length
    })
  }

  function clearTrail() {
    trail.value = []
  }

  onMounted(() => {
    document.addEventListener('mousemove', handleMouseMove)
  })

  onUnmounted(() => {
    document.removeEventListener('mousemove', handleMouseMove)
    if (animationFrame) {
      cancelAnimationFrame(animationFrame)
    }
  })

  return {
    trail,
    clearTrail
  }
}

/**
 * 页面加载进度
 */
export function usePageProgress() {
  const progress = ref(0)
  const isLoading = ref(false)
  let timeoutId = null

  function start(duration = 500) {
    isLoading.value = true
    progress.value = 0

    const startTime = Date.now()
    function update() {
      const elapsed = Date.now() - startTime
      progress.value = Math.min((elapsed / duration) * 100, 95)

      if (progress.value < 95) {
        timeoutId = requestAnimationFrame(update)
      }
    }

    timeoutId = requestAnimationFrame(update)
  }

  function complete() {
    progress.value = 100
    isLoading.value = false

    setTimeout(() => {
      progress.value = 0
    }, 300)
  }

  function fail() {
    progress.value = 0
    isLoading.value = false
  }

  onUnmounted(() => {
    if (timeoutId) {
      cancelAnimationFrame(timeoutId)
    }
  })

  return {
    progress,
    isLoading,
    start,
    complete,
    fail
  }
}

/**
 * 元素入场动画观察器
 */
export function useIntersectionAnimation(options = {}) {
  const isVisible = ref(false)
  const elementRef = ref(null)
  let observer = null

  const defaultOptions = {
    threshold: 0.1,
    rootMargin: '0px',
    triggerOnce: true,
    animation: 'fadeInUp'
  }

  const mergedOptions = { ...defaultOptions, ...options }

  onMounted(() => {
    if (!elementRef.value) return

    observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          isVisible.value = true

          if (mergedOptions.triggerOnce) {
            observer?.unobserve(entry.target)
          }
        } else if (!mergedOptions.triggerOnce) {
          isVisible.value = false
        }
      })
    }, {
      threshold: mergedOptions.threshold,
      rootMargin: mergedOptions.rootMargin
    })

    observer.observe(elementRef.value)
  })

  onUnmounted(() => {
    observer?.disconnect()
  })

  return {
    elementRef,
    isVisible
  }
}
