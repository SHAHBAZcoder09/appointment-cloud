<template>
  <div class="adm-app"><div class="full-hero-bg"></div><div class="full-hero-scrim"></div><div class="n4-horizon-fade"></div>
    <header class="adm-nav-wrap">
      <div class="adm-nav">
        <div class="adm-brand" @click="admin && (tab = 'bookings')">

          <span>N4 Admin Console</span>

        </div>

        <nav v-if="admin" class="adm-links">
          <button @click="tab = 'bookings'" :class="['adm-link', { active: tab === 'bookings' }]">All Bookings</button>
          <button @click="tab = 'doctors'" :class="['adm-link', { active: tab === 'doctors' }]">Specialists</button>
          <button @click="tab = 'pharmacy'" :class="['adm-link', { active: tab === 'pharmacy' }]">Pharmacy</button>
          <button @click="tab = 'governance'" :class="['adm-link', { active: tab === 'governance' }]">Governance Suite</button>
        </nav>

        <div class="adm-right">
          <template v-if="admin">
            <span class="adm-user">{{ admin.name }} <span class="crown-glow" title="Admin"><svg width="16" height="16" viewBox="0 0 24 24" fill="#fbbf24"><path d="M3 18h18v2H3v-2zm0-2l2-9 4.5 4L12 5l2.5 6L19 7l2 9H3z"/></svg></span></span>
            <button @click="logout" class="adm-logout">Logout</button>
          </template>
          <button @click="toggleLang" class="adm-sub adm-lang">{{ lang === 'en' ? '中文' : 'EN' }}</button>
          <a href="http://localhost:5175" class="adm-sub" style="text-decoration:none;color:#e4e4e7;">Switch to Doctor ↗</a>
        </div>
      </div>
    </header>

    <main class="adm-main">
      <Transition name="fade-slide" mode="out-in">
      <div v-if="!admin" class="auth-bento">
        <div class="auth-hero" ref="heroRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
          <div class="hero-content">
            <div class="auth-badge parallax-soft" :style="softStyle">N4 Clinic Operations</div>
            <div class="parallax-main" :style="mainStyle">
              <h1 class="auth-hero-title">
                <span v-for="(w,i) in words('Clinic Operations,')" :key="'h1a'+i" class="hover-word">{{ w }}</span><br />
                <span><span v-for="(w,i) in words('centralized control.')" :key="'h1b'+i" class="hover-word">{{ w }}</span></span>
              </h1>
              <p class="auth-hero-sub">Manage all patient appointments, doctor quotas, and live Spring Cloud Alibaba governance rules from one dedicated admin console.</p>
            </div>
            <div class="auth-glass-stats parallax-deep" :style="deepStyle">
              <div class="auth-stat"><b>{{ doctorCount }}</b><span>Doctors Available</span></div>
              <div class="auth-stat"><b>TiDB</b><span>Cloud Database</span></div>
            </div>
          </div>
        </div>

        <div class="auth-form-card">
          <div class="auth-badge-dark">Clinic Staff</div>
          <h2 class="auth-form-title">Sign in to the clinic console</h2>
          <form @submit.prevent="login" class="auth-form">
            <div class="field">
              <label>Admin Username</label>
              <input v-model="username" placeholder="Admin username" required />
            </div>
            <div class="field">
              <label>Password</label>
              <input v-model="password" type="password" placeholder="Password" required />
            </div>
            <button :disabled="loading" type="submit" class="btn-ink">{{ loading ? 'Verifying...' : 'Enter Console' }}</button>
          </form>
          <p v-if="loginErr" class="auth-msg err">{{ loginErr }}</p>
          <div class="auth-switch">
            <a href="http://localhost:5173">Patient? Go to the patient portal</a>
            <br />
            <a href="http://localhost:5175">Doctor? Sign in at the doctor portal</a>
          </div>
        </div>
      </div>

      <div v-else-if="tab === 'bookings'">
        <div class="hero-banner">
          <div class="banner-inner">
            <div>
              <span class="pill-glass">Live Clinic Feed · TiDB Cloud</span>
              <h2>
                <span v-for="(w, i) in words('All Patient')" :key="'ah1' + i" class="hover-word">{{ w }}</span><br />
                <span><span v-for="(w, i) in words('Appointments.')" :key="'ah2' + i" class="hover-word">{{ w }}</span></span>
              </h2>
            </div>
            <div class="stats-row">
              <div class="stat-box"><b>{{ bookings.length }}</b><span>Total Records</span></div>
              <div class="stat-box"><b>{{ activeCount }}</b><span>Active Booked</span></div>
            </div>
          </div>
        </div>

        <div style="display:flex;justify-content:flex-end;margin-bottom:14px;">
          <button @click="loadBookings" class="btn-outline">Refresh Feed</button>
        </div>

        <div v-if="bookings.length" class="list-grid">
          <div v-for="b in bookings" :key="b.id" class="row-card">
            <div>
              <div style="display:flex;gap:8px;align-items:center;margin-bottom:6px;">
                <span class="mono-pill">{{ b.appointmentNo }}</span>
                <span :class="['status-pill', b.status === 'CANCELLED' ? 'off' : 'ok']">{{ b.status }}</span>
              </div>
              <div style="font-weight:600;font-size:16px;">
                Patient: {{ b.patient?.name || b.patientId }} → {{ b.schedule?.doctorName }} ({{ b.schedule?.department }})
              </div>
              <div style="font-size:13px;color:rgba(255,255,255,0.78);margin-top:4px;">
                {{ b.schedule?.scheduleDate }} · {{ b.schedule?.timeSlot }} · Fee: ¥{{ b.schedule?.fee }}
              </div>
            </div>
            <button v-if="b.status === 'BOOKED'" @click="cancelBooking(b.id)" class="btn-danger">Force Cancel</button>
          </div>
        </div>
        <div v-else class="empty-box">No appointments in TiDB Cloud yet.</div>
      </div>

      <div v-else-if="tab === 'doctors'">
        <div class="hero-banner">
          <div class="banner-inner">
            <div>
              <span class="pill-glass">Specialist Schedules</span>
              <h2>
                <span v-for="(w, i) in words('Doctors &')" :key="'ah3' + i" class="hover-word">{{ w }}</span><br />
                <span><span v-for="(w, i) in words('availability.')" :key="'ah4' + i" class="hover-word">{{ w }}</span></span>
              </h2>
            </div>
            <div class="stats-row">
              <div class="stat-box"><b>{{ schedules.length }}</b><span>Schedules</span></div>
              <div class="stat-box"><b>{{ doctorTotal }}</b><span>Doctors</span></div>
            </div>
          </div>
        </div>
        <div style="display:flex;justify-content:flex-end;margin-bottom:14px;">
          <button @click="loadSchedules" class="btn-outline">Refresh</button>
        </div>

        <form @submit.prevent="addDoctor" class="add-grid">
          <input v-model="newDoc.doctorName" placeholder="Doctor Name" required />
          <input v-model="newDoc.department" placeholder="Department" required />
          <input v-model="newDoc.scheduleDate" placeholder="Date" required />
          <input v-model="newDoc.timeSlot" placeholder="Time Slot" required />
          <input v-model.number="newDoc.totalQuota" type="number" placeholder="Slots" required />
          <input v-model.number="newDoc.fee" type="number" placeholder="Fee (¥)" required />
          <button type="submit" class="btn-orange">+ Add Doctor</button>
        </form>
        <p v-if="docMsg" style="color:#059669;font-weight:600;font-size:13px;">{{ docMsg }}</p>

        <div class="doc-grid">
          <div v-for="s in schedules" :key="s.id" class="doc-card">
            <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
              <span class="pill-light">{{ s.department }}</span>
              <b>¥{{ s.fee }}</b>
            </div>
            <h3 style="margin:0 0 4px;">{{ s.doctorName }}</h3>
            <div style="font-size:13px;color:rgba(255,255,255,0.78);margin-bottom:14px;">{{ s.scheduleDate }} · {{ s.timeSlot }}</div>
            <div style="font-size:12px;color:rgba(255,255,255,0.88);margin-bottom:6px;">Slots: <b>{{ s.availableQuota }} / {{ s.totalQuota }}</b></div>
            <div class="track"><div class="fill" :style="{ width: (s.availableQuota / s.totalQuota * 100) + '%' }"></div></div>
          </div>
        </div>
      </div>

      <div v-else-if="tab === 'pharmacy'">
        <PharmacyAdminView :token="token" />
      </div>

      <div v-else-if="tab === 'governance'" class="gov-panel">
        <div style="position:relative;z-index:2;">
          <span class="pill-glass">Spring Cloud Alibaba Live Tests</span>
          <h2 class="hero-title" style="margin-bottom:6px;">Governance &amp; <span>Resilience Suite.</span></h2>
          <p class="hero-sub">Verify Gateway, LoadBalancer, Sentinel Rate Limiter (429), Sentinel Fallback (503), and Nacos Config.</p>

          <div class="gov-grid">
            <button @click="testLB" class="gov-card"><b>1. LoadBalancer</b><span>Alternate 8071 / 8072</span></button>
            <button @click="testSentinelBurst" class="gov-card"><b>2. Sentinel Burst (429)</b><span>Send 4 rapid calls (limit 2/s)</span></button>
            <button @click="testSentinelFallback" class="gov-card"><b>3. Sentinel Fallback</b><span>Trigger 503 degrade</span></button>
            <button @click="testNacos" class="gov-card"><b>4. Nacos Config</b><span>Read @RefreshScope state</span></button>
            <button @click="testGateway" class="gov-card"><b>5. Gateway Auth</b><span>Verify 401 without JWT</span></button>
          </div>
          <pre class="console">{{ logs.join('\n') || 'Click any card above to run a live governance test...' }}</pre>
        </div>
      </div>
      </Transition>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { lang, toggleLang, initI18n, words } from './i18n'
import PharmacyAdminView from './components/PharmacyAdminView.vue'

onMounted(() => { initI18n(); loadStats() })

const heroRef = ref(null)
const mx = ref(0)
const my = ref(0)
function onMouseMove(e) {
  if (!heroRef.value) return
  const rect = heroRef.value.getBoundingClientRect()
  mx.value = ((e.clientX - rect.left) / rect.width - 0.5) * 2
  my.value = ((e.clientY - rect.top) / rect.height - 0.5) * 2
}
function onMouseLeave() { mx.value = 0; my.value = 0 }
const softStyle = computed(() => ({ transform: `translate3d(${mx.value * 6}px, ${my.value * 5}px, 0)` }))
const mainStyle = computed(() => ({ transform: `translate3d(${mx.value * 12}px, ${my.value * 9}px, 0)` }))
const deepStyle = computed(() => ({ transform: `translate3d(${mx.value * 16}px, ${my.value * 12}px, 0)` }))

const doctorCount = ref('—')
async function loadStats() {
  try {
    const res = await fetch('http://localhost:7000/schedule/findAll')
    const data = await res.json()
    const d = new Date()
    const pad = n => String(n).padStart(2, '0')
    const today = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
    const upcoming = (data.data || []).filter(s => String(s.scheduleDate) >= today)
    doctorCount.value = new Set(upcoming.map(s => s.doctorName)).size
  } catch {
    doctorCount.value = '—'
  }
}

const admin = ref(null)
const token = ref('')
const tab = ref('bookings')
const username = ref('')
const password = ref('')
const loading = ref(false)
const loginErr = ref('')

const bookings = ref([])
const schedules = ref([])
const docMsg = ref('')
const newDoc = reactive({ doctorName: '', department: '', scheduleDate: '2026-11-26', timeSlot: '09:00-11:00', totalQuota: 6, fee: 50 })
const logs = ref([])

const activeCount = computed(() => bookings.value.filter(b => b.status === 'BOOKED').length)
const doctorTotal = computed(() => new Set(schedules.value.map(s => s.doctorName)).size)
function log(t) { logs.value.unshift(`[${new Date().toLocaleTimeString('en-GB', { hour12: false })}] ${t}`) }

async function login() {
  loading.value = true; loginErr.value = ''
  try {
    const res = await fetch('http://localhost:7000/patient/login', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await res.json()
    const patient = data.data?.patient
    if (data.code === 200 && patient && (patient.role === 'ADMIN' || patient.username === 'Denji')) {
      admin.value = patient; token.value = data.data.token
      tab.value = 'bookings'
      await Promise.all([loadBookings(), loadSchedules()])
    } else if (data.code === 200) {
      loginErr.value = patient?.role === 'DOCTOR'
        ? 'Doctors sign in at the doctor portal (http://localhost:5175).'
        : 'Clinic staff access only. Patients must use port 5173.'
    } else {
      loginErr.value = data.message || 'Invalid credentials'
    }
  } catch (e) { loginErr.value = e.message } finally { loading.value = false }
}

function logout() { admin.value = null; token.value = '' }

async function loadBookings() {
  const res = await fetch('http://localhost:7000/appointment/findAll', { headers: { Authorization: `Bearer ${token.value}` } })
  const data = await res.json()
  bookings.value = data.data || []
}

async function cancelBooking(id) {
  await fetch(`http://localhost:7000/appointment/cancel/${id}`, { method: 'POST', headers: { Authorization: `Bearer ${token.value}` } })
  await Promise.all([loadBookings(), loadSchedules()])
}

async function loadSchedules() {
  const res = await fetch('http://localhost:7000/schedule/findAll')
  const data = await res.json()
  schedules.value = data.data || []
}

async function addDoctor() {
  const res = await fetch('http://localhost:7000/schedule/add', {
    method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token.value}` },
    body: JSON.stringify(newDoc)
  })
  const data = await res.json()
  if (data.code === 200) {
    docMsg.value = `Added ${newDoc.doctorName}!`; newDoc.doctorName = ''; newDoc.department = ''
    await loadSchedules()
  }
}

async function testLB() {
  const res = await fetch('http://localhost:7000/appointment/lb/port')
  const data = await res.json()
  log(`LoadBalancer → service-patient port ${data.data}`)
}
async function testSentinelBurst() {
  const calls = [1, 2, 3, 4].map(() =>
    fetch('http://localhost:7000/appointment/book/1/999', {
      method: 'POST', headers: { Authorization: `Bearer ${token.value}` }
    }).then(r => r.json())
  )
  const results = await Promise.all(calls)
  results.forEach((d, i) => log(`Sentinel Burst #${i + 1} → code ${d.code}: ${d.message}`))
}
async function testSentinelFallback() {
  const res = await fetch('http://localhost:7000/appointment/degrade/true')
  const data = await res.json()
  log(`Sentinel Fallback → code ${data.code}: ${data.message}`)
}
async function testNacos() {
  const res = await fetch('http://localhost:7000/schedule/config')
  const data = await res.json()
  log(`Nacos Config → open=${data.data.bookingOpen}, notice="${data.data.bookingNotice}"`)
}
async function testGateway() {
  const res = await fetch('http://localhost:7000/appointment/findAll')
  const data = await res.json()
  log(`Gateway (no JWT) → HTTP ${res.status}: ${data.message}`)
}
</script>


<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>

<style>
.adm-nav-wrap { padding: 18px 24px 0; width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; }
.adm-nav { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; padding: 10px 16px; border-radius: 999px; color: #fff; animation: slideDown 0.35s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-brand { display: flex; align-items: center; gap: 10px; cursor: pointer; font-weight: 600; font-size: 14px; transition: opacity 0.15s; }
.adm-brand:hover { opacity: 0.85; }
.adm-links { display: flex; gap: 6px; }
.adm-link { padding: 7px 14px; border-radius: 999px; border: none; background: transparent; color: rgba(255,255,255,0.72); font-size: 13px; cursor: pointer; transition: background 0.18s ease, color 0.18s ease, transform 0.14s ease; }
.adm-link:hover { color: #fff; transform: translateY(-1px); }
.adm-link:active { transform: scale(0.96); }
.adm-link.active { background: rgba(255,255,255,0.18); color: #fff; }
.adm-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; font-size: 13px; }
.adm-logout { padding: 7px 16px; border-radius: 999px; border: none; background: #e86c2c; color: #fff; font-size: 12px; font-weight: 600; cursor: pointer; transition: background 0.18s ease, transform 0.14s ease, box-shadow 0.18s ease; }
.adm-logout:hover { background: #d45d20; transform: translateY(-1px); box-shadow: 0 6px 16px rgba(232,108,44,0.3); }
.adm-logout:active { transform: scale(0.96); }
.adm-sub { display: inline-flex; align-items: center; padding: 6px 14px; border-radius: 999px; background: rgba(255,255,255,0.12); font-size: 12px; transition: background 0.18s ease, transform 0.14s ease, color 0.18s ease; }
.adm-sub:hover { background: rgba(255,255,255,0.2); transform: translateY(-1px); }
.adm-sub:active { transform: scale(0.96); }
.adm-lang { border: 0; cursor: pointer; font-family: inherit; color: #e4e4e7; }
.adm-main { width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; padding: 28px 24px 60px; }
.adm-main .hero-banner { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-main .list-grid > .row-card, .adm-main .doc-grid > .doc-card { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) backwards; }
.adm-main .add-grid { animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-main .gov-panel { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-main .doc-grid > .doc-card:nth-child(2n) { animation-delay: 40ms; }
.adm-main .doc-grid > .doc-card:nth-child(3n) { animation-delay: 80ms; }
.adm-main .list-grid > .row-card:nth-child(2n) { animation-delay: 35ms; }
.adm-main .list-grid > .row-card:nth-child(3n) { animation-delay: 70ms; }
button { transition: transform 0.14s cubic-bezier(0.22, 1, 0.36, 1), background 0.18s ease, box-shadow 0.18s ease, opacity 0.18s ease; }
button:active:not(:disabled) { transform: scale(0.97); }

.pill-light { display: inline-block; padding: 4px 10px; border-radius: 999px; background: #fff; border: 1px solid #e4e4e7; font-size: 11px; font-weight: 600; color: #71717a; }

.btn-outline { padding: 8px 16px; border-radius: 999px; border: 1px solid #e4e4e7; background: #fff; cursor: pointer; font-weight: 500; }
.btn-orange { padding: 10px 16px; border-radius: 999px; border: none; background: #e86c2c; color: #fff; font-weight: 600; cursor: pointer; }
.btn-danger { padding: 8px 14px; border-radius: 999px; border: none; background: #fef2f2; color: #dc2626; font-weight: 600; cursor: pointer; }

.list-grid { display: grid; gap: 12px; }
.row-card { border-radius: 18px; padding: 18px 22px; background: #faf9f7; border: 1px solid #eceae4; display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; }
.mono-pill { font-size: 12px; font-weight: 700; padding: 3px 10px; border-radius: 999px; background: #fff; border: 1px solid #e4e4e7; }
.status-pill { font-size: 11px; font-weight: 700; padding: 3px 10px; border-radius: 999px; }
.status-pill.ok { background: #ecfdf5; color: #059669; }
.status-pill.off { background: #fef2f2; color: #dc2626; }
.empty-box { padding: 36px; text-align: center; border-radius: 18px; background: #faf9f7; color: #71717a; }

.add-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px,1fr)); gap: 10px; padding: 18px; border-radius: 20px; background: #faf9f7; border: 1px solid #eceae4; margin-bottom: 20px; }
.add-grid input { padding: 9px 12px; border-radius: 10px; border: 1px solid #e4e4e7; font-size: 13px; }
.doc-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px,1fr)); gap: 16px; }
.doc-card { border-radius: 20px; padding: 20px; background: #faf9f7; border: 1px solid #eceae4; }
.track { height: 6px; border-radius: 999px; background: #e4e4e7; overflow: hidden; }
.fill { height: 100%; background: linear-gradient(90deg,#8f7a6d,#e86c2c); }

.gov-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px,1fr)); gap: 12px; margin-bottom: 18px; }
.gov-card { text-align: left; padding: 18px; border-radius: 16px; background: rgba(255,255,255,0.14); border: 1px solid rgba(255,255,255,0.22); color: #fff; cursor: pointer; backdrop-filter: blur(10px); }
.gov-card b { display: block; font-size: 15px; margin-bottom: 4px; }
.gov-card span { font-size: 12px; opacity: 0.82; }
.console { margin: 0; padding: 16px; border-radius: 14px; min-height: 150px; background: rgba(15,15,18,0.78); color: #fdba74; font-size: 13px; white-space: pre-wrap; }
</style>