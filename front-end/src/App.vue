<template>
  <div class="n4-app"><div class="full-hero-bg"></div><div class="full-hero-scrim"></div><div class="n4-horizon-fade"></div>
    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand" @click="goHome" :style="{ cursor: patient ? 'pointer' : 'default' }">

          <span class="n4-brand-text">N4 Clinic</span>
        </div>

        <nav v-if="patient" class="n4-nav-links">
          <button @click="tab = 'schedules'" :class="['n4-nav-btn', { active: tab === 'schedules' }]">Specialists</button>
          <button @click="tab = 'appointments'" :class="['n4-nav-btn', { active: tab === 'appointments' }]">My Bookings</button>
          <button @click="tab = 'pharmacy'" :class="['n4-nav-btn', { active: tab === 'pharmacy' }]">Pharmacy</button>
        </nav>

        <div class="n4-nav-right">
          <template v-if="patient">
            <span class="n4-user-tag">
              {{ patient.name }}
              <span v-if="isAdmin" class="crown-glow" title="Admin"><svg width="16" height="16" viewBox="0 0 24 24" fill="#fbbf24"><path d="M3 18h18v2H3v-2zm0-2l2-9 4.5 4L12 5l2.5 6L19 7l2 9H3z"/></svg></span>
            </span>
            <button @click="logout" class="n4-pill-orange">Logout</button>
          </template>
          <button @click="toggleLang" class="n4-pill-subtle">{{ lang === 'en' ? '中文' : 'EN' }}</button>
          <a href="http://localhost:5174" class="n4-pill-subtle" style="text-decoration:none;">Switch to Admin ↗</a>
        </div>
      </div>
    </header>

    <main class="n4-main">
      <Transition name="fade-slide" mode="out-in">
        <LoginView v-if="!patient" key="login" @logged-in="onLoggedIn" />
        <ScheduleListView v-else-if="tab === 'schedules'" key="schedules" :patient="patient" :token="token" :isAdmin="isAdmin" @booked="tab = 'appointments'" />
        <MyAppointmentsView v-else-if="tab === 'appointments'" key="appointments" :patient="patient" :token="token" />
        <PharmacyPatientView v-else-if="tab === 'pharmacy'" key="pharmacy" :patient="patient" :token="token" />
      </Transition>
    </main>
    <AiChat v-if="patient" :token="token" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { lang, toggleLang, initI18n } from './i18n'
import LoginView from './components/LoginView.vue'
import ScheduleListView from './components/ScheduleListView.vue'
import MyAppointmentsView from './components/MyAppointmentsView.vue'
import PharmacyPatientView from './components/PharmacyPatientView.vue'
import AiChat from './components/AiChat.vue'

onMounted(() => initI18n())

const patient = ref(null)
const token = ref('')
const tab = ref('schedules')
const isAdmin = computed(() => patient.value?.role === 'ADMIN' || patient.value?.username === 'Denji')

function goHome() {
  if (patient.value) tab.value = 'schedules'
}
function onLoggedIn(data) {
  patient.value = data.patient
  token.value = data.token
  tab.value = 'schedules'
}
function logout() {
  patient.value = null
  token.value = ''
}
</script>

<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>

<style>
.n4-nav-wrap { padding: 18px 24px 0; width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; }
.n4-nav {
  display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px;
  padding: 10px 16px; border-radius: 999px; color: #ffffff;
  animation: slideDown 0.35s cubic-bezier(0.22, 1, 0.36, 1) both;
}
.n4-brand { display: flex; align-items: center; gap: 10px; transition: opacity 0.15s; }
.n4-brand:hover { opacity: 0.85; }
.n4-brand-text { font-weight: 600; font-size: 14px; letter-spacing: -0.02em; }
.n4-nav-links { display: flex; gap: 6px; }
.n4-nav-btn {
  padding: 7px 14px; border-radius: 999px; border: none; background: transparent;
  color: rgba(255,255,255,0.72); font-size: 13px; font-weight: 500; cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease, transform 0.14s ease;
}
.n4-nav-btn:hover { color: #fff; transform: translateY(-1px); }
.n4-nav-btn:active { transform: scale(0.96); }
.n4-nav-btn.active { background: rgba(255,255,255,0.18); color: #fff; }
.n4-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.n4-user-tag { font-size: 13px; color: rgba(255,255,255,0.85); display: flex; align-items: center; gap: 6px; }
.n4-pill-orange {
  padding: 7px 16px; border-radius: 999px; border: none;
  background: #e86c2c; color: #fff; font-size: 12px; font-weight: 600; cursor: pointer;
  transition: background 0.18s ease, transform 0.14s ease, box-shadow 0.18s ease;
}
.n4-pill-orange:hover { background: #d45d20; transform: translateY(-1px); box-shadow: 0 6px 16px rgba(232,108,44,0.3); }
.n4-pill-orange:active { transform: scale(0.96); }
.n4-pill-subtle { display: inline-flex; align-items: center; padding: 6px 14px; border-radius: 999px; background: rgba(255,255,255,0.12); font-size: 12px; color: #e4e4e7; transition: background 0.18s ease, transform 0.14s ease, color 0.18s ease; }
.n4-pill-subtle:hover { background: rgba(255,255,255,0.2); color: #fff; transform: translateY(-1px); }
.n4-pill-subtle:active { transform: scale(0.96); }
.n4-main { width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; padding: 28px 24px 60px; }

button { transition: transform 0.14s cubic-bezier(0.22, 1, 0.36, 1), background 0.18s ease, box-shadow 0.18s ease, opacity 0.18s ease; }
button:active:not(:disabled) { transform: scale(0.97); }
</style>
