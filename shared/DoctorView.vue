<template>
  <div class="doctor">
    <div class="hero-banner">
      <div class="banner-inner">
        <div>
          <span class="pill-glass">Doctor Console</span>
          <h2>
            <span v-for="(w, i) in words('My appointments')" :key="'dh1' + i" class="hover-word">{{ w }}</span><br />
            <span class="hero-fade"><span v-for="(w, i) in words('& prescriptions.')" :key="'dh2' + i" class="hover-word">{{ w }}</span></span>
          </h2>
          <p class="hero-sub" style="margin-bottom: 0;">{{ doctorName }}</p>
        </div>
        <div class="stats-row">
          <div class="stat-box"><b>{{ appointments.length }}</b><span>Appointments</span></div>
          <div class="stat-box"><b>{{ todayCount }}</b><span>Today</span></div>
          <div class="stat-box"><b>{{ completed }}</b><span>Completed</span></div>
          <div class="stat-box"><b>{{ prescriptions.length }}</b><span>Prescriptions</span></div>
        </div>
      </div>
      <div class="hero-actions">
        <button :class="['btn-outline', 'doctor-tab', { active: section !== 'prescriptions' }]" type="button" @click="setSection('appointments')">Appointments</button>
        <button :class="['btn-outline', 'doctor-tab', { active: section === 'prescriptions' }]" type="button" @click="setSection('prescriptions')">Prescriptions</button>
        <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
      </div>
    </div>

    <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

    <template v-if="section !== 'prescriptions'">
    <section class="doctor-overview" v-reveal>
      <div class="overview-grid">
        <div class="content-card">
          <div class="card-head">
            <div><span class="section-eyebrow">Today's focus</span><h3>{{ nextIsUpcoming ? 'Next booked visit' : 'Latest booked visit' }}</h3></div>
            <span class="icon-badge"><AppIcon name="calendar" :size="20" /></span>
          </div>
          <template v-if="nextAppointment">
            <div class="next-visit">
              <b>{{ nextAppointment.patient?.name || ('Patient #' + nextAppointment.patientId) }}</b>
              <span>{{ nextAppointment.appointmentNo }} · {{ nextAppointment.schedule?.scheduleDate }} · {{ nextAppointment.schedule?.timeSlot }}</span>
              <span>{{ nextAppointment.schedule?.department }} · {{ nextAppointment.schedule?.doctorName }}</span>
              <span v-if="!nextIsUpcoming" class="next-past-note">No upcoming visit in the current demo schedule; this is the latest booked visit.</span>
            </div>
            <div class="card-actions">
              <button class="btn-outline" type="button" @click="scrollTo('appointments-section')">Open appointment list</button>
              <button class="btn-orange" type="button" @click="complete(nextAppointment)">Complete visit</button>
            </div>
          </template>
          <template v-else>
            <p class="card-copy">No booked visits in the list. The live appointment feed updates when a patient books a slot.</p>
            <div class="card-actions"><button class="btn-outline" type="button" @click="loadAll(false)">Refresh list</button></div>
          </template>
        </div>

        <div class="content-card">
          <div class="card-head">
            <div><span class="section-eyebrow">Clinical checklist</span><h3>One clean hand-off.</h3></div>
            <span class="icon-badge"><AppIcon name="check" :size="20" /></span>
          </div>
          <div class="checklist">
            <div v-for="(step, i) in dashboard.workflow" :key="step.title" class="checklist-row">
              <span class="checklist-number">0{{ i + 1 }}</span>
              <div><b>{{ step.title }}</b><span>{{ step.text }}</span></div>
            </div>
          </div>
        </div>
      </div>

      <div class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Clinic notices</span><h3>Before the next patient.</h3></div>
          <span class="icon-badge"><AppIcon name="alert" :size="20" /></span>
        </div>
        <div class="notice-list">
          <div v-for="notice in notices.slice(0, 3)" :key="notice.title" class="notice-row">
            <span class="notice-tag">{{ notice.tag }}</span>
            <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
          </div>
        </div>
      </div>
    </section>

    <div class="doctor-toolbar" id="appointments-section">
      <div>
        <h3 class="doctor-section">Appointments</h3>
        <p class="list-helper">Search your list, filter by status, and open the next visit. Only your own schedule appears here.</p>
      </div>
      <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
    </div>

    <div class="filter-bar">
      <input v-model="appointmentSearch" class="doctor-search" aria-label="Search appointments" placeholder="Search patient or ID..." />
      <div class="filter-tabs">
        <button v-for="tab in appointmentTabs" :key="tab.key" :class="['filter-tab', { active: appointmentStatus === tab.key }]" @click="appointmentStatus = tab.key">
          {{ tab.label }} <b>{{ tab.count }}</b>
        </button>
      </div>
      <label class="sort-label">Sort
        <select v-model="appointmentSort">
          <option value="newest">Newest first</option>
          <option value="oldest">Oldest first</option>
        </select>
      </label>
    </div>

    <div v-if="filteredAppointments.length" class="doctor-list">
      <div v-for="(a, i) in filteredAppointments" :key="a.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
        <div class="doctor-row-main">
          <div class="doctor-head">
            <span class="mono-pill">{{ a.appointmentNo }}</span>
            <span :class="['status-pill', appointmentStatusClass(a.status)]">{{ a.status }}</span>
          </div>
          <div class="doctor-title">{{ a.patient?.name || ('Patient #' + a.patientId) }}</div>
          <div class="doctor-meta">{{ a.schedule?.scheduleDate }} · {{ a.schedule?.timeSlot }} · {{ a.schedule?.department }}</div>
          <StatusTimeline :steps="['Booked', 'Visit', 'Completed']" :current="appointmentTimeline(a)" :tone="a.status === 'CANCELLED' ? 'bad' : 'ok'" compact />
        </div>
        <div class="doctor-actions">
          <button v-if="a.status === 'BOOKED'" class="btn-outline" @click="complete(a)">Complete visit</button>
          <template v-else-if="a.status === 'COMPLETED'">
            <span v-if="activePrescription(a)" class="status-pill done">Prescribed</span>
            <button v-else-if="rejectedPrescription(a)" class="btn-orange" @click="openEdit(rejectedPrescription(a))">Fix prescription</button>
            <button v-else class="btn-orange" @click="openPrescribe(a)">Prescribe</button>
          </template>
        </div>
      </div>
    </div>
    <div v-else class="empty-rich">
      <span class="icon-badge"><AppIcon name="calendar" :size="24" /></span>
      <h3>{{ appointments.length ? 'No appointments match these filters.' : 'No appointments yet.' }}</h3>
      <p>{{ appointments.length ? 'Try another status, clear the search, or refresh the list.' : 'A patient booking from the patient portal will appear in this list.' }}</p>
      <button v-if="appointments.length" class="btn-outline" @click="clearAppointmentFilters">Clear filters</button>
    </div>
    </template>

    <div v-if="formOpen" class="prescribe-card">
      <div class="prescribe-head">
        <h3 class="doctor-section">
          {{ editing ? ('Edit prescription #' + editing.id) : ('Prescribe for ' + patientLabel) }}
        </h3>
        <p v-if="editing && editing.rejectReason" class="muted">Reason: {{ editing.rejectReason }}</p>
      </div>

      <form @submit.prevent="submitPrescription">
        <div v-for="row in rows" :key="row.key" class="rx-row">
          <label class="rx-field rx-med">
            <span>Medicine</span>
            <select v-model.number="row.medicineId" required @change="onMedicineChange(row)">
              <option :value="null" disabled>Select medicine</option>
              <option v-for="m in medicines" :key="m.id" :value="m.id" :disabled="medicineTaken(m.id, row)">
                {{ m.name }} · {{ availableLabel(m) }}
              </option>
            </select>
          </label>

          <label class="rx-field">
            <span>Dose</span>
            <span class="rx-dose-inputs">
              <input v-model.number="row.doseAmount" type="number" min="0.25" step="0.25" required @input="recalc(row)" />
              <input v-model.trim="row.doseUnit" placeholder="unit" required />
            </span>
          </label>

          <label class="rx-field rx-short">
            <span>Times/day</span>
            <select v-model.number="row.timesPerDay" @change="recalc(row)">
              <option v-for="n in 4" :key="n" :value="n">{{ n }}</option>
            </select>
          </label>

          <label class="rx-field rx-short">
            <span>Duration (days)</span>
            <input v-model.number="row.durationDays" type="number" min="1" max="90" required @input="recalc(row)" />
          </label>

          <label class="rx-field rx-short">
            <span>Quantity</span>
            <input v-model.number="row.quantity" type="number" min="1" required />
          </label>

          <button type="button" class="btn-danger rx-remove" :disabled="rows.length === 1" @click="removeRow(row)">Remove</button>
        </div>

        <div class="rx-actions">
          <button type="button" class="btn-outline" @click="addRow">+ Add medicine</button>
          <button type="submit" class="btn-orange" :disabled="issuing">
            {{ issuing ? 'Saving…' : (editing ? 'Resubmit prescription' : 'Issue prescription') }}
          </button>
          <button type="button" class="btn-outline" :disabled="issuing" @click="resetForm">Cancel</button>
        </div>
      </form>
    </div>

    <template v-if="section === 'prescriptions'">
    <div class="doctor-toolbar" id="prescriptions-section" style="margin-top: 24px;">
      <div>
        <h3 class="doctor-section">My prescriptions</h3>
        <p class="list-helper">Search the prescriptions you issued, follow the pharmacist review, and edit a rejected one before resubmitting.</p>
      </div>
      <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
    </div>

    <div class="filter-bar">
      <input v-model="prescriptionSearch" class="doctor-search" aria-label="Search prescriptions" placeholder="Search patient or Rx..." />
      <div class="filter-tabs">
        <button v-for="tab in prescriptionTabs" :key="tab.key" :class="['filter-tab', { active: prescriptionStatus === tab.key }]" @click="prescriptionStatus = tab.key">
          {{ tab.label }} <b>{{ tab.count }}</b>
        </button>
      </div>
      <label class="sort-label">Sort
        <select v-model="prescriptionSort">
          <option value="newest">Newest first</option>
          <option value="oldest">Oldest first</option>
          <option value="patient">Patient A–Z</option>
        </select>
      </label>
    </div>

    <div v-if="filteredPrescriptions.length" class="doctor-list">
      <div v-for="(p, i) in filteredPrescriptions" :key="p.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
        <div class="doctor-row-main">
          <div class="doctor-head">
            <span class="mono-pill">#{{ p.id }}</span>
            <span :class="['status-pill', prescriptionStatusClass(p.status)]">{{ p.status }}</span>
          </div>
          <div class="doctor-title">{{ p.patientName }}</div>
          <div class="presc-items">
            <span v-for="(med, idx) in p.items" :key="med.id ?? idx">
              {{ med.medicineName }} ×{{ med.quantity }}
              <template v-if="formatDosage(med, lang)"> · {{ formatDosage(med, lang) }}</template>
            </span>
          </div>
          <div v-if="p.rejectReason" class="doctor-meta">Reason: {{ p.rejectReason }}</div>
          <StatusTimeline :steps="['Received', 'Approved', 'Ordered', 'Dispensed']" :current="prescriptionTimeline(p)" :tone="p.status === 'REJECTED' ? 'bad' : 'ok'" compact />
        </div>
        <div class="rx-side">
          <span class="muted">{{ formatDateTime(p.createTime) }}</span>
          <button v-if="canEdit(p)" class="btn-outline" type="button" @click="openEdit(p)">Edit &amp; resubmit</button>
        </div>
      </div>
    </div>
    <div v-else class="empty-rich">
      <span class="icon-badge"><AppIcon name="file" :size="24" /></span>
      <h3>{{ prescriptions.length ? 'No prescriptions match these filters.' : 'No prescriptions issued yet.' }}</h3>
      <p>{{ prescriptions.length ? 'Try another status, clear the search, or reset the sort.' : 'Complete a visit and issue a prescription; it will appear here with the pharmacist status.' }}</p>
      <button v-if="prescriptions.length" class="btn-outline" @click="clearPrescriptionFilters">Clear filters</button>
    </div>
    </template>

    <div class="page-extras">
      <GuidePanel eyebrow="Prescription workflow" title="From visit to pickup." text="The doctor owns the visit and prescription; the pharmacist owns review and dispensing." icon="file" :items="dashboard.workflow" />
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Doctor help</span><h3>Visits and prescriptions.</h3></div>
          <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
        </div>
        <FaqList :items="doctorFaqs" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { lang, words } from '../admin-portal/src/i18n.js'
import { useAutoRefresh } from './useAutoRefresh.js'
import { formatDosage, suggestedQuantity } from './dosage.js'
import { createApi } from './api.js'
import { todayString } from './date.js'
import { appointmentStatusClass, prescriptionStatusClass, prescriptionTimeline } from './status.js'
import { formatDateTime } from './format.js'
import AppIcon from './AppIcon.vue'
import StatusTimeline from './StatusTimeline.vue'
import FaqList from './FaqList.vue'
import GuidePanel from './GuidePanel.vue'
import { dashboardContent, notices } from './clinicContent.js'

const props = defineProps({
  token: { type: String, default: '' },
  doctorName: { type: String, default: '' },
  section: { type: String, default: 'appointments' }
})

const emit = defineEmits(['update:section'])

const api = createApi(() => props.token)
const dashboard = dashboardContent.doctor
const appointments = ref([])
const prescriptions = ref([])
const medicines = ref([])
const message = ref('')
const messageError = ref(false)
const selected = ref(null)
const editing = ref(null)
const rows = ref([])
const issuing = ref(false)
const appointmentSearch = ref('')
const appointmentStatus = ref('ALL')
const appointmentSort = ref('newest')
const prescriptionSearch = ref('')
const prescriptionStatus = ref('ALL')
const prescriptionSort = ref('newest')
let rowSeq = 0

const completed = computed(() => appointments.value.filter(a => a.status === 'COMPLETED').length)
const todayCount = computed(() => appointments.value.filter(a => String(a.schedule?.scheduleDate) === todayString()).length)
const upcomingBooked = computed(() => appointments.value
  .filter(a => a.status === 'BOOKED' && String(a.schedule?.scheduleDate) >= todayString())
  .sort((a, b) => (String(a.schedule?.scheduleDate) + String(a.schedule?.timeSlot))
    .localeCompare(String(b.schedule?.scheduleDate) + String(b.schedule?.timeSlot))))
const latestBooked = computed(() => appointments.value
  .filter(a => a.status === 'BOOKED')
  .sort((a, b) => (String(b.schedule?.scheduleDate) + String(b.schedule?.timeSlot))
    .localeCompare(String(a.schedule?.scheduleDate) + String(a.schedule?.timeSlot))))
const nextAppointment = computed(() => upcomingBooked.value[0] || latestBooked.value[0] || null)
const nextIsUpcoming = computed(() => upcomingBooked.value.length > 0)
const formOpen = computed(() => selected.value !== null || editing.value !== null)

const appointmentTabs = computed(() => [
  { key: 'ALL', label: 'All', count: appointments.value.length },
  { key: 'BOOKED', label: 'Booked', count: appointments.value.filter(a => a.status === 'BOOKED').length },
  { key: 'COMPLETED', label: 'Completed', count: completed.value },
  { key: 'CANCELLED', label: 'Cancelled', count: appointments.value.filter(a => a.status === 'CANCELLED').length }
])

const filteredAppointments = computed(() => {
  const q = appointmentSearch.value.trim().toLowerCase()
  return appointments.value.filter(a => {
    if (appointmentStatus.value !== 'ALL' && a.status !== appointmentStatus.value) return false
    if (!q) return true
    return String(a.patient?.name || a.patientId).toLowerCase().includes(q)
      || String(a.appointmentNo).toLowerCase().includes(q)
      || String(a.schedule?.department).toLowerCase().includes(q)
  }).slice().sort((a, b) => {
    const da = String(a.schedule?.scheduleDate) + String(a.schedule?.timeSlot)
    const db = String(b.schedule?.scheduleDate) + String(b.schedule?.timeSlot)
    return appointmentSort.value === 'oldest' ? da.localeCompare(db) : db.localeCompare(da)
  })
})

const prescriptionTabs = computed(() => [
  { key: 'ALL', label: 'All', count: prescriptions.value.length },
  { key: 'RECEIVED', label: 'Review', count: prescriptions.value.filter(p => p.status === 'RECEIVED').length },
  { key: 'APPROVED', label: 'Approved', count: prescriptions.value.filter(p => p.status === 'APPROVED').length },
  { key: 'REJECTED', label: 'Rejected', count: prescriptions.value.filter(p => p.status === 'REJECTED').length },
  { key: 'ORDERED', label: 'Ordered', count: prescriptions.value.filter(p => p.status === 'ORDERED').length },
  { key: 'DISPENSED', label: 'Dispensed', count: prescriptions.value.filter(p => p.status === 'DISPENSED').length }
])

const filteredPrescriptions = computed(() => {
  const q = prescriptionSearch.value.trim().toLowerCase()
  return prescriptions.value.filter(p => {
    if (prescriptionStatus.value !== 'ALL' && p.status !== prescriptionStatus.value) return false
    if (!q) return true
    return String(p.patientName).toLowerCase().includes(q) || String(p.id).includes(q)
  }).slice().sort((a, b) => {
    if (prescriptionSort.value === 'patient') return String(a.patientName).localeCompare(String(b.patientName))
    return prescriptionSort.value === 'oldest' ? a.id - b.id : b.id - a.id
  })
})

const doctorFaqs = [
  { q: 'How do I complete a visit?', a: 'Press Complete visit on a BOOKED appointment. The status changes to COMPLETED and the prescribe action appears.' },
  { q: 'Can I edit a rejected prescription?', a: 'Yes. A rejected prescription can be opened, corrected, and resubmitted for pharmacist review.' },
  { q: 'Why is a prescription missing?', a: 'Use the status tabs or search by patient name. The list is filtered by the selected tab.' },
  { q: 'What happens after I prescribe?', a: 'The prescription moves to RECEIVED. The pharmacist approves or rejects it, then the patient can order it for pickup.' }
]

function appointmentTimeline(a) {
  if (a.status === 'COMPLETED') return 2
  return 0
}

function clearAppointmentFilters() {
  appointmentSearch.value = ''
  appointmentStatus.value = 'ALL'
  appointmentSort.value = 'newest'
}

function clearPrescriptionFilters() {
  prescriptionSearch.value = ''
  prescriptionStatus.value = 'ALL'
  prescriptionSort.value = 'newest'
}

function scrollTo(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function setSection(value) {
  emit('update:section', value)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
const patientLabel = computed(() => {
  const source = selected.value || null
  return source?.patient?.name || (source ? 'Patient #' + source.patientId : '')
})

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!props.token && !issuing.value && !formOpen.value
})

onMounted(() => loadAll(false))

async function loadAll(silent = false) {
  if (!silent) message.value = ''
  try {
    const [all, pres, meds] = await Promise.all([
      api('/appointment/findAll'),
      api(`/pharmacy/prescriptions/doctor/${encodeURIComponent(props.doctorName)}`),
      api('/pharmacy/medicines')
    ])
    appointments.value = (all || [])
      .filter(a => a.schedule && a.schedule.doctorName === props.doctorName)
      .sort((a, b) => String(b.schedule?.scheduleDate || '').localeCompare(String(a.schedule?.scheduleDate || '')))
    prescriptions.value = pres || []
    medicines.value = meds || []
  } catch (e) {
    if (!silent) {
      message.value = e.message
      messageError.value = true
    }
  }
}

async function complete(appointment) {
  if (!window.confirm('Complete this visit? This cannot be undone.')) return
  try {
    await api(`/appointment/${appointment.id}/complete`, { method: 'POST' })
    message.value = 'Visit completed. You can now issue a prescription.'
    messageError.value = false
    await loadAll(true)
  } catch (e) {
    message.value = e.message
    messageError.value = true
  }
}

function newRow() {
  return {
    key: ++rowSeq,
    medicineId: null,
    doseAmount: 1,
    doseUnit: 'tablet',
    timesPerDay: 1,
    durationDays: 1,
    quantity: 1
  }
}

function itemToRow(item) {
  const medicine = medicines.value.find(m => m.id === item.medicineId)
  return {
    key: ++rowSeq,
    medicineId: item.medicineId,
    doseAmount: item.doseAmount ?? 1,
    doseUnit: item.doseUnit || medicine?.unit || 'tablet',
    timesPerDay: item.timesPerDay ?? 1,
    durationDays: item.durationDays ?? 1,
    quantity: item.quantity ?? 1
  }
}

function openPrescribe(appointment) {
  selected.value = appointment
  editing.value = null
  rows.value = [newRow()]
  message.value = ''
  focusPrescribeForm()
}

function openEdit(prescription) {
  selected.value = null
  editing.value = prescription
  rows.value = prescription.items?.length ? prescription.items.map(itemToRow) : [newRow()]
  message.value = ''
  focusPrescribeForm()
}

function focusPrescribeForm() {
  nextTick(() => {
    document.querySelector('.prescribe-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  })
}

function resetForm() {
  selected.value = null
  editing.value = null
  rows.value = []
}

function addRow() {
  rows.value.push(newRow())
}

function removeRow(row) {
  if (rows.value.length === 1) return
  rows.value = rows.value.filter(r => r.key !== row.key)
}

function medicineAvailable(medicine) {
  return Math.max(0, Number(medicine.stock || 0) - Number(medicine.reservedStock || 0))
}

function availableLabel(medicine) {
  const available = medicineAvailable(medicine)
  return lang.value === 'zh' ? `${available} 可用` : `${available} available`
}

function medicineTaken(medicineId, currentRow) {
  return rows.value.some(r => r.key !== currentRow.key && r.medicineId === medicineId)
}

function onMedicineChange(row) {
  const medicine = medicines.value.find(m => m.id === row.medicineId)
  if (medicine?.unit) row.doseUnit = medicine.unit
  recalc(row)
}

function recalc(row) {
  row.quantity = suggestedQuantity(row.doseAmount, row.timesPerDay, row.durationDays)
}

function validateForm() {
  if (!rows.value.length) return 'Add at least one medicine.'
  const seen = new Set()
  for (const row of rows.value) {
    if (!row.medicineId) return 'Select a medicine for every row.'
    if (seen.has(row.medicineId)) return 'Each medicine can only be added once.'
    seen.add(row.medicineId)
    if (!(Number(row.doseAmount) > 0)) return 'Dose must be positive.'
    if (!row.doseUnit || !row.doseUnit.trim()) return 'Dose unit is required.'
    if (!(Number(row.timesPerDay) >= 1)) return 'Times per day is required.'
    if (!(Number(row.durationDays) >= 1)) return 'Duration must be at least 1 day.'
    if (!(Number(row.quantity) >= 1)) return 'Quantity must be at least 1.'
  }
  return null
}

async function submitPrescription() {
  if (issuing.value) return
  const problem = validateForm()
  if (problem) {
    message.value = problem
    messageError.value = true
    return
  }
  const items = rows.value.map(row => ({
    medicineId: row.medicineId,
    doseAmount: Number(row.doseAmount),
    doseUnit: row.doseUnit.trim(),
    timesPerDay: Number(row.timesPerDay),
    durationDays: Number(row.durationDays),
    quantity: Number(row.quantity)
  }))

  issuing.value = true
  message.value = ''
  try {
    if (editing.value) {
      await api(`/pharmacy/prescription/${editing.value.id}`, {
        method: 'PUT',
        body: JSON.stringify({ doctorName: props.doctorName, items })
      })
      message.value = 'Prescription resubmitted for pharmacist review.'
    } else {
      await api('/pharmacy/prescription', {
        method: 'POST',
        body: JSON.stringify({
          appointmentId: selected.value.id,
          patientId: selected.value.patientId,
          doctorName: props.doctorName,
          items
        })
      })
      message.value = 'Prescription issued.'
    }
    messageError.value = false
    resetForm()
    await loadAll(true)
  } catch (e) {
    message.value = e.message
    messageError.value = true
  } finally {
    issuing.value = false
  }
}

function prescriptionsFor(appointment) {
  return prescriptions.value.filter(p => p.appointmentId === appointment.id)
}

function activePrescription(appointment) {
  return prescriptionsFor(appointment).find(p => p.status !== 'REJECTED') || null
}

function rejectedPrescription(appointment) {
  return prescriptionsFor(appointment)
    .filter(p => p.status === 'REJECTED')
    .sort((a, b) => b.id - a.id)[0] || null
}

function canEdit(prescription) {
  if (prescription.status !== 'REJECTED') return false
  const siblings = prescriptions.value.filter(p => p.appointmentId === prescription.appointmentId)
  if (siblings.some(p => p.status !== 'REJECTED')) return false
  return !siblings.some(p => p.status === 'REJECTED' && p.id > prescription.id)
}

</script>

<style scoped>
.hero-banner { animation: fadeUp 0.32s cubic-bezier(0.22, 1, 0.36, 1) both; }
.hero-fade { color: rgba(255,255,255,0.80); }
.doctor-toolbar { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; margin-bottom: 10px; }
.doctor-section { font-size: 20px; letter-spacing: -0.02em; margin: 0; animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.list-helper { margin: 4px 0 0; max-width: 80ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.filter-bar { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 6px; margin-bottom: 10px; }
.doctor-search { padding: 7px 11px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.24); color: #fff; font-size: 10.5px; outline: none; min-width: 220px; }
.doctor-search::placeholder { color: rgba(255,255,255,0.4); }
.filter-tabs { display: flex; flex-wrap: wrap; gap: 4px; }
.filter-tab { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.15); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.6); font-family: inherit; font-size: 9px; cursor: pointer; }
.filter-tab b { margin-left: 3px; opacity: 0.7; }
.filter-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.sort-label { display: inline-flex; align-items: center; gap: 4px; color: rgba(255,255,255,0.48); font-size: 9px; }
.sort-label select { padding: 5px 6px; border-radius: 7px; border: 1px solid rgba(255,255,255,0.18); background: rgba(10,9,8,0.3); color: #fff; font-size: 9.5px; }
.sort-label select option { background: #18181b; }
.doctor-row-main { flex: 1; min-width: 250px; }
.doctor-list { display: grid; gap: 12px; }
.doctor-list .row-card { animation: fadeUp 0.28s cubic-bezier(0.22, 1, 0.36, 1) backwards; }
.doctor-head { display: flex; gap: 8px; align-items: center; margin-bottom: 6px; flex-wrap: wrap; }
.doctor-title { font-size: 16px; font-weight: 600; }
.doctor-meta { font-size: 13px; color: rgba(255,255,255,0.72); margin-top: 4px; }
.doctor-actions { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }

.prescribe-card {
  margin-top: 18px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(10,9,8,0.18);
  border: 1px solid rgba(255,255,255,0.18);
  animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both;
}
.prescribe-head { margin-bottom: 14px; }
.prescribe-head .muted { margin: 6px 0 0; }

.rx-row {
  display: grid;
  grid-template-columns: minmax(160px, 2.2fr) minmax(150px, 1.6fr) 92px 110px 92px auto;
  gap: 10px;
  align-items: end;
  padding: 12px;
  margin-bottom: 10px;
  border-radius: 14px;
  background: rgba(255,255,255,0.04);
  border: 1px solid rgba(255,255,255,0.12);
}
.rx-field { display: flex; flex-direction: column; gap: 5px; min-width: 0; }
.rx-field > span { font-size: 11px; font-weight: 600; color: rgba(255,255,255,0.62); }
.rx-field input,
.rx-field select {
  width: 100%;
  padding: 9px 10px;
  border-radius: 10px;
  border: 1px solid rgba(255,255,255,0.26);
  background: rgba(10,9,8,0.24);
  color: #fff;
  font-size: 13px;
  font-family: inherit;
}
.rx-field select option { background: #18181b; color: #fff; }
.rx-dose-inputs { display: flex; gap: 6px; }
.rx-dose-inputs input:first-child { flex: 1; min-width: 0; }
.rx-dose-inputs input:last-child { width: 72px; flex: none; }
.rx-remove { align-self: end; height: 38px; padding: 0 14px; }
.rx-actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 4px; }

.presc-items { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 6px; }
.presc-items span {
  font-size: 12px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.16);
}
.rx-side { display: flex; flex-direction: column; align-items: flex-end; gap: 8px; }
.status-pill.done { background: #e0e7ff; color: #3730a3; }
.muted { font-size: 12px; color: rgba(255,255,255,0.6); }

.hero-actions { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 14px; }
.hero-actions .doctor-tab.active {
  background: #ff7a1a !important;
  border-color: #ff7a1a !important;
  color: #ffffff !important;
  box-shadow: 0 8px 18px rgba(255, 90, 0, 0.32) !important;
}
.hero-actions .doctor-tab.active:hover:not(:disabled) {
  background: #ff6a12 !important;
  border-color: #ff6a12 !important;
}
.doctor-overview { display: grid; gap: 12px; margin-bottom: 16px; }
.overview-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; }
.card-head h3 { margin: 5px 0 0; font-size: 18px; letter-spacing: -0.02em; }
.card-copy { margin: 11px 0 0; color: rgba(255,255,255,0.65); font-size: 12px; line-height: 1.6; }
.card-actions { display: flex; flex-wrap: wrap; gap: 7px; margin-top: 13px; }
.next-visit { display: grid; gap: 4px; margin-top: 12px; padding: 10px 11px; border-radius: 10px; background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.1); }
.next-visit b { font-size: 15px; }
.next-visit span { color: rgba(255,255,255,0.55); font-size: 10.5px; }
.next-visit .next-past-note { color: #f0b28f; font-size: 9.5px; }
.checklist { display: grid; gap: 6px; margin-top: 11px; }
.checklist-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.checklist-number { flex: none; width: 22px; height: 22px; display: inline-flex; align-items: center; justify-content: center; border-radius: 7px; background: rgba(255,106,18,0.12); color: #ff8a3d; font-size: 8.5px; font-weight: 700; }
.checklist-row div { display: grid; gap: 1px; }
.checklist-row b { font-size: 10.5px; }
.checklist-row span:not(.checklist-number) { color: rgba(255,255,255,0.54); font-size: 9.5px; line-height: 1.45; }
.notice-list { display: grid; gap: 7px; margin-top: 11px; }
.notice-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.notice-row div { display: grid; gap: 2px; }
.notice-row b { font-size: 10.5px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.54); font-size: 9.5px; line-height: 1.45; }
.notice-tag { flex: none; padding: 2px 6px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 8px; font-weight: 700; text-transform: uppercase; }
.empty-rich { padding: 24px 20px; border-radius: 15px; background: rgba(10,9,8,0.3); border: 1px solid rgba(255,255,255,0.14); text-align: center; }
.empty-rich h3 { margin: 8px 0 4px; font-size: 16px; }
.empty-rich p { margin: 0 auto; max-width: 55ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
@media (max-width: 900px) {
  .rx-row { grid-template-columns: 1fr 1fr; align-items: stretch; }
  .rx-med { grid-column: 1 / -1; }
  .rx-remove { align-self: center; }
  .overview-grid, .page-extras { grid-template-columns: 1fr; }
  .doctor-search { min-width: 100%; }
}
</style>
