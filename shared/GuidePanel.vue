<template>
  <div class="guide-panel">
    <div class="guide-head">
      <span class="icon-badge small"><AppIcon :name="icon" :size="17" /></span>
      <div>
        <span class="section-eyebrow">{{ eyebrow }}</span>
        <h3>{{ title }}</h3>
      </div>
    </div>
    <p v-if="text" class="guide-text">{{ text }}</p>
    <div class="guide-steps">
      <div v-for="(item, i) in items" :key="item.title || item" class="guide-step">
        <span class="guide-number">0{{ i + 1 }}</span>
        <div>
          <b>{{ item.title || item }}</b>
          <span v-if="item.text">{{ item.text }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import AppIcon from './AppIcon.vue'

defineProps({
  eyebrow: { type: String, default: 'Guide' },
  title: { type: String, required: true },
  text: { type: String, default: '' },
  icon: { type: String, default: 'book' },
  items: { type: Array, default: () => [] }
})
</script>

<style scoped>
.guide-panel {
  padding: 15px 16px;
  border-radius: 16px;
  background: rgba(10, 9, 8, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(22px);
  -webkit-backdrop-filter: blur(22px);
}
.guide-head { display: flex; align-items: flex-start; gap: 9px; }
.guide-head h3 { margin: 4px 0 0; font-size: 16px; letter-spacing: -0.02em; }
.guide-text { margin: 8px 0 0; color: rgba(255, 255, 255, 0.62); font-size: 11px; line-height: 1.6; }
.guide-steps { display: grid; gap: 6px; margin-top: 12px; }
.guide-step { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255, 255, 255, 0.04); }
.guide-number { flex: none; width: 22px; height: 22px; display: inline-flex; align-items: center; justify-content: center; border-radius: 7px; background: rgba(255, 106, 18, 0.12); color: #ff8a3d; font-size: 8.5px; font-weight: 700; }
.guide-step div { display: grid; gap: 1px; }
.guide-step b { font-size: 10.5px; }
.guide-step span:not(.guide-number) { color: rgba(255, 255, 255, 0.5); font-size: 9.5px; line-height: 1.45; }
</style>
