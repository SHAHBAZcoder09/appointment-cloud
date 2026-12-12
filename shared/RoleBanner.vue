<template>
  <section id="overview" class="content-section" v-reveal>
    <div class="role-banner">
      <div>
        <span class="section-eyebrow">{{ role.eyebrow }}</span>
        <h2 class="role-title">{{ role.title }}</h2>
        <p class="section-text">{{ role.intro }}</p>
        <div class="role-actions">
          <a href="#signin" class="btn-orange">{{ role.primary }}</a>
          <a href="#services" class="btn-outline">{{ role.secondary }}</a>
        </div>
      </div>
      <div class="role-highlights">
        <div v-for="(item, i) in role.highlights" :key="item" class="highlight-row" :style="{ animationDelay: i * 60 + 'ms' }">
          <span class="highlight-check"><AppIcon name="check" :size="14" /></span>
          <span>{{ item }}</span>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import AppIcon from './AppIcon.vue'
import { roleContent } from './clinicContent.js'

const props = defineProps({
  variant: { type: String, default: 'patient' }
})

const role = computed(() => roleContent[props.variant] || roleContent.patient)
</script>

<style scoped>
.role-banner {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(280px, 0.65fr);
  gap: 24px;
  align-items: center;
  padding: 28px 30px;
  border-radius: 26px;
  background:
    linear-gradient(150deg, rgba(255, 255, 255, 0.13) 0%, rgba(255, 255, 255, 0.04) 48%, rgba(255, 106, 18, 0.08) 100%),
    rgba(10, 9, 8, 0.48);
  border: 1px solid rgba(255, 255, 255, 0.26);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.28);
  backdrop-filter: blur(34px) saturate(180%);
  -webkit-backdrop-filter: blur(34px) saturate(180%);
}
.role-title {
  margin: 10px 0 8px;
  font-size: clamp(27px, 3.2vw, 42px);
  line-height: 1.08;
  letter-spacing: -0.035em;
  font-weight: 600;
}
.role-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 18px;
}
.role-actions .btn-orange,
.role-actions .btn-outline { text-decoration: none; }
.role-highlights { display: grid; gap: 9px; }
.highlight-row {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 9px 11px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.13);
  color: rgba(255, 255, 255, 0.82);
  font-size: 12px;
  line-height: 1.45;
  animation: fadeUp 0.32s ease both;
}
.highlight-check {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex: none;
  border-radius: 50%;
  color: #18181b;
  background: #ff8a3d;
}
@media (max-width: 1050px) {
  .role-banner { grid-template-columns: 1fr; }
}
@media (max-width: 700px) {
  .role-banner { padding: 20px; }
}
</style>
