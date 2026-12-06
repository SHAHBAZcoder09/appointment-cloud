<template>
  <div class="n4-app">
    <div class="full-hero-bg"></div>
    <div class="full-hero-scrim"></div>
    <div class="n4-horizon-fade"></div>

    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand">
          <span class="n4-brand-text">N4 Doctor Console</span>
        </div>

        <nav v-if="doctor" class="n4-nav-links">
          <button class="n4-nav-btn active">My Appointments</button>
        </nav>

        <div class="n4-nav-right">
          <template v-if="doctor">
            <span class="n4-user-tag">{{ doctor.name }}</span>
            <button class="n4-pill-orange" @click="logout">Logout</button>
          </template>
          <button class="n4-pill-subtle" @click="toggleLang">{{ lang === 'en' ? '中文' : 'EN' }}</button>
          <a class="n4-pill-subtle" href="http://localhost:5173" style="text-decoration:none;">Switch to Patient ↗</a>
        </div>
      </div>
    </header>

    <main class="n4-main">
      <Transition name="fade-slide" mode="out-in">
        <div v-if="!doctor" key="login" class="auth-bento">
          <div class="auth-hero" ref="heroRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
            <div class="hero-content">
              <div class="auth-badge parallax-soft" :style="softStyle">N4 Doctor Portal</div>
              <div class="parallax-main" :style="mainStyle">
                <h1 class="auth-hero-title">
                  <span v-for="(w, i) in words('Your clinic day,')" :key="'dh1' + i" class="hover-word">{{ w }}</span><br />
                  <span><span v-for="(w, i) in words('in one place.')" :key="'dh2' + i" class="hover-word">{{ w }}</span></span>
                </h1>
                <p class="auth-hero-sub">Sign in to see your appointments, complete visits and issue prescriptions.</p>
              </div>
              <div class="auth-glass-stats parallax-deep" :style="deepStyle">
                <div class="auth-stat"><b>{{ doctorCount }}</b><span>Doctors Available</span></div>
                <div class="auth-stat"><b>TiDB</b><span>Cloud Database</span></div>
              </div>
            </div>
          </div>

          <div class="auth-form-card">
            <div class="auth-badge-dark">Clinic Doctor</div>
            <h2 class="auth-form-title">Doctor sign in</h2>
            <form @submit.prevent="login" class="auth-form">
              <div class="field">
                <label>Doctor Username</label>
                <input v-model="username" placeholder="Doctor username" required />
              </div>
              <div class="field">
                <label>Password</label>
                <input v-model="password" type="password" placeholder="Password" required />
              </div>
              <button :disabled="loading" type="submit" class="btn-ink">{{ loading ? 'Signing in...' : 'Sign In' }}</button>
            </form>
            <p v-if="error" class="auth-msg err">{{ error }}</p>
            <div class="auth-switch">
              <a href="http://localhost:5174">Administrator? Go to the admin console</a>
              <br />
              <a href="http://localhost:5173">Patient? Go to the patient portal</a>
            </div>
          </div>
        </div>

        <DoctorView v-else key="console" :token="token" :doctorName="doctor.name" />
      </Transition>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import DoctorView from '../../shared/DoctorView.vue'
import { lang, toggleLang, initI18n, words } from '../../admin-portal/src/i18n.js'

const BASE = 'http://localhost:7000'
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const doctor = ref(null)
const token = ref('')
const doctorCount = ref('—')

const heroRef = ref(null)
const mx = ref(0)
const my = ref(0)
function onMouseMove(e) {
  if (!heroRef.value) return
  const rect = heroRef.value.getBoundingClientRect()
  mx.value = ((e.clientX - rect.left) / rect.width - 0.5) * 2
  my.value = ((e.clientY - rect.top) / rect.height - 0.5) * 2
}
function onMouseLeave() {
  mx.value = 0
  my.value = 0
}
const softStyle = computed(() => ({ transform: `translate3d(${mx.value * 6}px, ${my.value * 5}px, 0)` }))
const mainStyle = computed(() => ({ transform: `translate3d(${mx.value * 12}px, ${my.value * 9}px, 0)` }))
const deepStyle = computed(() => ({ transform: `translate3d(${mx.value * 16}px, ${my.value * 12}px, 0)` }))

async function login() {
  loading.value = true
  error.value = ''
  try {
    const res = await fetch(`${BASE}/patient/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await res.json()
    if (data.code === 200 && data.data?.patient?.role === 'DOCTOR') {
      doctor.value = data.data.patient
      token.value = data.data.token
      password.value = ''
    } else if (data.code === 200) {
      error.value = 'This page is for doctors. Use the admin console or the patient portal.'
    } else {
      error.value = data.message || 'Invalid username or password'
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function logout() {
  doctor.value = null
  token.value = ''
}

async function loadStats() {
  try {
    const res = await fetch(`${BASE}/schedule/findAll`)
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

onMounted(() => {
  initI18n()
  loadStats()
})
</script>

<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>
<style src="../../shared/staff-ui.css"></style>

<style scoped>
.n4-nav-wrap {
  padding: 18px 24px 0;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
}
.n4-nav {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  border-radius: 999px;
  color: #fff;
  animation: slideDown 0.35s cubic-bezier(0.22, 1, 0.36, 1) both;
}
.n4-brand { display: flex; align-items: center; gap: 10px; }
.n4-brand-text { font-weight: 600; font-size: 14px; letter-spacing: -0.02em; }
.n4-nav-links { display: flex; gap: 6px; }
.n4-nav-btn {
  padding: 7px 14px;
  border-radius: 999px;
  border: none;
  background: transparent;
  color: rgba(255,255,255,0.72);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease, transform 0.14s ease;
}
.n4-nav-btn:hover { color: #fff; transform: translateY(-1px); }
.n4-nav-btn:active { transform: scale(0.96); }
.n4-nav-btn.active { background: rgba(255,255,255,0.18); color: #fff; }
.n4-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.n4-user-tag { font-size: 13px; color: rgba(255,255,255,0.85); }
.n4-pill-orange {
  padding: 7px 16px;
  border-radius: 999px;
  border: none;
  background: #e86c2c;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.18s ease, transform 0.14s ease, box-shadow 0.18s ease;
}
.n4-pill-orange:hover { background: #d45d20; transform: translateY(-1px); box-shadow: 0 6px 16px rgba(232,108,44,0.3); }
.n4-pill-orange:active { transform: scale(0.96); }
.n4-pill-subtle {
  display: inline-flex;
  align-items: center;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.12);
  font-size: 12px;
  color: #e4e4e7;
  transition: background 0.18s ease, transform 0.14s ease, color 0.18s ease;
}
.n4-pill-subtle:hover { background: rgba(255,255,255,0.2); color: #fff; transform: translateY(-1px); }
.n4-pill-subtle:active { transform: scale(0.96); }
.n4-main {
  position: relative;
  z-index: 2;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
  padding: 28px 24px 60px;
}
button { transition: transform 0.14s cubic-bezier(0.22, 1, 0.36, 1), background 0.18s ease, box-shadow 0.18s ease, opacity 0.18s ease; }
button:active:not(:disabled) { transform: scale(0.97); }
</style>
