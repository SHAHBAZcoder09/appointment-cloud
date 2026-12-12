<template>
  <div class="bookings-page">
    <div class="hero-panel">
      <div class="hero-inner">
        <div>
          <div class="hero-pill">Patient Records</div>
          <h1 class="hero-title">Your upcoming <span>&amp; past bookings.</span></h1>
          <p class="hero-sub">See every visit, open a printable receipt, follow the visit status, and cancel an active booking when plans change.</p>
        </div>
        <div class="hero-metrics">
          <div class="metric-glass"><b>{{ appointments.length }}</b><span>Total Bookings</span></div>
          <div class="metric-glass"><b>{{ bookedCount }}</b><span>Active</span></div>
          <div class="metric-glass"><b>{{ completedCount }}</b><span>Completed</span></div>
          <div class="metric-glass"><b>¥{{ activeFees }}</b><span>Active Fees</span></div>
        </div>
      </div>
    </div>

    <div class="summary-wrap"><SummaryCards :stats="summaryStats" /></div>

    <div class="page-heading">
      <div>
        <span class="section-eyebrow">Appointment book</span>
        <h2>One calendar, one clear record.</h2>
        <p>Use the month calendar to jump to a visit date, or filter by status. Each card shows the full appointment status and the next step.</p>
      </div>
      <div class="page-heading-actions">
        <button class="btn-outline" @click="loadAppointments">Refresh</button>
        <button class="btn-orange" @click="$emit('navigate', 'schedules')">Book another visit</button>
      </div>
    </div>

    <p v-if="msg" class="info-banner">{{ msg }}</p>
    <p v-if="loading" class="loading-note">Loading appointments…</p>

    <div class="bookings-layout">
      <aside class="calendar-card">
        <div class="calendar-head">
          <button class="cal-arrow" type="button" aria-label="Previous month" @click="changeMonth(-1)">‹</button>
          <b>{{ monthLabel }}</b>
          <button class="cal-arrow" type="button" aria-label="Next month" @click="changeMonth(1)">›</button>
        </div>
        <div class="calendar-week">
          <span v-for="d in ['S','M','T','W','T','F','S']" :key="d">{{ d }}</span>
        </div>
        <div class="calendar-grid">
          <button
            v-for="(cell, i) in calendarDays"
            :key="i"
            type="button"
            class="cal-day"
            :class="{ empty: !cell, has: cell && appointmentDates.has(cell.date), selected: cell && selectedDate === cell.date }"
            :disabled="!cell"
            @click="cell && selectDate(cell.date)"
          >
            <span v-if="cell">{{ cell.day }}</span>
            <i v-if="cell && appointmentDates.has(cell.date)"></i>
          </button>
        </div>
        <div class="calendar-foot">
          <button v-if="selectedDate" class="text-link" type="button" @click="selectedDate = ''">Clear selected date</button>
          <span v-else>Dots mark visit dates.</span>
        </div>
      </aside>

      <div class="bookings-main">
        <div class="filter-bar">
          <div class="status-tabs">
            <button v-for="tab in statusTabs" :key="tab.key" :class="['status-tab', { active: statusFilter === tab.key }]" @click="statusFilter = tab.key">
              {{ tab.label }} <b>{{ tab.count }}</b>
            </button>
          </div>
          <label class="sort-label">Sort
            <select v-model="sortBy">
              <option value="newest">Newest first</option>
              <option value="oldest">Oldest first</option>
              <option value="doctor">Doctor A–Z</option>
            </select>
          </label>
        </div>

        <div v-if="filteredAppointments.length" class="apt-list">
          <article v-for="a in filteredAppointments" :key="a.id" class="apt-card">
            <div class="apt-main">
              <div class="apt-head">
                <span class="apt-no">{{ a.appointmentNo }}</span>
                <span :class="['status-pill', a.status.toLowerCase()]">{{ a.status }}</span>
              </div>
              <div class="apt-doc">{{ a.schedule?.doctorName }} <span>· {{ a.schedule?.department }}</span></div>
              <div class="apt-meta">
                <AppIcon name="calendar" :size="13" /> {{ a.schedule?.scheduleDate }}
                <span class="dot-sep">·</span>
                <AppIcon name="clock" :size="13" /> {{ a.schedule?.timeSlot }}
                <span class="dot-sep">·</span>
                <span>Fee ¥{{ a.schedule?.fee }}</span>
              </div>
              <StatusTimeline
                :steps="['Booked', 'Visit', 'Completed']"
                :current="timelineIndex(a)"
                :tone="a.status === 'CANCELLED' ? 'bad' : 'ok'"
                compact
              />
            </div>
            <div class="apt-actions">
              <button class="btn-outline" @click="openReceipt(a, $event)">View Slip</button>
              <button v-if="a.status === 'BOOKED'" class="btn-danger" @click="cancel(a.id)">Cancel</button>
            </div>
          </article>
        </div>

        <div v-else-if="!loading" class="empty-rich">
          <span class="icon-badge"><AppIcon name="calendar" :size="24" /></span>
          <h3>{{ appointments.length ? 'No bookings match these filters.' : 'No appointments yet.' }}</h3>
          <p>{{ appointments.length ? 'Pick another status or clear the selected calendar date.' : 'Choose a specialist and book your first visit. The confirmation and printable receipt will appear here.' }}</p>
          <div class="empty-actions">
            <button v-if="appointments.length" class="btn-outline" @click="clearFilters">Clear filters</button>
            <button class="btn-orange" @click="$emit('navigate', 'schedules')">Browse specialists</button>
          </div>
        </div>
      </div>
    </div>

    <div class="page-extras">
      <GuidePanel
        eyebrow="Before the visit"
        title="What to bring and what happens next."
        text="A calm visit is mostly about the details: arrive early, bring the receipt, and keep the appointment number handy."
        icon="book"
        :items="visitGuide"
      />
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Booking help</span><h3>Cancellation and receipts.</h3></div>
          <span class="icon-badge small"><AppIcon name="file" :size="18" /></span>
        </div>
        <FaqList :items="bookingFaqs" />
      </section>
    </div>

    <div class="notice-strip">
      <div v-for="notice in notices.slice(0, 2)" :key="notice.title" class="notice-row">
        <span class="notice-tag">{{ notice.tag }}</span>
        <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
      </div>
      <div v-for="tip in healthTips.slice(0, 2)" :key="tip.title" class="notice-row">
        <span class="notice-tag tip">TIP</span>
        <div><b>{{ tip.title }}</b><span>{{ tip.text }}</span></div>
      </div>
    </div>

    <div v-if="receipt" class="modal-backdrop" role="dialog" aria-modal="true" aria-label="Appointment receipt" @click.self="closeReceipt" @keydown.esc.stop="closeReceipt">
      <div ref="receiptModal" class="paper-receipt" tabindex="-1" @keydown="trapReceiptFocus">
        <div :class="['stamp', receipt.status === 'BOOKED' ? 'ok' : 'void']">{{ receipt.status }}</div>
        <div style="text-align:center;border-bottom:1px dashed #9ca3af;padding-bottom:12px;margin-bottom:14px;">
          <div style="font-size:17px;font-weight:800;letter-spacing:1px;">N4 CLINIC MEDICAL CENTER</div>
          <div style="font-size:11px;color:#52525b;">OUTPATIENT REGISTRATION RECEIPT</div>
          <div style="font-size:12px;margin-top:4px;font-weight:700;">NO: {{ receipt.appointmentNo }}</div>
        </div>
        <div class="paper-rows">
          <div><span>PATIENT</span><b>{{ receipt.patient?.name }}</b></div>
          <div><span>CONTACT</span><b>{{ receipt.patient?.phone }}</b></div>
          <div><span>PHYSICIAN</span><b>{{ receipt.schedule?.doctorName }}</b></div>
          <div><span>DEPT</span><b>{{ receipt.schedule?.department }}</b></div>
          <div><span>VISIT DATE</span><b>{{ receipt.schedule?.scheduleDate }}</b></div>
          <div><span>TIME</span><b>{{ receipt.schedule?.timeSlot }}</b></div>
        </div>
        <div style="border-top:1px dashed #9ca3af;border-bottom:1px dashed #9ca3af;padding:10px 0;margin:14px 0;display:flex;justify-content:space-between;font-size:15px;font-weight:800;">
          <span>TOTAL FEE</span><span>¥{{ receipt.schedule?.fee }}</span>
        </div>
        <div style="text-align:center;font-size:10px;color:#71717a;margin-bottom:14px;">Please arrive 10 minutes early.</div>
        <div style="display:flex;gap:8px;">
          <button @click="printSlip" class="btn-orange" style="flex:1;">Print Receipt</button>
          <button @click="closeReceipt" class="btn-outline" style="flex:1;">Close</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import { API_BASE } from '../../../shared/api.js'
import AppIcon from '../../../shared/AppIcon.vue'
import SummaryCards from '../../../shared/SummaryCards.vue'
import StatusTimeline from '../../../shared/StatusTimeline.vue'
import GuidePanel from '../../../shared/GuidePanel.vue'
import FaqList from '../../../shared/FaqList.vue'
import { healthTips, notices } from '../../../shared/clinicContent.js'

const props = defineProps(['patient', 'token'])
const emit = defineEmits(['cancelled', 'navigate'])
const appointments = ref([])
const loading = ref(false)
const msg = ref('')
const receipt = ref(null)
const receiptModal = ref(null)
const receiptOpener = ref(null)
const statusFilter = ref('ALL')
const selectedDate = ref('')
const sortBy = ref('newest')
const monthCursor = ref(new Date(new Date().getFullYear(), new Date().getMonth(), 1))

const booked = computed(() => appointments.value.filter(a => a.status === 'BOOKED'))
const completed = computed(() => appointments.value.filter(a => a.status === 'COMPLETED'))
const cancelled = computed(() => appointments.value.filter(a => a.status === 'CANCELLED'))
const bookedCount = computed(() => booked.value.length)
const completedCount = computed(() => completed.value.length)
const cancelledCount = computed(() => cancelled.value.length)
const activeFees = computed(() => booked.value.reduce((s, a) => s + (Number(a.schedule?.fee) || 0), 0))

const summaryStats = computed(() => [
  { icon: 'calendar', value: appointments.value.length, label: 'Total bookings', note: 'All records' },
  { icon: 'check', value: bookedCount.value, label: 'Active', note: 'Booked visits' },
  { icon: 'stethoscope', value: completedCount.value, label: 'Completed', note: 'Finished visits' },
  { icon: 'alert', value: cancelledCount.value, label: 'Cancelled', note: 'Released slots' }
])

const statusTabs = computed(() => [
  { key: 'ALL', label: 'All', count: appointments.value.length },
  { key: 'BOOKED', label: 'Booked', count: bookedCount.value },
  { key: 'COMPLETED', label: 'Completed', count: completedCount.value },
  { key: 'CANCELLED', label: 'Cancelled', count: cancelledCount.value }
])

const filteredAppointments = computed(() => {
  const list = appointments.value.filter(a => {
    if (statusFilter.value !== 'ALL' && a.status !== statusFilter.value) return false
    if (selectedDate.value && a.schedule?.scheduleDate !== selectedDate.value) return false
    return true
  })
  return list.sort((a, b) => {
    if (sortBy.value === 'doctor') return String(a.schedule?.doctorName).localeCompare(String(b.schedule?.doctorName))
    const da = String(a.schedule?.scheduleDate) + String(a.schedule?.timeSlot)
    const db = String(b.schedule?.scheduleDate) + String(b.schedule?.timeSlot)
    return sortBy.value === 'oldest' ? da.localeCompare(db) : db.localeCompare(da)
  })
})

const monthLabel = computed(() => monthCursor.value.toLocaleDateString('en', { month: 'long', year: 'numeric' }))
const appointmentDates = computed(() => new Set(appointments.value.map(a => a.schedule?.scheduleDate).filter(Boolean)))
const calendarDays = computed(() => {
  const year = monthCursor.value.getFullYear()
  const month = monthCursor.value.getMonth()
  const firstDay = new Date(year, month, 1).getDay()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const cells = []
  for (let i = 0; i < firstDay; i++) cells.push(null)
  for (let day = 1; day <= daysInMonth; day++) {
    const date = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    cells.push({ day, date })
  }
  while (cells.length % 7 !== 0) cells.push(null)
  return cells
})

const visitGuide = [
  { title: 'Keep the receipt', text: 'The appointment number and time are on the printable slip.' },
  { title: 'Arrive 10 minutes early', text: 'Check in at the desk and keep your phone available.' },
  { title: 'Follow the next step', text: 'A completed visit can move into a prescription and pharmacy pickup.' }
]

const bookingFaqs = [
  { q: 'How do I cancel?', a: 'Open a BOOKED appointment and press Cancel. The slot is released for another patient and the status changes to CANCELLED.' },
  { q: 'Where is my receipt?', a: 'Press View Slip on any appointment. The printable receipt includes the appointment number, doctor, department, date, time, and fee.' },
  { q: 'Can I book another visit?', a: 'Yes. Use Book another visit or open the Specialists tab. Each doctor card lets you choose an exact date and time.' },
  { q: 'Why is an old visit still shown?', a: 'The history keeps completed and cancelled visits so the record stays complete. Use the status tabs or calendar to focus on active visits.' }
]

function timelineIndex(a) {
  if (a.status === 'COMPLETED') return 2
  if (a.status === 'CANCELLED') return 0
  return 0
}

function changeMonth(delta) {
  monthCursor.value = new Date(monthCursor.value.getFullYear(), monthCursor.value.getMonth() + delta, 1)
  selectedDate.value = ''
}

function selectDate(date) {
  selectedDate.value = selectedDate.value === date ? '' : date
}

function clearFilters() {
  statusFilter.value = 'ALL'
  selectedDate.value = ''
  sortBy.value = 'newest'
}

function printSlip() { window.print() }

async function loadAppointments() {
  loading.value = true
  msg.value = ''
  try {
    const res = await fetch(`${API_BASE}/appointment/list/${props.patient.id}`, { headers: { Authorization: `Bearer ${props.token}` } })
    const data = await res.json()
    if (data.code !== 200) throw new Error(data.message || 'Could not load appointments')
    appointments.value = data.data || []
  } catch (e) {
    msg.value = e.message
  } finally {
    loading.value = false
  }
}

async function cancel(id) {
  if (!window.confirm('Cancel this booking and release the slot?')) return
  try {
    const res = await fetch(`${API_BASE}/appointment/cancel/${id}`, { method: 'POST', headers: { Authorization: `Bearer ${props.token}` } })
    const data = await res.json()
    const text = data.code === 200 ? 'Appointment cancelled and quota released.' : data.message
    await loadAppointments()
    msg.value = text
    emit('cancelled')
  } catch (e) {
    msg.value = e.message
  }
}

function openReceipt(appointment, event) {
  receiptOpener.value = event?.currentTarget || null
  receipt.value = appointment
}

function closeReceipt() {
  const opener = receiptOpener.value
  receipt.value = null
  receiptOpener.value = null
  nextTick(() => opener?.focus())
}

function trapReceiptFocus(event) {
  if (event.key !== 'Tab' || !receiptModal.value) return
  const items = [...receiptModal.value.querySelectorAll('button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])')]
    .filter((el) => !el.disabled && el.offsetParent !== null)
  if (!items.length) return
  const first = items[0]
  const last = items[items.length - 1]
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

watch(receipt, async (value) => {
  if (!value) return
  await nextTick()
  receiptModal.value?.focus()
})

function onKey(event) {
  if (event.key === 'Escape' && receipt.value) closeReceipt()
}

onMounted(() => {
  loadAppointments()
  window.addEventListener('keydown', onKey)
})
onUnmounted(() => window.removeEventListener('keydown', onKey))
</script>

<style scoped>
.summary-wrap { margin-bottom: 14px; }
.page-heading { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-end; gap: 12px; margin: 18px 0 12px; }
.page-heading h2 { margin: 4px 0 4px; font-size: 25px; letter-spacing: -0.03em; }
.page-heading p { margin: 0; max-width: 78ch; color: rgba(255,255,255,0.62); font-size: 11.5px; line-height: 1.6; }
.page-heading-actions { display: flex; flex-wrap: wrap; gap: 7px; }
.info-banner { padding: 10px 14px; border-radius: 11px; background: rgba(24,22,20,0.55); border: 1px solid rgba(251,191,36,0.35); color: #fdba74; font-size: 12px; font-weight: 600; margin-bottom: 12px; }
.loading-note { color: rgba(255,255,255,0.6); font-size: 12px; }
.bookings-layout { display: grid; grid-template-columns: 250px 1fr; gap: 12px; align-items: start; }
.calendar-card { padding: 13px; border-radius: 16px; background: rgba(10,9,8,0.34); border: 1px solid rgba(255,255,255,0.15); position: sticky; top: 84px; }
.calendar-head { display: flex; align-items: center; justify-content: space-between; gap: 5px; margin-bottom: 8px; }
.calendar-head b { font-size: 12px; }
.cal-arrow { width: 24px; height: 24px; border-radius: 7px; border: 1px solid rgba(255,255,255,0.16); background: rgba(255,255,255,0.05); color: #fff; cursor: pointer; font-size: 15px; line-height: 1; }
.cal-arrow:hover { background: rgba(255,255,255,0.1); }
.calendar-week { display: grid; grid-template-columns: repeat(7, 1fr); gap: 2px; margin-bottom: 3px; }
.calendar-week span { text-align: center; color: rgba(255,255,255,0.4); font-size: 8px; font-weight: 600; }
.calendar-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 2px; }
.cal-day { position: relative; aspect-ratio: 1; border: 1px solid transparent; border-radius: 6px; background: transparent; color: rgba(255,255,255,0.72); font-size: 9px; font-family: inherit; cursor: pointer; }
.cal-day:hover:not(:disabled) { background: rgba(255,255,255,0.08); }
.cal-day.empty { cursor: default; }
.cal-day.has { color: #fff; font-weight: 700; }
.cal-day.has i { position: absolute; left: 50%; bottom: 2px; width: 3px; height: 3px; border-radius: 50%; background: #ff8a3d; transform: translateX(-50%); }
.cal-day.selected { background: rgba(255,106,18,0.2); border-color: rgba(255,106,18,0.5); }
.calendar-foot { margin-top: 7px; min-height: 16px; color: rgba(255,255,255,0.4); font-size: 8.5px; }
.text-link { border: 0; background: transparent; color: #ff8a3d; font-family: inherit; font-size: 9px; font-weight: 600; cursor: pointer; padding: 0; }
.bookings-main { min-width: 0; }
.filter-bar { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 9px; }
.status-tabs { display: flex; flex-wrap: wrap; gap: 4px; }
.status-tab { padding: 5px 9px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.16); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.65); font-family: inherit; font-size: 9.5px; cursor: pointer; }
.status-tab b { margin-left: 3px; font-size: 8.5px; opacity: 0.7; }
.status-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.sort-label { display: inline-flex; align-items: center; gap: 5px; color: rgba(255,255,255,0.5); font-size: 9.5px; }
.sort-label select { padding: 5px 6px; border-radius: 7px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.3); color: #fff; font-size: 10px; }
.sort-label select option { background: #18181b; }
.apt-list { display: grid; gap: 8px; }
.apt-card { border-radius: 15px; padding: 12px 13px; display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 10px; background: rgba(10,9,8,0.34); border: 1px solid rgba(255,255,255,0.15); }
.apt-main { flex: 1; min-width: 250px; }
.apt-head { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-bottom: 4px; }
.apt-no { font-size: 9.5px; font-weight: 700; padding: 2px 6px; border-radius: 999px; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.16); }
.status-pill { font-size: 8.5px; font-weight: 700; padding: 2px 6px; border-radius: 999px; }
.status-pill.booked { background: #ecfdf5; color: #059669; }
.status-pill.completed { background: #e0e7ff; color: #3730a3; }
.status-pill.cancelled { background: #fef2f2; color: #dc2626; }
.apt-doc { font-size: 14px; font-weight: 600; }
.apt-doc span { font-weight: 500; font-size: 11px; opacity: 0.65; }
.apt-meta { display: flex; align-items: center; flex-wrap: wrap; gap: 4px; color: rgba(255,255,255,0.52); font-size: 9.5px; margin-top: 3px; }
.dot-sep { opacity: 0.45; }
.apt-actions { display: flex; flex-wrap: wrap; gap: 5px; }
.empty-rich { padding: 28px 22px; border-radius: 16px; background: rgba(10,9,8,0.32); border: 1px solid rgba(255,255,255,0.15); text-align: center; }
.empty-rich h3 { margin: 9px 0 4px; font-size: 17px; }
.empty-rich p { margin: 0 auto; max-width: 55ch; color: rgba(255,255,255,0.58); font-size: 11px; line-height: 1.6; }
.empty-actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 7px; margin-top: 12px; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
.notice-strip { display: grid; grid-template-columns: 1fr 1fr; gap: 6px; margin-top: 12px; }
.notice-row { display: flex; align-items: flex-start; gap: 7px; padding: 7px 8px; border-radius: 8px; background: rgba(255,255,255,0.04); }
.notice-row div { display: grid; gap: 1px; }
.notice-row b { font-size: 10px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.5); font-size: 9px; line-height: 1.4; }
.notice-tag { flex: none; padding: 2px 5px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 7.5px; font-weight: 700; }
.notice-tag.tip { color: #a7f3d0; background: rgba(52,211,153,0.1); border-color: rgba(52,211,153,0.2); }
.modal-backdrop { position: fixed; inset: 0; background: rgba(10,10,12,0.65); backdrop-filter: blur(8px); display: flex; align-items: center; justify-content: center; z-index: 50; }
.paper-receipt { position: relative; width: 92%; max-width: 360px; padding: 26px 24px; background: #fffdf7; color: #18181b; font-family: 'Courier New', monospace; box-shadow: 0 24px 60px rgba(0,0,0,0.45); border-top: 6px solid #ff6a12; }
.paper-rows { display: grid; gap: 8px; font-size: 12px; }
.paper-rows div { display: flex; justify-content: space-between; }
.paper-rows span { color: #52525b; }
.stamp { position: absolute; top: 56px; right: 22px; padding: 4px 10px; border: 3px solid; border-radius: 6px; font-weight: 900; font-size: 14px; transform: rotate(-14deg); opacity: 0.85; pointer-events: none; }
.stamp.ok { border-color: #16a34a; color: #16a34a; }
.stamp.void { border-color: #dc2626; color: #dc2626; }
@media (max-width: 900px) {
  .bookings-layout { grid-template-columns: 1fr; }
  .calendar-card { position: static; }
  .page-extras, .notice-strip { grid-template-columns: 1fr; }
}
</style>
