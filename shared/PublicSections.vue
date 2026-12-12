<template>
  <div class="public-sections">
    <section id="stats" class="content-section" v-reveal>
      <div class="stat-strip">
        <div v-for="stat in liveStats" :key="stat.label" class="stat-strip-card">
          <span class="stat-strip-icon"><AppIcon :name="stat.icon" :size="19" /></span>
          <div>
            <b>{{ stat.value }}</b>
            <span>{{ stat.label }}</span>
            <small>{{ stat.note }}</small>
          </div>
        </div>
      </div>
    </section>

    <section id="services" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Services & departments"
        title="Care for every day, not just the urgent days."
        text="Eight connected departments share one clinic record. Each card explains what the department handles and how the visit continues into prescriptions, pharmacy stock, and pickup."
      />
      <div class="section-grid cols-4 services-grid">
        <article v-for="service in services" :key="service.title" class="content-card service-card" v-reveal>
          <span class="icon-badge"><AppIcon :name="service.icon" :size="22" /></span>
          <h3>{{ service.title }}</h3>
          <p>{{ service.text }}</p>
          <ul class="mini-list">
            <li v-for="point in service.points" :key="point"><AppIcon name="check" :size="12" /> {{ point }}</li>
          </ul>
        </article>
      </div>
    </section>

    <section id="doctors" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Featured doctors"
        title="Specialists with a clear next step."
        text="These are sample profiles from the demo schedule. The live portal shows each doctor's next available dates, remaining quota, and fee before you book."
      />
      <div class="section-grid cols-3 doctors-grid">
        <article v-for="doctor in doctors" :key="doctor.name" class="content-card doctor-profile" v-reveal>
          <div class="doctor-top">
            <span class="doctor-avatar">{{ doctor.initials }}</span>
            <span class="doctor-dept">{{ doctor.department }}</span>
          </div>
          <h3>{{ doctor.name }}</h3>
          <p>{{ doctor.bio }}</p>
          <div class="doctor-foot">
            <span><AppIcon name="clock" :size="14" /> {{ doctor.availability }}</span>
            <a href="#signin">Book in the portal <AppIcon name="arrow" :size="13" /></a>
          </div>
        </article>
      </div>
    </section>

    <section id="how" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="How it works"
        title="From a free slot to a finished visit."
        text="The demo keeps the hand-offs visible: booking, the consultation, the prescription, and the pharmacy pickup. Every step writes to the same appointment record."
      />
      <div class="section-grid cols-4 steps-grid">
        <article v-for="(step, i) in howItWorks" :key="step.title" class="content-card step-card" v-reveal>
          <span class="step-number">0{{ i + 1 }}</span>
          <span class="icon-badge"><AppIcon :name="step.icon" :size="22" /></span>
          <h3>{{ step.title }}</h3>
          <p>{{ step.text }}</p>
        </article>
      </div>
    </section>

    <section id="trust" class="content-section" v-reveal>
      <div class="trust-panel">
        <div class="trust-copy">
          <SectionHeading
            eyebrow="Trust & security"
            title="A demo that respects the shape of real clinic data."
            text="N4 Clinic is a course project, not a production medical product. The security and resilience work is real: bounded sessions, role-based access, hashed passwords, audit events, service discovery, and rate limiting. The data is sample data."
            tight
          />
          <p class="trust-note"><AppIcon name="alert" :size="15" /> Do not enter real medical or personal information. The demo uses a shared course database and local-only ports.</p>
        </div>
        <div class="trust-grid">
          <div v-for="badge in trustBadges" :key="badge.title" class="trust-card">
            <span class="icon-badge small"><AppIcon :name="badge.icon" :size="18" /></span>
            <b>{{ badge.title }}</b>
            <span>{{ badge.text }}</span>
          </div>
        </div>
      </div>
    </section>

    <section id="tips" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Health notes"
        title="Small habits that make a clinic day easier."
        text="Short, general reminders for the demo. They are not personal medical advice; a clinician should answer questions about your own health."
      />
      <div class="section-grid cols-3 tips-grid">
        <article v-for="tip in healthTips" :key="tip.title" class="content-card tip-card" v-reveal>
          <span class="icon-badge small"><AppIcon :name="tip.icon" :size="18" /></span>
          <h3>{{ tip.title }}</h3>
          <p>{{ tip.text }}</p>
        </article>
      </div>
    </section>

    <section id="testimonials" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Sample feedback"
        title="What the demo is trying to feel like."
        text="These quotes are sample content for the course presentation, not real patient reviews. They describe the parts of the flow the portal is designed to make calmer."
      />
      <div class="section-grid cols-3 quotes-grid">
        <blockquote v-for="quote in testimonials" :key="quote.name" class="content-card quote-card" v-reveal>
          <div class="quote-stars" aria-hidden="true">
            <AppIcon name="star" :size="14" /><AppIcon name="star" :size="14" /><AppIcon name="star" :size="14" /><AppIcon name="star" :size="14" /><AppIcon name="star" :size="14" />
          </div>
          <p>“{{ quote.quote }}”</p>
          <footer>
            <span class="quote-avatar">{{ quote.name.slice(0, 1) }}</span>
            <span><b>{{ quote.name }}</b><small>{{ quote.role }}</small></span>
          </footer>
        </blockquote>
      </div>
    </section>

    <section id="notices" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Clinic notices"
        title="What is happening this week."
        text="A small notice board for booking, pharmacy hours, seasonal advice, and demo reminders."
      />
      <div class="section-grid cols-4 notices-grid">
        <article v-for="notice in notices" :key="notice.title" class="content-card notice-card" v-reveal>
          <span class="notice-tag">{{ notice.tag }}</span>
          <h3>{{ notice.title }}</h3>
          <p>{{ notice.text }}</p>
        </article>
      </div>
    </section>

    <section id="faq" class="content-section" v-reveal>
      <SectionHeading
        eyebrow="FAQ"
        title="Questions patients ask before the first visit."
        text="Short answers about booking, prescriptions, pickup, accounts, privacy, and what is real in this demo."
      />
      <div class="faq-list">
        <details v-for="item in faqs" :key="item.q" class="faq-item">
          <summary>{{ item.q }}<span class="faq-mark">+</span></summary>
          <p>{{ item.a }}</p>
        </details>
      </div>
    </section>

    <section id="contact" class="content-section" v-reveal>
      <div class="contact-panel">
        <div>
          <SectionHeading
            eyebrow="Visit & contact"
            title="Come for the care. Stay for the clarity."
            text="The address, phone number, email, and hours below are sample content for the demo. The real portal runs on the laptop that starts Docker."
            tight
          />
          <div class="contact-lines">
            <p><AppIcon name="map" :size="17" /><span><b>Clinic</b>{{ clinic.address }}, {{ clinic.city }}</span></p>
            <p><AppIcon name="phone" :size="17" /><span><b>Phone</b>{{ clinic.phone }}</span></p>
            <p><AppIcon name="mail" :size="17" /><span><b>Email</b>{{ clinic.email }}</span></p>
            <p><AppIcon name="clock" :size="17" /><span><b>Hours</b>Mon–Fri 08:00–20:00 · Sat 09:00–18:00 · Sun 10:00–16:00</span></p>
          </div>
          <p class="contact-emergency"><AppIcon name="alert" :size="15" /> {{ clinic.emergency }}</p>
        </div>
        <div class="contact-cta">
          <span class="icon-badge"><AppIcon name="calendar" :size="22" /></span>
          <h3>Ready when you are.</h3>
          <p>Sign in to see live specialist slots, or jump back to the services to see what the clinic covers.</p>
          <a href="#signin" class="btn-orange">Sign in to the portal</a>
          <a href="#services" class="btn-outline">Explore services</a>
          <small>Sample accounts are listed in the README. The patient demo is <b>sara</b>.</small>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import AppIcon from './AppIcon.vue'
import SectionHeading from './SectionHeading.vue'
import { API_BASE } from './api.js'
import { todayString } from './date.js'
import {
  clinic,
  doctors,
  faqs,
  healthTips,
  howItWorks,
  notices,
  services,
  testimonials,
  trustBadges
} from './clinicContent.js'

defineProps({
  variant: { type: String, default: 'patient' }
})

const schedules = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await fetch(`${API_BASE}/schedule/findAll`)
    const data = await res.json()
    schedules.value = Array.isArray(data.data) ? data.data : []
  } catch {
    schedules.value = []
  } finally {
    loading.value = false
  }
})

const upcoming = computed(() => schedules.value.filter((s) => String(s.scheduleDate) >= todayString()))
const liveDoctors = computed(() => new Set(upcoming.value.map((s) => s.doctorName)).size)
const liveSlots = computed(() => upcoming.value.reduce((total, s) => total + (Number(s.availableQuota) || 0), 0))

const liveStats = computed(() => [
  {
    icon: 'users',
    value: loading.value ? '—' : liveDoctors.value,
    label: 'Doctors available',
    note: 'From the live demo schedule'
  },
  {
    icon: 'calendar',
    value: loading.value ? '—' : liveSlots.value,
    label: 'Open slots',
    note: 'Upcoming appointments'
  },
  {
    icon: 'stethoscope',
    value: services.length,
    label: 'Departments',
    note: 'One connected record'
  },
  {
    icon: 'shield',
    value: '24h',
    label: 'Session window',
    note: 'Role-based JWT access'
  }
])
</script>

<style scoped>
.public-sections {
  display: grid;
  gap: 30px;
  padding-top: 12px;
}
.content-section {
  position: relative;
}
.stat-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}
.stat-strip-card {
  display: flex;
  gap: 11px;
  align-items: flex-start;
  padding: 14px 15px;
  border-radius: 16px;
  background: rgba(10, 9, 8, 0.38);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
}
.stat-strip-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  flex: none;
  border-radius: 11px;
  color: #ff8a3d;
  background: rgba(255, 106, 18, 0.13);
  border: 1px solid rgba(255, 106, 18, 0.24);
}
.stat-strip-card b {
  display: block;
  font-size: 22px;
  line-height: 1.05;
  letter-spacing: -0.03em;
}
.stat-strip-card span {
  display: block;
  margin-top: 3px;
  font-size: 11px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.78);
}
.stat-strip-card small {
  display: block;
  margin-top: 2px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.48);
}
.services-grid,
.doctors-grid,
.steps-grid,
.tips-grid,
.quotes-grid,
.notices-grid {
  margin-top: 16px;
}
.service-card p,
.doctor-profile p,
.step-card p,
.tip-card p,
.notice-card p {
  margin: 7px 0 0;
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  line-height: 1.62;
}
.mini-list {
  list-style: none;
  margin: 11px 0 0;
  padding: 0;
  display: grid;
  gap: 5px;
}
.mini-list li {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.62);
  font-size: 10.5px;
}
.mini-list li :deep(.app-icon) { color: #ff8a3d; }
.doctor-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 10px;
}
.doctor-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 14px;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.02em;
  background: linear-gradient(145deg, rgba(255, 106, 18, 0.95), rgba(120, 48, 20, 0.95));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.3);
}
.doctor-dept {
  padding: 4px 9px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.7);
  font-size: 10px;
  font-weight: 600;
}
.doctor-profile h3 { margin: 0; font-size: 17px; letter-spacing: -0.02em; }
.doctor-foot {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 8px;
  margin-top: 13px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 10.5px;
  color: rgba(255, 255, 255, 0.56);
}
.doctor-foot span,
.doctor-foot a {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.doctor-foot a {
  color: #ff8a3d;
  text-decoration: none;
  font-weight: 600;
}
.doctor-foot a:hover { color: #ffb07a; }
.step-number {
  display: block;
  margin-bottom: 10px;
  color: rgba(255, 255, 255, 0.3);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.14em;
}
.step-card h3,
.service-card h3,
.tip-card h3,
.notice-card h3 {
  margin: 9px 0 0;
  font-size: 15px;
  letter-spacing: -0.015em;
}
.trust-panel {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.1fr);
  gap: 24px;
  padding: 26px 28px;
  border-radius: 24px;
  background: linear-gradient(150deg, rgba(255, 255, 255, 0.1), rgba(10, 9, 8, 0.42));
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(30px);
  -webkit-backdrop-filter: blur(30px);
}
.trust-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin: 14px 0 0;
  padding: 9px 11px;
  border-radius: 10px;
  background: rgba(255, 106, 18, 0.1);
  border: 1px solid rgba(255, 106, 18, 0.22);
  color: rgba(255, 220, 200, 0.82);
  font-size: 11px;
  line-height: 1.5;
}
.trust-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 9px;
}
.trust-card {
  padding: 11px 12px;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.055);
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.trust-card b {
  display: block;
  margin: 7px 0 3px;
  font-size: 11.5px;
}
.trust-card span:last-child {
  display: block;
  color: rgba(255, 255, 255, 0.58);
  font-size: 10.5px;
  line-height: 1.45;
}
.quote-card {
  margin: 0;
  display: flex;
  flex-direction: column;
}
.quote-stars {
  display: flex;
  gap: 2px;
  color: #ff8a3d;
}
.quote-card p {
  flex: 1;
  margin: 11px 0 14px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 12.5px;
  line-height: 1.65;
}
.quote-card footer {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
.quote-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 9px;
  background: rgba(255, 106, 18, 0.16);
  border: 1px solid rgba(255, 106, 18, 0.25);
  color: #ff8a3d;
  font-size: 11px;
  font-weight: 700;
}
.quote-card footer b { display: block; font-size: 11px; }
.quote-card footer small { display: block; color: rgba(255, 255, 255, 0.48); font-size: 10px; }
.notice-tag {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 999px;
  background: rgba(255, 106, 18, 0.12);
  border: 1px solid rgba(255, 106, 18, 0.22);
  color: #ff8a3d;
  font-size: 9.5px;
  font-weight: 700;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}
.faq-list {
  display: grid;
  gap: 7px;
  margin-top: 16px;
}
.faq-item {
  border-radius: 13px;
  background: rgba(10, 9, 8, 0.38);
  border: 1px solid rgba(255, 255, 255, 0.16);
  overflow: hidden;
}
.faq-item summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 13px 15px;
  cursor: pointer;
  list-style: none;
  color: rgba(255, 255, 255, 0.88);
  font-size: 12.5px;
  font-weight: 600;
}
.faq-item summary::-webkit-details-marker { display: none; }
.faq-mark {
  color: #ff8a3d;
  font-size: 18px;
  line-height: 1;
  transition: transform 0.18s ease;
}
.faq-item[open] .faq-mark { transform: rotate(45deg); }
.faq-item p {
  margin: 0;
  padding: 0 15px 14px;
  color: rgba(255, 255, 255, 0.66);
  font-size: 12px;
  line-height: 1.65;
}
.contact-panel {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(280px, 0.8fr);
  gap: 24px;
  padding: 26px 28px;
  border-radius: 24px;
  background: linear-gradient(150deg, rgba(255, 255, 255, 0.11), rgba(10, 9, 8, 0.45));
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(30px);
  -webkit-backdrop-filter: blur(30px);
}
.contact-lines {
  display: grid;
  gap: 9px;
  margin-top: 16px;
}
.contact-lines p {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin: 0;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
  line-height: 1.5;
}
.contact-lines p :deep(.app-icon) { color: #ff8a3d; margin-top: 1px; }
.contact-lines p span { display: grid; gap: 1px; }
.contact-lines p b { color: #fff; font-size: 10px; text-transform: uppercase; letter-spacing: 0.06em; }
.contact-emergency {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin: 14px 0 0;
  padding: 9px 11px;
  border-radius: 10px;
  background: rgba(255, 106, 18, 0.1);
  border: 1px solid rgba(255, 106, 18, 0.22);
  color: rgba(255, 220, 200, 0.82);
  font-size: 11px;
  line-height: 1.5;
}
.contact-cta {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  padding: 18px;
  border-radius: 17px;
  background: rgba(255, 255, 255, 0.055);
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.contact-cta h3 { margin: 11px 0 6px; font-size: 20px; letter-spacing: -0.02em; }
.contact-cta p { margin: 0 0 14px; color: rgba(255, 255, 255, 0.65); font-size: 12px; line-height: 1.6; }
.contact-cta .btn-orange,
.contact-cta .btn-outline { width: 100%; margin-bottom: 7px; text-decoration: none; }
.contact-cta small { margin-top: 7px; color: rgba(255, 255, 255, 0.46); font-size: 10.5px; line-height: 1.5; }
@media (max-width: 1050px) {
  .stat-strip { grid-template-columns: 1fr 1fr; }
  .trust-panel, .contact-panel { grid-template-columns: 1fr; }
}
@media (max-width: 700px) {
  .public-sections { gap: 22px; }
  .trust-panel, .contact-panel { padding: 20px; }
  .stat-strip { grid-template-columns: 1fr 1fr; }
  .trust-grid { grid-template-columns: 1fr; }
}
</style>
