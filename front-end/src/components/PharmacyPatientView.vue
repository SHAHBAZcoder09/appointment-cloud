<template>
  <div class="pharmacy-page">
    <div class="hero-panel">
      <div class="hero-inner">
        <div>
          <div class="hero-pill">Pharmacy</div>
          <h1 class="hero-title">Prescriptions <span>&amp; pickup orders.</span></h1>
          <p class="hero-sub">Follow a prescription from review to pickup, see the full dosage, and open a pickup order only when it is approved.</p>
        </div>
        <div class="hero-metrics">
          <div class="metric-glass"><b>{{ prescriptions.length }}</b><span>Prescriptions</span></div>
          <div class="metric-glass"><b>{{ orders.length }}</b><span>Orders</span></div>
          <div class="metric-glass"><b>{{ readyOrders.length }}</b><span>Ready</span></div>
        </div>
      </div>
    </div>

    <div class="summary-wrap"><SummaryCards :stats="summaryStats" /></div>

    <div class="page-heading">
      <div>
        <span class="section-eyebrow">Prescription desk</span>
        <h2>Know exactly what happens next.</h2>
        <p>Each prescription shows the review and pickup timeline. An approved prescription can be ordered for pickup; the pharmacist reserves stock before the order is ready.</p>
      </div>
      <button class="btn-outline" type="button" @click="loadAll(false)">Refresh</button>
    </div>

    <p v-if="message" class="pharm-msg">{{ message }}</p>

    <div class="pharm-grid">
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">My prescriptions</span><h3>Review and order status.</h3></div>
          <span class="icon-badge small"><AppIcon name="file" :size="18" /></span>
        </div>
        <div class="filter-tabs">
          <button v-for="tab in prescriptionTabs" :key="tab.key" :class="['filter-tab', { active: prescriptionFilter === tab.key }]" @click="prescriptionFilter = tab.key">
            {{ tab.label }} <b>{{ tab.count }}</b>
          </button>
        </div>

        <div v-if="filteredPrescriptions.length" class="pharm-list">
          <article v-for="p in filteredPrescriptions" :key="p.id" class="pharm-item">
            <div class="pharm-item-head">
              <span class="pharm-no">#{{ p.id }}</span>
              <span :class="['pharm-status', prescriptionStatusClass(p.status)]">{{ p.status }}</span>
            </div>
            <div class="pharm-title">{{ p.doctorName || 'Clinic doctor' }}</div>
            <div class="pharm-items">
              <span v-for="i in p.items" :key="i.id">
                {{ i.medicineName }} · {{ i.quantity }}<template v-if="formatDosage(i, lang)"> · {{ formatDosage(i, lang) }}</template>
              </span>
            </div>
            <StatusTimeline
              :steps="['Received', 'Approved', 'Ordered', 'Dispensed']"
              :current="prescriptionTimeline(p)"
              :tone="p.status === 'REJECTED' ? 'bad' : 'ok'"
              compact
            />
            <div class="pharm-item-foot">
              <span v-if="p.status === 'RECEIVED'" class="pharm-note">Waiting for pharmacist review.</span>
              <span v-else-if="p.status === 'REJECTED'" class="pharm-note bad">Rejected: {{ p.rejectReason || 'see pharmacy' }}</span>
              <span v-else-if="p.status === 'ORDERED'" class="pharm-note">{{ orderFor(p)?.status === 'READY' ? 'Ready for pickup at the counter.' : 'Order placed — pay at the counter.' }}</span>
              <span v-else-if="p.status === 'DISPENSED'" class="pharm-note">Dispensed at the pharmacy counter.</span>
              <span v-else class="pharm-note">Approved and ready to order.</span>
              <button v-if="p.status === 'APPROVED'" class="btn-orange" :disabled="orderingId === p.id" @click="order(p)">{{ orderingId === p.id ? 'Ordering…' : 'Order for pickup' }}</button>
            </div>
          </article>
        </div>
        <div v-else class="empty-inline">
          <b>{{ prescriptions.length ? 'No prescriptions match this filter.' : 'No prescriptions yet.' }}</b>
          <span>{{ prescriptions.length ? 'Choose another status to see the full history.' : 'A doctor can add one after a completed visit.' }}</span>
          <button v-if="prescriptions.length" class="btn-outline" @click="prescriptionFilter = 'ALL'">Clear filter</button>
        </div>
      </section>

      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">My orders</span><h3>Pickup progress.</h3></div>
          <span class="icon-badge small"><AppIcon name="pill" :size="18" /></span>
        </div>
        <div class="filter-tabs">
          <button v-for="tab in orderTabs" :key="tab.key" :class="['filter-tab', { active: orderFilter === tab.key }]" @click="orderFilter = tab.key">
            {{ tab.label }} <b>{{ tab.count }}</b>
          </button>
        </div>

        <div v-if="filteredOrders.length" class="pharm-list">
          <article v-for="o in filteredOrders" :key="o.id" class="pharm-item">
            <div class="pharm-item-head">
              <span class="pharm-no">{{ o.orderNo }}</span>
              <span :class="['pharm-status', orderStatusClass(o.status)]">{{ o.saving ? 'SAVING…' : o.status }}</span>
            </div>
            <div class="pharm-title">¥{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</div>
            <div class="pharm-items">
              <span v-for="(i, idx) in o.items" :key="i.id ?? idx">{{ i.medicineName }} · {{ i.quantity }}</span>
            </div>
            <StatusTimeline
              :steps="['Reserved', 'Ready', 'Dispensed']"
              :current="orderTimeline(o)"
              :tone="o.status === 'CANCELLED' ? 'bad' : 'ok'"
              compact
            />
            <div class="pharm-item-foot">
              <span class="pharm-note">{{ formatDateTime(o.createTime) }}</span>
              <span v-if="o.saving" class="pharm-note">Saving order…</span>
              <span v-else-if="o.status === 'READY'" class="pharm-note good">Ready for pickup at the pharmacy counter.</span>
              <span v-else-if="o.status === 'DISPENSED'" class="pharm-note">Collected.</span>
              <span v-else-if="o.status === 'CANCELLED'" class="pharm-note bad">Cancelled; stock released.</span>
              <span v-else class="pharm-note">Reserved — the pharmacist will prepare it.</span>
            </div>
          </article>
        </div>
        <div v-else class="empty-inline">
          <b>{{ orders.length ? 'No orders match this filter.' : 'No pharmacy orders yet.' }}</b>
          <span>{{ orders.length ? 'Choose another status to see the full order history.' : 'Order an approved prescription and the pickup progress will appear here.' }}</span>
          <button v-if="orders.length" class="btn-outline" @click="orderFilter = 'ALL'">Clear filter</button>
        </div>
      </section>
    </div>

    <div class="page-extras">
      <GuidePanel
        eyebrow="Pickup guide"
        title="From approval to the counter."
        text="The pharmacy reserves stock when you order, marks the order ready when it is prepared, and dispenses it at the counter."
        icon="pill"
        :items="pickupGuide"
      />
      <section class="content-card">
        <div class="card-head">
          <div><span class="section-eyebrow">Pharmacy help</span><h3>Prescriptions, payment, and pickup.</h3></div>
          <span class="icon-badge small"><AppIcon name="book" :size="18" /></span>
        </div>
        <FaqList :items="pharmacyFaqs" />
      </section>
    </div>

    <div class="notice-strip">
      <div v-for="notice in notices.slice(0, 2)" :key="notice.title" class="notice-row">
        <span class="notice-tag">{{ notice.tag }}</span>
        <div><b>{{ notice.title }}</b><span>{{ notice.text }}</span></div>
      </div>
      <div v-for="tip in healthTips.slice(0, 2)" :key="tip.title" class="notice-row">
        <span class="notice-tag tip">TIP</span>
        <div><b>{{ tip.title }}</b><span>{{ tip.text }}</span></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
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
import { healthTips, notices } from '../../../shared/clinicContent.js'

const props = defineProps({
  patient: { type: Object, default: null },
  token: { type: String, default: '' }
})

const api = createApi(() => props.token)
const prescriptions = ref([])
const orders = ref([])
const message = ref('')
const orderingId = ref(null)
const prescriptionFilter = ref('ALL')
const orderFilter = ref('ALL')

const readyOrders = computed(() => orders.value.filter(o => o.status === 'READY'))
const approvedCount = computed(() => prescriptions.value.filter(p => p.status === 'APPROVED').length)
const orderedCount = computed(() => prescriptions.value.filter(p => p.status === 'ORDERED').length)
const dispensedCount = computed(() => prescriptions.value.filter(p => p.status === 'DISPENSED').length)

const summaryStats = computed(() => [
  { icon: 'file', value: prescriptions.value.length, label: 'Prescriptions', note: 'All records' },
  { icon: 'check', value: approvedCount.value, label: 'Ready to order', note: 'Approved' },
  { icon: 'pill', value: orders.value.length, label: 'Pickup orders', note: 'Reserved and collected' },
  { icon: 'clock', value: readyOrders.value.length, label: 'Ready now', note: 'At the counter' }
])

const prescriptionTabs = computed(() => [
  { key: 'ALL', label: 'All', count: prescriptions.value.length },
  { key: 'RECEIVED', label: 'Review', count: prescriptions.value.filter(p => p.status === 'RECEIVED').length },
  { key: 'APPROVED', label: 'Approved', count: approvedCount.value },
  { key: 'ORDERED', label: 'Ordered', count: orderedCount.value },
  { key: 'DISPENSED', label: 'Dispensed', count: dispensedCount.value },
  { key: 'REJECTED', label: 'Rejected', count: prescriptions.value.filter(p => p.status === 'REJECTED').length }
])

const orderTabs = computed(() => [
  { key: 'ALL', label: 'All', count: orders.value.length },
  { key: 'RESERVED', label: 'Reserved', count: orders.value.filter(o => o.status === 'RESERVED').length },
  { key: 'READY', label: 'Ready', count: readyOrders.value.length },
  { key: 'DISPENSED', label: 'Collected', count: orders.value.filter(o => o.status === 'DISPENSED').length },
  { key: 'CANCELLED', label: 'Cancelled', count: orders.value.filter(o => o.status === 'CANCELLED').length }
])

const filteredPrescriptions = computed(() => prescriptions.value
  .filter(p => prescriptionFilter.value === 'ALL' || p.status === prescriptionFilter.value)
  .slice()
  .sort((a, b) => b.id - a.id))

const filteredOrders = computed(() => orders.value
  .filter(o => orderFilter.value === 'ALL' || o.status === orderFilter.value)
  .slice()
  .sort((a, b) => String(b.createTime || '').localeCompare(String(a.createTime || ''))))

const pickupGuide = [
  { title: 'Pharmacist reviews', text: 'A prescription starts as Received and is approved or rejected with a reason.' },
  { title: 'Order and reserve', text: 'An approved prescription can be ordered; stock is reserved for pickup.' },
  { title: 'Ready at the counter', text: 'The pharmacist marks the order ready when it is prepared.' },
  { title: 'Dispense and collect', text: 'Dispensing deducts stock and releases the reservation.' }
]

const pharmacyFaqs = [
  { q: 'When can I order?', a: 'Only after the pharmacist approves the prescription. The Order for pickup button appears on an APPROVED card.' },
  { q: 'When do I pay?', a: 'The demo shows payment at the pharmacy counter. The order total is visible before pickup.' },
  { q: 'What does READY mean?', a: 'The medicine has been prepared and reserved. Bring the order number to the pickup counter.' },
  { q: 'What if I do not collect?', a: 'The pharmacy can cancel a reserved or ready order, which releases the reserved stock and returns the prescription to APPROVED.' }
]

async function loadAll(silent = false) {
  if (!props.patient) return
  if (!silent) message.value = ''
  try {
    const [pres, ords] = await Promise.all([
      api(`/pharmacy/prescriptions/${props.patient.id}`),
      api(`/pharmacy/orders/${props.patient.id}`)
    ])
    prescriptions.value = pres || []
    orders.value = ords || []
  } catch (e) {
    if (!silent) message.value = e.message
  }
}

async function order(prescription) {
  if (orderingId.value) return
  if (!window.confirm('Order this prescription for pickup? Stock will be reserved.')) return
  const previousStatus = prescription.status
  const tempId = 'temp-' + Date.now()
  const optimistic = {
    id: tempId,
    saving: true,
    status: 'RESERVED',
    totalAmount: null,
    pickupType: 'PICKUP',
    createTime: '',
    items: prescription.items || []
  }
  orders.value.unshift(optimistic)
  prescription.status = 'ORDERED'
  orderingId.value = prescription.id
  try {
    const created = await api('/pharmacy/order', {
      method: 'POST',
      body: JSON.stringify({ prescriptionId: prescription.id, pickupType: 'PICKUP' })
    })
    const at = orders.value.findIndex(o => o.id === tempId)
    if (at >= 0 && created) orders.value.splice(at, 1, created)
    message.value = 'Prescription ordered. Pay at the pharmacy counter.'
  } catch (e) {
    orders.value = orders.value.filter(o => o.id !== tempId)
    prescription.status = previousStatus
    message.value = e.message
  } finally {
    orderingId.value = null
  }
}

function orderFor(prescription) {
  return orders.value.find(order => order.prescriptionId === prescription.id) || null
}

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!props.patient && !orderingId.value
})

onMounted(loadAll)
</script>

<style scoped>
.summary-wrap { margin-bottom: 14px; }
.page-heading { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: flex-end; gap: 12px; margin: 18px 0 12px; }
.page-heading h2 { margin: 4px 0 4px; font-size: 25px; letter-spacing: -0.03em; }
.page-heading p { margin: 0; max-width: 78ch; color: rgba(255,255,255,0.62); font-size: 11.5px; line-height: 1.6; }
.pharm-msg { padding: 10px 14px; border-radius: 11px; background: rgba(24,22,20,0.55); border: 1px solid rgba(251,191,36,0.35); color: #fdba74; font-size: 12px; font-weight: 600; margin-bottom: 12px; }
.pharm-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; margin-bottom: 9px; }
.card-head h3 { margin: 4px 0 0; font-size: 16px; }
.filter-tabs { display: flex; flex-wrap: wrap; gap: 4px; margin-bottom: 9px; }
.filter-tab { padding: 4px 8px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.16); background: rgba(255,255,255,0.04); color: rgba(255,255,255,0.62); font-family: inherit; font-size: 9px; cursor: pointer; }
.filter-tab b { margin-left: 3px; opacity: 0.7; }
.filter-tab.active { background: #fff; border-color: #fff; color: #18181b; }
.pharm-list { display: grid; gap: 7px; }
.pharm-item { padding: 10px 11px; border-radius: 12px; background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.1); }
.pharm-item-head { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-bottom: 4px; }
.pharm-no { font-size: 9.5px; font-weight: 700; padding: 2px 6px; border-radius: 999px; background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.16); }
.pharm-status { font-size: 8.5px; font-weight: 700; padding: 2px 6px; border-radius: 999px; }
.pharm-status.issued { background: #ecfdf5; color: #059669; }
.pharm-status.ordered { background: #e0e7ff; color: #3730a3; }
.pharm-status.cancelled { background: #fef2f2; color: #dc2626; }
.pharm-title { font-size: 13px; font-weight: 600; }
.pharm-items { display: flex; flex-wrap: wrap; gap: 4px; margin-top: 5px; }
.pharm-items span { font-size: 9px; padding: 2px 6px; border-radius: 999px; background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12); }
.pharm-item-foot { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 6px; margin-top: 7px; }
.pharm-note { color: rgba(255,255,255,0.52); font-size: 9px; }
.pharm-note.good { color: #a7f3d0; }
.pharm-note.bad { color: #fecaca; }
.empty-inline { padding: 16px; border-radius: 11px; background: rgba(255,255,255,0.04); border: 1px solid rgba(255,255,255,0.1); display: grid; gap: 4px; }
.empty-inline b { font-size: 12px; }
.empty-inline span { color: rgba(255,255,255,0.52); font-size: 10px; line-height: 1.5; }
.empty-inline .btn-outline { justify-self: start; margin-top: 4px; }
.page-extras { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-top: 16px; }
.notice-strip { display: grid; grid-template-columns: 1fr 1fr; gap: 6px; margin-top: 12px; }
.notice-row { display: flex; align-items: flex-start; gap: 7px; padding: 7px 8px; border-radius: 8px; background: rgba(255,255,255,0.04); }
.notice-row div { display: grid; gap: 1px; }
.notice-row b { font-size: 10px; }
.notice-row span:not(.notice-tag) { color: rgba(255,255,255,0.5); font-size: 9px; line-height: 1.4; }
.notice-tag { flex: none; padding: 2px 5px; border-radius: 999px; background: rgba(255,106,18,0.12); border: 1px solid rgba(255,106,18,0.2); color: #ff8a3d; font-size: 7.5px; font-weight: 700; }
.notice-tag.tip { color: #a7f3d0; background: rgba(52,211,153,0.1); border-color: rgba(52,211,153,0.2); }
@media (max-width: 900px) {
  .pharm-grid, .page-extras, .notice-strip { grid-template-columns: 1fr; }
  .page-heading h2 { font-size: 21px; }
}
</style>
