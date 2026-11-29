import { ref } from 'vue'

export const lang = ref(localStorage.getItem('n4_admin_lang') || 'en')

const dict = {
  'N4 Admin Console': 'N4 管理控制台',
  'All Bookings': '全部预约',
  'Specialists': '专家管理',
  'Governance Suite': '治理套件',
  'Logout': '退出登录',
  'Patient Portal ↗': '患者门户 ↗',

  'N4 Clinic Operations': 'N4 诊所运营',
  'Clinic Operations,': '诊所运营，',
  'centralized control.': '集中管控。',
  'Manage all patient appointments, doctor quotas, and live Spring Cloud Alibaba governance rules from one dedicated admin console.':
    '在一个专用管理控制台中，管理所有患者预约、医生号源以及 Spring Cloud Alibaba 实时治理规则。',
  'Restricted Access': '受限访问',
  'Sign in as Clinic Admin': '以诊所管理员身份登录',
  'Admin Username': '管理员用户名',
  'Password': '密码',
  'Admin username': '管理员用户名',
  'Enter Console': '进入控制台',
  'Verifying...': '验证中...',
  'Admin access only. Patients must use port 5173.': '仅限管理员访问。患者请使用 5173 端口。',
  'Invalid credentials': '用户名或密码错误',

  'Live Clinic Feed · TiDB Cloud': '诊所实时数据 · TiDB Cloud',
  'All Patient': '所有患者',
  'Appointments.': '预约。',
  'Total Records': '记录总数',
  'Active Booked': '有效预约',
  'Refresh Feed': '刷新数据',
  'Force Cancel': '强制取消',
  'No appointments in TiDB Cloud yet.': 'TiDB Cloud 中暂无预约。',

  'Specialist Schedules': '专家排班',
  'Refresh': '刷新',
  'Doctor Name': '医生姓名',
  'Department': '科室',
  'Date': '日期',
  'Time Slot': '时间段',
  'Slots': '号源数',
  'Fee (¥)': '挂号费 (¥)',
  '+ Add Doctor': '+ 添加医生',

  'Spring Cloud Alibaba Live Tests': 'Spring Cloud Alibaba 实时测试',
  'Governance & Resilience Suite': '治理与弹性套件',
  'Verify Gateway, LoadBalancer, Sentinel Rate Limiter (429), Sentinel Fallback (503), and Nacos Config.':
    '验证网关、负载均衡、Sentinel 限流 (429)、Sentinel 降级 (503) 以及 Nacos 配置。',
  '1. LoadBalancer': '1. 负载均衡',
  'Alternate 8071 / 8072': '在 8071 / 8072 间轮询',
  '2. Sentinel Burst (429)': '2. Sentinel 突发限流 (429)',
  'Send 4 rapid calls (limit 2/s)': '快速发送 4 次请求（限制 2 次/秒）',
  '3. Sentinel Fallback': '3. Sentinel 降级',
  'Trigger 503 degrade': '触发 503 降级',
  '4. Nacos Config': '4. Nacos 配置',
  'Read @RefreshScope state': '读取 @RefreshScope 状态',
  '5. Gateway Auth': '5. 网关鉴权',
  'Verify 401 without JWT': '验证无 JWT 时的 401',
  'Click any card above to run a live governance test...': '点击上方任意卡片以运行实时治理测试...',

  'Cardiology': '心内科',
  'Dermatology': '皮肤科',
  'Pediatrics': '儿科',
  'Neurology': '神经内科',
  'Orthopedics': '骨科',
  'Ophthalmology': '眼科',
  'General Medicine': '全科',
  'Dentistry': '口腔科',
  'ENT': '耳鼻喉科',
  'Gynecology': '妇科',
  'Urology': '泌尿科',
  'Psychiatry': '精神科',
  'Endocrinology': '内分泌科',
  'Gastroenterology': '消化内科',
  'Oncology': '肿瘤科',
  'Radiology': '放射科',

  'Fee: ¥': '费用：¥',
  'Patient:': '患者：',
  'Slots:': '号源：',
  'BOOKED': '已预约',
  'CANCELLED': '已取消'
}

const patterns = [
  [/^Network error: (.+)$/, '网络错误：$1'],
  [/^Added (.+)!$/, '已添加 $1！'],
  [/^LoadBalancer → service-patient port (.+)$/, '负载均衡 → service-patient 端口 $1'],
  [/^Sentinel Burst #(\d+) → code (\d+): (.+)$/, 'Sentinel 突发限流 #$1 → 状态码 $2：$3'],
  [/^Sentinel Fallback → code (\d+): (.+)$/, 'Sentinel 降级 → 状态码 $1：$2'],
  [/^Nacos Config → open=(.+), notice="(.*)"$/, 'Nacos 配置 → 开放=$1，公告="$2"'],
  [/^Gateway \(no JWT\) → HTTP (\d+): (.+)$/, '网关（无 JWT）→ HTTP $1：$2']
]

const messages = {
  'Unauthorized: please log in first': '未授权：请先登录',
  'Circuit breaker fallback triggered!': '熔断降级已触发！',
  'Too many booking requests! Blocked by Sentinel rate limiter.': '预约请求过多！已被 Sentinel 限流。',
  'Booking service temporarily unavailable': '预约服务暂时不可用',
  'No available slots for this schedule': '该排班已无可用号源',
  'Booking is currently paused by clinic admin (Nacos Config)': '诊所管理员已暂停预约（Nacos 配置）',
  'You already have an active booking for this schedule': '您已预约该排班，请勿重复预约',
  'Patient not found': '未找到患者',
  'Appointment not found': '未找到预约',
  'Only BOOKED appointments can be cancelled': '只有“已预约”状态可以取消',
  'Username already exists': '用户名已存在',
  'Clinic booking is open.': '诊所预约已开放。'
}

const inlineKeys = [
  'Fee: ¥',
  'Patient:',
  'Slots:',
  'Cardiology',
  'Dermatology',
  'Pediatrics',
  'Neurology',
  'Orthopedics',
  'Ophthalmology',
  'General Medicine',
  'Dentistry',
  'Gynecology',
  'Urology',
  'Psychiatry',
  'Endocrinology',
  'Gastroenterology',
  'Oncology',
  'Radiology',
  ...Object.keys(messages)
].sort((a, b) => b.length - a.length)

const nodeState = new WeakMap()
const placeholderState = new WeakMap()
let observer = null
let observedRoot = null

function applyInline(text) {
  let out = text
  for (const fragment of inlineKeys) {
    if (!out.includes(fragment)) continue
    out = out.split(fragment).join(messages[fragment] || dict[fragment])
  }
  return out
}

function translateLine(text) {
  const key = text.trim()
  if (!key) return text

  const exact = dict[key]
  if (exact) return applyInline(text.replace(key, () => exact))

  for (const [re, replacement] of patterns) {
    if (re.test(key)) return applyInline(text.replace(key, () => key.replace(re, replacement)))
  }
  return applyInline(text)
}

function translateText(text) {
  if (!text.includes('\n')) return translateLine(text)
  return text
    .split('\n')
    .map((line) => {
      const m = line.match(/^(\s*)(\[[^\]]*\]\s*)?(.*)$/)
      return m[1] + (m[2] || '') + translateLine(m[3])
    })
    .join('\n')
}

export function words(phrase) {
  const value = lang.value === 'zh' ? dict[phrase] || phrase : phrase
  return value.split(' ')
}

function translateTree(root) {
  const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT)
  let node
  while ((node = walker.nextNode())) {
    const parent = node.parentElement
    if (!parent) continue
    const tag = parent.tagName
    if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'NOSCRIPT') continue

    let state = nodeState.get(node)
    if (!state) {
      state = { orig: node.nodeValue, applied: node.nodeValue }
      nodeState.set(node, state)
    } else if (node.nodeValue !== state.applied) {
      state.orig = node.nodeValue
      state.applied = node.nodeValue
    }

    const next = lang.value === 'zh' ? translateText(state.orig) : state.orig
    if (next !== node.nodeValue) node.nodeValue = next
    state.applied = next
  }

  root.querySelectorAll('input[placeholder], textarea[placeholder]').forEach((el) => {
    let state = placeholderState.get(el)
    if (!state) {
      state = { orig: el.placeholder, applied: el.placeholder }
      placeholderState.set(el, state)
    } else if (el.placeholder !== state.applied) {
      state.orig = el.placeholder
      state.applied = el.placeholder
    }
    const next = lang.value === 'zh' ? translateText(state.orig) : state.orig
    if (el.placeholder !== next) el.placeholder = next
    state.applied = next
  })
}

export function applyTranslation(root = document.getElementById('app')) {
  if (!root) return
  if (document.documentElement) {
    document.documentElement.lang = lang.value === 'zh' ? 'zh-CN' : 'en'
  }
  const wasObserving = observer !== null
  if (wasObserving) observer.disconnect()
  try {
    translateTree(root)
  } finally {
    if (wasObserving) {
      observer.takeRecords()
      observer.observe(observedRoot, { childList: true, subtree: true, characterData: true })
    }
  }
}

export function toggleLang() {
  lang.value = lang.value === 'en' ? 'zh' : 'en'
  localStorage.setItem('n4_admin_lang', lang.value)
  applyTranslation(document.getElementById('app'))
}

export function initI18n() {
  const root = document.getElementById('app')
  if (!root) return
  if (observer) {
    observer.disconnect()
    observer = null
  }
  applyTranslation(root)
  observedRoot = root
  observer = new MutationObserver(() => {
    applyTranslation(root)
  })
  observer.observe(root, { childList: true, subtree: true, characterData: true })
}
