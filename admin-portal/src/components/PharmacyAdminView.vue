<template>
  <div class="pharmacy-admin">
    <div class="hero-banner">
      <div class="banner-inner">
        <div>
          <span class="pill-glass">Pharmacy</span>
          <h2>Medicines &amp; <span>prescriptions.</span></h2>
          <p class="hero-sub">Manage stock, follow the prescription review queue, and move pickup orders from reservation to dispensing.</p>
        </div>
        <div class="stats-row">
          <div class="stat-box"><b>{{ medicines.length }}</b><span>Medicines</span></div>
          <div class="stat-box"><b>{{ lowStock }}</b><span>Low stock</span></div>
          <div class="stat-box"><b>{{ pendingRx }}</b><span>To review</span></div>
          <div class="stat-box"><b>{{ readyOrders }}</b><span>Ready</span></div>
        </div>
      </div>
    </div>

    <div class="summary-wrap"><SummaryCards :stats="summaryStats" /></div>

    <div class="page-heading">
      <div>
        <span class="section-eyebrow">Pharmacy operations</span>
        <h2>Stock, review, and pickup in one place.</h2>
        <p>Search the medicine shelf, check the review queue, and follow every order status. The counts update from the live pharmacy data.</p>
      </div>
      <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
    </div>

    <div class="pharm-tabs">
      <button :class="['pharm-tab', { active: section === 'medicines' }]" @click="section = 'medicines'">Medicines</button>
      <button :class="['pharm-tab', { active: section === 'prescriptions' }]" @click="section = 'prescriptions'">Prescriptions</button>
      <button :class="['pharm-tab', { active: section === 'orders' }]" @click="section = 'orders'">Orders</button>
    </div>

    <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

    <div v-if="section === 'medicines'">
      <div class="filter-bar">
        <input v-model="medSearch" class="admin-search" aria-label="Search medicines" placeholder="Search medicine..." />
        <div class="filter-tabs">
          <button v-for="tab in medTabs" :key="tab.key" :class="['filter-tab', { active: medFilter === tab.key }]" @click="medFilter = tab.key">
            {{ tab.label }} <b>{{ tab.count }}</b>
          </button>
        </div>
      </div>

      <form class="add-grid" @submit.prevent="addMedicine">
        <input v-model="newMed.name" aria-label="Medicine name" placeholder="Medicine name" required />
        <input v-model="newMed.category" aria-label="Category" placeholder="Category" required />
        <input v-model="newMed.unit" aria-label="Unit" placeholder="Unit (tablet)" required />
        <input v-model.number="newMed.price" aria-label="Price" type="number" step="0.01" min="0.01" placeholder="Price" required />
        <input v-model.number="newMed.stock" aria-label="Stock" type="number" min="0" placeholder="Stock" required />
        <label class="pharm-check"><input v-model="newMed.prescriptionRequired" type="checkbox" /> Rx required</label>
        <button class="btn-orange" type="submit">+ Add medicine</button>
      </form>

      <div v-if="filteredMedicines.length" class="med-grid">
        <div v-for="m in filteredMedicines" :key="m.id" class="doc-card med-card">
          <div class="med-top">
            <span class="pill-light">{{ m.category }}</span>
            <b>¥{{ formatMoney(m.price) }}</b>
          </div>
          <h3>{{ m.name }}</h3>
          <div class="med-meta">
            Stock: <b :class="{ low: availableStock(m) < 20 }">{{ availableStock(m) }}</b> {{ m.unit }}
            <span v-if="m.reservedStock"> · {{ m.reservedStock }} reserved</span>
            <span v-if="m.prescriptionRequired"> · Rx</span>
          </div>
          <div class="med-foot">
            <span :class="['stock-badge', { low: availableStock(m) < 20 }]">{{ availableStock(m) < 20 ? 'Low stock' : 'In stock' }}</span>
            <button class="btn-outline" @click="restock(m)">+10 stock</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-rich">
        <span class="icon-badge"><AppIcon name="pill" :size="24" /></span>
        <h3>{{ medicines.length ? 'No medicines match these filters.' : 'No medicines yet.' }}</h3>
        <p>{{ medicines.length ? 'Try another search or filter.' : 'Add the first medicine with the form above.' }}</p>
        <button v-if="medicines.length" class="btn-outline" @click="clearMedFilters">Clear filters</button>
      </div>
    </div>

    <div v-else-if="section === 'prescriptions'">
      <div class="section-helper">
        <div><span class="section-eyebrow">Review queue</span><h3>Prescriptions issued by doctors.</h3><p>Approve or reject in the pharmacist portal. This admin view shows the full status and dosage for the clinic record.</p></div>
        <span class="icon-badge small"><AppIcon name="file" :size="18" /></span>
      </div>
      <div class="filter-bar">
        <input v-model="prescriptionSearch" class="admin-search" aria-label="Search prescriptions" placeholder="Search patient or doctor..." />
        <div class="filter-tabs">
          <button v-for="tab in prescriptionTabs" :key="tab.key" :class="['filter-tab', { active: prescriptionFilter === tab.key }]" @click="prescriptionFilter = tab.key">
            {{ tab.label }} <b>{{ tab.count }}</b>
          </button>
        </div>
      </div>

      <div v-if="filteredPrescriptions.length" class="presc-list">
        <div v-for="p in filteredPrescriptions" :key="p.id" class="row-card presc-row">
          <div class="presc-main">
            <div class="presc-head">
              <span class="mono-pill">#{{ p.id }}</span>
              <span :class="['status-pill', prescriptionStatusClass(p.status)]">{{ p.status }}</span>
            </div>
            <div class="presc-title">{{ p.patientName }} · {{ p.doctorName }}</div>
            <div class="presc-items">
              <span v-for="i in p.items" :key="i.id">{{ i.medicineName }} · {{ i.quantity }}<template v-if="formatDosage(i, lang)"> · {{ formatDosage(i, lang) }}</template></span>
            </div>
            <div v-if="p.rejectReason" class="muted">Reason: {{ p.rejectReason }}</div>
            <StatusTimeline :steps="['Received', 'Approved', 'Ordered', 'Dispensed']" :current="prescriptionTimeline(p)" :tone="p.status === 'REJECTED' ? 'bad' : 'ok'" compact />
          </div>
          <span class="muted">{{ formatDateTime(p.createTime) }}</span>
        </div>
      </div>
      <div v-else class="empty-rich">
        <span class="icon-badge"><AppIcon name="file" :size="24" /></span>
        <h3>{{ prescriptions.length ? 'No prescriptions match these filters.' : 'No prescriptions yet.' }}</h3>
        <p>{{ prescriptions.length ? 'Try another status or clear the search.' : 'A doctor can issue one after a completed visit.' }}</p>
        <button v-if="prescriptions.length" class="btn-outline" @click="clearPrescriptionFilters">Clear filters</button>
      </div>
    </div>

    <div v-else>
      <div class="section-helper">
        <div><span class="section-eyebrow">Pickup orders</span><h3>Reserved, ready, dispensed.</h3><p>Each order moves through a clear sequence. Cancelling a reserved or ready order releases the reserved stock.</p></div>
        <span class="icon-badge small"><AppIcon name="clock" :size="18" /></span>
      </div>
      <div class="filter-bar">
        <input v-model="orderSearch" class="admin-search" aria-label="Search orders" placeholder="Search order or patient..." />
        <div class="filter-tabs">
          <button v-for="tab in orderTabs" :key="tab.key" :class="['filter-tab', { active: orderFilter === tab.key }]" @click="orderFilter = tab.key">
            {{ tab.label }} <b>{{ tab.count }}</b>
          </button>
        </div>
      </div>

      <div v-if="filteredOrders.length" class="presc-list">
        <div v-for="o in filteredOrders" :key="o.id" class="row-card presc-row">
          <div class="presc-main">
            <div class="presc-head">
              <span class="mono-pill">{{ o.orderNo }}</span>
              <span :class="['status-pill', orderStatusClass(o.status)]">{{ o.status }}</span>
            </div>
            <div class="presc-title">{{ o.patientName }} · ¥{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</div>
            <div class="presc-items">
              <span v-for="i in o.items" :key="i.id">{{ i.medicineName }} · {{ i.quantity }}</span>
            </div>
            <StatusTimeline :steps="['Reserved', 'Ready', 'Dispensed']" :current="orderTimeline(o)" :tone="o.status === 'CANCELLED' ? 'bad' : 'ok'" compact />
          </div>
          <div class="order-actions">
            <button v-if="o.status === 'RESERVED'" class="btn-outline" @click="setStatus(o, 'READY')">Mark ready</button>
            <button v-if="o.status === 'READY'" class="btn-orange" @click="setStatus(o, 'DISPENSED')">Dispense</button>
            <button v-if="o.status === 'RESERVED' || o.status === 'READY'" class="btn-danger" @click="setStatus(o, 'CANCELLED')">Cancel</button>
            <span v-if="o.status === 'DISPENSED'" class="muted">Collected</span>
            <span v-if="o.status === 'CANCELLED'" class="muted">Stock released</span>
          </div>
        </div>
      </div>
      <div v-else class="empty-rich">
        <span class="icon-badge"><AppIcon name="clock" :size="24" /></span>
        <h3>{{ orders.length ? 'No orders match these filters.' : 'No pickup orders yet.' }}</h3>
        <p>{{ orders.length ? 'Try another status or clear the search.' : 'A patient can order an approved prescription for pickup.' }}</p>
        <button v-if="orders.length" class="btn-outline" @click="clearOrderFilters">Clear filters</button>
      </div>
    </div>

    <div class="page-extras">
      <GuidePanel
        eyebrow="Pharmacy workflow"
        title="A safe hand-over, step by step."
        text="The queue is easier when every step has a clear owner and a visible status."
        icon="pill"
        :items="pharmacyGuide"
      />
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Admin help</span><h3>Stock, review, and dispensing.</h3></div>
          <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
        </div>
        <FaqList :items="pharmacyFaqs" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { lang } from '../i18n'
import { useAutoRefresh } from '../../../shared/useAutoRefresh.js'
import { formatDosage } from '../../../shared/dosage.js'
import { createApi } from '../../../shared/api.js'
import { prescriptionStatusClass, orderStatusClass, prescriptionTimeline, orderTimeline } from '../../../shared/status.js'
import { formatDateTime, formatMoney } from '../../../shared/format.js'
import AppIcon from '../../../shared/AppIcon.vue'
import SummaryCards from '../../../shared/SummaryCards.vue'
import StatusTimeline from '../../../shared/StatusTimeline.vue'
import GuidePanel from '../../../shared/GuidePanel.vue'
import FaqList from '../../../shared/FaqList.vue'

const props = defineProps({
  token: { type: String, default: '' }
})

const api = createApi(() => props.token)
const section = ref('medicines')
const medicines = ref([])
const prescriptions = ref([])
const orders = ref([])
const message = ref('')
const messageError = ref(false)
const medSearch = ref('')
const medFilter = ref('all')
const prescriptionSearch = ref('')
const prescriptionFilter = ref('ALL')
const orderSearch = ref('')
const orderFilter = ref('ALL')

const newMed = reactive({
  name: '',
  category: 'General',
  unit: 'tablet',
  price: null,
  stock: 10,
  prescriptionRequired: false
})

const lowStock = computed(() => medicines.value.filter(m => availableStock(m) < 20).length)
const pendingRx = computed(() => prescriptions.value.filter(p => p.status === 'RECEIVED').length)
const readyOrders = computed(() => orders.value.filter(o => o.status === 'READY').length)

const summaryStats = computed(() => [
  { icon: 'pill', value: medicines.value.length, label: 'Medicines', note: 'On the shelf' },
  { icon: 'alert', value: lowStock.value, label: 'Low stock', note: 'Below 20 units' },
  { icon: 'file', value: pendingRx.value, label: 'To review', note: 'Prescriptions waiting' },
  { icon: 'clock', value: readyOrders.value, label: 'Ready orders', note: 'At the counter' }
])

const medTabs = computed(() => [
  { key: 'all', label: 'All', count: medicines.value.length },
  { key: 'low', label: 'Low stock', count: lowStock.value },
  { key: 'rx', label: 'Rx only', count: medicines.value.filter(m => m.prescriptionRequired).length }
])

const prescriptionTabs = computed(() => [
  { key: 'ALL', label: 'All', count: prescriptions.value.length },
  { key: 'RECEIVED', label: 'Review', count: prescriptions.value.filter(p => p.status === 'RECEIVED').length },
  { key: 'APPROVED', label: 'Approved', count: prescriptions.value.filter(p => p.status === 'APPROVED').length },
  { key: 'ORDERED', label: 'Ordered', count: prescriptions.value.filter(p => p.status === 'ORDERED').length },
  { key: 'DISPENSED', label: 'Dispensed', count: prescriptions.value.filter(p => p.status === 'DISPENSED').length },
  { key: 'REJECTED', label: 'Rejected', count: prescriptions.value.filter(p => p.status === 'REJECTED').length }
])

const orderTabs = computed(() => [
  { key: 'ALL', label: 'All', count: orders.value.length },
  { key: 'RESERVED', label: 'Reserved', count: orders.value.filter(o => o.status === 'RESERVED').length },
  { key: 'READY', label: 'Ready', count: readyOrders.value },
  { key: 'DISPENSED', label: 'Collected', count: orders.value.filter(o => o.status === 'DISPENSED').length },
  { key: 'CANCELLED', label: 'Cancelled', count: orders.value.filter(o => o.status === 'CANCELLED').length }
])

const filteredMedicines = computed(() => {
  const q = medSearch.value.trim().toLowerCase()
  return medicines.value.filter(m => {
    if (medFilter.value === 'low' && availableStock(m) >= 20) return false
    if (medFilter.value === 'rx' && !m.prescriptionRequired) return false
    if (!q) return true
    return String(m.name || '').toLowerCase().includes(q) || String(m.category || '').toLowerCase().includes(q)
  })
})

const filteredPrescriptions = computed(() => {
  const q = prescriptionSearch.value.trim().toLowerCase()
  return prescriptions.value.filter(p => {
    if (prescriptionFilter.value !== 'ALL' && p.status !== prescriptionFilter.value) return false
    if (!q) return true
    return String(p.patientName).toLowerCase().includes(q) || String(p.doctorName).toLowerCase().includes(q)
  })
})

const filteredOrders = computed(() => {
  const q = orderSearch.value.trim().toLowerCase()
  return orders.value.filter(o => {
    if (orderFilter.value !== 'ALL' && o.status !== orderFilter.value) return false
    if (!q) return true
    return String(o.patientName).toLowerCase().includes(q) || String(o.orderNo).toLowerCase().includes(q)
  })
})

const pharmacyGuide = [
  { title: 'Check the review queue', text: 'A pharmacist approves or rejects a received prescription.' },
  { title: 'Keep stock healthy', text: 'Low-stock medicines are marked; restock from this page.' },
  { title: 'Prepare the order', text: 'Mark a reserved order ready when the medicine is packed.' },
  { title: 'Dispense and release', text: 'Dispensing deducts stock; cancellation releases the reservation.' }
]

const pharmacyFaqs = [
  { q: 'Why are some medicines low?', a: 'Available stock is the on-hand amount minus the reserved amount. Anything below 20 is marked Low stock.' },
  { q: 'Who reviews prescriptions?', a: 'The pharmacist portal owns the approve/reject action. This admin view shows the queue and the final status.' },
  { q: 'What happens when I dispense?', a: 'Stock is deducted, the reservation is released, and the related prescription is marked Dispensed.' },
  { q: 'Can I cancel an order?', a: 'A reserved or ready order can be cancelled; the reserved stock is released and an ordered prescription returns to Approved.' }
]

async function loadAll(silent = false) {
  if (!silent) {
    message.value = ''
    messageError.value = false
  }
  try {
    const [meds, pres, ords] = await Promise.all([
      api('/pharmacy/medicines'),
      api('/pharmacy/prescriptions/all'),
      api('/pharmacy/orders')
    ])
    medicines.value = meds || []
    prescriptions.value = pres || []
    orders.value = ords || []
  } catch (e) {
    if (!silent) {
      message.value = e.message
      messageError.value = true
    }
  }
}

async function addMedicine() {
  try {
    await api('/pharmacy/medicine/add', { method: 'POST', body: JSON.stringify(newMed) })
    message.value = ''
    messageError.value = false
    newMed.name = ''
    newMed.price = null
    await loadAll()
  } catch (e) {
    message.value = e.message
    messageError.value = true
  }
}

async function restock(medicine) {
  try {
    await api(`/pharmacy/medicine/stock/${medicine.id}`, { method: 'POST' })
    await loadAll()
  } catch (e) {
    message.value = e.message
    messageError.value = true
  }
}

async function setStatus(order, status) {
  if (status === 'DISPENSED'
      && !window.confirm('Dispense this order? Stock will be deducted and cannot be undone.')) return
  if (status === 'CANCELLED'
      && !window.confirm('Cancel this reservation and release stock?')) return
  try {
    await api(`/pharmacy/order/${order.id}/status?value=${status}`, { method: 'POST' })
    await loadAll()
    messageError.value = false
  } catch (e) {
    message.value = e.message
    messageError.value = true
  }
}

function availableStock(medicine) {
  return Math.max(0, Number(medicine.stock || 0) - Number(medicine.reservedStock || 0))
}

function clearMedFilters() {
  medSearch.value = ''
  medFilter.value = 'all'
}

function clearPrescriptionFilters() {
  prescriptionSearch.value = ''
  prescriptionFilter.value = 'ALL'
}

function clearOrderFilters() {
  orderSearch.value = ''
  orderFilter.value = 'ALL'
}

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!props.token
})

onMounted(loadAll)
</script>

<style scoped>
.summary-wrap { margin-bottom: 14px; }
.page-heading { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-end; gap: 12px; margin: 16px 0 12px; }
.page-heading h2 { margin: 4px 0 4px; font-size: 25px; letter-spacing: -0.03em; }
.page-heading p { margin: 0; max-width: 78ch; color: rgba(255,255,255,0.62); font-size: 11.5px; line-height: 1.6; }
.pharm-tabs { display: flex; flex-wrap: wrap; gap: 6px; align-items: center; margin-bottom: 12px; }
.filter-bar { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 7px; margin-bottom: 10px; }
.admin-search { padding: 7px 11px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.2); background: rgba(10,9,8,0.24); color: #fff; font-size: 11px; outline: none; min-width: 200px; }
.admin-search::placeholder { color: rgba(255,255,255,0.4); }
.filter-tabs { display: flex; flex-wrap: wrap; gap: 4px; }
.filter-tab { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.15); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.6); font-family: inherit; font-size: 9px; cursor: pointer; }
.filter-tab b { margin-left: 3px; opacity: 0.7; }
.filter-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.section-helper { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; padding: 12px 14px; border-radius: 14px; background: rgba(10,9,8,0.3); border: 1px solid rgba(255,255,255,0.13); margin-bottom: 10px; }
.section-helper h3 { margin: 4px 0 3px; font-size: 16px; }
.section-helper p { margin: 0; color: rgba(255,255,255,0.55); font-size: 10px; line-height: 1.5; }
.med-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 10px; }
.med-card { display: flex; flex-direction: column; gap: 7px; }
.med-top { display: flex; justify-content: space-between; align-items: center; }
.med-card h3 { margin: 0; font-size: 16px; }
.med-meta { font-size: 11px; color: rgba(255,255,255,0.7); }
.med-meta .low { color: #fca5a5; }
.med-foot { display: flex; align-items: center; justify-content: space-between; gap: 7px; margin-top: 3px; }
.stock-badge { padding: 3px 7px; border-radius: 999px; background: rgba(52,211,153,0.12); border: 1px solid rgba(52,211,153,0.2); color: #a7f3d0; font-size: 8.5px; font-weight: 600; }
.stock-badge.low { background: rgba(248,113,113,0.12); border-color: rgba(248,113,113,0.24); color: #fecaca; }
.pharm-check { display: flex; align-items: center; gap: 7px; font-size: 11px; color: rgba(255,255,255,0.75); }
.presc-list { display: grid; gap: 8px; }
.presc-row { padding: 11px 13px; }
.presc-main { flex: 1; min-width: 250px; }
.presc-head { display: flex; gap: 6px; align-items: center; margin-bottom: 4px; flex-wrap: wrap; }
.presc-title { font-weight: 600; font-size: 13px; }
.presc-items { display: flex; flex-wrap: wrap; gap: 4px; margin-top: 5px; }
.presc-items span { font-size: 9px; padding: 2px 6px; border-radius: 999px; background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12); }
.muted { font-size: 9.5px; color: rgba(255,255,255,0.52); }
.order-actions { display: flex; gap: 5px; flex-wrap: wrap; align-items: center; }
.empty-rich { padding: 26px 20px; border-radius: 15px; background: rgba(10,9,8,0.3); border: 1px solid rgba(255,255,255,0.14); text-align: center; }
.empty-rich h3 { margin: 8px 0 4px; font-size: 16px; }
.empty-rich p { margin: 0 auto; max-width: 55ch; color: rgba(255,255,255,0.55); font-size: 10.5px; line-height: 1.55; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
@media (max-width: 900px) {
  .page-extras { grid-template-columns: 1fr; }
  .page-heading h2 { font-size: 21px; }
  .admin-search { min-width: 100%; }
}
</style>
