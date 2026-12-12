<template>
  <div class="section-head" :class="{ center: align === 'center', tight: tight }">
    <span v-if="eyebrow" class="section-eyebrow">{{ eyebrow }}</span>
    <h2 class="section-title">{{ title }}</h2>
    <p v-if="text" class="section-text">{{ text }}</p>
  </div>
</template>

<script setup>
defineProps({
  eyebrow: { type: String, default: '' },
  title: { type: String, required: true },
  text: { type: String, default: '' },
  align: { type: String, default: 'left' },
  tight: { type: Boolean, default: false }
})
</script>
