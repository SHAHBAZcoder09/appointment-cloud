<template>
  <div class="n4-app" :key="lang">
    <div class="full-hero-bg"></div>
    <div class="full-hero-scrim"></div>
    <div class="n4-horizon-fade"></div>

    <header class="n4-nav-wrap">
      <div class="n4-nav">
        <div class="n4-brand"><span class="n4-brand-text">N4 Pharmacy Console</span></div>
        <nav v-if="user" class="n4-nav-links">
          <button :class="['n4-nav-btn', { active: section === 'prescriptions' }]" @click="setSection('prescriptions')">Prescriptions</button>
          <button :class="['n4-nav-btn', { active: section === 'orders' }]" @click="setSection('orders')">Orders</button>
        </nav>
        <PublicNavLinks v-else />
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
        <div v-if="!user" key="public" class="public-login-block">
          <RoleBanner variant="pharmacist" />
          <div id="signin" class="public-signin">
            <div class="auth-bento">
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
                <div class="auth-stat"><b>10</b><span>Doctors on staff</span></div>
                <div class="auth-stat"><b>TiDB</b><span>Cloud Database</span></div>
              </div>
            </div>
          </div>

          <div class="auth-form-card">
            <div class="auth-badge-dark">Pharmacy Staff</div>
            <h2 class="auth-form-title">Pharmacist sign in</h2>
            <form class="auth-form" @submit.prevent="login">
              <div class="field">
                <label for="pharmacist-login-username">Pharmacist Username</label>
                <input id="pharmacist-login-username" v-model="username" placeholder="Pharmacist username" autocomplete="username" required />
              </div>
              <div class="field">
                <label for="pharmacist-login-password">Password</label>
                <PasswordField id="pharmacist-login-password" v-model="password" placeholder="Password" autocomplete="current-password" required />
              </div>
              <button :disabled="loading" type="submit" class="btn-orange btn-block">{{ loading ? 'Signing in...' : 'Sign In' }}</button>
            </form>
            <p v-if="error" class="auth-msg err">{{ error }}</p>
          </div>
          </div>
          </div>
          <PublicSections variant="pharmacist" />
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
                <div class="stat-box"><b>{{ lowStock }}</b><span>Low stock</span></div>
              </div>
            </div>
          </div>

          <section class="pharm-overview" v-reveal>
            <div class="overview-grid">
              <div class="content-card">
                <div class="card-head">
                  <div><span class="section-eyebrow">Today's queue</span><h3>Clear the review list.</h3></div>
                  <span class="icon-badge"><AppIcon name="pill" :size="20" /></span>
                </div>
                <div class="mini-stat-row">
                  <div><b>{{ pendingReview }}</b><span>Awaiting review</span></div>
                  <div><b>{{ activeOrders }}</b><span>Active orders</span></div>
                  <div><b>{{ dispensed }}</b><span>Dispensed</span></div>
                  <div><b>{{ lowStock }}</b><span>Low stock</span></div>
                </div>
                <div class="card-actions">
                  <button class="btn-outline" type="button" @click="setSection('prescriptions')">Review queue</button>
                  <button class="btn-outline" type="button" @click="setSection('orders')">Pickup orders</button>
                  <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
                </div>
              </div>

              <div class="content-card">
                <div class="card-head">
                  <div><span class="section-eyebrow">Pharmacy workflow</span><h3>One safe hand-over.</h3></div>
                  <span class="icon-badge"><AppIcon name="check" :size="20" /></span>
                </div>
                <div class="checklist">
                  <div v-for="(step, i) in dashboard.workflow" :key="step.title" class="checklist-row">
                    <span class="checklist-number">0{{ i + 1 }}</span>
                    <div><b>{{ step.title }}</b><span>{{ step.text }}</span></div>
                  </div>
                </div>
              </div>
            </div>

            <div class="content-card">
              <div class="card-head">
                <div><span class="section-eyebrow">Stock watch</span><h3>What needs attention.</h3></div>
                <span class="icon-badge"><AppIcon name="alert" :size="20" /></span>
              </div>
              <div v-if="lowStockItems.length" class="pill-list">
                <span v-for="m in lowStockItems" :key="m.id" class="mini-pill">{{ m.name }} · {{ Number(m.stock) - Number(m.reservedStock || 0) }}</span>
              </div>
              <p v-else class="card-copy">Stock levels look comfortable across the demo medicines.</p>
            </div>

            <div class="content-card">
              <div class="card-head">
                <div><span class="section-eyebrow">Clinic notices</span><h3>Before the next pickup.</h3></div>
                <span class="icon-badge"><AppIcon name="clock" :size="20" /></span>
              </div>
              <div class="notice-list">
                <div v-for="notice in notices.slice(0, 3)" :key="notice.title" class="notice-row">
                  <span class="notice-tag">{{ notice.tag }}</span>
                  <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
                </div>
              </div>
            </div>
          </section>

          <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

          <div class="list-toolbar" id="pharmacy-list">
            <div>
              <h3 class="list-heading">{{ section === 'prescriptions' ? 'Prescription review' : 'Pickup orders' }}</h3>
              <p class="list-helper">{{ section === 'prescriptions' ? 'Search the review queue, filter by status, and clear one prescription at a time.' : 'Follow reserved, ready, and collected orders; cancel a reservation when stock must be released.' }}</p>
            </div>
            <button class="btn-outline" @click="loadAll(false)">Refresh</button>
          </div>

          <div v-if="section === 'prescriptions'">
            <div class="filter-bar">
              <input v-model="prescriptionSearch" class="pharm-search" aria-label="Search prescriptions" placeholder="Search patient or Rx..." />
              <div class="filter-tabs">
                <button v-for="tab in prescriptionTabs" :key="tab.key" :class="['filter-tab', { active: prescriptionFilter === tab.key }]" @click="prescriptionFilter = tab.key">
                  {{ tab.label }} <b>{{ tab.count }}</b>
                </button>
              </div>
              <label class="sort-label">Sort
                <select v-model="prescriptionSort">
                  <option value="newest">Newest first</option>
                  <option value="oldest">Oldest first</option>
                  <option value="patient">Patient A–Z</option>
                </select>
              </label>
            </div>

            <div v-if="filteredPrescriptions.length" class="pharm-list">
              <div v-for="(p, i) in filteredPrescriptions" :key="p.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
                <div class="pharm-row-main">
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
                  <StatusTimeline :steps="['Received', 'Approved', 'Ordered', 'Dispensed']" :current="prescriptionTimeline(p)" :tone="p.status === 'REJECTED' ? 'bad' : 'ok'" compact />
                </div>
                <div class="pharm-actions">
                  <button v-if="p.status === 'RECEIVED'" class="btn-orange" :disabled="busyId === p.id" @click="review(p, 'APPROVED', $event)">Approve</button>
                  <button v-if="p.status === 'RECEIVED'" class="btn-danger" :disabled="busyId === p.id" @click="review(p, 'REJECTED', $event)">Reject</button>
                  <span v-if="p.status === 'APPROVED'" class="muted">Waiting for patient order</span>
                  <span v-if="p.status === 'ORDERED'" class="muted">Order reserved</span>
                  <span v-if="p.status === 'DISPENSED'" class="muted">Dispensed</span>
                </div>
              </div>
            </div>
            <div v-else class="empty-rich">
              <span class="icon-badge"><AppIcon name="file" :size="24" /></span>
              <h3>{{ prescriptions.length ? 'No prescriptions match these filters.' : 'No prescriptions waiting.' }}</h3>
              <p>{{ prescriptions.length ? 'Try another status, clear the search, or reset the sort.' : 'A prescription appears here after a doctor completes a visit and issues it.' }}</p>
              <button v-if="prescriptions.length" class="btn-outline" @click="clearPrescriptionFilters">Clear filters</button>
            </div>
          </div>

          <div v-else>
            <div class="filter-bar">
              <input v-model="orderSearch" class="pharm-search" aria-label="Search orders" placeholder="Search order or patient..." />
              <div class="filter-tabs">
                <button v-for="tab in orderTabs" :key="tab.key" :class="['filter-tab', { active: orderFilter === tab.key }]" @click="orderFilter = tab.key">
                  {{ tab.label }} <b>{{ tab.count }}</b>
                </button>
              </div>
              <label class="sort-label">Sort
                <select v-model="orderSort">
                  <option value="newest">Newest first</option>
                  <option value="oldest">Oldest first</option>
                </select>
              </label>
            </div>

            <div v-if="filteredOrders.length" class="pharm-list">
              <div v-for="(o, i) in filteredOrders" :key="o.id" class="row-card" :style="{ animationDelay: Math.min(i, 8) * 45 + 'ms' }">
                <div class="pharm-row-main">
                  <div class="pharm-head">
                    <span class="mono-pill">{{ o.orderNo }}</span>
                    <span :class="['status-pill', orderStatusClass(o.status)]">{{ o.status }}</span>
                  </div>
                  <div class="pharm-title">{{ o.patientName }} · ¥{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</div>
                  <div class="pharm-items">
                    <span v-for="i in o.items" :key="i.id ?? i.medicineId">{{ i.medicineName }} ×{{ i.quantity }}</span>
                  </div>
                  <StatusTimeline :steps="['Reserved', 'Ready', 'Dispensed']" :current="orderTimeline(o)" :tone="o.status === 'CANCELLED' ? 'bad' : 'ok'" compact />
                </div>
                <div class="pharm-actions">
                  <button v-if="o.status === 'RESERVED'" class="btn-outline" :disabled="busyId === o.id" @click="setOrderStatus(o, 'READY')">Mark ready</button>
                  <button v-if="o.status === 'READY'" class="btn-orange" :disabled="busyId === o.id" @click="setOrderStatus(o, 'DISPENSED')">Dispense</button>
                  <button v-if="o.status === 'RESERVED' || o.status === 'READY'" class="btn-danger" :disabled="busyId === o.id" @click="setOrderStatus(o, 'CANCELLED')">Cancel</button>
                  <span v-if="o.status === 'DISPENSED'" class="muted">Collected</span>
                  <span v-if="o.status === 'CANCELLED'" class="muted">Stock released</span>
                </div>
              </div>
            </div>
            <div v-else class="empty-rich">
              <span class="icon-badge"><AppIcon name="clock" :size="24" /></span>
              <h3>{{ orders.length ? 'No orders match these filters.' : 'No pharmacy orders yet.' }}</h3>
              <p>{{ orders.length ? 'Try another status, clear the search, or reset the sort.' : 'A patient can order an approved prescription for pickup.' }}</p>
              <button v-if="orders.length" class="btn-outline" @click="clearOrderFilters">Clear filters</button>
            </div>
          </div>

          <div class="page-extras">
            <GuidePanel eyebrow="Pharmacy workflow" title="A clear hand-over." text="Review, reserve, prepare, and dispense with the same record visible to the patient." icon="pill" :items="dashboard.workflow" />
            <section class="content-card">
              <div class="card-head">
                <div><span class="section-eyebrow">Pharmacy help</span><h3>Review and pickup questions.</h3></div>
                <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
              </div>
              <FaqList :items="pharmacyFaqs" />
            </section>
          </div>
        </div>
      </Transition>
    </main>

    <div v-if="rejecting" class="modal-backdrop" role="dialog" aria-modal="true" aria-label="Reject prescription" @click.self="closeReject" @keydown.esc.stop.prevent="closeReject">
      <div ref="rejectModal" class="reason-modal" tabindex="-1" @keydown="trapRejectFocus">
        <div class="reason-head">
          <div>
            <span class="section-eyebrow">Reject prescription</span>
            <h3>#{{ rejecting.id }} · {{ rejecting.patientName }}</h3>
          </div>
          <span class="icon-badge small"><AppIcon name="alert" :size="18" /></span>
        </div>
        <p class="reason-copy">Tell the doctor what needs clarification. The reason is shown in the doctor and patient views.</p>
        <textarea ref="rejectTextarea" v-model="rejectReason" rows="3" aria-label="Reason for rejection" placeholder="Explain what needs to change..."></textarea>
        <p v-if="rejectError" class="reason-error">{{ rejectError }}</p>
        <div class="reason-actions">
          <button class="btn-outline" type="button" @click="closeReject">Cancel</button>
          <button class="btn-danger" type="button" @click="confirmReject">Reject prescription</button>
        </div>
      </div>
    </div>

    <ClinicFooter variant="pharmacist" />
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { lang, toggleLang, initI18n, words } from '../../admin-portal/src/i18n.js'
import PasswordField from '../../shared/PasswordField.vue'
import LangToggle from '../../shared/LangToggle.vue'
import PortalSwitcher from '../../shared/PortalSwitcher.vue'
import PublicNavLinks from '../../shared/PublicNavLinks.vue'
import RoleBanner from '../../shared/RoleBanner.vue'
import PublicSections from '../../shared/PublicSections.vue'
import ClinicFooter from '../../shared/ClinicFooter.vue'
import AppIcon from '../../shared/AppIcon.vue'
import StatusTimeline from '../../shared/StatusTimeline.vue'
import GuidePanel from '../../shared/GuidePanel.vue'
import FaqList from '../../shared/FaqList.vue'
import { useAutoRefresh } from '../../shared/useAutoRefresh.js'
import { formatDosage } from '../../shared/dosage.js'
import { createApi, API_BASE } from '../../shared/api.js'
import { prescriptionStatusClass, orderStatusClass, prescriptionTimeline, orderTimeline } from '../../shared/status.js'
import { useParallax } from '../../shared/useParallax.js'
import { formatMoney } from '../../shared/format.js'
import { dashboardContent, notices } from '../../shared/clinicContent.js'

const api = createApi(() => token.value)
const dashboard = dashboardContent.pharmacist
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const user = ref(null)
const token = ref('')
const section = ref('prescriptions')
const prescriptions = ref([])
const orders = ref([])
const medicines = ref([])
const message = ref('')
const messageError = ref(false)
const busyId = ref(null)
const prescriptionSearch = ref('')
const prescriptionFilter = ref('ALL')
const prescriptionSort = ref('newest')
const orderSearch = ref('')
const orderFilter = ref('ALL')
const orderSort = ref('newest')
const rejecting = ref(null)
const rejectReason = ref('')
const rejectError = ref('')
const rejectModal = ref(null)
const rejectTextarea = ref(null)
const rejectOpener = ref(null)

const { heroRef, onMouseMove, onMouseLeave, softStyle, mainStyle, deepStyle } = useParallax()

const pendingReview = computed(() => prescriptions.value.filter(p => p.status === 'RECEIVED').length)
const activeOrders = computed(() => orders.value.filter(o => o.status === 'RESERVED' || o.status === 'READY').length)
const dispensed = computed(() => orders.value.filter(o => o.status === 'DISPENSED').length)
const lowStockItems = computed(() => medicines.value
  .filter(m => (Number(m.stock) || 0) - (Number(m.reservedStock) || 0) < 20)
  .slice(0, 4))
const lowStock = computed(() => medicines.value
  .filter(m => (Number(m.stock) || 0) - (Number(m.reservedStock) || 0) < 20).length)

const prescriptionTabs = computed(() => [
  { key: 'ALL', label: 'All', count: prescriptions.value.length },
  { key: 'RECEIVED', label: 'Review', count: pendingReview.value },
  { key: 'APPROVED', label: 'Approved', count: prescriptions.value.filter(p => p.status === 'APPROVED').length },
  { key: 'ORDERED', label: 'Ordered', count: prescriptions.value.filter(p => p.status === 'ORDERED').length },
  { key: 'DISPENSED', label: 'Dispensed', count: prescriptions.value.filter(p => p.status === 'DISPENSED').length },
  { key: 'REJECTED', label: 'Rejected', count: prescriptions.value.filter(p => p.status === 'REJECTED').length }
])

const orderTabs = computed(() => [
  { key: 'ALL', label: 'All', count: orders.value.length },
  { key: 'RESERVED', label: 'Reserved', count: orders.value.filter(o => o.status === 'RESERVED').length },
  { key: 'READY', label: 'Ready', count: orders.value.filter(o => o.status === 'READY').length },
  { key: 'DISPENSED', label: 'Collected', count: orders.value.filter(o => o.status === 'DISPENSED').length },
  { key: 'CANCELLED', label: 'Cancelled', count: orders.value.filter(o => o.status === 'CANCELLED').length }
])

const filteredPrescriptions = computed(() => {
  const q = prescriptionSearch.value.trim().toLowerCase()
  return prescriptions.value.filter(p => {
    if (prescriptionFilter.value !== 'ALL' && p.status !== prescriptionFilter.value) return false
    if (!q) return true
    return String(p.patientName).toLowerCase().includes(q) || String(p.doctorName).toLowerCase().includes(q) || String(p.id).includes(q)
  }).slice().sort((a, b) => {
    if (prescriptionSort.value === 'patient') return String(a.patientName).localeCompare(String(b.patientName))
    return prescriptionSort.value === 'oldest' ? a.id - b.id : b.id - a.id
  })
})

const filteredOrders = computed(() => {
  const q = orderSearch.value.trim().toLowerCase()
  return orders.value.filter(o => {
    if (orderFilter.value !== 'ALL' && o.status !== orderFilter.value) return false
    if (!q) return true
    return String(o.patientName).toLowerCase().includes(q) || String(o.orderNo).toLowerCase().includes(q)
  }).slice().sort((a, b) => {
    const da = String(a.createTime || '')
    const db = String(b.createTime || '')
    return orderSort.value === 'oldest' ? da.localeCompare(db) : db.localeCompare(da)
  })
})

const pharmacyFaqs = [
  { q: 'What does the review tab show?', a: 'Prescriptions with RECEIVED status. Approve or reject each one; a rejection needs a reason.' },
  { q: 'When can an order be marked ready?', a: 'After the patient orders an approved prescription and the reserved stock is available.' },
  { q: 'What does dispensing do?', a: 'It deducts the reserved stock, releases the reservation, and marks the order and prescription Dispensed.' },
  { q: 'Why is a prescription missing?', a: 'Use the status tabs or search by patient or doctor. The list is filtered by the selected tab.' }
]

function clearPrescriptionFilters() {
  prescriptionSearch.value = ''
  prescriptionFilter.value = 'ALL'
  prescriptionSort.value = 'newest'
}

function clearOrderFilters() {
  orderSearch.value = ''
  orderFilter.value = 'ALL'
  orderSort.value = 'newest'
}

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
      window.scrollTo({ top: 0, behavior: 'smooth' })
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
    const [pres, ords, meds] = await Promise.all([
      api('/pharmacy/prescriptions/all'),
      api('/pharmacy/orders'),
      fetch(`${API_BASE}/pharmacy/medicines`, {
        headers: { Authorization: `Bearer ${token.value}` }
      }).then(r => r.json())
    ])
    prescriptions.value = pres || []
    orders.value = ords || []
    medicines.value = meds.data || []
  } catch (e) {
    if (!silent) {
      message.value = e.message
      messageError.value = true
    }
  }
}

async function review(prescription, decision, event) {
  if (decision === 'REJECTED') {
    rejecting.value = prescription
    rejectReason.value = 'Prescription needs clarification'
    rejectError.value = ''
    rejectOpener.value = event?.currentTarget || null
    await nextTick()
    rejectTextarea.value?.focus()
    rejectTextarea.value?.select()
    return
  }
  await submitReview(prescription, decision, '')
}

function closeReject() {
  const opener = rejectOpener.value
  rejecting.value = null
  rejectOpener.value = null
  nextTick(() => opener?.focus())
}

function trapRejectFocus(event) {
  if (event.key !== 'Tab' || !rejectModal.value) return
  const items = [...rejectModal.value.querySelectorAll('button, textarea, [tabindex]:not([tabindex="-1"])')]
    .filter((el) => !el.disabled && el.offsetParent !== null)
  if (!items.length) return
  const first = items[0]
  const last = items[items.length - 1]
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

async function submitReview(prescription, decision, reason) {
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

async function confirmReject() {
  if (!rejectReason.value.trim()) {
    rejectError.value = 'Add a short reason so the doctor knows what to change.'
    rejectTextarea.value?.focus()
    return
  }
  const prescription = rejecting.value
  closeReject()
  await submitReview(prescription, 'REJECTED', rejectReason.value)
}

function setSection(value) {
  section.value = value
  nextTick(() => document.getElementById('pharmacy-list')?.scrollIntoView({ behavior: 'smooth', block: 'start' }))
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
.list-toolbar { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 10px; }
.list-heading { margin: 0; font-size: 20px; letter-spacing: -0.02em; animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.list-helper { margin: 4px 0 0; max-width: 80ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.filter-bar { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 6px; margin-bottom: 10px; }
.pharm-search { padding: 7px 11px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.24); color: #fff; font-size: 10.5px; outline: none; min-width: 200px; }
.pharm-search::placeholder { color: rgba(255,255,255,0.4); }
.filter-tabs { display: flex; flex-wrap: wrap; gap: 4px; }
.filter-tab { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.15); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.6); font-family: inherit; font-size: 9px; cursor: pointer; }
.filter-tab b { margin-left: 3px; opacity: 0.7; }
.filter-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.sort-label { display: inline-flex; align-items: center; gap: 4px; color: rgba(255,255,255,0.48); font-size: 9px; }
.sort-label select { padding: 5px 6px; border-radius: 7px; border: 1px solid rgba(255,255,255,0.18); background: rgba(10,9,8,0.3); color: #fff; font-size: 9.5px; }
.sort-label select option { background: #18181b; }
.pharm-row-main { flex: 1; min-width: 250px; }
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
.public-login-block { display: grid; gap: 8px; }
.public-signin { scroll-margin-top: 96px; }
.pharm-overview { display: grid; gap: 12px; margin-bottom: 16px; }
.overview-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; }
.card-head h3 { margin: 5px 0 0; font-size: 18px; letter-spacing: -0.02em; }
.card-copy { margin: 11px 0 0; color: rgba(255,255,255,0.65); font-size: 12px; line-height: 1.6; }
.card-actions { display: flex; flex-wrap: wrap; gap: 7px; margin-top: 12px; }
.mini-stat-row { display: grid; grid-template-columns: 1fr 1fr; gap: 7px; margin-top: 11px; }
.mini-stat-row div { padding: 8px 9px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.mini-stat-row b { display: block; font-size: 17px; line-height: 1; }
.mini-stat-row span { display: block; margin-top: 3px; color: rgba(255,255,255,0.5); font-size: 9.5px; }
.checklist { display: grid; gap: 6px; margin-top: 11px; }
.checklist-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.checklist-number { flex: none; width: 22px; height: 22px; display: inline-flex; align-items: center; justify-content: center; border-radius: 7px; background: rgba(255,106,18,0.12); color: #ff8a3d; font-size: 8.5px; font-weight: 700; }
.checklist-row div { display: grid; gap: 1px; }
.checklist-row b { font-size: 10.5px; }
.checklist-row span:not(.checklist-number) { color: rgba(255,255,255,0.54); font-size: 9.5px; line-height: 1.45; }
.pill-list { display: flex; flex-wrap: wrap; gap: 5px; margin-top: 10px; }
.mini-pill { padding: 3px 7px; border-radius: 999px; background: rgba(255,106,18,0.1); border: 1px solid rgba(255,106,18,0.18); color: #f0b28f; font-size: 9.5px; }
.notice-list { display: grid; gap: 7px; margin-top: 11px; }
.notice-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.notice-row div { display: grid; gap: 2px; }
.notice-row b { font-size: 10.5px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.54); font-size: 9.5px; line-height: 1.45; }
.notice-tag { flex: none; padding: 2px 6px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 8px; font-weight: 700; text-transform: uppercase; }
.modal-backdrop { position: fixed; inset: 0; z-index: 80; display: flex; align-items: center; justify-content: center; padding: 20px; background: rgba(8,8,10,0.62); backdrop-filter: blur(8px); }
.reason-modal { width: 100%; max-width: 440px; padding: 20px; border-radius: 18px; background: #1a1816; border: 1px solid rgba(255,255,255,0.2); box-shadow: 0 28px 70px rgba(0,0,0,0.5); }
.reason-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; }
.reason-head h3 { margin: 5px 0 0; font-size: 18px; }
.reason-copy { margin: 10px 0 8px; color: rgba(255,255,255,0.62); font-size: 11px; line-height: 1.55; }
.reason-modal textarea { width: 100%; resize: vertical; padding: 10px 11px; border-radius: 10px; border: 1px solid rgba(255,255,255,0.22); background: rgba(255,255,255,0.06); color: #fff; font-family: inherit; font-size: 12px; line-height: 1.5; }
.reason-modal textarea:focus { outline: 2px solid rgba(255,106,18,0.55); outline-offset: 1px; }
.reason-error { margin: 6px 0 0; color: #fecaca; font-size: 10px; }
.reason-actions { display: flex; justify-content: flex-end; gap: 7px; margin-top: 12px; }
.empty-rich { padding: 24px 20px; border-radius: 15px; background: rgba(10,9,8,0.3); border: 1px solid rgba(255,255,255,0.14); text-align: center; }
.empty-rich h3 { margin: 8px 0 4px; font-size: 16px; }
.empty-rich p { margin: 0 auto; max-width: 55ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
@media (max-width: 900px) {
  .overview-grid, .page-extras { grid-template-columns: 1fr; }
  .n4-nav { border-radius: 26px; }
  .n4-nav-links { order: 3; width: 100%; justify-content: center; }
  .pharm-search { min-width: 100%; }
}
</style>
