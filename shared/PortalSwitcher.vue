<template>
  <div class="ps" ref="wrap">
    <button
      ref="trigger"
      type="button"
      class="ps-trigger"
      :class="{ open }"
      :aria-expanded="open ? 'true' : 'false'"
      aria-haspopup="menu"
      @click="toggle"
    >
      <svg class="ps-grid" viewBox="0 0 16 16" width="13" height="13" aria-hidden="true">
        <rect x="1.5" y="1.5" width="5.5" height="5.5" rx="1.4" fill="currentColor" />
        <rect x="9" y="1.5" width="5.5" height="5.5" rx="1.4" fill="currentColor" opacity="0.55" />
        <rect x="1.5" y="9" width="5.5" height="5.5" rx="1.4" fill="currentColor" opacity="0.55" />
        <rect x="9" y="9" width="5.5" height="5.5" rx="1.4" fill="currentColor" />
      </svg>
      <span>{{ label }}</span>
      <svg class="ps-chev" viewBox="0 0 12 12" width="11" height="11" aria-hidden="true">
        <path d="M2.5 4.5 6 8l3.5-3.5" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </button>

    <Transition name="ps-pop">
      <div v-if="open" class="ps-menu" role="menu" :aria-label="label" @keydown.esc.stop.prevent="close(true)">
        <button
          v-for="p in portals"
          :key="p.key"
          ref="items"
          type="button"
          role="menuitem"
          class="ps-item"
          :class="{ current: p.key === current }"
          :aria-current="p.key === current ? 'page' : undefined"
          @click="go(p)"
        >
          <span class="ps-meta">
            <span class="ps-name">{{ p.name[lang] || p.name.en }}</span>
            <span class="ps-port">localhost:{{ p.port }}</span>
          </span>
          <svg v-if="p.key === current" class="ps-check" viewBox="0 0 14 14" width="14" height="14" aria-hidden="true">
            <path d="M2.5 7.5 5.6 10.5 11.5 3.8" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <svg v-else class="ps-arrow" viewBox="0 0 14 14" width="12" height="12" aria-hidden="true">
            <path d="M4 10 10 4M5 4h5v5" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </button>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

const props = defineProps({
  current: { type: String, default: '' },
  lang: { type: String, default: 'en' }
})

const portals = [
  { key: 'patient', port: 5173, name: { en: 'Patient Portal', zh: '患者门户' } },
  { key: 'admin', port: 5174, name: { en: 'Admin Console', zh: '管理后台' } },
  { key: 'doctor', port: 5175, name: { en: 'Doctor Portal', zh: '医生门户' } },
  { key: 'pharmacist', port: 5176, name: { en: 'Pharmacist Portal', zh: '药剂师门户' } }
]

const open = ref(false)
const wrap = ref(null)
const trigger = ref(null)
const items = ref([])
const label = computed(() => (props.lang === 'zh' ? '切换门户' : 'Portals'))

function toggle() {
  open.value = !open.value
  if (open.value) nextTick(() => items.value[0]?.focus())
}

function close(refocus = false) {
  open.value = false
  if (refocus) trigger.value?.focus()
}

function go(p) {
  if (p.key === props.current) {
    close(true)
    return
  }
  open.value = false
  window.location.href = `http://localhost:${p.port}/?lang=${props.lang === 'zh' ? 'zh' : 'en'}`
}

function onDocPointer(e) {
  if (open.value && wrap.value && !wrap.value.contains(e.target)) close()
}
function onDocKey(e) {
  if (e.key === 'Escape' && open.value) close(true)
}

onMounted(() => {
  document.addEventListener('pointerdown', onDocPointer)
  document.addEventListener('keydown', onDocKey)
})
onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', onDocPointer)
  document.removeEventListener('keydown', onDocKey)
})
</script>

<style scoped>
.ps { position: relative; display: inline-flex; }

.ps-trigger {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 30px;
  padding: 0 11px;
  border-radius: 999px;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.12);
  color: #e4e4e7;
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease, border-color 0.18s ease, transform 0.14s ease;
}
.ps-trigger:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
  transform: translateY(-1px);
}
.ps-trigger:active { transform: scale(0.97); }
.ps-trigger.open {
  background: rgba(255, 255, 255, 0.22);
  border-color: rgba(255, 255, 255, 0.28);
  color: #ffffff;
}
.ps-trigger:focus-visible { outline: 2px solid #ffffff; outline-offset: 2px; box-shadow: 0 0 0 4px rgba(232, 108, 44, 0.50); }

.ps-chev { transition: transform 0.22s cubic-bezier(0.22, 1, 0.36, 1); }
.ps-trigger.open .ps-chev { transform: rotate(180deg); }
.ps-grid { opacity: 0.9; }

.ps-menu {
  position: absolute;
  top: calc(100% + 9px);
  right: 0;
  z-index: 60;
  width: 258px;
  padding: 6px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: linear-gradient(150deg, rgba(46, 40, 36, 0.97) 0%, rgba(16, 15, 14, 0.98) 100%);
  backdrop-filter: blur(26px) saturate(160%);
  -webkit-backdrop-filter: blur(26px) saturate(160%);
  box-shadow: 0 22px 54px rgba(0, 0, 0, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.12);
  transform-origin: top right;
}

.ps-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 9px 11px;
  border: 0;
  border-radius: 11px;
  background: transparent;
  color: #e4e4e7;
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  transition: background 0.15s ease;
}
.ps-item:hover { background: rgba(255, 255, 255, 0.09); }
.ps-item:focus-visible { outline: 2px solid rgba(255, 255, 255, 0.5); outline-offset: -2px; }
.ps-item.current { background: rgba(232, 108, 44, 0.16); }

.ps-meta { display: flex; flex-direction: column; gap: 2px; min-width: 0; flex: 1; }
.ps-name { font-size: 12.5px; font-weight: 500; line-height: 1.2; color: #f4f4f5; }
.ps-port {
  font-size: 10.5px;
  line-height: 1.2;
  color: rgba(255, 255, 255, 0.48);
  font-variant-numeric: tabular-nums;
}
.ps-check { color: #f08a4b; flex: none; }
.ps-arrow { color: rgba(255, 255, 255, 0.35); flex: none; transition: color 0.15s ease, transform 0.15s ease; }
.ps-item:hover .ps-arrow { color: rgba(255, 255, 255, 0.8); transform: translate(1px, -1px); }

.ps-pop-enter-active { transition: opacity 0.18s ease, transform 0.18s cubic-bezier(0.22, 1, 0.36, 1); }
.ps-pop-leave-active { transition: opacity 0.13s ease, transform 0.13s ease; }
.ps-pop-enter-from, .ps-pop-leave-to { opacity: 0; transform: translateY(-6px) scale(0.97); }

@media (prefers-reduced-motion: reduce) {
  .ps-trigger, .ps-chev, .ps-arrow, .ps-pop-enter-active, .ps-pop-leave-active { transition: none; }
}
</style>
