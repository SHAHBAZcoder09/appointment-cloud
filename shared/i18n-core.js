import { ref } from 'vue'

// Shared translation engine for the patient and admin apps.
// Each app passes its own dictionary and only keeps the wording.
export function createI18n({ dict, patterns = [], messages = {}, inlineKeys = [], storageKey, defaultLang = 'en' }) {
  const fromUrl = (() => {
    try {
      return new URLSearchParams(window.location.search).get('lang')
    } catch {
      return null
    }
  })()
  if (fromUrl === 'en' || fromUrl === 'zh') localStorage.setItem(storageKey, fromUrl)
  const lang = ref(fromUrl === 'en' || fromUrl === 'zh' ? fromUrl : localStorage.getItem(storageKey) || defaultLang)
  const keys = [...inlineKeys, ...Object.keys(messages)].sort((a, b) => b.length - a.length)

  const nodeState = new WeakMap()
  const placeholderState = new WeakMap()
  let observer = null
  let observedRoot = null

  function applyInline(text) {
    let out = text
    for (const fragment of keys) {
      if (!out.includes(fragment)) continue
      out = out.split(fragment).join(messages[fragment] || dict[fragment])
    }
    return out
  }

  function translateLine(text) {
    const key = text.trim()
    if (!key) return text

    const exact = dict[key]
    if (exact) return applyInline(text.replace(key, () => exact))

    for (const [re, replacement] of patterns) {
      if (re.test(key)) return applyInline(text.replace(key, () => key.replace(re, replacement)))
    }

    return applyInline(text)
  }

  function translateText(text) {
    if (!text.includes('\n')) return translateLine(text)
    return text
      .split('\n')
      .map((line) => {
        const m = line.match(/^(\s*)(\[[^\]]*\]\s*)?(.*)$/)
        return m[1] + (m[2] || '') + translateLine(m[3])
      })
      .join('\n')
  }

  function words(phrase) {
    const value = lang.value === 'zh' ? dict[phrase] || phrase : phrase
    return value.split(' ')
  }

  function translateTree(root) {
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT)
    let node
    while ((node = walker.nextNode())) {
      const parent = node.parentElement
      if (!parent) continue
      const tag = parent.tagName
      if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'NOSCRIPT') continue

      let state = nodeState.get(node)
      if (!state) {
        state = { orig: node.nodeValue, applied: node.nodeValue }
        nodeState.set(node, state)
      } else if (node.nodeValue !== state.applied) {
        state.orig = node.nodeValue
        state.applied = node.nodeValue
      }

      const next = lang.value === 'zh' ? translateText(state.orig) : state.orig
      if (next !== node.nodeValue) node.nodeValue = next
      state.applied = next
    }

    root.querySelectorAll('input[placeholder], textarea[placeholder]').forEach((el) => {
      let state = placeholderState.get(el)
      if (!state) {
        state = { orig: el.placeholder, applied: el.placeholder }
        placeholderState.set(el, state)
      } else if (el.placeholder !== state.applied) {
        state.orig = el.placeholder
        state.applied = el.placeholder
      }
      const next = lang.value === 'zh' ? translateText(state.orig) : state.orig
      if (el.placeholder !== next) el.placeholder = next
      state.applied = next
    })
  }

  function applyTranslation(root = document.getElementById('app')) {
    if (!root) return
    if (document.documentElement) {
      document.documentElement.lang = lang.value === 'zh' ? 'zh-CN' : 'en'
    }

    const wasObserving = observer !== null
    if (wasObserving) observer.disconnect()
    try {
      translateTree(root)
    } finally {
      if (wasObserving) {
        observer.takeRecords()
        observer.observe(observedRoot, { childList: true, subtree: true, characterData: true })
      }
    }
  }

  function toggleLang() {
    lang.value = lang.value === 'en' ? 'zh' : 'en'
    localStorage.setItem(storageKey, lang.value)
    applyTranslation(document.getElementById('app'))
  }

  function initI18n() {
    const root = document.getElementById('app')
    if (!root) return
    if (observer) {
      observer.disconnect()
      observer = null
    }
    applyTranslation(root)
    observedRoot = root
    observer = new MutationObserver(() => {
      applyTranslation(root)
    })
    observer.observe(root, { childList: true, subtree: true, characterData: true })
  }

  return { lang, words, applyTranslation, toggleLang, initI18n }
}
