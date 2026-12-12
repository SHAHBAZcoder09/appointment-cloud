// Small scroll-reveal directive. It keeps the current design language and
// automatically turns itself off when the user prefers reduced motion.
export const reveal = {
  mounted(el, binding) {
    const reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches
    if (reduced || !('IntersectionObserver' in window)) {
      el.classList.add('reveal', 'is-visible')
      return
    }

    el.classList.add('reveal')
    if (binding.value && typeof binding.value.delay === 'number') {
      el.style.transitionDelay = `${binding.value.delay}ms`
    }

    const observer = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible')
            observer.unobserve(entry.target)
          }
        }
      },
      { threshold: 0.1, rootMargin: '0px 0px -8% 0px' }
    )
    observer.observe(el)
    el.__n4Reveal = observer
  },
  unmounted(el) {
    if (el.__n4Reveal) {
      el.__n4Reveal.disconnect()
      delete el.__n4Reveal
    }
  }
}
