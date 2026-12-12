<template>
  <footer class="clinic-footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <div class="footer-logo"><AppIcon name="heart" :size="22" /></div>
        <h3>N4 Clinic</h3>
        <p>{{ clinic.tagline }} A course demo for a connected clinic workflow: booking, visits, prescriptions, pharmacy pickup, and clinic operations.</p>
        <span class="footer-demo">{{ roleLabel }} · sample content</span>
      </div>

      <div class="footer-col">
        <h4>Explore</h4>
        <a v-for="link in links" :key="link.href" :href="link.href">{{ link.label }}</a>
      </div>

      <div class="footer-col">
        <h4>Portals</h4>
        <a href="http://localhost:5173">Patient portal</a>
        <a href="http://localhost:5174">Admin console</a>
        <a href="http://localhost:5175">Doctor portal</a>
        <a href="http://localhost:5176">Pharmacy desk</a>
      </div>

      <div class="footer-col footer-contact">
        <h4>Visit &amp; contact</h4>
        <p><AppIcon name="map" :size="15" /> {{ clinic.address }}, {{ clinic.city }}</p>
        <p><AppIcon name="phone" :size="15" /> {{ clinic.phone }}</p>
        <p><AppIcon name="mail" :size="15" /> {{ clinic.email }}</p>
        <p><AppIcon name="clock" :size="15" /> Mon–Fri 08:00–20:00 · Sat 09:00–18:00</p>
        <p class="footer-emergency">{{ clinic.emergency }}</p>
      </div>
    </div>

    <div class="footer-bottom">
      <span>© 2026 N4 Clinic demo. Not medical advice.</span>
      <span>Vue 3 · Spring Boot · Nacos · Sentinel · Redis · TiDB</span>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'
import AppIcon from './AppIcon.vue'
import { clinic, publicNavLinks } from './clinicContent.js'

const props = defineProps({
  variant: { type: String, default: 'patient' }
})

const links = publicNavLinks
const roleLabel = computed(() => ({
  patient: 'Patient portal',
  admin: 'Admin console',
  doctor: 'Doctor portal',
  pharmacist: 'Pharmacy desk'
}[props.variant] || 'N4 Clinic demo'))
</script>

<style scoped>
.clinic-footer {
  position: relative;
  z-index: 2;
  margin-top: 34px;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
  background: linear-gradient(180deg, rgba(14, 12, 11, 0.38), rgba(9, 8, 7, 0.72));
  backdrop-filter: blur(28px) saturate(160%);
  -webkit-backdrop-filter: blur(28px) saturate(160%);
}
.footer-inner {
  width: min(92vw, 1520px);
  margin: 0 auto;
  padding: 36px 24px 28px;
  display: grid;
  grid-template-columns: 1.7fr 0.8fr 0.8fr 1.2fr;
  gap: 28px;
}
.footer-brand h3 {
  margin: 10px 0 8px;
  font-size: 20px;
  letter-spacing: -0.02em;
}
.footer-brand p {
  margin: 0;
  max-width: 36ch;
  color: rgba(255, 255, 255, 0.68);
  font-size: 12.5px;
  line-height: 1.7;
}
.footer-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  color: #fff;
  background: linear-gradient(145deg, rgba(255, 106, 18, 0.95), rgba(160, 64, 24, 0.95));
  box-shadow: 0 10px 24px rgba(255, 106, 18, 0.28), inset 0 1px 0 rgba(255, 255, 255, 0.35);
}
.footer-demo {
  display: inline-block;
  margin-top: 14px;
  padding: 4px 10px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.07);
  color: rgba(255, 255, 255, 0.72);
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}
.footer-col h4 {
  margin: 4px 0 12px;
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.58);
}
.footer-col a {
  display: block;
  width: fit-content;
  margin: 0 0 8px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 12.5px;
  text-decoration: none;
  transition: color 0.16s ease, transform 0.16s ease;
}
.footer-col a:hover {
  color: #ff8a3d;
  transform: translateX(2px);
}
.footer-contact p {
  display: flex;
  gap: 8px;
  align-items: flex-start;
  margin: 0 0 8px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
  line-height: 1.55;
}
.footer-contact p :deep(.app-icon) {
  margin-top: 1px;
  color: #ff8a3d;
}
.footer-emergency {
  margin-top: 12px !important;
  padding: 6px 8px;
  border-radius: 8px;
  background: rgba(255, 106, 18, 0.1);
  border: 1px solid rgba(255, 106, 18, 0.22);
  color: rgba(255, 220, 200, 0.88) !important;
  font-size: 10.5px !important;
}
.footer-bottom {
  width: min(92vw, 1520px);
  margin: 0 auto;
  padding: 14px 24px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 8px;
  color: rgba(255, 255, 255, 0.46);
  font-size: 10.5px;
}
@media (max-width: 1050px) {
  .footer-inner { grid-template-columns: 1.4fr 1fr 1fr; }
  .footer-contact { grid-column: 1 / -1; }
}
@media (max-width: 700px) {
  .footer-inner { grid-template-columns: 1fr 1fr; padding-top: 28px; }
  .footer-brand { grid-column: 1 / -1; }
  .footer-contact { grid-column: 1 / -1; }
}
</style>
