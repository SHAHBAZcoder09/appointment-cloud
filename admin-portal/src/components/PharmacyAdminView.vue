<template>
  <div class="pharmacy">
    <div class="hero-banner">
      <div class="banner-inner">
        <div>
          <span class="pill-glass">Pharmacy</span>
          <h2>Medicines &amp; <span>prescriptions.</span></h2>
        </div>
        <div class="stats-row">
          <div class="stat-box"><b>{{ medicines.length }}</b><span>Medicines</span></div>
          <div class="stat-box"><b>{{ lowStock }}</b><span>Low stock</span></div>
          <div class="stat-box"><b>{{ orders.length }}</b><span>Orders</span></div>
        </div>
      </div>
    </div>

    <div class="pharm-tabs">
      <button :class="['pharm-tab', { active: section === 'medicines' }]" @click="section = 'medicines'">Medicines</button>
      <button :class="['pharm-tab', { active: section === 'prescriptions' }]" @click="section = 'prescriptions'">Prescriptions</button>
      <button :class="['pharm-tab', { active: section === 'orders' }]" @click="section = 'orders'">Orders</button>
      <button class="btn-outline pharm-refresh" @click="loadAll(false)">Refresh</button>
    </div>

    <p v-if="message" :class="['auth-msg', messageError ? 'err' : 'ok']">{{ message }}</p>

    <div v-if="section === 'medicines'">
      <form class="add-grid" @submit.prevent="addMedicine">
        <input v-model="newMed.name" aria-label="Medicine name" placeholder="Medicine name" required />
        <input v-model="newMed.category" aria-label="Category" placeholder="Category" required />
        <input v-model="newMed.unit" aria-label="Unit" placeholder="Unit (tablet)" required />
        <input v-model.number="newMed.price" aria-label="Price" type="number" step="0.01" min="0.01" placeholder="Price" required />
        <input v-model.number="newMed.stock" aria-label="Stock" type="number" min="0" placeholder="Stock" required />
        <label class="pharm-check"><input v-model="newMed.prescriptionRequired" type="checkbox" /> Rx required</label>
        <button class="btn-orange" type="submit">+ Add medicine</button>
      </form>

      <div class="med-grid">
        <div v-for="m in medicines" :key="m.id" class="doc-card med-card">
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
          <button class="btn-outline" @click="restock(m)">+10 stock</button>
        </div>
      </div>
      <div v-if="!medicines.length" class="empty-box">No medicines yet.</div>
    </div>

    <div v-else-if="section === 'prescriptions'">
      <p class="muted" style="margin: 0 0 14px;">Prescriptions are issued by doctors in the doctor console.</p>

      <div class="presc-list">
        <div v-for="p in prescriptions" :key="p.id" class="row-card">
          <div>
            <div class="presc-head">
              <span class="mono-pill">#{{ p.id }}</span>
              <span :class="['status-pill', prescriptionStatusClass(p.status)]">{{ p.status }}</span>
            </div>
            <div class="presc-title">{{ p.patientName }} · {{ p.doctorName }}</div>
            <div class="presc-items">
              <span v-for="i in p.items" :key="i.id">
                {{ i.medicineName }} ×{{ i.quantity }}<template v-if="formatDosage(i, lang)"> · {{ formatDosage(i, lang) }}</template>
              </span>
            </div>
            <div v-if="p.rejectReason" class="muted">Reason: {{ p.rejectReason }}</div>
          </div>
          <span class="muted">{{ formatDateTime(p.createTime) }}</span>
        </div>
      </div>
      <div v-if="!prescriptions.length" class="empty-box">No prescriptions waiting.</div>
    </div>

    <div v-else>
      <div class="presc-list">
        <div v-for="o in orders" :key="o.id" class="row-card">
          <div>
            <div class="presc-head">
              <span class="mono-pill">{{ o.orderNo }}</span>
              <span :class="['status-pill', statusClass(o.status)]">{{ o.status }}</span>
            </div>
            <div class="presc-title">{{ o.patientName }} · ¥{{ formatMoney(o.totalAmount) }} · {{ o.pickupType }}</div>
            <div class="presc-items">
              <span v-for="i in o.items" :key="i.id">{{ i.medicineName }} ×{{ i.quantity }}</span>
            </div>
          </div>
          <div class="order-actions">
            <button v-if="o.status === 'RESERVED'" class="btn-outline" @click="setStatus(o, 'READY')">Mark ready</button>
            <button v-if="o.status === 'READY'" class="btn-orange" @click="setStatus(o, 'DISPENSED')">Dispense</button>
            <button v-if="o.status === 'RESERVED' || o.status === 'READY'" class="btn-danger" @click="setStatus(o, 'CANCELLED')">Cancel</button>
          </div>
        </div>
      </div>
      <div v-if="!orders.length" class="empty-box">No pharmacy orders yet.</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { lang } from '../i18n'
import { useAutoRefresh } from '../../../shared/useAutoRefresh.js'
import { formatDosage } from '../../../shared/dosage.js'
import { createApi } from '../../../shared/api.js'
import { formatDateTime, formatMoney } from '../../../shared/format.js'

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

const newMed = reactive({
  name: '',
  category: 'General',
  unit: 'tablet',
  price: null,
  stock: 10,
  prescriptionRequired: false
})

const lowStock = computed(() => medicines.value.filter(m => availableStock(m) < 20).length)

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

function statusClass(status) {
  if (status === 'READY' || status === 'DISPENSED') return 'ok'
  if (status === 'CANCELLED') return 'off'
  return ''
}

function prescriptionStatusClass(status) {
  if (status === 'REJECTED') return 'off'
  if (status === 'DISPENSED') return 'ok'
  return ''
}

useAutoRefresh(() => loadAll(true), {
  interval: 15000,
  enabled: () => !!props.token
})

onMounted(loadAll)
</script>

<style scoped>
.pharm-tabs { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; margin-bottom: 18px; }
.pharm-refresh { margin-left: auto; }
.med-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 14px; }
.med-card { display: flex; flex-direction: column; gap: 8px; }
.med-top { display: flex; justify-content: space-between; align-items: center; }
.med-card h3 { margin: 0; font-size: 18px; }
.med-meta { font-size: 13px; color: rgba(255,255,255,0.76); }
.med-meta .low { color: #fca5a5; }
.pharm-check { display: flex; align-items: center; gap: 8px; font-size: 12px; color: rgba(255,255,255,0.82); }
.presc-list { display: grid; gap: 12px; }
.presc-head { display: flex; gap: 8px; align-items: center; margin-bottom: 6px; flex-wrap: wrap; }
.presc-title { font-weight: 600; font-size: 15px; }
.presc-items { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 6px; }
.presc-items span {
  font-size: 12px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.16);
}
.muted { font-size: 12px; color: rgba(255,255,255,0.6); }
.order-actions { display: flex; gap: 8px; flex-wrap: wrap; }
</style>
