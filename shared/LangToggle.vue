<template>
  <button
    type="button"
    class="lt"
    :class="{ zh: lang === 'zh' }"
    :aria-label="lang === 'en' ? 'Switch to Chinese' : 'Switch to English'"
    :title="lang === 'en' ? 'Switch to Chinese' : 'Switch to English'"
    @click="$emit('toggle')"
  >
    <span class="lt-track">
      <span class="lt-knob" aria-hidden="true"></span>
      <span class="lt-opt" :class="{ on: lang === 'en' }">EN</span>
      <span class="lt-opt" :class="{ on: lang === 'zh' }">中文</span>
    </span>
  </button>
</template>

<script setup>
defineProps({
  lang: { type: String, default: 'en' }
})
defineEmits(['toggle'])
</script>

<style scoped>
.lt {
  display: inline-flex;
  border: 0;
  padding: 0;
  background: transparent;
  border-radius: 999px;
  cursor: pointer;
  font-family: inherit;
  transition: transform 0.16s cubic-bezier(0.22, 1, 0.36, 1);
}
.lt:hover { transform: translateY(-1px); }
.lt:active { transform: scale(0.96); }
.lt:focus-visible { outline: 2px solid #ffffff; outline-offset: 2px; box-shadow: 0 0 0 4px rgba(232, 108, 44, 0.50); }

.lt-track {
  position: relative;
  display: flex;
  align-items: center;
  width: 92px;
  height: 30px;
  padding: 3px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}
.lt:hover .lt-track {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.2);
}

.lt-knob {
  position: absolute;
  top: 3px;
  left: 3px;
  width: 43px;
  height: 24px;
  border-radius: 999px;
  background: linear-gradient(180deg, #ffffff 0%, #e8e8ec 100%);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.28), inset 0 1px 0 #ffffff;
  transition: transform 0.3s cubic-bezier(0.22, 1, 0.36, 1);
}
.lt.zh .lt-knob { transform: translateX(43px); }

.lt-opt {
  position: relative;
  z-index: 1;
  flex: 1;
  text-align: center;
  font-size: 11px;
  font-weight: 600;
  line-height: 1;
  letter-spacing: 0.01em;
  color: rgba(255, 255, 255, 0.66);
  user-select: none;
  transition: color 0.22s ease;
}
.lt-opt.on { color: #18181b; }

@media (prefers-reduced-motion: reduce) {
  .lt, .lt-knob, .lt-opt { transition: none; }
}
</style>
