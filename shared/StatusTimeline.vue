<template>
  <div class="status-timeline" :class="{ compact }">
    <div v-for="(step, i) in steps" :key="step" class="timeline-step" :class="{ done: i < current, active: i === current, bad: tone === 'bad' && i === current }">
      <span class="timeline-dot"><AppIcon v-if="i < current" name="check" :size="9" /><span v-else>{{ i + 1 }}</span></span>
      <span class="timeline-label">{{ step }}</span>
    </div>
  </div>
</template>

<script setup>
import AppIcon from './AppIcon.vue'

defineProps({
  steps: { type: Array, default: () => [] },
  current: { type: Number, default: 0 },
  tone: { type: String, default: 'ok' },
  compact: { type: Boolean, default: false }
})
</script>

<style scoped>
.status-timeline { display: flex; align-items: center; gap: 0; margin-top: 12px; }
.timeline-step { display: flex; align-items: center; gap: 5px; flex: 1; min-width: 0; }
.timeline-step:not(:last-child)::after { content: ''; flex: 1; height: 1px; margin: 0 5px; background: rgba(255, 255, 255, 0.12); }
.timeline-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex: none;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.48);
  font-size: 8px;
  font-weight: 700;
}
.timeline-step.done .timeline-dot { color: #18181b; background: #ff8a3d; border-color: #ff8a3d; }
.timeline-step.active .timeline-dot { color: #18181b; background: #fff; border-color: #fff; box-shadow: 0 0 0 3px rgba(255, 106, 18, 0.26); }
.timeline-step.bad .timeline-dot { background: #fecaca; border-color: #f87171; color: #7f1d1d; box-shadow: 0 0 0 3px rgba(248, 113, 113, 0.2); }
.timeline-label { color: rgba(255, 255, 255, 0.46); font-size: 8.5px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.timeline-step.done .timeline-label,
.timeline-step.active .timeline-label { color: rgba(255, 255, 255, 0.82); }
.status-timeline.compact .timeline-label { font-size: 8px; }
@media (max-width: 620px) {
  .timeline-label { display: none; }
  .timeline-step:not(:last-child)::after { margin: 0 3px; }
}
</style>
