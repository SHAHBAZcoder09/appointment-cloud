<template>
  <div class="pharmacy">
    <div class="hero-panel">
      <div class="hero-inner">
        <div>
          <div class="hero-pill">Pharmacy</div>
          <h1 class="hero-title">Prescriptions <span>&amp; pickup orders.</span></h1>
        </div>
        <div class="hero-metrics">
          <div class="metric-glass"><b>{{ prescriptions.length }}</b><span>Prescriptions</span></div>
          <div class="metric-glass"><b>{{ orders.length }}</b><span>Orders</span></div>
        </div>
      </div>
    </div>

    <p v-if="message" class="pharm-msg">{{ message }}</p>

    <h2 class="pharm-section">My prescriptions</h2>
    <div v-if="prescriptions.length" class="pharm-list">
      <div v-for="p in prescriptions" :key="p.id" class="doc-card pharm-card">
        <div>
          <div class="pharm-head">
            <span class="pharm-no">#{{ p.id }}</span>
            <span :class="['pharm-status', p.saving || p.status === 'ISSUED' ? 'issued' : 'ordered']">{{ p.saving ? 'SAVING…' : p.status }}</span>
          </div>
          <div class="pharm-title">{{ p.doctorName || 'Clinic doctor' }}</div>
          <div class="pharm-items">
            <span v-for="i in p.items" :key="i.id">
              {{ i.medicineName }} ×{{ i.quantity }}<template v-if="i.dosage"> · {{ i.dosage }}</template>
            </span>
          </div>
        </div>
        <button v-if="p.status === 'ISSUED'" class="pharm-btn" :disabled="orderingId === p.id" @click="order(p)">{{ orderingId === p.id ? 'Ordering…' : 'Order for pickup' }}</button>
        <span v-else class="pharm-note">Order placed — pay at the counter</span>
      </div>
    </div>
    <div v-else class="empty-card">No prescriptions yet. Your doctor will add one after your visit.</div>

    <h2 class="pharm-section" style="margin-top: 26px;">My orders</h2>
    <div v-if="orders.length" class="pharm-list">
      <div v-for="o in orders" :key="o.id" class="doc-card pharm-card">
        <div>
          <div class="pharm-head">
            <span class="pharm-no">{{ o.orderNo }}</span>
            <span :class="['pharm-status', o.status === 'CANCELLED' ? 'cancelled' : 'ordered']">{{ o.saving ? 'SAVING…' : o.status }}</span>
          </div>
          <div class="pharm-title">
            <template v-if="o.saving">Saving order…</template>
            <template v-else>¥{{ o.totalAmount }} · {{ o.pickupType }}</template>
          </div>
          <div class="pharm-items">
            <span v-for="(i, idx) in o.items" :key="i.id ?? idx">{{ i.medicineName }} ×{{ i.quantity }}</span>
          </div>
        </div>
        <span class="pharm-note">{{ o.createTime }}</span>
      </div>
    </div>
    <div v-else class="empty-card">No pharmacy orders yet.</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  patient: { type: Object, default: null },
  token: { type: String, default: '' }
})

const BASE = 'http://localhost:7000'
const prescriptions = ref([])
const orders = ref([])
const message = ref('')
const orderingId = ref(null)

async function api(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${props.token}`,
      ...(options.headers || {})
    }
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`)
  if (data.code && data.code !== 200) throw new Error(data.message || 'Request failed')
  return data.data
}

async function loadAll() {
  if (!props.patient) return
  message.value = ''
  try {
    const [pres, ords] = await Promise.all([
      api(`/pharmacy/prescriptions/${props.patient.id}`),
      api(`/pharmacy/orders/${props.patient.id}`)
    ])
    prescriptions.value = pres || []
    orders.value = ords || []
  } catch (e) {
    message.value = e.message
  }
}

async function order(prescription) {
  if (orderingId.value) return
  const previousStatus = prescription.status
  const tempId = 'temp-' + Date.now()
  const optimistic = {
    id: tempId,
    saving: true,
    status: 'PLACED',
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

onMounted(loadAll)
</script>

<style scoped>
.pharm-msg {
  padding: 12px 16px;
  border-radius: 14px;
  background: rgba(24, 22, 20, 0.72);
  border: 1px solid rgba(251, 191, 36, 0.35);
  color: #fdba74;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 18px;
}
.pharm-section { font-size: 22px; letter-spacing: -0.02em; margin: 0 0 14px; }
.pharm-list { display: grid; gap: 14px; }
.pharm-card { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 14px; }
.pharm-head { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.pharm-no {
  font-size: 12px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.22);
}
.pharm-status { font-size: 11px; font-weight: 700; padding: 3px 10px; border-radius: 999px; }
.pharm-status.issued { background: #ecfdf5; color: #059669; }
.pharm-status.ordered { background: #e0e7ff; color: #3730a3; }
.pharm-status.cancelled { background: #fef2f2; color: #dc2626; }
.pharm-title { font-size: 17px; font-weight: 600; }
.pharm-items { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.pharm-items span {
  font-size: 12px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.16);
}
.pharm-btn {
  padding: 10px 18px;
  border-radius: 999px;
  border: none;
  background: #e86c2c;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}
.pharm-btn:hover { background: #d45d20; transform: translateY(-1px); }
.pharm-note { font-size: 12px; color: rgba(255,255,255,0.65); }
</style>
