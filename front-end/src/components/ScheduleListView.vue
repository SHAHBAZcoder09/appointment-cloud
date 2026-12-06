<template>
  <div>

    <div class="hero-panel">
      <div class="hero-inner">
        <div>
          <div class="hero-pill">
            <span :class="['dot', clinicConfig?.bookingOpen ? 'open' : 'paused']"></span>
            <span>{{ clinicConfig?.bookingNotice || 'Clinic booking is OPEN!' }}</span>
          </div>
          <h1 class="hero-title">
            <span v-for="(w,i) in words('Board-Certified')" :key="'st1'+i" class="hover-word">{{ w }}</span><br />
            <span><span v-for="(w,i) in words('Clinic Specialists.')" :key="'st2'+i" class="hover-word">{{ w }}</span></span>
          </h1>
        </div>
        <div class="hero-metrics">
          <div class="metric-glass">
            <b>{{ doctorCount }}</b>
            <span>Doctors Available</span>
          </div>
          <div class="metric-glass">
            <b>{{ totalOpenSlots }}</b>
            <span>Open Slots</span>
          </div>
        </div>
      </div>
    </div>

    <div class="toolbar">
      <div class="dept-pills">
        <button v-for="dept in departments" :key="dept" @click="selectedDept = dept"
          :class="['dept-pill', { active: selectedDept === dept }]">{{ dept }}</button>
      </div>
      <div class="toolbar-right">
        <input v-model="search" placeholder="Search doctor or specialty..." class="search-input" />
        <button v-if="isAdmin" @click="showAdd = !showAdd" class="btn-dark-pill">
          {{ showAdd ? 'Close' : '+ Add Doctor' }}
        </button>
        <button @click="loadAll" class="btn-light-pill">Refresh</button>
      </div>
    </div>

    <form v-if="showAdd && isAdmin" @submit.prevent="addDoctor" class="add-card">
      <input v-model="newDoc.doctorName" placeholder="Doctor Name (e.g. Dr. Ali)" required />
      <input v-model="newDoc.department" placeholder="Department" required />
      <input v-model="newDoc.scheduleDate" placeholder="Date (2026-11-25)" required />
      <input v-model="newDoc.timeSlot" placeholder="Time (09:00-11:00)" required />
      <input v-model.number="newDoc.totalQuota" type="number" placeholder="Slots" required />
      <input v-model.number="newDoc.fee" type="number" placeholder="Fee (¥)" required />
      <button type="submit" class="btn-orange-pill">Save Schedule</button>
    </form>

    <p v-if="statusMsg" :class="['feedback', isError ? 'err' : 'ok']">{{ statusMsg }}</p>
    <p v-if="loading" style="color:#71717a;font-size:14px;">Loading specialists...</p>

    <div class="doc-grid">
      <div v-for="(s, idx) in doctorCards" :key="s.id" class="doc-card" :style="{ animationDelay: (idx * 45) + 'ms' }">
        <div>
          <div class="doc-top">
            <span class="dept-tag">{{ s.department }}</span>
            <span class="fee-tag">¥{{ s.fee }}</span>
          </div>
          <h3 class="doc-name">{{ s.doctorName }}</h3>
          <div class="doc-meta">
            {{ s.scheduleDate }} · {{ s.timeSlot }}
            <span v-if="s.slots.length > 1"> · +{{ s.slots.length - 1 }} more date{{ s.slots.length > 2 ? 's' : '' }}</span>
          </div>

          <div class="quota-box">
            <div class="quota-labels">
              <span>Available Quota</span>
              <b>{{ s.availableQuota }} / {{ s.totalQuota }}</b>
            </div>
            <div class="quota-track">
              <div class="quota-fill" :style="{ width: (s.availableQuota / s.totalQuota * 100) + '%' }"></div>
            </div>
          </div>
        </div>

        <button
          :disabled="s.availableQuota <= 0 || bookingId === s.id || (clinicConfig && !clinicConfig.bookingOpen)"
          @click="book(s.id)"
          :class="['book-btn', { disabled: s.availableQuota <= 0 || (clinicConfig && !clinicConfig.bookingOpen) }]">
          {{ bookingId === s.id ? 'Booking...' : (s.availableQuota <= 0 ? 'Fully Booked' : 'Book Appointment') }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { words } from '../i18n'

const props = defineProps(['patient', 'token', 'isAdmin'])
const emit = defineEmits(['booked'])

const schedules = ref([])
const clinicConfig = ref(null)
const selectedDept = ref('All')
const search = ref('')
const showAdd = ref(false)
const newDoc = reactive({ doctorName: '', department: '', scheduleDate: '2026-11-25', timeSlot: '09:00-11:00', totalQuota: 5, fee: 45 })
const loading = ref(false)
const bookingId = ref(null)
const statusMsg = ref('')
const isError = ref(false)

const today = (() => {
  const d = new Date()
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
})()
const upcoming = computed(() => schedules.value.filter(s => String(s.scheduleDate) >= today))
const doctorCount = computed(() => new Set(upcoming.value.map(s => s.doctorName)).size)
const departments = computed(() => ['All', ...new Set(upcoming.value.map(s => s.department))])
const totalOpenSlots = computed(() => upcoming.value.reduce((acc, s) => acc + (s.availableQuota || 0), 0))
const filtered = computed(() =>
  upcoming.value.filter(s =>
    (selectedDept.value === 'All' || s.department === selectedDept.value) &&
    (s.doctorName.toLowerCase().includes(search.value.toLowerCase()) ||
     s.department.toLowerCase().includes(search.value.toLowerCase()))
  )
)
// One card per doctor. A doctor with several future dates shows the nearest one.
const doctorCards = computed(() => {
  const groups = new Map()
  for (const s of filtered.value) {
    if (!groups.has(s.doctorName)) groups.set(s.doctorName, [])
    groups.get(s.doctorName).push(s)
  }
  return [...groups.values()].map(slots => {
    slots.sort((a, b) => (a.scheduleDate + a.timeSlot).localeCompare(b.scheduleDate + b.timeSlot))
    return { ...slots[0], slots }
  })
})

async function loadAll() {
  loading.value = true
  try {
    const [sRes, cRes] = await Promise.all([
      fetch('http://localhost:7000/schedule/findAll'),
      fetch('http://localhost:7000/schedule/config')
    ])
    const sData = await sRes.json()
    schedules.value = sData.data || []
    if (cRes.ok) { const cData = await cRes.json(); clinicConfig.value = cData.data }
  } catch (e) {
    statusMsg.value = 'Failed to load: ' + e.message; isError.value = true
  } finally { loading.value = false }
}

async function addDoctor() {
  const res = await fetch('http://localhost:7000/schedule/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${props.token}` },
    body: JSON.stringify(newDoc)
  })
  const data = await res.json()
  if (data.code === 200) {
    statusMsg.value = `Added ${newDoc.doctorName}!`; isError.value = false
    showAdd.value = false; newDoc.doctorName = ''; newDoc.department = ''
    await loadAll()
  } else {
    statusMsg.value = data.message || 'Failed to add'; isError.value = true
  }
}

async function book(scheduleId) {
  bookingId.value = scheduleId; statusMsg.value = ''
  try {
    const res = await fetch(`http://localhost:7000/appointment/book/${props.patient.id}/${scheduleId}`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${props.token}` }
    })
    const data = await res.json()
    if (data.code === 200) {
      statusMsg.value = `Confirmed! Appointment No: ${data.data.appointmentNo}`; isError.value = false
      await loadAll(); emit('booked')
    } else {
      statusMsg.value = data.message || 'Booking failed'; isError.value = true
    }
  } catch (e) {
    statusMsg.value = 'Error: ' + e.message; isError.value = true
  } finally { bookingId.value = null }
}

onMounted(loadAll)
</script>

<style scoped>
.dot { width: 8px; height: 8px; border-radius: 50%; }
.dot.open { background: #4ade80; box-shadow: 0 0 8px #4ade80; }
.dot.paused { background: #f87171; }

.toolbar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 20px; }
.dept-pills { display: flex; flex-wrap: wrap; gap: 6px; }
.dept-pill { padding: 8px 16px; border-radius: 999px; border: 1px solid #e4e4e7; background: #fff; color: #52525b; font-size: 13px; font-weight: 500; cursor: pointer; }
.dept-pill:hover { border-color: #18181b; transform: translateY(-1px); }
.dept-pill.active { background: #18181b; color: #fff; border-color: #18181b; }
.toolbar-right { display: flex; flex-wrap: wrap; gap: 8px; }
.search-input { padding: 9px 14px; border-radius: 999px; border: 1px solid #e4e4e7; font-size: 13px; outline: none; min-width: 210px; transition: border-color 0.18s; }
.search-input:focus { border-color: #d87433; }
.btn-dark-pill { padding: 9px 16px; border-radius: 999px; border: none; background: #18181b; color: #fff; font-size: 13px; font-weight: 600; cursor: pointer; }
.btn-dark-pill:hover { transform: translateY(-1px); }
.btn-light-pill { padding: 9px 16px; border-radius: 999px; border: 1px solid #e4e4e7; background: #fff; color: #18181b; font-size: 13px; font-weight: 500; cursor: pointer; }
.btn-light-pill:hover { border-color: #18181b; transform: translateY(-1px); }
.btn-orange-pill { padding: 9px 16px; border-radius: 999px; border: none; background: #e86c2c; color: #fff; font-size: 13px; font-weight: 600; cursor: pointer; }

.add-card { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; padding: 18px; border-radius: 20px; background: #faf9f7; border: 1px solid #eceae4; margin-bottom: 20px; animation: fadeUp 0.22s ease both; }
.add-card input { padding: 9px 12px; border-radius: 10px; border: 1px solid #e4e4e7; font-size: 13px; }
.feedback { padding: 12px 16px; border-radius: 14px; font-size: 13px; font-weight: 600; margin-bottom: 18px; animation: fadeUp 0.2s ease both; }
.feedback.ok { background: #ecfdf5; color: #059669; }
.feedback.err { background: #fef2f2; color: #dc2626; }

.doc-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 18px; }
.doc-card {
  border-radius: 22px; padding: 24px; background: #faf9f7; border: 1px solid #eceae4;
  display: flex; flex-direction: column; justify-content: space-between;
  transition: transform 0.2s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.2s ease, border-color 0.2s ease;
  animation: fadeUp 0.28s cubic-bezier(0.22, 1, 0.36, 1) backwards;
}
.doc-card:hover { transform: translateY(-4px); box-shadow: 0 16px 34px rgba(24,24,27,0.08); border-color: #d6d3cd; }
.doc-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.dept-tag { padding: 5px 12px; border-radius: 999px; background: #fff; border: 1px solid #e4e4e7; font-size: 12px; font-weight: 500; color: #52525b; }
.fee-tag { font-size: 18px; font-weight: 600; color: #18181b; }
.doc-name { margin: 0 0 6px; font-size: 20px; letter-spacing: -0.02em; font-weight: 600; }
.doc-meta { font-size: 13px; color: #71717a; margin-bottom: 18px; }
.quota-box { padding: 12px 14px; border-radius: 14px; background: #fff; border: 1px solid #eceae4; margin-bottom: 18px; }
.quota-labels { display: flex; justify-content: space-between; font-size: 12px; color: #71717a; margin-bottom: 8px; }
.quota-labels b { color: #18181b; }
.quota-track { height: 6px; border-radius: 999px; background: #f4f4f5; overflow: hidden; }
.quota-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, #8f7a6d, #e86c2c); transition: width 0.35s cubic-bezier(0.22, 1, 0.36, 1); }
.book-btn { width: 100%; padding: 11px; border-radius: 999px; border: none; background: #18181b; color: #fff; font-size: 13px; font-weight: 600; cursor: pointer; }
.book-btn:hover:not(.disabled) { background: #e86c2c; transform: translateY(-1px); box-shadow: 0 6px 16px rgba(232,108,44,0.28); }
.book-btn.disabled { background: #d4d4d8; cursor: not-allowed; }
</style>
