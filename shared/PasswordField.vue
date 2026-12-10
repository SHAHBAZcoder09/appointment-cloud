<template>
  <div class="password-field">
    <input
      v-bind="$attrs"
      :value="modelValue"
      :type="visible ? 'text' : 'password'"
      @input="$emit('update:modelValue', $event.target.value)"
    />
    <button
      type="button"
      class="password-eye"
      :aria-label="visible ? 'Hide password' : 'Show password'"
      :title="visible ? 'Hide password' : 'Show password'"
      @pointerdown.prevent="toggle"
      @click="onClick"
    >
      <svg v-if="!visible" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M3 3l18 18" />
        <path d="M10.6 10.7a2 2 0 0 0 2.7 2.7" />
        <path d="M9.4 5.2A10.7 10.7 0 0 1 12 5c5.5 0 9 7 9 7a15.6 15.6 0 0 1-3.2 4.1" />
        <path d="M6.3 6.4C4.2 7.8 3 10.1 3 12c0 0 3.5 7 9 7a10.8 10.8 0 0 0 4.8-1.1" />
      </svg>
      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <path d="M2.5 12S6 5 12 5s9.5 7 9.5 7S18 19 12 19 2.5 12 2.5 12z" />
        <circle cx="12" cy="12" r="3" />
      </svg>
    </button>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineOptions({ inheritAttrs: false })
defineProps({
  modelValue: { type: String, default: '' }
})
defineEmits(['update:modelValue'])
const visible = ref(false)

function toggle() {
  visible.value = !visible.value
}

// pointerdown handles mouse/touch; click with detail 0 is keyboard activation
function onClick(event) {
  if (event.detail === 0) toggle()
}
</script>

<style scoped>
.password-field {
  position: relative;
  width: 100%;
}
.password-field input {
  width: 100%;
  padding-right: 50px;
}
.password-eye {
  position: absolute;
  top: 50%;
  right: 2px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  padding: 0;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: rgba(255, 255, 255, 0.62);
  cursor: pointer;
  transform: translateY(-50%);
  transition: color 0.18s ease, background 0.18s ease;
}
.password-eye:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}
.password-eye:focus-visible {
  outline: 2px solid #ffffff;
  outline-offset: 2px;
  box-shadow: 0 0 0 4px rgba(232, 108, 44, 0.50);
}
.password-eye svg {
  width: 18px;
  height: 18px;
}
</style>
