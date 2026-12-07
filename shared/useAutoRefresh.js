import { onBeforeUnmount, onMounted } from 'vue'

/**
 * Poll a data loader every 15s and when the tab becomes visible again.
 * Skips while the tab is hidden or while enabled() returns false.
 */
export function useAutoRefresh(refresh, options = {}) {
  const interval = options.interval ?? 15000
  const enabled = options.enabled ?? (() => true)
  let timer = null
  let running = false

  async function run() {
    if (running || document.hidden || !enabled()) return
    running = true
    try {
      await refresh()
    } catch {
      // Keep the current data on screen; the manual refresh shows errors.
    } finally {
      running = false
    }
  }

  function onVisible() {
    if (!document.hidden) run()
  }

  onMounted(() => {
    timer = setInterval(run, interval)
    document.addEventListener('visibilitychange', onVisible)
    window.addEventListener('focus', onVisible)
  })

  onBeforeUnmount(() => {
    if (timer) clearInterval(timer)
    timer = null
    document.removeEventListener('visibilitychange', onVisible)
    window.removeEventListener('focus', onVisible)
  })

  return { refreshNow: run }
}
