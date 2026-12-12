<template>
  <div class="patient-overview">
    <section class="overview-hero" v-reveal>
      <div>
        <span class="section-eyebrow">{{ dashboard.eyebrow }}</span>
        <h2 class="overview-title">{{ greeting }}, {{ patient?.name || 'there' }}.</h2>
        <p class="overview-sub">{{ dashboard.intro }}</p>
        <div class="overview-actions">
          <button class="btn-orange" @click="$emit('navigate', 'schedules')">Book a specialist</button>
          <button class="btn-outline" @click="$emit('navigate', 'appointments')">My bookings</button>
          <button class="btn-outline" @click="refresh">Refresh</button>
        </div>
      </div>
      <div class="overview-stats">
        <div class="overview-stat"><b>{{ loading ? '—' : (nextAppointment ? 1 : 0) }}</b><span>Next visit</span></div>
        <div class="overview-stat"><b>{{ loading ? '—' : activeBookings }}</b><span>Active bookings</span></div>
        <div class="overview-stat"><b>{{ loading ? '—' : prescriptions.length }}</b><span>Prescriptions</span></div>
        <div class="overview-stat"><b>{{ loading ? '—' : orders.length }}</b><span>Pharmacy orders</span></div>
      </div>
    </section>

    <p v-if="loading" class="overview-loading">Loading your care snapshot…</p>
    <p v-if="message" class="overview-message">{{ message }}</p>

    <div class="overview-grid">
      <section class="content-card next-card" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Next appointment</span>
            <h3>{{ loading ? 'Checking your next visit…' : nextAppointment ? nextAppointment.schedule?.doctorName : 'No upcoming visit' }}</h3>
          </div>
          <span class="icon-badge"><AppIcon name="calendar" :size="20" /></span>
        </div>

        <template v-if="loading">
          <p class="card-copy">Loading your appointments, prescriptions, and pharmacy orders…</p>
        </template>
        <template v-else-if="nextAppointment">
          <div class="next-details">
            <div><span>Appointment</span><b>{{ nextAppointment.appointmentNo }}</b></div>
            <div><span>Department</span><b>{{ nextAppointment.schedule?.department }}</b></div>
            <div><span>Date</span><b>{{ nextAppointment.schedule?.scheduleDate }}</b></div>
            <div><span>Time</span><b>{{ nextAppointment.schedule?.timeSlot }}</b></div>
            <div><span>Fee</span><b>¥{{ formatMoney(nextAppointment.schedule?.fee) }}</b></div>
            <div><span>Status</span><b>{{ nextAppointment.status }}</b></div>
          </div>
          <div class="card-actions">
            <button class="btn-outline" @click="$emit('navigate', 'appointments')">Open my bookings</button>
            <button class="btn-orange" @click="$emit('navigate', 'schedules')">Find another slot</button>
          </div>
        </template>
        <template v-else>
          <p class="card-copy">You do not have an active visit yet. Choose a department, compare the next open slots, and confirm a time that fits your day.</p>
          <div class="card-actions">
            <button class="btn-orange" @click="$emit('navigate', 'schedules')">Browse specialists</button>
          </div>
        </template>
      </section>

      <section class="content-card quick-card" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Quick actions</span>
            <h3>Move without hunting.</h3>
          </div>
          <span class="icon-badge"><AppIcon name="spark" :size="20" /></span>
        </div>
        <div class="quick-grid">
          <button class="quick-action" @click="$emit('navigate', 'schedules')">
            <AppIcon name="calendar" :size="19" /><span><b>Book a visit</b><small>See open specialist slots</small></span>
          </button>
          <button class="quick-action" @click="$emit('navigate', 'appointments')">
            <AppIcon name="file" :size="19" /><span><b>My bookings</b><small>Receipts and cancellation</small></span>
          </button>
          <button class="quick-action" @click="$emit('navigate', 'pharmacy')">
            <AppIcon name="pill" :size="19" /><span><b>Pharmacy</b><small>Prescriptions and pickup</small></span>
          </button>
          <a class="quick-action" href="#health-notes">
            <AppIcon name="heart" :size="19" /><span><b>Health notes</b><small>Small habits for the week</small></span>
          </a>
        </div>
      </section>
    </div>

    <div class="overview-grid">
      <section class="content-card snapshot-card" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Care snapshot</span>
            <h3>Prescriptions</h3>
          </div>
          <button class="text-link" @click="$emit('navigate', 'pharmacy')">Open pharmacy <AppIcon name="arrow" :size="13" /></button>
        </div>
        <div v-if="prescriptions.length" class="snapshot-list">
          <div v-for="p in prescriptions.slice(0, 4)" :key="p.id" class="snapshot-row">
            <span class="snapshot-icon"><AppIcon name="file" :size="15" /></span>
            <div><b>{{ p.doctorName || 'Clinic doctor' }}</b><span>{{ p.items?.length || 0 }} medicines · #{{ p.id }}</span></div>
            <span :class="['status-chip', p.status.toLowerCase()]">{{ p.status }}</span>
          </div>
        </div>
        <p v-else class="card-copy">No prescriptions yet. A doctor can add one after a completed visit.</p>
      </section>

      <section class="content-card snapshot-card" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Care snapshot</span>
            <h3>Pharmacy orders</h3>
          </div>
          <button class="text-link" @click="$emit('navigate', 'pharmacy')">Open orders <AppIcon name="arrow" :size="13" /></button>
        </div>
        <div v-if="orders.length" class="snapshot-list">
          <div v-for="o in orders.slice(0, 4)" :key="o.id" class="snapshot-row">
            <span class="snapshot-icon"><AppIcon name="pill" :size="15" /></span>
            <div><b>{{ o.orderNo }}</b><span>{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</span></div>
            <span :class="['status-chip', o.status.toLowerCase()]">{{ o.status }}</span>
          </div>
        </div>
        <p v-else class="card-copy">No pharmacy orders yet. Approved prescriptions can be ordered for pickup.</p>
      </section>
    </div>

    <section class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Care checklist"
        title="A simple path through the clinic."
        text="The demo keeps the hand-offs visible. Start with the next visit, then follow the prescription and the pharmacy pickup."
      />
      <div class="section-grid cols-3 checklist-grid">
        <article v-for="(step, i) in dashboard.workflow" :key="step.title" class="content-card" v-reveal>
          <span class="step-number">0{{ i + 1 }}</span>
          <span class="icon-badge"><AppIcon :name="step.icon" :size="20" /></span>
          <h3>{{ step.title }}</h3>
          <p>{{ step.text }}</p>
        </article>
      </div>
    </section>

    <div class="overview-grid">
      <section class="content-card" id="health-notes" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Health notes</span>
            <h3>Small habits, not big resolutions.</h3>
          </div>
          <span class="icon-badge"><AppIcon name="heart" :size="20" /></span>
        </div>
        <div class="tip-list">
          <div v-for="tip in healthTips.slice(0, 3)" :key="tip.title" class="tip-row">
            <span class="snapshot-icon"><AppIcon :name="tip.icon" :size="15" /></span>
            <div><b>{{ tip.title }}</b><span>{{ tip.text }}</span></div>
          </div>
        </div>
      </section>

      <section class="content-card" v-reveal>
        <div class="card-head">
          <div>
            <span class="section-eyebrow">Clinic notices</span>
            <h3>What is happening this week.</h3>
          </div>
          <span class="icon-badge"><AppIcon name="alert" :size="20" /></span>
        </div>
        <div class="notice-list">
          <div v-for="notice in notices.slice(0, 3)" :key="notice.title" class="notice-row">
            <span class="notice-tag">{{ notice.tag }}</span>
            <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
          </div>
        </div>
      </section>
    </div>

    <section class="content-section" v-reveal>
      <SectionHeading
        eyebrow="Find care"
        title="Departments you can book next."
        text="The live schedule decides what is available. These cards are a quick way to choose a starting point before opening the specialist list."
      />
      <div class="section-grid cols-4 department-grid">
        <article v-for="service in services.slice(0, 8)" :key="service.title" class="content-card department-card" v-reveal>
          <span class="icon-badge"><AppIcon :name="service.icon" :size="20" /></span>
          <h3>{{ service.title }}</h3>
          <p>{{ service.text }}</p>
          <button class="text-link" @click="$emit('navigate', 'schedules')">See slots <AppIcon name="arrow" :size="13" /></button>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import AppIcon from '../../../shared/AppIcon.vue'
import SectionHeading from '../../../shared/SectionHeading.vue'
import { createApi } from '../../../shared/api.js'
import { todayString } from '../../../shared/date.js'
import { useAutoRefresh } from '../../../shared/useAutoRefresh.js'
import { formatMoney } from '../../../shared/format.js'
import { dashboardContent, healthTips, notices, services } from '../../../shared/clinicContent.js'

const props = defineProps({
  patient: { type: Object, default: null },
  token: { type: String, default: '' }
})
defineEmits(['navigate'])

const api = createApi(() => props.token)
const dashboard = dashboardContent.patient
const appointments = ref([])
const prescriptions = ref([])
const orders = ref([])
const message = ref('')
const loading = ref(false)

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) return 'Good morning'
  if (hour < 18) return 'Good afternoon'
  return 'Good evening'
})

const nextAppointment = computed(() => appointments.value
  .filter((a) => a.status === 'BOOKED' && String(a.schedule?.scheduleDate) >= todayString())
  .sort((a, b) => (a.schedule?.scheduleDate + a.schedule?.timeSlot).localeCompare(b.schedule?.scheduleDate + b.schedule?.timeSlot))[0] || null)

const activeBookings = computed(() => appointments.value.filter((a) => a.status === 'BOOKED').length)

async function load(silent = false) {
  if (!props.patient) return
  if (!silent) {
    loading.value = true
    message.value = ''
  }
  try {
    const [apts, pres, ords] = await Promise.all([
      api(`/appointment/list/${props.patient.id}`),
      api(`/pharmacy/prescriptions/${props.patient.id}`),
      api(`/pharmacy/orders/${props.patient.id}`)
    ])
    appointments.value = apts || []
    prescriptions.value = pres || []
    orders.value = ords || []
  } catch (e) {
    if (!silent) message.value = e.message
  } finally {
    if (!silent) loading.value = false
  }
}

async function refresh() {
  await load()
}

useAutoRefresh(() => load(true), { interval: 20000, enabled: () => !!props.patient })
onMounted(load)
</script>

<style scoped>
.patient-overview { display: grid; gap: 20px; }
.overview-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(300px, 0.7fr);
  gap: 20px;
  align-items: center;
  padding: 26px 28px;
  border-radius: 24px;
  background:
    linear-gradient(150deg, rgba(255, 255, 255, 0.13), rgba(255, 255, 255, 0.03) 55%, rgba(255, 106, 18, 0.08)),
    rgba(10, 9, 8, 0.46);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.26);
  backdrop-filter: blur(32px) saturate(180%);
  -webkit-backdrop-filter: blur(32px) saturate(180%);
}
.overview-title {
  margin: 7px 0 8px;
  font-size: clamp(27px, 3.2vw, 42px);
  line-height: 1.05;
  letter-spacing: -0.04em;
  font-weight: 600;
}
.overview-sub { margin: 0; max-width: 62ch; color: rgba(255, 255, 255, 0.7); font-size: 12.5px; line-height: 1.7; }
.overview-actions { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 16px; }
.overview-stats { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.overview-stat {
  padding: 12px 13px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.14);
}
.overview-stat b { display: block; font-size: 22px; line-height: 1; letter-spacing: -0.03em; }
.overview-stat span { display: block; margin-top: 5px; color: rgba(255, 255, 255, 0.66); font-size: 10.5px; }
.overview-message,
.overview-loading {
  margin: 0;
  padding: 9px 13px;
  border-radius: 10px;
  font-size: 12px;
}
.overview-message {
  background: rgba(255, 106, 18, 0.12);
  border: 1px solid rgba(255, 106, 18, 0.24);
  color: #ffd1b8;
}
.overview-loading {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.62);
}
.overview-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; }
.card-head h3 { margin: 5px 0 0; font-size: 18px; letter-spacing: -0.02em; }
.next-details { display: grid; grid-template-columns: 1fr 1fr; gap: 7px 14px; margin-top: 13px; }
.next-details div { display: grid; gap: 2px; padding: 7px 8px; border-radius: 8px; background: rgba(255, 255, 255, 0.045); }
.next-details span { color: rgba(255, 255, 255, 0.48); font-size: 9.5px; text-transform: uppercase; letter-spacing: 0.06em; }
.next-details b { font-size: 11.5px; font-weight: 600; }
.card-copy { margin: 11px 0 0; color: rgba(255, 255, 255, 0.65); font-size: 12px; line-height: 1.6; }
.card-actions { display: flex; flex-wrap: wrap; gap: 7px; margin-top: 13px; }
.quick-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 7px; margin-top: 12px; }
.quick-action {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 9px 10px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.13);
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
  text-align: left;
  text-decoration: none;
  cursor: pointer;
  font-family: inherit;
  transition: background 0.16s ease, border-color 0.16s ease, transform 0.16s ease;
}
.quick-action:hover { background: rgba(255, 255, 255, 0.1); border-color: rgba(255, 255, 255, 0.24); transform: translateY(-1px); }
.quick-action :deep(.app-icon) { color: #ff8a3d; margin-top: 1px; }
.quick-action span { display: grid; gap: 1px; }
.quick-action b { font-size: 11px; }
.quick-action small { color: rgba(255, 255, 255, 0.5); font-size: 9.5px; }
.text-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: 0;
  background: transparent;
  color: #ff8a3d;
  font-family: inherit;
  font-size: 10.5px;
  font-weight: 600;
  cursor: pointer;
  padding: 2px 0;
}
.text-link:hover { color: #ffb07a; }
.snapshot-list { display: grid; gap: 6px; margin-top: 11px; }
.snapshot-row { display: flex; align-items: center; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255, 255, 255, 0.045); }
.snapshot-icon { display: inline-flex; align-items: center; justify-content: center; width: 26px; height: 26px; flex: none; border-radius: 8px; background: rgba(255, 106, 18, 0.11); color: #ff8a3d; }
.snapshot-row div { flex: 1; min-width: 0; display: grid; gap: 1px; }
.snapshot-row b { font-size: 11px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.snapshot-row span:not(.snapshot-icon):not(.status-chip) { color: rgba(255, 255, 255, 0.48); font-size: 9.5px; }
.status-chip { padding: 2px 7px; border-radius: 999px; font-size: 8.5px; font-weight: 700; background: rgba(255, 255, 255, 0.1); color: rgba(255, 255, 255, 0.8); }
.status-chip.approved, .status-chip.ready, .status-chip.dispensed { background: rgba(52, 211, 153, 0.16); color: #a7f3d0; }
.status-chip.rejected, .status-chip.cancelled { background: rgba(248, 113, 113, 0.16); color: #fecaca; }
.status-chip.received, .status-chip.ordered, .status-chip.reserved { background: rgba(251, 191, 36, 0.14); color: #fde68a; }
.tip-list, .notice-list { display: grid; gap: 7px; margin-top: 11px; }
.tip-row, .notice-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255, 255, 255, 0.045); }
.tip-row div, .notice-row div { display: grid; gap: 2px; }
.tip-row b, .notice-row b { font-size: 10.5px; }
.tip-row span:not(.snapshot-icon), .notice-row span:not(.notice-tag) { color: rgba(255, 255, 255, 0.54); font-size: 9.5px; line-height: 1.45; }
.notice-tag { flex: none; padding: 2px 6px; border-radius: 999px; background: rgba(255, 106, 18, 0.12); border: 1px solid rgba(255, 106, 18, 0.2); color: #ff8a3d; font-size: 8px; font-weight: 700; text-transform: uppercase; }
.checklist-grid { margin-top: 14px; }
.checklist-grid h3, .department-card h3 { margin: 8px 0 0; font-size: 14px; }
.checklist-grid p, .department-card p { margin: 5px 0 0; color: rgba(255, 255, 255, 0.62); font-size: 10.5px; line-height: 1.55; }
.step-number { display: block; margin-bottom: 7px; color: rgba(255, 255, 255, 0.3); font-size: 9px; font-weight: 700; letter-spacing: 0.14em; }
.department-grid { margin-top: 14px; }
.department-card { display: flex; flex-direction: column; }
.department-card .text-link { margin-top: auto; padding-top: 9px; }
@media (max-width: 1000px) {
  .overview-hero, .overview-grid { grid-template-columns: 1fr; }
  .overview-stats { grid-template-columns: repeat(4, 1fr); }
}
@media (max-width: 650px) {
  .overview-hero { padding: 20px; }
  .overview-stats { grid-template-columns: 1fr 1fr; }
  .quick-grid { grid-template-columns: 1fr; }
  .next-details { grid-template-columns: 1fr; }
}
</style>
