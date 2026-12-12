import { ref, computed } from 'vue'

/**
 * Pointer parallax for the public hero panels.
 * Returns the panel ref, the two pointer handlers, and three depth styles.
 */
export function useParallax() {
  const heroRef = ref(null)
  const mx = ref(0)
  const my = ref(0)

  function onMouseMove(e) {
    if (!heroRef.value) return
    const rect = heroRef.value.getBoundingClientRect()
    mx.value = ((e.clientX - rect.left) / rect.width - 0.5) * 2
    my.value = ((e.clientY - rect.top) / rect.height - 0.5) * 2
  }

  function onMouseLeave() {
    mx.value = 0
    my.value = 0
  }

  const softStyle = computed(() => ({ transform: `translate3d(${mx.value * 6}px, ${my.value * 5}px, 0)` }))
  const mainStyle = computed(() => ({ transform: `translate3d(${mx.value * 12}px, ${my.value * 9}px, 0)` }))
  const deepStyle = computed(() => ({ transform: `translate3d(${mx.value * 16}px, ${my.value * 12}px, 0)` }))

  return { heroRef, onMouseMove, onMouseLeave, softStyle, mainStyle, deepStyle }
}
