<template>
  <div class="summary-grid" :class="`cols-${columns}`">
    <div v-for="stat in stats" :key="stat.label" class="summary-card">
      <span class="summary-icon"><AppIcon :name="stat.icon || 'chart'" :size="18" /></span>
      <div>
        <b>{{ stat.value }}</b>
        <span>{{ stat.label }}</span>
        <small v-if="stat.note">{{ stat.note }}</small>
      </div>
    </div>
  </div>
</template>

<script setup>
import AppIcon from './AppIcon.vue'

defineProps({
  stats: { type: Array, default: () => [] },
  columns: { type: [Number, String], default: 4 }
})
</script>

<style scoped>
.summary-grid { display: grid; gap: 8px; }
.summary-grid.cols-2 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
.summary-grid.cols-3 { grid-template-columns: repeat(3, minmax(0, 1fr)); }
.summary-grid.cols-4 { grid-template-columns: repeat(4, minmax(0, 1fr)); }
.summary-card {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 11px 12px;
  border-radius: 13px;
  background: rgba(10, 9, 8, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}
.summary-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  flex: none;
  border-radius: 9px;
  color: #ff8a3d;
  background: rgba(255, 106, 18, 0.12);
  border: 1px solid rgba(255, 106, 18, 0.2);
}
.summary-card b { display: block; font-size: 19px; line-height: 1; letter-spacing: -0.03em; }
.summary-card span { display: block; margin-top: 4px; color: rgba(255, 255, 255, 0.7); font-size: 10px; font-weight: 600; }
.summary-card small { display: block; margin-top: 2px; color: rgba(255, 255, 255, 0.42); font-size: 9px; }
@media (max-width: 900px) {
  .summary-grid.cols-4 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .summary-grid.cols-3 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 560px) {
  .summary-grid.cols-4,
  .summary-grid.cols-3,
  .summary-grid.cols-2 { grid-template-columns: 1fr; }
}
</style>
