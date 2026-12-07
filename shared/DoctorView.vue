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
          <div class="stat-box"><b>{{ completed }}</b><span>Completed</span></div>
          <div class="stat-box"><b>{{ prescriptions.length }}</b><span>Prescriptions</span></div>
        </div>
      </div>
    </div>

    <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

    <div class="doctor-toolbar">
      <h3 class="doctor-section">Appointments</h3>
      <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
    </div>

    <div class="doctor-list">
      <div v-for="(a, i) in appointments" :key="a.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
        <div>
          <div class="doctor-head">
            <span class="mono-pill">{{ a.appointmentNo }}</span>
            <span :class="['status-pill', statusClass(a.status)]">{{ a.status }}</span>
          </div>
          <div class="doctor-title">{{ a.patient?.name || ('Patient #' + a.patientId) }}</div>
          <div class="doctor-meta">
            {{ a.schedule?.scheduleDate }} · {{ a.schedule?.timeSlot }} · {{ a.schedule?.department }}
          </div>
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
    <div v-if="!appointments.length" class="empty-box">No appointments yet.</div>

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

    <h3 class="doctor-section" style="margin-top: 26px;">My prescriptions</h3>
    <div class="doctor-list">
      <div v-for="(p, i) in prescriptions" :key="p.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
        <div>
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
        </div>
        <div class="rx-side">
          <span class="muted">{{ p.createTime }}</span>
          <button v-if="canEdit(p)" class="btn-outline" type="button" @click="openEdit(p)">Edit &amp; resubmit</button>
        </div>
      </div>
    </div>
    <div v-if="!prescriptions.length" class="empty-box">No prescriptions issued yet.</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { lang, words } from '../admin-portal/src/i18n.js'
import { useAutoRefresh } from './useAutoRefresh.js'
import { formatDosage, suggestedQuantity } from './dosage.js'

const props = defineProps({
  token: { type: String, default: '' },
  doctorName: { type: String, default: '' }
})

const BASE = 'http://localhost:7000'
const appointments = ref([])
const prescriptions = ref([])
const medicines = ref([])
const message = ref('')
const messageError = ref(false)
const selected = ref(null)
const editing = ref(null)
const rows = ref([])
const issuing = ref(false)
let rowSeq = 0

const completed = computed(() => appointments.value.filter(a => a.status === 'COMPLETED').length)
const formOpen = computed(() => selected.value !== null || editing.value !== null)
const patientLabel = computed(() => {
  const source = selected.value || null
  return source?.patient?.name || (source ? 'Patient #' + source.patientId : '')
})

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!props.token && !issuing.value && !formOpen.value
})

onMounted(() => loadAll(false))

async function api(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${props.token}`,
      ...(options.headers || {})
    }
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`)
  if (data.code && data.code !== 200) throw new Error(data.message || 'Request failed')
  return data.data
}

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
  try {
    await api(`/appointment/${appointment.id}/complete`, { method: 'POST' })
    message.value = ''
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
}

function openEdit(prescription) {
  selected.value = null
  editing.value = prescription
  rows.value = prescription.items?.length ? prescription.items.map(itemToRow) : [newRow()]
  message.value = ''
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

function statusClass(status) {
  if (status === 'COMPLETED') return 'done'
  if (status === 'CANCELLED') return 'off'
  return 'ok'
}

function prescriptionStatusClass(status) {
  if (status === 'REJECTED') return 'off'
  if (status === 'DISPENSED') return 'done'
  return 'ok'
}
</script>

<style scoped>
.hero-banner { animation: fadeUp 0.32s cubic-bezier(0.22, 1, 0.36, 1) both; }
.hero-fade { color: rgba(255,255,255,0.80); }
.doctor-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 12px; }
.doctor-section { font-size: 20px; letter-spacing: -0.02em; margin: 0; animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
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

@media (max-width: 900px) {
  .rx-row { grid-template-columns: 1fr 1fr; align-items: stretch; }
  .rx-med { grid-column: 1 / -1; }
  .rx-remove { align-self: center; }
}
</style>
