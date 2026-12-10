<template>
  <div class="auth-bento">
    <div class="auth-hero" ref="heroRef" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
      <div class="hero-content">
        <div class="auth-badge parallax-soft" :style="softStyle">N4 Clinic Appointment System</div>
        <div class="parallax-main" :style="mainStyle">
          <h1 class="auth-hero-title">
            <span v-for="(w,i) in words('Find a doctor.')" :key="'lt1'+i" class="hover-word">{{ w }}</span><br />
            <span><span v-for="(w,i) in words('Book a time.')" :key="'lt2'+i" class="hover-word">{{ w }}</span></span>
          </h1>
          <p class="auth-hero-sub">
            Search by department, pick an open slot, and get a printable confirmation.
          </p>
        </div>
        <div class="auth-glass-stats parallax-deep" :style="deepStyle">
          <div class="auth-stat">
            <b>10</b>
            <span>Doctors Available</span>
          </div>
          <div class="auth-stat">
            <b>TiDB</b>
            <span>Cloud Database</span>
          </div>
        </div>
      </div>
    </div>

    <div class="auth-form-card">
      <div class="auth-badge-dark">{{ isRegister ? 'New Patient' : 'Welcome Back' }}</div>
      <h2 class="auth-form-title">{{ isRegister ? 'Create your account' : 'Sign in to N4 Clinic' }}</h2>

      <form v-if="!isRegister" @submit.prevent="login" class="auth-form">
        <div class="field">
          <label>Username</label>
          <input v-model="username" placeholder="Enter your username" required />
        </div>
        <div class="field">
          <label>Password</label>
          <PasswordField v-model="password" placeholder="Enter your password" autocomplete="current-password" required />
        </div>
        <button :disabled="loading" type="submit" class="btn-orange btn-block">
          {{ loading ? 'Signing in...' : 'Sign In' }}
        </button>
      </form>

      <form v-else @submit.prevent="register" class="auth-form">
        <div class="field">
          <label>Full Name</label>
          <input v-model="reg.name" placeholder="e.g. Sara Ali" required />
        </div>
        <div class="field">
          <label>Username</label>
          <input v-model="reg.username" placeholder="Choose a username" required />
        </div>
        <div class="field">
          <label>Password</label>
          <PasswordField v-model="reg.password" placeholder="Create a password" autocomplete="new-password" required />
          <div class="pw-meter">
            <div class="pw-bars">
              <span v-for="n in 5" :key="n" :class="{ on: passwordScore >= n, strong: passwordStrong }"></span>
            </div>
            <ul class="pw-rules">
              <li v-for="rule in passwordRules" :key="rule.key" :class="{ ok: rule.ok }">
                <span class="tick">{{ rule.ok ? '✓' : '•' }}</span>{{ rule.label }}
              </li>
            </ul>
          </div>
        </div>
        <div style="display:flex;gap:12px;">
          <div class="field" style="flex:2;">
            <label>Phone (10 digits)</label>
            <input v-model="reg.phone" @input="reg.phone = reg.phone.replace(/\D/g, '').slice(0, 10)" inputmode="numeric" required maxlength="10" pattern="\d{10}" placeholder="9876543210" />
          </div>
          <div class="field" style="flex:1;">
            <label>Age</label>
            <input v-model.number="reg.age" type="number" min="1" max="120" required />
          </div>
        </div>
        <button :disabled="loading || !passwordStrong" type="submit" class="btn-orange btn-block">
          {{ loading ? 'Creating account...' : 'Create Account' }}
        </button>
      </form>

      <p v-if="msg" :class="['auth-msg', isError ? 'err' : 'ok']">{{ msg }}</p>
      <div class="auth-switch">
        <a href="#" @click.prevent="isRegister = !isRegister; msg = ''">
          {{ isRegister ? 'Already have an account? Sign in' : 'New patient? Create an account' }}
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { words } from '../i18n'
import PasswordField from '../../../shared/PasswordField.vue'
import { API_BASE } from '../../../shared/api.js'

const emit = defineEmits(['logged-in'])
const isRegister = ref(false)
const username = ref('')
const password = ref('')
const reg = reactive({ name: '', username: '', password: '', phone: '', age: 25 })
const loading = ref(false)
const msg = ref('')
const isError = ref(false)

const passwordRules = computed(() => {
  const pw = reg.password || ''
  return [
    { key: 'len', ok: pw.length >= 8, label: 'At least 8 characters' },
    { key: 'upper', ok: /[A-Z]/.test(pw), label: 'One uppercase letter' },
    { key: 'lower', ok: /[a-z]/.test(pw), label: 'One lowercase letter' },
    { key: 'number', ok: /[0-9]/.test(pw), label: 'One number' },
    { key: 'special', ok: /[^A-Za-z0-9\s]/.test(pw), label: 'One special character (@ # $ !)' }
  ]
})
const passwordScore = computed(() => passwordRules.value.filter(rule => rule.ok).length)
const passwordStrong = computed(() => passwordScore.value === passwordRules.value.length)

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

async function login() {
  loading.value = true; msg.value = ''
  try {
    const res = await fetch(`${API_BASE}/patient/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value })
    })
    const data = await res.json()
    if (data.code === 200) {
      if (data.data?.patient?.role === 'DOCTOR') {
        msg.value = 'Doctors sign in at the doctor portal (port 5175).'
        isError.value = true
        return
      }
      emit('logged-in', data.data)
    } else {
      msg.value = data.message || 'Invalid credentials'
      isError.value = true
    }
  } catch (e) {
    msg.value = 'Network error: ' + e.message; isError.value = true
  } finally { loading.value = false }
}

async function register() {
  if (!passwordStrong.value) {
    msg.value = 'Choose a stronger password: 8+ characters with uppercase, lowercase, a number and a symbol.'
    isError.value = true
    return
  }
  if (!/^\d{10}$/.test(reg.phone)) {
    msg.value = 'Phone number must be exactly 10 digits.'; isError.value = true; return
  }
  loading.value = true; msg.value = ''
  try {
    const res = await fetch(`${API_BASE}/patient/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(reg)
    })
    const data = await res.json()
    if (data.code === 200) {
      msg.value = 'Account created. Sign in to continue.'; isError.value = false
      username.value = reg.username; isRegister.value = false
    } else {
      msg.value = data.message || 'Registration failed'; isError.value = true
    }
  } catch (e) {
    msg.value = 'Network error: ' + e.message; isError.value = true
  } finally { loading.value = false }
}
</script>
