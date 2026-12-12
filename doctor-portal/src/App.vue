<template>
  <div class="n4-app" :key="lang">
    <div class="full-hero-bg"></div>
    <div class="full-hero-scrim"></div>
    <div class="n4-horizon-fade"></div>

    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand">
          <span class="n4-brand-text">N4 Doctor Console</span>
        </div>

        <nav v-if="doctor" class="n4-nav-links">
          <button :class="['n4-nav-btn', { active: section === 'appointments' }]" @click="section = 'appointments'">My Appointments</button>
          <button :class="['n4-nav-btn', { active: section === 'prescriptions' }]" @click="section = 'prescriptions'">Prescriptions</button>
        </nav>
        <PublicNavLinks v-else />

        <div class="n4-nav-right">
          <template v-if="doctor">
            <span class="n4-user-tag">{{ doctor.name }}</span>
            <button class="n4-pill-orange" @click="logout">Logout</button>
          </template>
          <LangToggle :lang="lang" @toggle="toggleLang" />
          <PortalSwitcher current="doctor" :lang="lang" />
        </div>
      </div>
    </header>

    <main class="n4-main">
      <Transition name="fade-slide" mode="out-in">
        <div v-if="!doctor" key="public" class="public-login-block">
          <RoleBanner variant="doctor" />
          <div id="signin" class="public-signin">
            <div class="auth-bento">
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
                  <label for="doctor-login-username">Doctor Username</label>
                  <input id="doctor-login-username" v-model="username" placeholder="Doctor username" autocomplete="username" required />
                </div>
                <div class="field">
                  <label for="doctor-login-password">Password</label>
                  <PasswordField id="doctor-login-password" v-model="password" placeholder="Password" autocomplete="current-password" required />
                </div>
                <button :disabled="loading" type="submit" class="btn-orange btn-block">{{ loading ? 'Signing in...' : 'Sign In' }}</button>
              </form>
              <p v-if="error" class="auth-msg err">{{ error }}</p>
            </div>
          </div>
          </div>
          <PublicSections variant="doctor" />
        </div>

        <div v-else key="console">
          <DoctorView :token="token" :doctorName="doctor.name" :section="section" @update:section="section = $event" />
        </div>
      </Transition>
    </main>

    <ClinicFooter variant="doctor" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import DoctorView from '../../shared/DoctorView.vue'
import PasswordField from '../../shared/PasswordField.vue'
import LangToggle from '../../shared/LangToggle.vue'
import PortalSwitcher from '../../shared/PortalSwitcher.vue'
import PublicNavLinks from '../../shared/PublicNavLinks.vue'
import RoleBanner from '../../shared/RoleBanner.vue'
import PublicSections from '../../shared/PublicSections.vue'
import ClinicFooter from '../../shared/ClinicFooter.vue'
import { lang, toggleLang, initI18n, words } from '../../admin-portal/src/i18n.js'
import { API_BASE } from '../../shared/api.js'
import { useParallax } from '../../shared/useParallax.js'
import { todayString } from '../../shared/date.js'

const BASE = API_BASE
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const doctor = ref(null)
const token = ref('')
const section = ref('appointments')
const doctorCount = ref('—')

const { heroRef, onMouseMove, onMouseLeave, softStyle, mainStyle, deepStyle } = useParallax()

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
      window.scrollTo({ top: 0, behavior: 'smooth' })
    } else if (data.code === 200) {
      error.value = 'This page is for doctors. Clinic staff use the admin console; patients use the patient portal.'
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
  section.value = 'appointments'
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function loadStats() {
  try {
    const res = await fetch(`${BASE}/schedule/findAll`)
    const data = await res.json()
    const upcoming = (data.data || []).filter(s => String(s.scheduleDate) >= todayString())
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
<style src="../../shared/buttons.css"></style>

<style scoped>
.n4-nav-wrap {
  padding: 18px 24px 0;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
}
.n4-nav {
  display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px;
  padding: 10px 16px; border-radius: 999px; color: #fff;
  animation: slideDown 0.35s cubic-bezier(0.22, 1, 0.36, 1) both;
}
.n4-brand { display: flex; align-items: center; gap: 10px; }
.n4-brand-text { font-weight: 600; font-size: 14px; letter-spacing: -0.02em; }
.n4-nav-links { display: flex; gap: 6px; }
.n4-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.n4-user-tag { font-size: 13px; color: rgba(255,255,255,0.85); }
.n4-main {
  position: relative;
  z-index: 2;
  width: min(92vw, 1520px);
  max-width: 1520px;
  margin: 0 auto;
  padding: 28px 24px 20px;
}
.public-login-block { display: grid; gap: 8px; }
.public-signin { scroll-margin-top: 96px; }
@media (max-width: 820px) {
  .n4-nav { border-radius: 26px; }
  .n4-nav-links { order: 3; width: 100%; justify-content: center; }
}
</style>
