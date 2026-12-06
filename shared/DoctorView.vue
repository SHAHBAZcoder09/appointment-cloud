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

    <p v-if="message" class="auth-msg err">{{ message }}</p>

    <h3 class="doctor-section">Appointments</h3>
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
          <button v-if="a.status === 'COMPLETED'" class="btn-orange" @click="selected = a">Prescribe</button>
        </div>
      </div>
    </div>
    <div v-if="!appointments.length" class="empty-box">No appointments for you.</div>

    <div v-if="selected" class="prescribe-card">
      <h3 class="doctor-section">
        Prescribe for {{ selected.patient?.name || ('Patient #' + selected.patientId) }}
      </h3>
      <form class="add-grid" @submit.prevent="prescribe">
        <select v-model.number="item.medicineId" required>
          <option :value="null" disabled>Select medicine</option>
          <option v-for="m in medicines" :key="m.id" :value="m.id">{{ m.name }} ({{ m.stock }})</option>
        </select>
        <input v-model="item.dosage" placeholder="Dosage (1 tablet daily)" />
        <input v-model.number="item.quantity" type="number" min="1" placeholder="Quantity" required />
        <button class="btn-orange" type="submit" :disabled="issuing">{{ issuing ? 'Issuing…' : 'Issue prescription' }}</button>
        <button class="btn-outline" type="button" :disabled="issuing" @click="selected = null">Cancel</button>
      </form>
    </div>

    <h3 class="doctor-section" style="margin-top: 26px;">My prescriptions</h3>
    <div class="doctor-list">
      <div v-for="(p, i) in prescriptions" :key="p.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
        <div>
          <div class="doctor-head">
            <span class="mono-pill">{{ p.saving ? 'NEW' : '#' + p.id }}</span>
            <span :class="['status-pill', p.saving || p.status === 'ISSUED' ? 'ok' : 'done']">{{ p.saving ? 'SAVING…' : p.status }}</span>
          </div>
          <div class="doctor-title">{{ p.patientName }}</div>
          <div class="presc-items">
            <span v-for="(i, idx) in p.items" :key="i.id ?? idx">{{ i.medicineName }} ×{{ i.quantity }}</span>
          </div>
        </div>
        <span class="muted">{{ p.createTime }}</span>
      </div>
    </div>
    <div v-if="!prescriptions.length" class="empty-box">No prescriptions issued yet.</div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { words } from '../admin-portal/src/i18n.js'

const props = defineProps({
  token: { type: String, default: '' },
  doctorName: { type: String, default: '' }
})

const BASE = 'http://localhost:7000'
const appointments = ref([])
const prescriptions = ref([])
const medicines = ref([])
const message = ref('')
const selected = ref(null)
const issuing = ref(false)
const item = reactive({ medicineId: null, dosage: '1 tablet daily', quantity: 1 })

const completed = computed(() => appointments.value.filter(a => a.status === 'COMPLETED').length)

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

async function loadAppointments() {
  const all = await api('/appointment/findAll')
  appointments.value = (all || [])
    .filter(a => a.schedule && a.schedule.doctorName === props.doctorName)
    .sort((a, b) => String(b.schedule?.scheduleDate || '').localeCompare(String(a.schedule?.scheduleDate || '')))
}

async function loadPrescriptions() {
  prescriptions.value = await api(`/pharmacy/prescriptions/doctor/${encodeURIComponent(props.doctorName)}`) || []
}

async function loadAll() {
  message.value = ''
  try {
    const [, , meds] = await Promise.all([
      loadAppointments(),
      loadPrescriptions(),
      api('/pharmacy/medicines')
    ])
    medicines.value = meds || []
  } catch (e) {
    message.value = e.message
  }
}

async function complete(appointment) {
  try {
    await api(`/appointment/${appointment.id}/complete`, { method: 'POST' })
    message.value = ''
    await loadAppointments()
  } catch (e) {
    message.value = e.message
  }
}

async function prescribe() {
  if (!selected.value || issuing.value) return
  const appointment = selected.value
  const medicine = medicines.value.find(m => m.id === item.medicineId)
  const payload = {
    appointmentId: appointment.id,
    patientId: appointment.patientId,
    doctorName: props.doctorName,
    items: [{
      medicineId: item.medicineId,
      dosage: item.dosage,
      quantity: item.quantity
    }]
  }
  const tempId = 'temp-' + Date.now()
  const optimistic = {
    id: tempId,
    saving: true,
    status: 'ISSUED',
    patientName: appointment.patient?.name || ('Patient #' + appointment.patientId),
    doctorName: props.doctorName,
    createTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
    items: [{
      medicineId: item.medicineId,
      medicineName: medicine?.name || 'Medicine',
      quantity: item.quantity
    }]
  }
  prescriptions.value.unshift(optimistic)
  selected.value = null
  issuing.value = true
  try {
    const created = await api('/pharmacy/prescription', {
      method: 'POST',
      body: JSON.stringify(payload)
    })
    const at = prescriptions.value.findIndex(p => p.id === tempId)
    if (at >= 0 && created) prescriptions.value.splice(at, 1, created)
    message.value = 'Prescription issued.'
    item.medicineId = null
    item.quantity = 1
  } catch (e) {
    prescriptions.value = prescriptions.value.filter(p => p.id !== tempId)
    selected.value = appointment
    message.value = e.message
  } finally {
    issuing.value = false
  }
}

function statusClass(status) {
  if (status === 'COMPLETED') return 'done'
  if (status === 'CANCELLED') return 'off'
  return 'ok'
}

onMounted(loadAll)
</script>

<style scoped>
.hero-banner { animation: fadeUp 0.32s cubic-bezier(0.22, 1, 0.36, 1) both; }
.hero-fade { color: rgba(255,255,255,0.80); }
.doctor-section { font-size: 20px; letter-spacing: -0.02em; margin: 0 0 12px; animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.doctor-list { display: grid; gap: 12px; }
.doctor-list .row-card { animation: fadeUp 0.28s cubic-bezier(0.22, 1, 0.36, 1) backwards; }
.doctor-head { display: flex; gap: 8px; align-items: center; margin-bottom: 6px; flex-wrap: wrap; }
.doctor-title { font-size: 16px; font-weight: 600; }
.doctor-meta { font-size: 13px; color: rgba(255,255,255,0.72); margin-top: 4px; }
.doctor-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.prescribe-card {
  margin-top: 18px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(10,9,8,0.18);
  border: 1px solid rgba(255,255,255,0.18);
  animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both;
}
.prescribe-card .add-grid { margin-bottom: 0; }
.add-grid select {
  padding: 9px 12px;
  border-radius: 10px;
  border: 1px solid rgba(255,255,255,0.26);
  background: rgba(10,9,8,0.24);
  color: #fff;
  font-size: 13px;
}
.add-grid select option { background: #18181b; color: #fff; }
.presc-items { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 6px; }
.presc-items span {
  font-size: 12px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.16);
}
.status-pill.done { background: #e0e7ff; color: #3730a3; }
.muted { font-size: 12px; color: rgba(255,255,255,0.6); }
</style>
