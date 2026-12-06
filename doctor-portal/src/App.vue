<template>
  <div class="n4-app">
    <div class="full-hero-bg"></div>
    <div class="full-hero-scrim"></div>
    <div class="n4-horizon-fade"></div>

    <main v-if="!doctor" class="doctor-auth-main">
      <div class="auth-bento">
        <div class="auth-hero">
          <div class="hero-content">
            <div class="auth-badge">N4 Doctor Portal</div>
            <div>
              <h1 class="auth-hero-title">Your clinic day,<br /><span>in one place.</span></h1>
              <p class="auth-hero-sub">Sign in to see your appointments, complete visits and issue prescriptions.</p>
            </div>
            <div class="auth-glass-stats">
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
    </main>

    <div v-else>
      <header class="doctor-nav-wrap">
        <div class="n4-nav doctor-nav">
          <span class="doctor-brand">N4 Doctor Console</span>
          <div class="doctor-nav-right">
            <span class="doctor-user">{{ doctor.name }}</span>
            <button class="doctor-logout" @click="logout">Logout</button>
            <a class="doctor-link" href="http://localhost:5174">Admin Console ↗</a>
          </div>
        </div>
      </header>
      <main class="doctor-main">
        <DoctorView :token="token" :doctorName="doctor.name" />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import DoctorView from '../../shared/DoctorView.vue'

const BASE = 'http://localhost:7000'
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const doctor = ref(null)
const token = ref('')
const doctorCount = ref('—')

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

onMounted(async () => {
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
})
</script>

<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>
<style src="../../shared/staff-ui.css"></style>

<style scoped>
.doctor-auth-main {
  position: relative;
  z-index: 2;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
  padding: 44px 24px 60px;
}
.doctor-nav-wrap {
  position: relative;
  z-index: 2;
  padding: 18px 24px 0;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
}
.doctor-nav {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  border-radius: 999px;
  color: #fff;
}
.doctor-brand { font-weight: 600; font-size: 14px; letter-spacing: -0.02em; }
.doctor-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.doctor-user { font-size: 13px; color: rgba(255,255,255,0.85); }
.doctor-logout {
  padding: 7px 16px;
  border-radius: 999px;
  border: none;
  background: #e86c2c;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}
.doctor-logout:hover { background: #d45d20; }
.doctor-link {
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.12);
  font-size: 12px;
  color: #e4e4e7;
  text-decoration: none;
}
.doctor-main {
  position: relative;
  z-index: 2;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
  padding: 28px 24px 60px;
}
</style>
