<template>
  <div class="n4-app">
    <div class="full-hero-bg"></div>
    <div class="full-hero-scrim"></div>
    <div class="n4-horizon-fade"></div>

    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand"><span class="n4-brand-text">N4 Pharmacy Console</span></div>
        <nav v-if="user" class="n4-nav-links">
          <button :class="['n4-nav-btn', { active: section === 'prescriptions' }]" @click="section = 'prescriptions'">Prescriptions</button>
          <button :class="['n4-nav-btn', { active: section === 'orders' }]" @click="section = 'orders'">Orders</button>
        </nav>
        <div class="n4-nav-right">
          <template v-if="user">
            <span class="n4-user-tag">{{ user.name }}</span>
            <button class="n4-pill-orange" @click="logout">Logout</button>
          </template>
          <LangToggle :lang="lang" @toggle="toggleLang" />
          <PortalSwitcher current="pharmacist" :lang="lang" />
        </div>
      </div>
    </header>

    <main class="n4-main">
      <Transition name="fade-slide" mode="out-in">
        <div v-if="!user" key="login" class="auth-bento">
          <div class="auth-hero" ref="heroRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
            <div class="hero-content">
              <div class="auth-badge parallax-soft" :style="softStyle">N4 Pharmacist Portal</div>
              <div class="parallax-main" :style="mainStyle">
                <h1 class="auth-hero-title">
                  <span v-for="(w, i) in words('Review prescriptions.')" :key="'ph1' + i" class="hover-word">{{ w }}</span><br />
                  <span><span v-for="(w, i) in words('Hand over medicine.')" :key="'ph2' + i" class="hover-word">{{ w }}</span></span>
                </h1>
                <p class="auth-hero-sub">Approve or reject prescriptions, prepare pickup orders, and dispense at the counter.</p>
              </div>
              <div class="auth-glass-stats parallax-deep" :style="deepStyle">
                <div class="auth-stat"><b>10</b><span>Doctors Available</span></div>
                <div class="auth-stat"><b>TiDB</b><span>Cloud Database</span></div>
              </div>
            </div>
          </div>

          <div class="auth-form-card">
            <div class="auth-badge-dark">Pharmacy Staff</div>
            <h2 class="auth-form-title">Pharmacist sign in</h2>
            <form class="auth-form" @submit.prevent="login">
              <div class="field">
                <label>Pharmacist Username</label>
                <input v-model="username" placeholder="Pharmacist username" required />
              </div>
              <div class="field">
                <label>Password</label>
                <PasswordField v-model="password" placeholder="Password" autocomplete="current-password" required />
              </div>
              <button :disabled="loading" type="submit" class="btn-orange btn-block">{{ loading ? 'Signing in...' : 'Sign In' }}</button>
            </form>
            <p v-if="error" class="auth-msg err">{{ error }}</p>
          </div>
        </div>

        <div v-else key="console">
          <div class="hero-banner">
            <div class="banner-inner">
              <div>
                <span class="pill-glass">Pharmacist Console</span>
                <h2>
                  <span v-for="(w, i) in words('Review &')" :key="'ch1' + i" class="hover-word">{{ w }}</span><br />
                  <span class="hero-fade"><span v-for="(w, i) in words('dispense.')" :key="'ch2' + i" class="hover-word">{{ w }}</span></span>
                </h2>
                <p class="hero-sub" style="margin-bottom: 0;">{{ user.name }}</p>
              </div>
              <div class="stats-row">
                <div class="stat-box"><b>{{ pendingReview }}</b><span>Awaiting review</span></div>
                <div class="stat-box"><b>{{ activeOrders }}</b><span>Active orders</span></div>
                <div class="stat-box"><b>{{ dispensed }}</b><span>Dispensed</span></div>
              </div>
            </div>
          </div>

          <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

          <div class="list-toolbar">
            <h3 class="list-heading">{{ section === 'prescriptions' ? 'Prescription review' : 'Pickup orders' }}</h3>
            <button class="btn-outline" @click="loadAll(false)">Refresh</button>
          </div>

          <div v-if="section === 'prescriptions'">
            <div v-if="prescriptions.length" class="pharm-list">
              <div v-for="(p, i) in prescriptions" :key="p.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
                <div>
                  <div class="pharm-head">
                    <span class="mono-pill">#{{ p.id }}</span>
                    <span :class="['status-pill', prescriptionStatusClass(p.status)]">{{ p.status }}</span>
                  </div>
                  <div class="pharm-title">{{ p.patientName }} · {{ p.doctorName }}</div>
                  <div class="pharm-items">
                    <span v-for="i in p.items" :key="i.id ?? i.medicineId">
                      {{ i.medicineName }} ×{{ i.quantity }}<template v-if="formatDosage(i, lang)"> · {{ formatDosage(i, lang) }}</template>
                    </span>
                  </div>
                  <div v-if="p.rejectReason" class="muted">Reason: {{ p.rejectReason }}</div>
                </div>
                <div class="pharm-actions">
                  <button v-if="p.status === 'RECEIVED'" class="btn-orange" :disabled="busyId === p.id" @click="review(p, 'APPROVED')">Approve</button>
                  <button v-if="p.status === 'RECEIVED'" class="btn-danger" :disabled="busyId === p.id" @click="review(p, 'REJECTED')">Reject</button>
                  <span v-if="p.status === 'APPROVED'" class="muted">Waiting for patient order</span>
                  <span v-if="p.status === 'ORDERED'" class="muted">Order reserved</span>
                </div>
              </div>
            </div>
            <div v-else class="empty-box">No prescriptions waiting.</div>
          </div>

          <div v-else>
            <div v-if="orders.length" class="pharm-list">
              <div v-for="(o, i) in orders" :key="o.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
                <div>
                  <div class="pharm-head">
                    <span class="mono-pill">{{ o.orderNo }}</span>
                    <span :class="['status-pill', orderStatusClass(o.status)]">{{ o.status }}</span>
                  </div>
                  <div class="pharm-title">{{ o.patientName }} · ¥{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</div>
                  <div class="pharm-items">
                    <span v-for="i in o.items" :key="i.id ?? i.medicineId">{{ i.medicineName }} ×{{ i.quantity }}</span>
                  </div>
                </div>
                <div class="pharm-actions">
                  <button v-if="o.status === 'RESERVED'" class="btn-outline" :disabled="busyId === o.id" @click="setOrderStatus(o, 'READY')">Mark ready</button>
                  <button v-if="o.status === 'READY'" class="btn-orange" :disabled="busyId === o.id" @click="setOrderStatus(o, 'DISPENSED')">Dispense</button>
                  <button v-if="o.status === 'RESERVED' || o.status === 'READY'" class="btn-danger" :disabled="busyId === o.id" @click="setOrderStatus(o, 'CANCELLED')">Cancel</button>
                </div>
              </div>
            </div>
            <div v-else class="empty-box">No pharmacy orders yet.</div>
          </div>
        </div>
      </Transition>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { lang, toggleLang, initI18n, words } from '../../admin-portal/src/i18n.js'
import PasswordField from '../../shared/PasswordField.vue'
import LangToggle from '../../shared/LangToggle.vue'
import PortalSwitcher from '../../shared/PortalSwitcher.vue'
import { useAutoRefresh } from '../../shared/useAutoRefresh.js'
import { formatDosage } from '../../shared/dosage.js'
import { createApi, API_BASE } from '../../shared/api.js'
import { formatDateTime, formatMoney } from '../../shared/format.js'

const api = createApi(() => token.value)
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const user = ref(null)
const token = ref('')
const section = ref('prescriptions')
const prescriptions = ref([])
const orders = ref([])
const message = ref('')
const messageError = ref(false)
const busyId = ref(null)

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

const pendingReview = computed(() => prescriptions.value.filter(p => p.status === 'RECEIVED').length)
const activeOrders = computed(() => orders.value.filter(o => o.status === 'RESERVED' || o.status === 'READY').length)
const dispensed = computed(() => orders.value.filter(o => o.status === 'DISPENSED').length)

async function login() {
  loading.value = true
  error.value = ''
  try {
    const res = await fetch(`${API_BASE}/patient/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await res.json()
    if (data.code === 200 && data.data?.patient?.role === 'PHARMACIST') {
      user.value = data.data.patient
      token.value = data.data.token
      password.value = ''
      await loadAll()
    } else if (data.code === 200) {
      error.value = 'This portal is for pharmacists only.'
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
  user.value = null
  token.value = ''
  prescriptions.value = []
  orders.value = []
}

async function loadAll(silent = false) {
  if (!silent) {
    message.value = ''
    messageError.value = false
  }
  try {
    const [pres, ords] = await Promise.all([
      api('/pharmacy/prescriptions/all'),
      api('/pharmacy/orders')
    ])
    prescriptions.value = pres || []
    orders.value = ords || []
  } catch (e) {
    if (!silent) {
      message.value = e.message
      messageError.value = true
    }
  }
}

async function review(prescription, decision) {
  let reason = ''
  if (decision === 'REJECTED') {
    const chinese = lang.value === 'zh'
    reason = window.prompt(
      chinese ? '拒绝原因：' : 'Reason for rejection:',
      chinese ? '处方需要说明' : 'Prescription needs clarification'
    ) || ''
    if (!reason.trim()) return
  }
  busyId.value = prescription.id
  try {
    await api(`/pharmacy/prescription/${prescription.id}/review?decision=${decision}&reason=${encodeURIComponent(reason)}`, { method: 'POST' })
    await loadAll()
    message.value = decision === 'APPROVED' ? 'Prescription approved.' : 'Prescription rejected.'
    messageError.value = false
  } catch (e) {
    message.value = e.message
    messageError.value = true
  } finally {
    busyId.value = null
  }
}

async function setOrderStatus(order, status) {
  if (status === 'DISPENSED'
      && !window.confirm('Dispense this order? Stock will be deducted and cannot be undone.')) return
  if (status === 'CANCELLED'
      && !window.confirm('Cancel this reservation and release stock?')) return
  busyId.value = order.id
  try {
    await api(`/pharmacy/order/${order.id}/status?value=${status}`, { method: 'POST' })
    await loadAll()
    message.value = `Order ${status.toLowerCase()}.`
    messageError.value = false
  } catch (e) {
    message.value = e.message
    messageError.value = true
  } finally {
    busyId.value = null
  }
}

function prescriptionStatusClass(status) {
  if (status === 'REJECTED') return 'off'
  if (status === 'DISPENSED') return 'ok'
  if (status === 'RECEIVED') return 'pending'
  return 'ok'
}

function orderStatusClass(status) {
  if (status === 'CANCELLED') return 'off'
  if (status === 'DISPENSED' || status === 'READY') return 'ok'
  return 'pending'
}

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!user.value && !busyId.value
})

onMounted(() => initI18n())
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
.n4-brand { display: flex; align-items: center; gap: 10px; transition: opacity 0.15s; }
.n4-brand:hover { opacity: 0.85; }
.n4-brand-text { font-weight: 600; font-size: 14px; letter-spacing: -0.02em; }
.n4-nav-links { display: flex; gap: 6px; }
.n4-nav-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.n4-user-tag { font-size: 13px; color: rgba(255,255,255,0.85); }
.n4-main {
  position: relative; z-index: 2; width: min(92vw, 1520px); max-width: 1520px;
  margin: 0 auto; padding: 28px 24px 60px;
}
.hero-banner { animation: fadeUp 0.32s cubic-bezier(0.22, 1, 0.36, 1) both; }
.hero-fade { color: rgba(255,255,255,0.80); }
.list-toolbar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 14px; }
.list-heading { margin: 0; font-size: 20px; letter-spacing: -0.02em; animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.pharm-list { display: grid; gap: 12px; }
.pharm-list .row-card { animation: fadeUp 0.28s cubic-bezier(0.22, 1, 0.36, 1) backwards; }
.pharm-head { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-bottom: 6px; }
.pharm-title { font-size: 16px; font-weight: 600; }
.pharm-items { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.pharm-items span {
  font-size: 12px; padding: 3px 9px; border-radius: 999px;
  background: rgba(255,255,255,0.10); border: 1px solid rgba(255,255,255,0.16);
}
.pharm-actions { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.status-pill.pending { background: #fffbeb; color: #b45309; }
.status-pill.off { background: #fef2f2; color: #dc2626; }
.muted { font-size: 12px; color: rgba(255,255,255,0.65); }
</style>
