<template>
  <div class="specialists-page">
    <div class="hero-panel">
      <div class="hero-inner">
        <div>
          <div class="hero-pill">
            <span :class="['dot', clinicConfig?.bookingOpen ? 'open' : 'paused']"></span>
            <span>{{ clinicConfig?.bookingNotice || 'Clinic booking is open.' }}</span>
          </div>
          <h1 class="hero-title">
            <span v-for="(w,i) in words('Clinic')" :key="'st1'+i" class="hover-word">{{ w }}</span><br />
            <span><span v-for="(w,i) in words('Specialists.')" :key="'st2'+i" class="hover-word">{{ w }}</span></span>
          </h1>
          <p class="hero-sub">Compare departments, choose a doctor, and pick the exact date and time that fits your day. Every card shows the remaining quota before you confirm.</p>
        </div>
        <div class="hero-metrics">
          <div class="metric-glass"><b>{{ doctorCount }}</b><span>Doctors Available</span></div>
          <div class="metric-glass"><b>{{ totalOpenSlots }}</b><span>Open Slots</span></div>
          <div class="metric-glass"><b>{{ nextAvailableLabel }}</b><span>Next Date</span></div>
        </div>
      </div>
    </div>

    <div class="summary-wrap">
      <SummaryCards :stats="summaryStats" />
    </div>

    <div class="page-heading">
      <div>
        <span class="section-eyebrow">Book a visit</span>
        <h2>Choose a specialist and an exact slot.</h2>
        <p>Filter by department or search by name. Each doctor card shows every upcoming date as a selectable chip, so you are not limited to the first slot.</p>
      </div>
      <div class="page-heading-actions">
        <button v-if="isAdmin" @click="showAdd = !showAdd" class="btn-outline">{{ showAdd ? 'Close form' : '+ Add Doctor' }}</button>
        <button @click="loadAll" class="btn-outline">Refresh</button>
      </div>
    </div>

    <div class="toolbar">
      <div class="dept-pills">
        <button v-for="dept in departments" :key="dept" @click="selectedDept = dept"
          :class="['dept-pill', { active: selectedDept === dept }]">{{ dept }}</button>
      </div>
      <div class="toolbar-right">
        <input v-model="search" aria-label="Search doctor or specialty" placeholder="Search doctor or specialty..." class="search-input" />
        <label class="sort-label">
          <span>Sort</span>
          <select v-model="sortBy">
            <option value="soonest">Soonest</option>
            <option value="name">Doctor A–Z</option>
            <option value="department">Department</option>
            <option value="slots">Most open slots</option>
          </select>
        </label>
        <label class="check-label"><input v-model="onlyAvailable" type="checkbox" /> Available only</label>
      </div>
    </div>

    <form v-if="showAdd && isAdmin" @submit.prevent="addDoctor" class="add-card">
      <input v-model="newDoc.doctorName" aria-label="Doctor name" placeholder="Doctor Name (e.g. Dr. Ali)" required />
      <input v-model="newDoc.department" aria-label="Department" placeholder="Department" required />
      <input v-model="newDoc.scheduleDate" aria-label="Schedule date" placeholder="Date (YYYY-MM-DD)" required />
      <input v-model="newDoc.timeSlot" aria-label="Time slot" placeholder="Time (09:00-11:00)" required />
      <input v-model.number="newDoc.totalQuota" aria-label="Total slots" type="number" placeholder="Slots" required />
      <input v-model.number="newDoc.fee" aria-label="Fee" type="number" placeholder="Fee (¥)" required />
      <button type="submit" class="btn-orange">Save Schedule</button>
    </form>

    <p v-if="statusMsg" :class="['feedback', isError ? 'err' : 'ok']">{{ statusMsg }}</p>
    <p v-if="loading" class="loading-note">Loading specialists…</p>

    <div v-if="doctorCards.length" class="doc-grid">
      <article v-for="(s, idx) in doctorCards" :key="s.doctorName" class="doc-card" :style="{ animationDelay: (idx * 35) + 'ms' }">
        <div>
          <div class="doc-top">
            <span class="dept-tag">{{ s.department }}</span>
            <span class="fee-tag">¥{{ s.fee }}</span>
          </div>
          <h3 class="doc-name">{{ s.doctorName }}</h3>
          <p class="doc-bio">{{ s.bio }}</p>
          <div class="doc-meta">
            <AppIcon name="calendar" :size="13" /> {{ s.slots.length }} upcoming date{{ s.slots.length > 1 ? 's' : '' }}
            <span class="dot-sep">·</span>
            <AppIcon name="clock" :size="13" /> {{ currentSlot(s).timeSlot }}
          </div>

          <div class="slot-label">Choose a slot</div>
          <div class="slot-chips">
            <button
              v-for="slot in s.slots"
              :key="slot.id"
              type="button"
              :class="['slot-chip', { active: currentSlot(s).id === slot.id, full: slot.availableQuota <= 0 }]"
              :disabled="slot.availableQuota <= 0"
              :aria-pressed="currentSlot(s).id === slot.id"
              @click="selectSlot(s, slot)"
            >
              <b>{{ shortDate(slot.scheduleDate) }}</b>
              <span>{{ slot.timeSlot }}</span>
              <small>{{ slot.availableQuota > 0 ? slot.availableQuota + ' left' : 'Full' }}</small>
            </button>
          </div>

          <div class="quota-box">
            <div class="quota-labels">
              <span>Available quota</span>
              <b>{{ currentSlot(s).availableQuota }} / {{ currentSlot(s).totalQuota }}</b>
            </div>
            <div class="quota-track">
              <div class="quota-fill" :style="{ width: quotaPercent(currentSlot(s)) + '%' }"></div>
            </div>
          </div>
        </div>

        <button
          :disabled="currentSlot(s).availableQuota <= 0 || bookingId === currentSlot(s).id || (clinicConfig && !clinicConfig.bookingOpen)"
          @click="book(currentSlot(s).id)"
          :class="['book-btn', { disabled: currentSlot(s).availableQuota <= 0 || (clinicConfig && !clinicConfig.bookingOpen) }]">
          {{ bookingId === currentSlot(s).id ? 'Booking…' : (currentSlot(s).availableQuota <= 0 ? 'Fully Booked' : 'Book this slot') }}
        </button>
      </article>
    </div>

    <div v-else-if="!loading" class="empty-rich">
      <span class="icon-badge"><AppIcon name="search" :size="24" /></span>
      <h3>{{ noSchedules ? 'No schedules are open right now.' : 'No specialists match these filters.' }}</h3>
      <p v-if="noSchedules">The clinic has no upcoming schedules in the current demo data. An admin can add a doctor schedule, or refresh after the demo dates are updated.</p>
      <p v-else>Try another department, clear the search, or include fully booked doctors. The full landing page still has department descriptions if you are not sure where to start.</p>
      <div class="empty-actions">
        <button v-if="!noSchedules" class="btn-orange" @click="clearFilters">Clear filters</button>
        <button class="btn-outline" @click="loadAll">Refresh schedules</button>
        <button v-if="isAdmin" class="btn-outline" @click="showAdd = true">Add a schedule</button>
      </div>
    </div>

    <div class="page-extras">
      <GuidePanel
        eyebrow="How booking works"
        title="From a free slot to a confirmed visit."
        text="The portal reserves the slot before the confirmation appears. The appointment, receipt, and later prescription all stay on the same record."
        icon="calendar"
        :items="bookingGuide"
      />
      <div class="content-card help-card">
        <div class="help-head">
          <span class="icon-badge small"><AppIcon name="stethoscope" :size="18" /></span>
          <div><span class="section-eyebrow">Not sure where to start?</span><h3>Pick by what you need.</h3></div>
        </div>
        <p>Cardiology for chest pain or blood pressure, Dermatology for skin and hair, Pediatrics for children, General Medicine for everyday concerns. The department pills above filter the live list.</p>
        <div class="help-pills">
          <button v-for="dept in suggestedDepartments" :key="dept" class="mini-dept" @click="selectedDept = dept">{{ dept }}</button>
        </div>
      </div>
    </div>

    <div class="bottom-grid">
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Booking help</span><h3>Questions before you confirm.</h3></div>
          <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
        </div>
        <FaqList :items="bookingFaqs" />
      </section>
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Notices &amp; tips</span><h3>Before you arrive.</h3></div>
          <span class="icon-badge small"><AppIcon name="alert" :size="18" /></span>
        </div>
        <div class="notice-list">
          <div v-for="notice in notices.slice(0, 2)" :key="notice.title" class="notice-row">
            <span class="notice-tag">{{ notice.tag }}</span>
            <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
          </div>
          <div v-for="tip in healthTips.slice(0, 2)" :key="tip.title" class="notice-row">
            <span class="notice-tag tip">TIP</span>
            <div><b>{{ tip.title }}</b><span>{{ tip.text }}</span></div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { words } from '../i18n'
import { API_BASE } from '../../../shared/api.js'
import { todayString, tomorrowString } from '../../../shared/date.js'
import AppIcon from '../../../shared/AppIcon.vue'
import SummaryCards from '../../../shared/SummaryCards.vue'
import GuidePanel from '../../../shared/GuidePanel.vue'
import FaqList from '../../../shared/FaqList.vue'
import { healthTips, notices } from '../../../shared/clinicContent.js'

const props = defineProps(['patient', 'token', 'isAdmin'])
const emit = defineEmits(['booked'])

const schedules = ref([])
const clinicConfig = ref(null)
const selectedDept = ref('All')
const search = ref('')
const sortBy = ref('soonest')
const onlyAvailable = ref(false)
const selectedSlots = reactive({})
const showAdd = ref(false)
const newDoc = reactive({ doctorName: '', department: '', scheduleDate: tomorrowString(), timeSlot: '09:00-11:00', totalQuota: 5, fee: 45 })
const loading = ref(false)
const bookingId = ref(null)
const statusMsg = ref('')
const isError = ref(false)

const today = todayString()
const upcoming = computed(() => schedules.value.filter(s => String(s.scheduleDate) >= today))
const doctorCount = computed(() => new Set(upcoming.value.map(s => s.doctorName)).size)
const departments = computed(() => ['All', ...new Set(upcoming.value.map(s => s.department))])
const totalOpenSlots = computed(() => upcoming.value.reduce((acc, s) => acc + (s.availableQuota || 0), 0))
const nextAvailable = computed(() => upcoming.value
  .filter(s => s.availableQuota > 0)
  .sort((a, b) => (a.scheduleDate + a.timeSlot).localeCompare(b.scheduleDate + b.timeSlot))[0] || null)
const nextAvailableLabel = computed(() => nextAvailable.value ? shortDate(nextAvailable.value.scheduleDate) : '—')
const noSchedules = computed(() => !upcoming.value.length)

const filtered = computed(() => {
  const q = search.value.trim().toLowerCase()
  return upcoming.value.filter(s => {
    if (selectedDept.value !== 'All' && s.department !== selectedDept.value) return false
    if (onlyAvailable.value && s.availableQuota <= 0) return false
    if (!q) return true
    return String(s.doctorName).toLowerCase().includes(q) || String(s.department).toLowerCase().includes(q)
  })
})

const doctorCards = computed(() => {
  const groups = new Map()
  for (const s of filtered.value) {
    if (!groups.has(s.doctorName)) groups.set(s.doctorName, [])
    groups.get(s.doctorName).push(s)
  }
  const cards = [...groups.values()].map(slots => {
    slots.sort((a, b) => (a.scheduleDate + a.timeSlot).localeCompare(b.scheduleDate + b.timeSlot))
    return { ...slots[0], slots, bio: doctorBio(slots[0].doctorName, slots[0].department) }
  })
  cards.sort((a, b) => {
    if (sortBy.value === 'name') return a.doctorName.localeCompare(b.doctorName)
    if (sortBy.value === 'department') return a.department.localeCompare(b.department) || a.doctorName.localeCompare(b.doctorName)
    if (sortBy.value === 'slots') return totalSlots(b) - totalSlots(a)
    return (a.scheduleDate + a.timeSlot).localeCompare(b.scheduleDate + b.timeSlot)
  })
  return cards
})

const summaryStats = computed(() => [
  { icon: 'users', value: doctorCount.value, label: 'Doctors', note: 'In the live schedule' },
  { icon: 'calendar', value: totalOpenSlots.value, label: 'Open slots', note: 'Across all dates' },
  { icon: 'stethoscope', value: Math.max(0, departments.value.length - 1), label: 'Departments', note: 'Available to book' },
  { icon: 'clock', value: nextAvailableLabel.value, label: 'Next date', note: 'Soonest open slot' }
])

const bookingGuide = [
  { title: 'Pick a department and doctor', text: 'Use the pills and search to narrow the list.' },
  { title: 'Choose the exact slot', text: 'Select a date chip and check the remaining quota.' },
  { title: 'Confirm and keep the receipt', text: 'The appointment appears in My Bookings with a printable slip.' }
]

const suggestedDepartments = computed(() => {
  const available = new Set(upcoming.value.map(s => s.department))
  const preferred = ['Cardiology', 'Dermatology', 'Pediatrics', 'General Medicine']
  const picks = preferred.filter(d => available.has(d))
  return picks.length ? picks.slice(0, 4) : [...available].slice(0, 4)
})

const bookingFaqs = [
  { q: 'Can I choose a later date?', a: 'Yes. Each doctor card lists every upcoming date as a chip. Select the chip, then press Book this slot.' },
  { q: 'Why is a slot disabled?', a: 'The remaining quota is zero, so the slot is fully booked. Try another date or another doctor.' },
  { q: 'What happens after I confirm?', a: 'The appointment is saved with a confirmation number and appears in My Bookings, where you can view or print the receipt.' },
  { q: 'Can I cancel?', a: 'Open My Bookings, find the BOOKED appointment, and cancel it. The slot is released for another patient.' }
]

function totalSlots(card) {
  return card.slots.reduce((sum, s) => sum + (Number(s.availableQuota) || 0), 0)
}

function doctorBio(name, department) {
  const bios = {
    'Dr. Malik': 'Leads the cardiology clinic with clear explanations and practical follow-up.',
    'Dr. Sharry': 'Skin, hair, and nail concerns with a simple routine you can keep.',
    'Dr. Nasir': 'A parent-friendly pediatric desk for everyday childhood concerns.',
    'Dr. Ayesha Khan': 'Headaches, dizziness, and nerve symptoms with a clear next step.',
    'Dr. Bilal Raza': 'Joint and mobility care focused on safe, realistic movement.',
    'Dr. Omar Farooq': 'Routine eye health and vision changes with careful notes.',
    'Dr. Sana Iqbal': 'Everyday health, prevention, and referrals to the right specialist.'
  }
  return bios[name] || `A ${String(department || 'clinic').toLowerCase()} specialist in the N4 Clinic demo schedule.`
}

function shortDate(value) {
  if (!value) return '—'
  const date = new Date(String(value) + 'T00:00:00')
  if (Number.isNaN(date.getTime())) return String(value)
  return date.toLocaleDateString('en', { month: 'short', day: 'numeric' })
}

function currentSlot(card) {
  const selected = selectedSlots[card.doctorName]
  const found = selected ? card.slots.find(s => s.id === selected.id) : null
  return found || card.slots.find(s => s.availableQuota > 0) || card.slots[0]
}

function selectSlot(card, slot) {
  if (slot.availableQuota <= 0) return
  selectedSlots[card.doctorName] = slot
}

function quotaPercent(slot) {
  if (!slot || !slot.totalQuota) return 0
  return Math.min(100, Math.max(0, (Number(slot.availableQuota) / Number(slot.totalQuota)) * 100))
}

function clearFilters() {
  selectedDept.value = 'All'
  search.value = ''
  onlyAvailable.value = false
  sortBy.value = 'soonest'
}

async function loadAll() {
  loading.value = true
  try {
    const [sRes, cRes] = await Promise.all([
      fetch(`${API_BASE}/schedule/findAll`),
      fetch(`${API_BASE}/schedule/config`)
    ])
    const sData = await sRes.json()
    schedules.value = sData.data || []
    if (cRes.ok) { const cData = await cRes.json(); clinicConfig.value = cData.data }
  } catch (e) {
    statusMsg.value = 'Failed to load: ' + e.message; isError.value = true
  } finally {
    loading.value = false
  }
}

async function addDoctor() {
  statusMsg.value = ''
  try {
    const res = await fetch(`${API_BASE}/schedule/add`, {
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
  } catch (e) {
    statusMsg.value = e.message
    isError.value = true
  }
}

async function book(scheduleId) {
  bookingId.value = scheduleId; statusMsg.value = ''
  try {
    const res = await fetch(`${API_BASE}/appointment/book/${props.patient.id}/${scheduleId}`, {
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
  } finally {
    bookingId.value = null
  }
}

onMounted(loadAll)
</script>

<style scoped>
.dot { width: 8px; height: 8px; border-radius: 50%; }
.dot.open { background: #4ade80; box-shadow: 0 0 8px #4ade80; }
.dot.paused { background: #f87171; }
.summary-wrap { margin-bottom: 16px; }
.page-heading {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: flex-end;
  gap: 12px;
  margin: 18px 0 12px;
}
.page-heading h2 { margin: 4px 0 4px; font-size: 25px; letter-spacing: -0.03em; }
.page-heading p { margin: 0; max-width: 76ch; color: rgba(255,255,255,0.62); font-size: 11.5px; line-height: 1.6; }
.page-heading-actions { display: flex; flex-wrap: wrap; gap: 7px; }
.toolbar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 10px; margin-bottom: 16px; }
.dept-pills { display: flex; flex-wrap: wrap; gap: 5px; }
.toolbar-right { display: flex; flex-wrap: wrap; align-items: center; gap: 7px; }
.search-input { padding: 8px 13px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.24); background: rgba(10,9,8,0.24); color: #fff; font-size: 12px; outline: none; min-width: 220px; }
.search-input::placeholder { color: rgba(255,255,255,0.45); }
.search-input:focus { border-color: rgba(255,255,255,0.5); }
.sort-label, .check-label { display: inline-flex; align-items: center; gap: 5px; color: rgba(255,255,255,0.6); font-size: 10.5px; }
.sort-label select { padding: 7px 8px; border-radius: 9px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.3); color: #fff; font-size: 11px; }
.sort-label select option { background: #18181b; color: #fff; }
.check-label input { accent-color: #ff6a12; }
.add-card { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 9px; padding: 16px; border-radius: 18px; background: rgba(10,9,8,0.35); border: 1px solid rgba(255,255,255,0.16); margin-bottom: 16px; animation: fadeUp 0.22s ease both; }
.add-card input { padding: 8px 10px; border-radius: 9px; border: 1px solid rgba(255,255,255,0.22); background: rgba(10,9,8,0.24); color: #fff; font-size: 12px; }
.feedback { padding: 10px 14px; border-radius: 11px; font-size: 12px; font-weight: 600; margin-bottom: 14px; }
.feedback.ok { background: rgba(5,150,105,0.16); color: #a7f3d0; border: 1px solid rgba(52,211,153,0.25); }
.feedback.err { background: rgba(220,38,38,0.16); color: #fecaca; border: 1px solid rgba(248,113,113,0.25); }
.loading-note { color: rgba(255,255,255,0.6); font-size: 12px; }
.doc-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(290px, 1fr)); gap: 12px; }
.doc-card {
  border-radius: 20px; padding: 18px;
  background: linear-gradient(150deg, rgba(255,255,255,0.1), rgba(255,255,255,0.03) 55%, rgba(255,106,18,0.04)), rgba(10,9,8,0.38);
  border: 1px solid rgba(255,255,255,0.18);
  display: flex; flex-direction: column; justify-content: space-between;
  box-shadow: 0 14px 34px rgba(0,0,0,0.2), inset 0 1px 0 rgba(255,255,255,0.18);
  backdrop-filter: blur(24px) saturate(165%);
  -webkit-backdrop-filter: blur(24px) saturate(165%);
  transition: transform 0.2s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.2s ease, border-color 0.2s ease;
  animation: fadeUp 0.28s cubic-bezier(0.22, 1, 0.36, 1) backwards;
}
.doc-card:hover { transform: translateY(-3px); box-shadow: 0 22px 44px rgba(0,0,0,0.28); border-color: rgba(255,255,255,0.3); }
.doc-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 9px; }
.dept-tag { padding: 4px 9px; border-radius: 999px; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.18); font-size: 9.5px; font-weight: 600; color: rgba(255,255,255,0.78); }
.fee-tag { font-size: 17px; font-weight: 600; }
.doc-name { margin: 0 0 4px; font-size: 17px; letter-spacing: -0.02em; }
.doc-bio { margin: 0 0 7px; color: rgba(255,255,255,0.56); font-size: 10px; line-height: 1.45; }
.doc-meta { display: flex; align-items: center; gap: 4px; color: rgba(255,255,255,0.52); font-size: 10px; margin-bottom: 9px; }
.dot-sep { opacity: 0.5; }
.slot-label { margin-bottom: 5px; color: rgba(255,255,255,0.5); font-size: 9px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.08em; }
.slot-chips { display: flex; flex-wrap: wrap; gap: 5px; margin-bottom: 9px; }
.slot-chip {
  display: inline-flex; flex-direction: column; align-items: flex-start; gap: 1px;
  padding: 5px 8px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.16);
  background: rgba(255,255,255,0.05); color: #fff; font-family: inherit; cursor: pointer;
  transition: background 0.16s ease, border-color 0.16s ease, transform 0.16s ease;
}
.slot-chip b { font-size: 10px; }
.slot-chip span { color: rgba(255,255,255,0.55); font-size: 8.5px; }
.slot-chip small { color: #a7f3d0; font-size: 8px; }
.slot-chip:hover:not(:disabled) { background: rgba(255,255,255,0.1); border-color: rgba(255,255,255,0.3); transform: translateY(-1px); }
.slot-chip.active { background: rgba(255,106,18,0.16); border-color: rgba(255,106,18,0.5); }
.slot-chip.full { opacity: 0.42; cursor: not-allowed; }
.slot-chip.full small { color: #fecaca; }
.quota-box { padding: 9px 10px; border-radius: 10px; background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.1); margin-bottom: 12px; }
.quota-labels { display: flex; justify-content: space-between; font-size: 9.5px; color: rgba(255,255,255,0.55); margin-bottom: 5px; }
.quota-labels b { color: #fff; }
.quota-track { height: 5px; border-radius: 999px; background: rgba(255,255,255,0.09); overflow: hidden; }
.quota-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, #8f7a6d, #ff6a12); transition: width 0.35s cubic-bezier(0.22, 1, 0.36, 1); }
.book-btn { width: 100%; padding: 9px; border: 0; border-radius: 999px; background: #ff6a12; color: #fff; font-family: inherit; font-size: 11.5px; font-weight: 600; cursor: pointer; }
.book-btn:hover:not(:disabled) { background: #e05600; }
.book-btn:disabled, .book-btn.disabled { opacity: 0.55; cursor: not-allowed; }
.empty-rich { padding: 30px 24px; border-radius: 20px; background: rgba(10,9,8,0.32); border: 1px solid rgba(255,255,255,0.15); text-align: center; }
.empty-rich h3 { margin: 10px 0 5px; font-size: 18px; }
.empty-rich p { margin: 0 auto; max-width: 58ch; color: rgba(255,255,255,0.58); font-size: 11.5px; line-height: 1.6; }
.empty-actions { display: flex; flex-wrap: wrap; justify-content: center; gap: 7px; margin-top: 14px; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 20px; }
.help-card { display: flex; flex-direction: column; }
.help-head { display: flex; align-items: flex-start; gap: 9px; }
.help-head h3 { margin: 4px 0 0; font-size: 16px; }
.help-card p { margin: 9px 0 0; color: rgba(255,255,255,0.6); font-size: 10.5px; line-height: 1.55; }
.help-pills { display: flex; flex-wrap: wrap; gap: 5px; margin-top: 10px; }
.mini-dept { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.18); background: rgba(255,255,255,0.05); color: #fff; font-family: inherit; font-size: 9.5px; cursor: pointer; }
.mini-dept:hover { background: rgba(255,106,18,0.13); border-color: rgba(255,106,18,0.35); }
.bottom-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
.notice-list { display: grid; gap: 6px; }
.notice-row { display: flex; align-items: flex-start; gap: 7px; padding: 6px 7px; border-radius: 8px; background: rgba(255,255,255,0.04); }
.notice-row div { display: grid; gap: 1px; }
.notice-row b { font-size: 10px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.5); font-size: 9px; line-height: 1.4; }
.notice-tag { flex: none; padding: 2px 5px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 7.5px; font-weight: 700; text-transform: uppercase; }
.notice-tag.tip { color: #a7f3d0; background: rgba(52,211,153,0.1); border-color: rgba(52,211,153,0.2); }
@media (max-width: 900px) {
  .page-extras, .bottom-grid { grid-template-columns: 1fr; }
}
@media (max-width: 620px) {
  .page-heading h2 { font-size: 21px; }
  .search-input { min-width: 100%; }
  .doc-grid { grid-template-columns: 1fr; }
}
</style>
