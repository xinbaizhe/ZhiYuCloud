import { onMounted, onUnmounted } from 'vue'

/**
 * Keyboard shortcuts composable
 * @param {Object} shortcuts - Map of keyboard shortcuts to handlers
 * @param {Object} options - Configuration options
 * @param {boolean} options.enabled - Enable/disable all shortcuts
 * @param {string} options.preventDefault - Prevent default browser behavior
 */
export function useKeyboard(shortcuts, options = {}) {
  const { enabled = true, preventDefault = true } = options

  function handleKeyDown(event) {
    if (!enabled) return

    // Don't trigger shortcuts when typing in input/textarea
    const tagName = event.target.tagName.toLowerCase()
    if (tagName === 'input' || tagName === 'textarea' || event.target.isContentEditable) {
      return
    }

    // Build key combination string
    const keys = []
    if (event.ctrlKey || event.metaKey) keys.push('ctrl')
    if (event.altKey) keys.push('alt')
    if (event.shiftKey) keys.push('shift')
    if (event.key && event.key !== 'Control' && event.key !== 'Alt' && event.key !== 'Shift' && event.key !== 'Meta') {
      keys.push(event.key.toLowerCase())
    }

    const combo = keys.join('+')

    // Check if this combo matches any shortcut
    const handler = shortcuts[combo]
    if (handler) {
      if (preventDefault) {
        event.preventDefault()
        event.stopPropagation()
      }
      handler(event)
    }
  }

  onMounted(() => {
    document.addEventListener('keydown', handleKeyDown)
  })

  onUnmounted(() => {
    document.removeEventListener('keydown', handleKeyDown)
  })
}

/**
 * Predefined keyboard shortcut combinations
 */
export const SHORTCUTS = {
  // Navigation
  'ctrl+1': 'Go to Dashboard',
  'ctrl+2': 'Go to Sentiment',
  'ctrl+3': 'Go to Alert',
  'ctrl+4': 'Go to Crawler',

  // Actions
  'ctrl+r': 'Refresh data',
  'ctrl+f': 'Focus search',
  'ctrl+n': 'New item',
  'ctrl+s': 'Save',
  'ctrl+e': 'Export',

  // General
  'ctrl+,': 'Open settings',
  'ctrl+/': 'Show help',
  'escape': 'Close dialog/Go back',
  '?': 'Show keyboard shortcuts'
}

/**
 * Format shortcut for display
 * @param {string} combo - Keyboard combination
 * @returns {string} Formatted shortcut
 */
export function formatShortcut(combo) {
  return combo
    .split('+')
    .map(key => {
      if (key === 'ctrl') return 'Ctrl'
      if (key === 'alt') return 'Alt'
      if (key === 'shift') return 'Shift'
      if (key === 'meta') return 'Cmd'
      if (key === 'escape') return 'Esc'
      if (key === ' ') return 'Space'
      return key.toUpperCase()
    })
    .join(' + ')
}

export default useKeyboard
