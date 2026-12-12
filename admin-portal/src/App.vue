<template>
  <div class="adm-app" :key="lang"><div class="full-hero-bg"></div><div class="full-hero-scrim"></div><div class="n4-horizon-fade"></div>
    <header class="adm-nav-wrap">
      <div class="adm-nav">
        <div class="adm-brand" role="button" tabindex="0" @click="goHome" @keydown.enter.prevent="goHome" @keydown.space.prevent="goHome">
          <span>N4 Admin Console</span>
        </div>

        <nav v-if="admin" class="adm-links">
          <button @click="tab = 'overview'" :class="['adm-link', { active: tab === 'overview' }]">Overview</button>
          <button @click="tab = 'bookings'" :class="['adm-link', { active: tab === 'bookings' }]">All Bookings</button>
          <button @click="tab = 'doctors'" :class="['adm-link', { active: tab === 'doctors' }]">Specialists</button>
          <button @click="tab = 'pharmacy'" :class="['adm-link', { active: tab === 'pharmacy' }]">Pharmacy</button>
          <button @click="tab = 'governance'" :class="['adm-link', { active: tab === 'governance' }]">Governance Suite</button>
        </nav>
        <PublicNavLinks v-else />

        <div class="adm-right">
          <template v-if="admin">
            <span class="adm-user">{{ admin.name }} <span class="crown-glow" title="Admin"><svg width="16" height="16" viewBox="0 0 24 24" fill="#fbbf24"><path d="M3 18h18v2H3v-2zm0-2l2-9 4.5 4L12 5l2.5 6L19 7l2 9H3z"/></svg></span></span>
            <button @click="logout" class="adm-logout">Logout</button>
          </template>
          <LangToggle :lang="lang" @toggle="toggleLang" />
          <PortalSwitcher current="admin" :lang="lang" />
        </div>
      </div>
    </header>

    <main class="adm-main">
      <Transition name="fade-slide" mode="out-in">
        <div v-if="!admin" key="public" class="public-login-block">
          <RoleBanner variant="admin" />
          <div id="signin" class="public-signin">
            <div class="auth-bento">
            <div class="auth-hero" ref="heroRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
              <div class="hero-content">
                <div class="auth-badge parallax-soft" :style="softStyle">N4 Clinic Operations</div>
                <div class="parallax-main" :style="mainStyle">
                  <h1 class="auth-hero-title">
                    <span v-for="(w,i) in words('Bookings, schedules,')" :key="'h1a'+i" class="hover-word">{{ w }}</span><br />
                    <span><span v-for="(w,i) in words('pharmacy.')" :key="'h1b'+i" class="hover-word">{{ w }}</span></span>
                  </h1>
                  <p class="auth-hero-sub">Manage appointments, doctor schedules, pharmacy stock and governance tests from one console.</p>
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
                  <label for="admin-login-username">Admin Username</label>
                  <input id="admin-login-username" v-model="username" placeholder="Admin username" autocomplete="username" required />
                </div>
                <div class="field">
                  <label for="admin-login-password">Password</label>
                  <PasswordField id="admin-login-password" v-model="password" placeholder="Password" autocomplete="current-password" required />
                </div>
                <button :disabled="loading" type="submit" class="btn-orange btn-block">{{ loading ? 'Verifying...' : 'Enter Console' }}</button>
              </form>
              <p v-if="loginErr" class="auth-msg err">{{ loginErr }}</p>
            </div>
          </div>
          </div>
          <PublicSections variant="admin" />
        </div>

        <div v-else-if="tab === 'overview'" key="overview">
          <section class="overview-hero" v-reveal>
            <div>
              <span class="section-eyebrow">{{ dashboard.eyebrow }}</span>
              <h2 class="overview-title">{{ dashboard.title }}</h2>
              <p class="overview-sub">{{ dashboard.intro }}</p>
              <div class="overview-actions">
                <button class="btn-orange" @click="tab = 'bookings'">Open bookings</button>
                <button class="btn-outline" @click="tab = 'doctors'">Manage schedules</button>
                <button class="btn-outline" @click="loadOverview">Refresh</button>
              </div>
            </div>
            <div class="overview-stats">
              <div class="overview-stat"><b>{{ todayCount }}</b><span>Today's bookings</span></div>
              <div class="overview-stat"><b>{{ activeCount }}</b><span>Active bookings</span></div>
              <div class="overview-stat"><b>{{ doctorTotal }}</b><span>Doctors</span></div>
              <div class="overview-stat"><b>{{ pendingRx }}</b><span>Awaiting review</span></div>
            </div>
          </section>

          <div class="overview-grid">
            <section class="content-card" v-reveal>
              <div class="card-head">
                <div>
                  <span class="section-eyebrow">Today</span>
                  <h3>Bookings on the board.</h3>
                </div>
                <button class="text-link" @click="tab = 'bookings'">All bookings <AppIcon name="arrow" :size="13" /></button>
              </div>
              <div v-if="todayBookings.length" class="overview-list">
                <div v-for="b in todayBookings.slice(0, 5)" :key="b.id" class="overview-row">
                  <span class="overview-row-icon"><AppIcon name="calendar" :size="15" /></span>
                  <div><b>{{ b.patient?.name || 'Patient' }} · {{ b.schedule?.doctorName }}</b><span>{{ b.appointmentNo }} · {{ b.schedule?.timeSlot }}</span></div>
                  <span :class="['status-chip', b.status.toLowerCase()]">{{ b.status }}</span>
                </div>
              </div>
              <p v-else class="card-copy">No bookings on today's board yet. The live feed updates when a patient books.</p>
            </section>

            <section class="content-card" v-reveal>
              <div class="card-head">
                <div>
                  <span class="section-eyebrow">Pharmacy pulse</span>
                  <h3>Stock and review queue.</h3>
                </div>
                <button class="text-link" @click="tab = 'pharmacy'">Open pharmacy <AppIcon name="arrow" :size="13" /></button>
              </div>
              <div class="mini-stat-row">
                <div><b>{{ lowStock }}</b><span>Low stock</span></div>
                <div><b>{{ pendingRx }}</b><span>To review</span></div>
                <div><b>{{ readyOrders }}</b><span>Ready orders</span></div>
                <div><b>¥{{ formatMoney(revenue) }}</b><span>Active fees</span></div>
              </div>
              <div v-if="lowStockItems.length" class="pill-list">
                <span v-for="m in lowStockItems" :key="m.id" class="mini-pill">{{ m.name }} · {{ m.stock - m.reservedStock }}</span>
              </div>
              <p v-else class="card-copy">Stock levels look comfortable across the demo medicines.</p>
            </section>
          </div>

          <section class="content-card admin-quick-card" v-reveal>
            <div class="card-head">
              <div>
                <span class="section-eyebrow">Quick actions</span>
                <h3>Jump into the workspace.</h3>
              </div>
              <span class="icon-badge"><AppIcon name="spark" :size="20" /></span>
            </div>
            <div class="admin-quick-grid">
              <button class="quick-action" @click="tab = 'bookings'"><AppIcon name="calendar" :size="19" /><span><b>All bookings</b><small>Review and force cancel</small></span></button>
              <button class="quick-action" @click="tab = 'doctors'"><AppIcon name="users" :size="19" /><span><b>Specialists</b><small>Schedules and slots</small></span></button>
              <button class="quick-action" @click="tab = 'pharmacy'"><AppIcon name="pill" :size="19" /><span><b>Pharmacy</b><small>Stock, prescriptions, orders</small></span></button>
              <button class="quick-action" @click="tab = 'governance'"><AppIcon name="activity" :size="19" /><span><b>Governance</b><small>Live resilience checks</small></span></button>
            </div>
          </section>

          <section class="content-section" v-reveal>
            <SectionHeading eyebrow="Console workflow" title="A calmer operations loop." text="The console is split into four workspaces, but the data is one clinic record. Start with the board, then move to schedules or the pharmacy queue." />
            <div class="section-grid cols-3">
              <article v-for="(step, i) in dashboard.workflow" :key="step.title" class="content-card" v-reveal>
                <span class="step-number">0{{ i + 1 }}</span>
                <span class="icon-badge"><AppIcon :name="step.icon" :size="20" /></span>
                <h3>{{ step.title }}</h3>
                <p>{{ step.text }}</p>
              </article>
            </div>
          </section>

          <section class="content-card" v-reveal>
            <div class="card-head">
              <div>
                <span class="section-eyebrow">Clinic notices</span>
                <h3>What the team should know.</h3>
              </div>
              <span class="icon-badge"><AppIcon name="alert" :size="20" /></span>
            </div>
            <div class="notice-list">
              <div v-for="notice in notices.slice(0, 3)" :key="notice.title" class="notice-row">
                <span class="notice-tag">{{ notice.tag }}</span>
                <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
              </div>
            </div>
          </section>
        </div>

        <div v-else-if="tab === 'bookings'" key="bookings">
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

          <SummaryCards :stats="bookingsSummary" class="summary-wrap" />

          <div class="inner-heading">
            <div>
              <span class="section-eyebrow">Appointment feed</span>
              <h3>Every booking, one searchable board.</h3>
              <p>Search by patient, appointment number, doctor, or department. Use the status tabs to jump between active, completed, and cancelled visits.</p>
            </div>
            <button @click="loadBookings" class="btn-outline">Refresh</button>
          </div>

          <div class="filter-bar">
            <input v-model="bookingSearch" class="admin-search" aria-label="Search bookings" placeholder="Search patient or doctor..." />
            <div class="filter-tabs">
              <button v-for="tab in bookingStatusTabs" :key="tab.key" :class="['filter-tab', { active: bookingStatus === tab.key }]" @click="bookingStatus = tab.key">
                {{ tab.label }} <b>{{ tab.count }}</b>
              </button>
            </div>
            <label class="sort-label">Sort
              <select v-model="bookingSort">
                <option value="newest">Newest first</option>
                <option value="oldest">Oldest first</option>
                <option value="patient">Patient A–Z</option>
              </select>
            </label>
          </div>

          <p v-if="bookingMsg" :class="['auth-msg', bookingError ? 'err' : 'ok']">{{ bookingMsg }}</p>

          <div v-if="filteredBookings.length" class="list-grid">
            <div v-for="b in filteredBookings" :key="b.id" class="row-card">
              <div>
                <div style="display:flex;gap:8px;align-items:center;margin-bottom:6px;">
                  <span class="mono-pill">{{ b.appointmentNo }}</span>
                  <span :class="['status-pill', b.status.toLowerCase()]">{{ b.status }}</span>
                </div>
                <div style="font-weight:600;font-size:15px;">
                  Patient: {{ b.patient?.name || b.patientId }} · {{ b.schedule?.doctorName }} ({{ b.schedule?.department }})
                </div>
                <div style="font-size:12px;color:rgba(255,255,255,0.72);margin-top:4px;">
                  {{ b.schedule?.scheduleDate }} · {{ b.schedule?.timeSlot }} · Fee: ¥{{ b.schedule?.fee }}
                </div>
                <StatusTimeline :steps="['Booked', 'Visit', 'Completed']" :current="bookingTimeline(b)" :tone="b.status === 'CANCELLED' ? 'bad' : 'ok'" compact />
              </div>
              <button v-if="b.status === 'BOOKED'" @click="cancelBooking(b.id)" class="btn-danger">Force Cancel</button>
            </div>
          </div>
          <div v-else class="empty-rich">
            <span class="icon-badge"><AppIcon name="calendar" :size="24" /></span>
            <h3>{{ bookings.length ? 'No bookings match these filters.' : 'No appointments yet.' }}</h3>
            <p>{{ bookings.length ? 'Try another status, clear the search, or reset the sort.' : 'The live feed updates when a patient books a specialist.' }}</p>
            <button v-if="bookings.length" class="btn-outline" @click="clearBookingFilters">Clear filters</button>
          </div>

          <div class="page-extras">
            <GuidePanel eyebrow="Booking workflow" title="From request to visit." text="The admin feed is the operational view of the same appointment record the patient and doctor use." icon="calendar" :items="dashboard.workflow" />
            <section class="content-card">
              <div class="card-head">
                <div><span class="section-eyebrow">Admin help</span><h3>Bookings and cancellations.</h3></div>
                <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
              </div>
              <FaqList :items="bookingFaqs" />
            </section>
          </div>
        </div>

        <div v-else-if="tab === 'doctors'" key="doctors">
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
          <SummaryCards :stats="schedulesSummary" class="summary-wrap" />

          <div class="inner-heading">
            <div>
              <span class="section-eyebrow">Schedule directory</span>
              <h3>Doctors, dates, and remaining slots.</h3>
              <p>Search or filter the schedule directory, then add a new doctor shift. The patient portal hides past dates, so add a future date for the demo.</p>
            </div>
            <button @click="loadSchedules" class="btn-outline">Refresh</button>
          </div>

          <div class="filter-bar">
            <input v-model="scheduleSearch" class="admin-search" aria-label="Search schedules" placeholder="Search doctor or department..." />
            <div class="filter-tabs">
              <button v-for="dept in scheduleDepartments" :key="dept" :class="['filter-tab', { active: scheduleDept === dept }]" @click="scheduleDept = dept">{{ dept === 'ALL' ? 'All departments' : dept }}</button>
            </div>
            <label class="sort-label">Sort
              <select v-model="scheduleSort">
                <option value="soonest">Soonest</option>
                <option value="doctor">Doctor A–Z</option>
                <option value="slots">Most open slots</option>
              </select>
            </label>
          </div>

          <form @submit.prevent="addDoctor" class="add-grid">
            <input v-model="newDoc.doctorName" aria-label="Doctor name" placeholder="Doctor Name" required />
            <input v-model="newDoc.department" aria-label="Department" placeholder="Department" required />
            <input v-model="newDoc.scheduleDate" aria-label="Schedule date" placeholder="Date (YYYY-MM-DD)" required />
            <input v-model="newDoc.timeSlot" aria-label="Time slot" placeholder="Time Slot" required />
            <input v-model.number="newDoc.totalQuota" aria-label="Total slots" type="number" placeholder="Slots" required />
            <input v-model.number="newDoc.fee" aria-label="Fee" type="number" placeholder="Fee (¥)" required />
            <button type="submit" class="btn-orange">+ Add Doctor</button>
          </form>
          <p v-if="docMsg" :class="['auth-msg', docError ? 'err' : 'ok']">{{ docMsg }}</p>

          <div v-if="filteredSchedules.length" class="doc-grid">
            <div v-for="s in filteredSchedules" :key="s.id" class="doc-card">
              <div style="display:flex;justify-content:space-between;margin-bottom:9px;">
                <span class="pill-light">{{ s.department }}</span>
                <b>¥{{ s.fee }}</b>
              </div>
              <h3 style="margin:0 0 4px;">{{ s.doctorName }}</h3>
              <div style="font-size:12px;color:rgba(255,255,255,0.72);margin-bottom:10px;">{{ s.scheduleDate }} · {{ s.timeSlot }}</div>
              <div style="font-size:11px;color:rgba(255,255,255,0.82);margin-bottom:5px;">Slots: <b>{{ s.availableQuota }} / {{ s.totalQuota }}</b></div>
              <div class="track"><div class="fill" :style="{ width: (s.availableQuota / s.totalQuota * 100) + '%' }"></div></div>
            </div>
          </div>
          <div v-else class="empty-rich">
            <span class="icon-badge"><AppIcon name="users" :size="24" /></span>
            <h3>{{ schedules.length ? 'No schedules match these filters.' : 'No schedules yet.' }}</h3>
            <p>{{ schedules.length ? 'Try another department, clear the search, or reset the sort.' : 'Add the first doctor schedule with the form above.' }}</p>
            <button v-if="schedules.length" class="btn-outline" @click="clearScheduleFilters">Clear filters</button>
          </div>

          <div class="page-extras">
            <GuidePanel eyebrow="Schedule workflow" title="Keep the directory useful." text="A healthy schedule is future-dated and has enough quota for the demo. The patient portal reads the same records." icon="users" :items="dashboard.workflow" />
            <section class="content-card">
              <div class="card-head">
                <div><span class="section-eyebrow">Admin help</span><h3>Schedules and quotas.</h3></div>
                <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
              </div>
              <FaqList :items="scheduleFaqs" />
            </section>
          </div>
        </div>

        <div v-else-if="tab === 'pharmacy'" key="pharmacy">
          <PharmacyAdminView :token="token" />
        </div>

        <div v-else-if="tab === 'governance'" key="governance" class="gov-panel">
          <div style="position:relative;z-index:2;">
            <span class="pill-glass">Spring Cloud Alibaba Live Tests</span>
            <h2 class="hero-title" style="margin-bottom:6px;">Governance &amp; <span>Resilience Suite.</span></h2>
            <p class="hero-sub">Run live checks across Gateway routing, JWT security, Nacos discovery, LoadBalancer, Sentinel rate limiting, and fallback recovery.</p>

            <div class="gov-group">
              <span class="gov-group-title">Security &amp; Identity</span>
              <div class="gov-grid">
                <button @click="testGateway" class="gov-card"><b>1. Gateway Auth</b><span>401 without a JWT</span></button>
                <button @click="testJwtTamper" class="gov-card"><b>2. JWT Tamper</b><span>401 on a forged signature</span></button>
                <button @click="testRoleGuard" class="gov-card"><b>3. Role Guard</b><span>Patient token blocked with 403</span></button>
                <button @click="testSecurityHeaders" class="gov-card"><b>4. Security Headers</b><span>nosniff, DENY, no-referrer</span></button>
              </div>
            </div>

            <div class="gov-group">
              <span class="gov-group-title">Gateway &amp; Routing</span>
              <div class="gov-grid">
                <button @click="testAgePredicate" class="gov-card"><b>5. Custom Age Predicate</b><span>age=25 passes, age=17 blocked</span></button>
                <button @click="testGatewayRateLimit" class="gov-card"><b>6. Gateway Rate Limit</b><span>Burst the limited route → 429</span></button>
                <button @click="testSentinelBurst" class="gov-card"><b>7. Sentinel Burst</b><span>4 rapid bookings → 429</span></button>
              </div>
            </div>

            <div class="gov-group">
              <span class="gov-group-title">Discovery &amp; Load Balancing</span>
              <div class="gov-grid">
                <button @click="testInstances" class="gov-card"><b>8. Service Discovery</b><span>Nacos instances of service-patient</span></button>
                <button @click="testLB" class="gov-card"><b>9. LoadBalancer</b><span>Call one instance via lb://</span></button>
                <button @click="testLBDistribution" class="gov-card"><b>10. LB Distribution</b><span>12 calls split across 8071 / 8072</span></button>
              </div>
            </div>

            <div class="gov-group">
              <span class="gov-group-title">Resilience &amp; Config</span>
              <div class="gov-grid">
                <button @click="testSentinelFallback" class="gov-card"><b>11. Sentinel Fallback</b><span>Trigger 503 degrade</span></button>
                <button @click="testDegradeRecovery" class="gov-card"><b>12. Degrade Recovery</b><span>503 then healthy again</span></button>
                <button @click="testNacos" class="gov-card"><b>13. Nacos Config</b><span>Read @RefreshScope state</span></button>
              </div>
            </div>

            <div class="console-wrap">
              <div class="console-head">
                <span>Live results</span>
                <button type="button" class="console-clear" @click="logs = []">Clear</button>
              </div>
              <pre class="console">{{ logs.join('\n') || 'Click any card above to run a live governance test...' }}</pre>
            </div>
          </div>
        </div>
      </Transition>
    </main>

    <ClinicFooter variant="admin" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { lang, toggleLang, initI18n, words } from './i18n'
import { API_BASE } from '../../shared/api.js'
import { formatMoney } from '../../shared/format.js'
import { useParallax } from '../../shared/useParallax.js'
import { todayString, tomorrowString } from '../../shared/date.js'
import AppIcon from '../../shared/AppIcon.vue'
import SectionHeading from '../../shared/SectionHeading.vue'
import SummaryCards from '../../shared/SummaryCards.vue'
import GuidePanel from '../../shared/GuidePanel.vue'
import FaqList from '../../shared/FaqList.vue'
import StatusTimeline from '../../shared/StatusTimeline.vue'
import PublicNavLinks from '../../shared/PublicNavLinks.vue'
import RoleBanner from '../../shared/RoleBanner.vue'
import PublicSections from '../../shared/PublicSections.vue'
import ClinicFooter from '../../shared/ClinicFooter.vue'
import { dashboardContent, notices } from '../../shared/clinicContent.js'
import PharmacyAdminView from './components/PharmacyAdminView.vue'
import PasswordField from '../../shared/PasswordField.vue'
import LangToggle from '../../shared/LangToggle.vue'
import PortalSwitcher from '../../shared/PortalSwitcher.vue'

const dashboard = dashboardContent.admin

onMounted(() => {
  initI18n()
  loadStats()
  newDoc.scheduleDate = tomorrowString()
})

const { heroRef, onMouseMove, onMouseLeave, softStyle, mainStyle, deepStyle } = useParallax()

const doctorCount = ref('—')
async function loadStats() {
  try {
    const res = await fetch(API_BASE + '/schedule/findAll')
    const data = await res.json()
    const upcoming = (data.data || []).filter(s => String(s.scheduleDate) >= todayString())
    doctorCount.value = new Set(upcoming.map(s => s.doctorName)).size
  } catch {
    doctorCount.value = '—'
  }
}

const admin = ref(null)
const token = ref('')
const tab = ref('overview')
const username = ref('')
const password = ref('')
const loading = ref(false)
const loginErr = ref('')

const bookings = ref([])
const schedules = ref([])
const medicines = ref([])
const prescriptions = ref([])
const orders = ref([])
const docMsg = ref('')
const docError = ref(false)
const bookingMsg = ref('')
const bookingError = ref(false)
const newDoc = reactive({ doctorName: '', department: '', scheduleDate: tomorrowString(), timeSlot: '09:00-11:00', totalQuota: 6, fee: 50 })
const logs = ref([])
const bookingSearch = ref('')
const bookingStatus = ref('ALL')
const bookingSort = ref('newest')
const scheduleSearch = ref('')
const scheduleDept = ref('ALL')
const scheduleSort = ref('soonest')

const activeCount = computed(() => bookings.value.filter(b => b.status === 'BOOKED').length)
const doctorTotal = computed(() => new Set(schedules.value.map(s => s.doctorName)).size)
const todayBookings = computed(() => bookings.value.filter(b => String(b.schedule?.scheduleDate) === todayString()))
const todayCount = computed(() => todayBookings.value.length)
const revenue = computed(() => bookings.value
  .filter(b => b.status === 'BOOKED')
  .reduce((sum, b) => sum + (Number(b.schedule?.fee) || 0), 0))
const lowStockItems = computed(() => medicines.value
  .filter(m => (Number(m.stock) || 0) - (Number(m.reservedStock) || 0) < 20)
  .slice(0, 4))
const lowStock = computed(() => medicines.value
  .filter(m => (Number(m.stock) || 0) - (Number(m.reservedStock) || 0) < 20).length)
const pendingRx = computed(() => prescriptions.value.filter(p => p.status === 'RECEIVED').length)
const readyOrders = computed(() => orders.value.filter(o => o.status === 'READY').length)
const completedCount = computed(() => bookings.value.filter(b => b.status === 'COMPLETED').length)
const cancelledCount = computed(() => bookings.value.filter(b => b.status === 'CANCELLED').length)
const openSlots = computed(() => schedules.value.reduce((sum, s) => sum + (Number(s.availableQuota) || 0), 0))
const scheduleDepartments = computed(() => ['ALL', ...new Set(schedules.value.map(s => s.department))])

const bookingsSummary = computed(() => [
  { icon: 'calendar', value: bookings.value.length, label: 'Total bookings', note: 'All records' },
  { icon: 'check', value: activeCount.value, label: 'Active booked', note: 'Currently open' },
  { icon: 'stethoscope', value: completedCount.value, label: 'Completed', note: 'Finished visits' },
  { icon: 'alert', value: cancelledCount.value, label: 'Cancelled', note: 'Released slots' }
])

const schedulesSummary = computed(() => [
  { icon: 'calendar', value: schedules.value.length, label: 'Schedules', note: 'Upcoming and past' },
  { icon: 'users', value: doctorTotal.value, label: 'Doctors', note: 'In the directory' },
  { icon: 'stethoscope', value: Math.max(0, scheduleDepartments.value.length - 1), label: 'Departments', note: 'Covered by schedules' },
  { icon: 'clock', value: openSlots.value, label: 'Open slots', note: 'Remaining quota' }
])

const bookingStatusTabs = computed(() => [
  { key: 'ALL', label: 'All', count: bookings.value.length },
  { key: 'BOOKED', label: 'Booked', count: activeCount.value },
  { key: 'COMPLETED', label: 'Completed', count: completedCount.value },
  { key: 'CANCELLED', label: 'Cancelled', count: cancelledCount.value }
])

const filteredBookings = computed(() => {
  const q = bookingSearch.value.trim().toLowerCase()
  const list = bookings.value.filter(b => {
    if (bookingStatus.value !== 'ALL' && b.status !== bookingStatus.value) return false
    if (!q) return true
    return String(b.appointmentNo).toLowerCase().includes(q)
      || String(b.patient?.name || b.patientId).toLowerCase().includes(q)
      || String(b.schedule?.doctorName).toLowerCase().includes(q)
      || String(b.schedule?.department).toLowerCase().includes(q)
  })
  return list.sort((a, b) => {
    if (bookingSort.value === 'patient') return String(a.patient?.name || '').localeCompare(String(b.patient?.name || ''))
    const da = String(a.schedule?.scheduleDate) + String(a.schedule?.timeSlot)
    const db = String(b.schedule?.scheduleDate) + String(b.schedule?.timeSlot)
    return bookingSort.value === 'oldest' ? da.localeCompare(db) : db.localeCompare(da)
  })
})

const filteredSchedules = computed(() => {
  const q = scheduleSearch.value.trim().toLowerCase()
  const list = schedules.value.filter(s => {
    if (scheduleDept.value !== 'ALL' && s.department !== scheduleDept.value) return false
    if (!q) return true
    return String(s.doctorName).toLowerCase().includes(q) || String(s.department).toLowerCase().includes(q)
  })
  return list.sort((a, b) => {
    if (scheduleSort.value === 'doctor') return String(a.doctorName).localeCompare(String(b.doctorName))
    if (scheduleSort.value === 'slots') return (Number(b.availableQuota) || 0) - (Number(a.availableQuota) || 0)
    return (String(a.scheduleDate) + String(a.timeSlot)).localeCompare(String(b.scheduleDate) + String(b.timeSlot))
  })
})

const bookingFaqs = [
  { q: 'What does Force Cancel do?', a: 'It cancels a BOOKED appointment and releases the slot for another patient. The record stays in the feed as CANCELLED.' },
  { q: 'Why is a patient missing?', a: 'Use the search box to match the patient name, appointment number, doctor, or department.' },
  { q: 'Can I see completed visits?', a: 'Yes. The status tabs split Booked, Completed, and Cancelled records.' },
  { q: 'Where do prescriptions appear?', a: 'After a completed visit, the doctor can issue a prescription; it then appears in the Pharmacy tab.' }
]

const scheduleFaqs = [
  { q: 'How do I add a schedule?', a: 'Fill the form above with the doctor, department, date, time, quota, and fee, then press + Add Doctor.' },
  { q: 'What does the quota mean?', a: 'Available quota is the number of remaining slots. It decreases when a patient books.' },
  { q: 'Why does a date not appear?', a: 'The patient portal hides past dates. Use a future date when adding a schedule.' },
  { q: 'Can I filter by department?', a: 'Yes. Use the department chips above the schedule cards.' }
]

function bookingTimeline(b) {
  return b.status === 'COMPLETED' ? 2 : 0
}

function clearBookingFilters() {
  bookingSearch.value = ''
  bookingStatus.value = 'ALL'
  bookingSort.value = 'newest'
}

function clearScheduleFilters() {
  scheduleSearch.value = ''
  scheduleDept.value = 'ALL'
  scheduleSort.value = 'soonest'
}

function log(t) { logs.value.unshift(`[${new Date().toLocaleTimeString('en-GB', { hour12: false })}] ${t}`) }

function goHome() {
  if (admin.value) {
    tab.value = 'overview'
  } else {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

async function login() {
  loading.value = true; loginErr.value = ''
  try {
    const res = await fetch(`${API_BASE}/patient/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await res.json()
    const patient = data.data?.patient
    if (data.code === 200 && patient && patient.role === 'ADMIN') {
      admin.value = patient; token.value = data.data.token
      tab.value = 'overview'
      window.scrollTo({ top: 0, behavior: 'smooth' })
      await Promise.all([loadBookings(), loadSchedules(), loadPharmacyStats()])
    } else if (data.code === 200) {
      loginErr.value = patient?.role === 'DOCTOR'
        ? 'Doctors sign in at the doctor portal.'
        : 'This console is for clinic staff. Patients sign in at the patient portal.'
    } else {
      loginErr.value = data.message || 'Invalid credentials'
    }
  } catch (e) { loginErr.value = e.message } finally { loading.value = false }
}

function logout() {
  admin.value = null
  token.value = ''
  tab.value = 'overview'
}

async function loadBookings() {
  bookingMsg.value = ''
  try {
    const res = await fetch(API_BASE + '/appointment/findAll', { headers: { Authorization: `Bearer ${token.value}` } })
    const data = await res.json()
    if (data.code !== 200) throw new Error(data.message || 'Could not load bookings')
    bookings.value = data.data || []
  } catch (e) {
    bookingMsg.value = e.message
    bookingError.value = true
  }
}

async function loadPharmacyStats() {
  try {
    const headers = { headers: { Authorization: `Bearer ${token.value}` } }
    const [meds, pres, ords] = await Promise.all([
      fetch(API_BASE + '/pharmacy/medicines', headers).then(r => r.json()),
      fetch(API_BASE + '/pharmacy/prescriptions/all', headers).then(r => r.json()),
      fetch(API_BASE + '/pharmacy/orders', headers).then(r => r.json())
    ])
    medicines.value = meds.data || []
    prescriptions.value = pres.data || []
    orders.value = ords.data || []
  } catch {
    medicines.value = []
    prescriptions.value = []
    orders.value = []
  }
}

async function loadOverview() {
  await Promise.all([loadBookings(), loadSchedules(), loadPharmacyStats()])
}

async function cancelBooking(id) {
  if (!window.confirm('Cancel this booking and release the slot?')) return
  bookingMsg.value = ''
  try {
    const res = await fetch(`${API_BASE}/appointment/cancel/${id}`, { method: 'POST', headers: { Authorization: `Bearer ${token.value}` } })
    const data = await res.json()
    if (data.code !== 200) throw new Error(data.message || 'Could not cancel the booking')
    await Promise.all([loadBookings(), loadSchedules()])
    bookingError.value = false
    bookingMsg.value = 'Booking cancelled and the slot was released.'
  } catch (e) {
    bookingError.value = true
    bookingMsg.value = e.message
  }
}

async function loadSchedules() {
  try {
    const res = await fetch(API_BASE + '/schedule/findAll')
    const data = await res.json()
    if (data.code !== 200) throw new Error(data.message || 'Could not load schedules')
    schedules.value = data.data || []
  } catch (e) {
    docError.value = true
    docMsg.value = e.message
  }
}

async function addDoctor() {
  docMsg.value = ''
  try {
    const res = await fetch(`${API_BASE}/schedule/add`, {
      method: 'POST', headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token.value}` },
      body: JSON.stringify(newDoc)
    })
    const data = await res.json()
    if (data.code === 200) {
      docError.value = false
      docMsg.value = `Added ${newDoc.doctorName}!`; newDoc.doctorName = ''; newDoc.department = ''
      await loadSchedules()
    } else {
      docError.value = true
      docMsg.value = data.message || 'Could not add the schedule'
    }
  } catch (e) {
    docError.value = true
    docMsg.value = e.message
  }
}

async function testLB() {
  const res = await fetch(API_BASE + '/appointment/lb/port')
  const data = await res.json()
  log(`LoadBalancer → service-patient port ${data.data}`)
}
async function testSentinelBurst() {
  try {
    const calls = [1, 2, 3, 4].map(() =>
      fetch(API_BASE + '/appointment/book/1/999', {
        method: 'POST', headers: { Authorization: `Bearer ${token.value}` }
      }).then((r) => r.json())
    )
    const results = await Promise.all(calls)
    const limited = results.filter((d) => d.code === 429).length
    const reached = results.length - limited
    emit('Sentinel Burst', [
      ...results.map((d, i) => `#${i + 1} code ${d.code}: ${d.message}`),
      limited
        ? `PASS: ${limited}/${results.length} blocked by Sentinel${reached ? `, ${reached} reached the service` : ''}`
        : 'CHECK: no 429 returned'
    ])
  } catch (e) {
    emit('Sentinel Burst', [`Error: ${e.message}`])
  }
}
async function testSentinelFallback() {
  const res = await fetch(API_BASE + '/appointment/degrade/true')
  const data = await res.json()
  log(`Sentinel Fallback → code ${data.code}: ${data.message}`)
}
async function testNacos() {
  const res = await fetch(API_BASE + '/schedule/config')
  const data = await res.json()
  log(`Nacos Config → open=${data.data.bookingOpen}, notice="${data.data.bookingNotice}"`)
}
async function testGateway() {
  const res = await fetch(API_BASE + '/appointment/findAll')
  const data = await res.json()
  log(`Gateway (no JWT) → HTTP ${res.status}: ${data.message}`)
}

async function statusOf(url, options = {}) {
  const res = await fetch(url, options)
  let body = {}
  try { body = await res.json() } catch { body = {} }
  return { status: res.status, code: body.code, message: body.message, data: body.data }
}

function emit(title, lines) {
  log(`${title}\n${lines.map((line) => '  ' + line).join('\n')}`)
}

async function testJwtTamper() {
  const tokenText = token.value || ''
  const forged = tokenText.length > 8
    ? `${tokenText.slice(0, -3)}${tokenText.slice(-3) === 'AAA' ? 'BBB' : 'AAA'}`
    : 'x.y.z'
  try {
    const r = await statusOf(API_BASE + '/appointment/findAll', {
      headers: { Authorization: `Bearer ${forged}` }
    })
    emit('JWT Tamper', [
      `HTTP ${r.status}: ${r.message || 'signature rejected'}`,
      r.status === 401 ? 'PASS: forged signature refused' : 'CHECK: expected 401'
    ])
  } catch (e) {
    emit('JWT Tamper', [`Error: ${e.message}`])
  }
}

async function testRoleGuard() {
  try {
    const login = await fetch(API_BASE + '/patient/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'sara', password: 'Sara#1769' })
    }).then((r) => r.json())
    const patientToken = login && login.data && login.data.token
    if (!patientToken) {
      emit('Role Guard', [`Could not obtain a demo patient token (code ${login && login.code})`])
      return
    }
    const headers = { Authorization: `Bearer ${patientToken}`, 'Content-Type': 'application/json' }
    const list = await statusOf(API_BASE + '/appointment/findAll', { headers })
    const add = await statusOf(API_BASE + '/schedule/add', {
      method: 'POST',
      headers,
      body: JSON.stringify({
        doctorName: 'RBAC Probe', department: 'Cardiology', scheduleDate: '2027-01-01',
        timeSlot: '09:00-11:00', totalQuota: 1, fee: 1
      })
    })
    const pass = list.code === 403 && add.code === 403
    emit('Role Guard (patient token)', [
      `/appointment/findAll → code ${list.code}: ${list.message || ''}`,
      `/schedule/add → code ${add.code}: ${add.message || ''}`,
      pass ? 'PASS: admin routes rejected' : 'CHECK: expected 403 on both'
    ])
  } catch (e) {
    emit('Role Guard', [`Error: ${e.message}`])
  }
}

async function testSecurityHeaders() {
  const names = [
    'X-Content-Type-Options', 'X-Frame-Options', 'Referrer-Policy',
    'Permissions-Policy', 'Cross-Origin-Resource-Policy'
  ]
  try {
    const res = await fetch(API_BASE + '/schedule/config')
    const present = names.filter((name) => res.headers.get(name))
    emit('Security Headers', [
      `${present.length}/${names.length} present`,
      ...names.map((name) => `${name}: ${res.headers.get(name) || 'not exposed'}`)
    ])
  } catch (e) {
    emit('Security Headers', [`Error: ${e.message}`])
  }
}

async function testAgePredicate() {
  const base = API_BASE + '/age/schedule/findAll'
  async function probe(url) {
    try {
      const res = await fetch(url)
      let body = {}
      try { body = await res.json() } catch { body = {} }
      return { status: res.status, code: body.code, blocked: false }
    } catch {
      // An unmatched gateway route returns 404 with no CORS headers, so the
      // browser reports a network error. That is the "blocked" outcome here.
      return { status: 404, code: null, blocked: true }
    }
  }
  try {
    const allowed = await probe(`${base}?age=25`)
    const blocked = await probe(`${base}?age=17`)
    const missing = await probe(base)
    const label = (r) => (r.blocked ? 'blocked (route not matched)' : `HTTP ${r.status}${r.code ? ` (code ${r.code})` : ''}`)
    emit('Custom Age Predicate', [
      `age=25 → HTTP ${allowed.status}${allowed.code ? ` (code ${allowed.code})` : ''}`,
      `age=17 → ${label(blocked)}`,
      `no age → ${label(missing)}`,
      allowed.status === 200 && (blocked.blocked || blocked.status === 404) ? 'PASS: predicate enforced' : 'CHECK: expected 200 then blocked'
    ])
  } catch (e) {
    emit('Custom Age Predicate', [`Error: ${e.message}`])
  }
}

async function testGatewayRateLimit() {
  try {
    const results = []
    for (let i = 0; i < 6; i++) {
      const r = await statusOf(API_BASE + '/limited/schedule/findAll')
      results.push(`#${i + 1} HTTP ${r.status}`)
    }
    const limited = results.filter((line) => line.includes('429')).length
    emit('Gateway Rate Limit', [
      ...results,
      limited ? `PASS: ${limited} call(s) hit 429` : 'No 429 seen — check the Sentinel rule'
    ])
  } catch (e) {
    emit('Gateway Rate Limit', [`Error: ${e.message}`])
  }
}

async function testInstances() {
  try {
    const r = await statusOf(API_BASE + '/appointment/demo/instances', {
      headers: { Authorization: `Bearer ${token.value}` }
    })
    const list = Array.isArray(r.data) ? r.data : []
    emit('Service Discovery', [
      `service-patient instances: ${list.length}`,
      ...list.map((item) => `${item.host}:${item.port}`),
      list.length > 1 ? 'PASS: multiple instances registered in Nacos' : 'CHECK: expected more than one instance'
    ])
  } catch (e) {
    emit('Service Discovery', [`Error: ${e.message}`])
  }
}

async function testLBDistribution() {
  try {
    const counts = {}
    const calls = 12
    for (let i = 0; i < calls; i++) {
      const r = await statusOf(API_BASE + '/appointment/lb/port', {
        headers: { Authorization: `Bearer ${token.value}` }
      })
      if (r.data) counts[r.data] = (counts[r.data] || 0) + 1
    }
    const entries = Object.entries(counts)
    emit('LoadBalancer Distribution', [
      ...entries.map(([port, n]) => `:${port} → ${n} call${n > 1 ? 's' : ''}`),
      entries.length > 1 ? 'PASS: traffic spread across instances' : 'Only one instance answered'
    ])
  } catch (e) {
    emit('LoadBalancer Distribution', [`Error: ${e.message}`])
  }
}

async function testDegradeRecovery() {
  try {
    // The degrade rule needs 3 requests to open the circuit.
    let opened = 0
    for (let i = 0; i < 3; i++) {
      const r = await statusOf(API_BASE + '/appointment/degrade/true')
      if (r.code === 503) opened++
    }
    if (opened > 0) {
      log('Degrade Recovery → circuit opened, waiting for it to close (up to ~15s)...')
    }
    // The circuit stays open for its time window, so poll until it closes.
    let up = { code: null, message: '' }
    let waited = 0
    while (waited < 15000) {
      await new Promise((resolve) => setTimeout(resolve, 1500))
      waited += 1500
      up = await statusOf(API_BASE + '/appointment/degrade/false')
      if (up.code === 200) break
    }
    emit('Degrade Recovery', [
      `circuit opened with ${opened} failing call(s)`,
      `recovered → code ${up.code}${up.message ? ': ' + up.message : ''} after ~${Math.round(waited / 1000)}s`,
      opened > 0 && up.code === 200 ? 'PASS: fallback then recovered' : 'CHECK: circuit did not recover in time'
    ])
  } catch (e) {
    emit('Degrade Recovery', [`Error: ${e.message}`])
  }
}
</script>

<style src="../../shared/theme.css"></style>
<style src="../../shared/auth.css"></style>
<style src="../../shared/buttons.css"></style>

<style>
.adm-nav-wrap { padding: 18px 24px 0; width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; }
.adm-nav { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; padding: 10px 16px; border-radius: 999px; color: #fff; animation: slideDown 0.35s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-brand { display: flex; align-items: center; gap: 10px; cursor: pointer; font-weight: 600; font-size: 14px; transition: opacity 0.15s; }
.adm-brand:hover { opacity: 0.85; }
.adm-links { display: flex; flex-wrap: wrap; gap: 4px; }
.adm-right { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; font-size: 13px; }
.adm-main { width: min(92vw, 1520px); max-width: 1520px; margin: 0 auto; padding: 28px 24px 20px; }
.adm-main .hero-banner { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-main .list-grid > .row-card,
.adm-main .doc-grid > .doc-card { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) backwards; }
.adm-main .add-grid { animation: fadeUp 0.24s cubic-bezier(0.22, 1, 0.36, 1) both; }
.adm-main .gov-panel { animation: fadeUp 0.3s cubic-bezier(0.22, 1, 0.36, 1) both; }
.list-grid { display: grid; gap: 10px; }
.list-grid .row-card > div:first-child { flex: 1; min-width: 240px; }
.row-card { border-radius: 16px; padding: 14px 16px; background: #faf9f7; border: 1px solid #eceae4; display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 10px; }
.mono-pill { font-size: 11px; font-weight: 700; padding: 3px 9px; border-radius: 999px; background: #fff; border: 1px solid #e4e4e7; }
.status-pill { font-size: 10px; font-weight: 700; padding: 3px 9px; border-radius: 999px; }
.status-pill.ok { background: #ecfdf5; color: #059669; }
.status-pill.off { background: #fef2f2; color: #dc2626; }
.add-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px,1fr)); gap: 8px; padding: 14px; border-radius: 16px; background: #faf9f7; border: 1px solid #eceae4; margin-bottom: 14px; }
.add-grid input { padding: 8px 10px; border-radius: 9px; border: 1px solid #e4e4e7; font-size: 12px; }
.doc-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px,1fr)); gap: 10px; }
.doc-card { border-radius: 17px; padding: 14px; background: #faf9f7; border: 1px solid #eceae4; }
.track { height: 5px; border-radius: 999px; background: #e4e4e7; overflow: hidden; }
.fill { height: 100%; background: linear-gradient(90deg,#8f7a6d,#ff6a12); }
.pill-light { display: inline-block; padding: 4px 9px; border-radius: 999px; background: #fff; border: 1px solid #e4e4e7; font-size: 10px; font-weight: 600; color: #71717a; }
.gov-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px,1fr)); gap: 10px; margin-bottom: 16px; }
.gov-group { margin-bottom: 6px; }
.gov-group-title { display: block; margin: 0 0 8px; font-size: 10.5px; font-weight: 700; letter-spacing: 0.12em; text-transform: uppercase; color: #ff8a3d; }
.gov-card { text-align: left; padding: 16px; border-radius: 14px; background: rgba(255,255,255,0.14); border: 1px solid rgba(255,255,255,0.22); color: #fff; cursor: pointer; backdrop-filter: blur(10px); transition: transform 0.16s cubic-bezier(0.22, 1, 0.36, 1), background 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease; }
.gov-card:hover { background: rgba(255,255,255,0.2); border-color: rgba(255,255,255,0.38); transform: translateY(-2px); box-shadow: 0 14px 30px rgba(0,0,0,0.28); }
.gov-card:active { transform: scale(0.98); }
.gov-card b { display: block; font-size: 14px; margin-bottom: 4px; }
.gov-card span { font-size: 11px; opacity: 0.82; }
.console-wrap { margin-top: 4px; }
.console-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.console-head > span { font-size: 11px; font-weight: 600; letter-spacing: 0.06em; text-transform: uppercase; color: rgba(255,255,255,0.72); }
.console-clear { border: 1px solid rgba(255,255,255,0.32); background: rgba(5,4,3,0.34); color: #fff; border-radius: 999px; padding: 5px 12px; font-size: 11px; font-weight: 500; cursor: pointer; }
.console-clear:hover { background: rgba(255,255,255,0.16); border-color: rgba(255,255,255,0.5); }
.console { margin: 0; padding: 14px; border-radius: 12px; min-height: 140px; background: rgba(15,15,18,0.78); color: #fdba74; font-size: 12px; white-space: pre-wrap; }
.public-login-block { display: grid; gap: 8px; }
.public-signin { scroll-margin-top: 96px; }
.overview-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 20px;
  align-items: center;
  padding: 26px 28px;
  border-radius: 24px;
  background: linear-gradient(150deg, rgba(255,255,255,0.13), rgba(255,255,255,0.03) 55%, rgba(255,106,18,0.08)), rgba(10,9,8,0.46);
  border: 1px solid rgba(255,255,255,0.25);
  box-shadow: 0 24px 60px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.26);
  backdrop-filter: blur(32px) saturate(180%);
  -webkit-backdrop-filter: blur(32px) saturate(180%);
}
.overview-title { margin: 7px 0 8px; font-size: clamp(27px, 3.2vw, 42px); line-height: 1.05; letter-spacing: -0.04em; font-weight: 600; }
.overview-sub { margin: 0; max-width: 62ch; color: rgba(255,255,255,0.7); font-size: 12.5px; line-height: 1.7; }
.overview-actions { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 16px; }
.overview-stats { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.overview-stat { padding: 12px 13px; border-radius: 14px; background: rgba(255,255,255,0.07); border: 1px solid rgba(255,255,255,0.14); }
.overview-stat b { display: block; font-size: 22px; line-height: 1; letter-spacing: -0.03em; }
.overview-stat span { display: block; margin-top: 5px; color: rgba(255,255,255,0.66); font-size: 10.5px; }
.overview-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 14px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; }
.card-head h3 { margin: 5px 0 0; font-size: 18px; letter-spacing: -0.02em; }
.card-copy { margin: 11px 0 0; color: rgba(255,255,255,0.65); font-size: 12px; line-height: 1.6; }
.overview-list { display: grid; gap: 6px; margin-top: 11px; }
.overview-row { display: flex; align-items: center; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.overview-row-icon { display: inline-flex; align-items: center; justify-content: center; width: 26px; height: 26px; flex: none; border-radius: 8px; background: rgba(255,106,18,0.11); color: #ff8a3d; }
.overview-row div { flex: 1; min-width: 0; display: grid; gap: 1px; }
.overview-row b { font-size: 11px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.overview-row span:not(.overview-row-icon):not(.status-chip) { color: rgba(255,255,255,0.48); font-size: 9.5px; }
.mini-stat-row { display: grid; grid-template-columns: 1fr 1fr; gap: 7px; margin-top: 11px; }
.mini-stat-row div { padding: 8px 9px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.mini-stat-row b { display: block; font-size: 17px; line-height: 1; }
.mini-stat-row span { display: block; margin-top: 3px; color: rgba(255,255,255,0.5); font-size: 9.5px; }
.pill-list { display: flex; flex-wrap: wrap; gap: 5px; margin-top: 10px; }
.mini-pill { padding: 3px 7px; border-radius: 999px; background: rgba(255,106,18,0.1); border: 1px solid rgba(255,106,18,0.18); color: #f0b28f; font-size: 9.5px; }
.admin-quick-card { margin-top: 12px; }
.admin-quick-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 7px; margin-top: 12px; }
.quick-action { display: flex; align-items: flex-start; gap: 8px; padding: 9px 10px; border-radius: 10px; border: 1px solid rgba(255,255,255,0.13); background: rgba(255,255,255,0.05); color: #fff; text-align: left; cursor: pointer; font-family: inherit; transition: background 0.16s ease, border-color 0.16s ease, transform 0.16s ease; }
.quick-action:hover { background: rgba(255,255,255,0.1); border-color: rgba(255,255,255,0.24); transform: translateY(-1px); }
.quick-action :deep(.app-icon) { color: #ff8a3d; margin-top: 1px; }
.quick-action span { display: grid; gap: 1px; }
.quick-action b { font-size: 11px; }
.quick-action small { color: rgba(255,255,255,0.5); font-size: 9.5px; }
.text-link { display: inline-flex; align-items: center; gap: 4px; border: 0; background: transparent; color: #ff8a3d; font-family: inherit; font-size: 10.5px; font-weight: 600; cursor: pointer; padding: 2px 0; }
.text-link:hover { color: #ffb07a; }
.status-chip { padding: 2px 7px; border-radius: 999px; font-size: 8.5px; font-weight: 700; background: rgba(255,255,255,0.1); color: rgba(255,255,255,0.8); }
.status-chip.booked { background: rgba(52,211,153,0.16); color: #a7f3d0; }
.status-chip.completed { background: rgba(129,140,248,0.16); color: #c7d2fe; }
.status-chip.cancelled { background: rgba(248,113,113,0.16); color: #fecaca; }
.step-number { display: block; margin-bottom: 7px; color: rgba(255,255,255,0.3); font-size: 9px; font-weight: 700; letter-spacing: 0.14em; }
.section-grid h3 { margin: 8px 0 0; font-size: 14px; }
.section-grid p { margin: 5px 0 0; color: rgba(255,255,255,0.62); font-size: 10.5px; line-height: 1.55; }
.notice-list { display: grid; gap: 7px; margin-top: 11px; }
.notice-row { display: flex; align-items: flex-start; gap: 8px; padding: 7px 8px; border-radius: 9px; background: rgba(255,255,255,0.045); }
.notice-row div { display: grid; gap: 2px; }
.notice-row b { font-size: 10.5px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.54); font-size: 9.5px; line-height: 1.45; }
.notice-tag { flex: none; padding: 2px 6px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 8px; font-weight: 700; text-transform: uppercase; }
.summary-wrap { margin-bottom: 14px; }
.inner-heading { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-end; gap: 10px; margin: 16px 0 10px; }
.inner-heading h3 { margin: 4px 0 3px; font-size: 20px; letter-spacing: -0.025em; }
.inner-heading p { margin: 0; max-width: 80ch; color: rgba(255,255,255,0.58); font-size: 10.5px; line-height: 1.55; }
.filter-bar { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 6px; margin-bottom: 10px; }
.admin-search { padding: 7px 11px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.24); color: #fff; font-size: 10.5px; outline: none; min-width: 240px; }
.admin-search::placeholder { color: rgba(255,255,255,0.4); }
.filter-tabs { display: flex; flex-wrap: wrap; gap: 4px; }
.filter-tab { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.15); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.6); font-family: inherit; font-size: 9px; cursor: pointer; }
.filter-tab b { margin-left: 3px; opacity: 0.7; }
.filter-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.sort-label { display: inline-flex; align-items: center; gap: 4px; color: rgba(255,255,255,0.48); font-size: 9px; }
.sort-label select { padding: 5px 6px; border-radius: 7px; border: 1px solid rgba(255,255,255,0.18); background: rgba(10,9,8,0.3); color: #fff; font-size: 9.5px; }
.sort-label select option { background: #18181b; }
.empty-rich { padding: 26px 20px; border-radius: 15px; background: rgba(10,9,8,0.3); border: 1px solid rgba(255,255,255,0.14); text-align: center; }
.empty-rich h3 { margin: 8px 0 4px; font-size: 16px; }
.empty-rich p { margin: 0 auto; max-width: 55ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 14px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
@media (max-width: 1000px) {
  .overview-hero, .overview-grid { grid-template-columns: 1fr; }
  .overview-stats { grid-template-columns: repeat(4, 1fr); }
  .admin-quick-grid { grid-template-columns: 1fr 1fr; }
  .page-extras { grid-template-columns: 1fr; }
  .admin-search { min-width: 100%; }
}
@media (max-width: 700px) {
  .adm-nav { border-radius: 26px; }
  .adm-links { order: 3; width: 100%; justify-content: center; }
  .overview-hero { padding: 20px; }
  .overview-stats { grid-template-columns: 1fr 1fr; }
  .admin-quick-grid { grid-template-columns: 1fr; }
}
</style>
