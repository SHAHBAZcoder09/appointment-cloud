<template>
  <div class="n4-app" :key="lang"><div class="full-hero-bg"></div><div class="full-hero-scrim"></div><div class="n4-horizon-fade"></div>
    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand" role="button" tabindex="0" @click="goHome" @keydown.enter.prevent="goHome" @keydown.space.prevent="goHome" :style="{ cursor: 'pointer' }">
          <span class="n4-brand-text">N4 Clinic</span>
        </div>

        <nav v-if="patient" class="n4-nav-links">
          <button @click="tab = 'overview'" :class="['n4-nav-btn', { active: tab === 'overview' }]">Overview</button>
          <button @click="tab = 'schedules'" :class="['n4-nav-btn', { active: tab === 'schedules' }]">Specialists</button>
          <button @click="tab = 'appointments'" :class="['n4-nav-btn', { active: tab === 'appointments' }]">My Bookings</button>
          <button @click="tab = 'pharmacy'" :class="['n4-nav-btn', { active: tab === 'pharmacy' }]">Pharmacy</button>
        </nav>
        <PublicNavLinks v-else />

        <div class="n4-nav-right">
          <template v-if="patient">
            <span class="n4-user-tag">
              {{ patient.name }}
              <span v-if="isAdmin" class="crown-glow" title="Admin"><svg width="16" height="16" viewBox="0 0 24 24" fill="#fbbf24"><path d="M3 18h18v2H3v-2zm0-2l2-9 4.5 4L12 5l2.5 6L19 7l2 9H3z"/></svg></span>
            </span>
            <button @click="logout" class="n4-pill-orange">Logout</button>
          </template>
          <LangToggle :lang="lang" @toggle="toggleLang" />
          <PortalSwitcher current="patient" :lang="lang" />
        </div>
      </div>
    </header>

    <main class="n4-main">
      <Transition name="fade-slide" mode="out-in">
        <div v-if="!patient" key="public" class="public-login-block">
          <RoleBanner variant="patient" />
          <div id="signin" class="public-signin">
            <LoginView @logged-in="onLoggedIn" />
          </div>
          <PublicSections variant="patient" />
        </div>
        <PatientOverview
          v-else-if="tab === 'overview'"
          key="overview"
          :patient="patient"
          :token="token"
          @navigate="tab = $event"
        />
        <ScheduleListView v-else-if="tab === 'schedules'" key="schedules" :patient="patient" :token="token" :isAdmin="isAdmin" @booked="tab = 'appointments'" />
        <MyAppointmentsView v-else-if="tab === 'appointments'" key="appointments" :patient="patient" :token="token" @navigate="tab = $event" />
        <PharmacyPatientView v-else-if="tab === 'pharmacy'" key="pharmacy" :patient="patient" :token="token" />
      </Transition>
    </main>

    <ClinicFooter variant="patient" />
    <AiChat v-if="patient" :token="token" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { lang, toggleLang, initI18n } from './i18n'
import LoginView from './components/LoginView.vue'
import PatientOverview from './components/PatientOverview.vue'
import LangToggle from '../../shared/LangToggle.vue'
import PortalSwitcher from '../../shared/PortalSwitcher.vue'
import PublicNavLinks from '../../shared/PublicNavLinks.vue'
import RoleBanner from '../../shared/RoleBanner.vue'
import PublicSections from '../../shared/PublicSections.vue'
import ClinicFooter from '../../shared/ClinicFooter.vue'
import ScheduleListView from './components/ScheduleListView.vue'
import MyAppointmentsView from './components/MyAppointmentsView.vue'
import PharmacyPatientView from './components/PharmacyPatientView.vue'
import AiChat from './components/AiChat.vue'

onMounted(() => initI18n())

const patient = ref(null)
const token = ref('')
const tab = ref('overview')
const isAdmin = computed(() => patient.value?.role === 'ADMIN')

function goHome() {
  if (patient.value) {
    tab.value = 'overview'
  } else {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}
function onLoggedIn(data) {
  patient.value = data.patient
  token.value = data.token
  tab.value = 'overview'
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
function logout() {
  patient.value = null
  token.value = ''
  tab.value = 'overview'
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>
<style src="../../shared/buttons.css"></style>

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
.n4-nav-links { display: flex; flex-wrap: wrap; gap: 4px; }
.n4-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.n4-user-tag { font-size: 13px; color: rgba(255,255,255,0.85); display: flex; align-items: center; gap: 6px; }
.n4-main { width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; padding: 28px 24px 20px; }
.public-login-block { display: grid; gap: 8px; }
.public-signin { scroll-margin-top: 96px; }
@media (max-width: 820px) {
  .n4-nav { border-radius: 26px; }
  .n4-nav-links { order: 3; width: 100%; justify-content: center; }
}
</style>
