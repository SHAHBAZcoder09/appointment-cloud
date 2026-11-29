import { ref } from 'vue'

export const lang = ref(localStorage.getItem('n4_lang') || 'en')

const dict = {
  'N4 Clinic': 'N4 诊所',
  'N4 Clinic Appointment System': 'N4 诊所预约系统',
  'Specialists': '专家列表',
  'My Bookings': '我的预约',
  'Governance': '服务治理',
  'Admin Console ↗': '管理后台 ↗',
  'Admin Console': '管理后台',
  'Logout': '退出登录',
  'Sign Out': '退出登录',

  'Welcome Back': '欢迎回来',
  'New Patient': '新患者',
  'Sign in to N4 Clinic': '登录 N4 诊所',
  'Create your account': '创建您的账号',
  'Username': '用户名',
  'Password': '密码',
  'Full Name': '姓名',
  'Age': '年龄',
  'Phone (10 digits)': '手机号（10 位数字）',
  'Enter your username': '请输入用户名',
  'Enter your password': '请输入密码',
  'Choose a username': '请选择用户名',
  'Create a password': '请设置密码',
  'e.g. Sara Ali': '例如：Sara Ali',
  'Sign In': '登录',
  'Signing in...': '正在登录...',
  'Create Account': '创建账号',
  'Creating account...': '正在创建账号...',
  'Already have an account? Sign in': '已有账号？立即登录',
  'New patient? Start your profile': '新患者？立即注册',
  'Personalized care,': '个性化诊疗，',
  'without the wait.': '无需等待。',
  'Book board-certified specialists in seconds. Powered by microservices, live slot validation, and instant confirmation.':
    '几秒钟内即可预约认证专家。由微服务架构、实时号源校验与即时确认提供支持。',
  'Gateway Uptime': '网关在线率',
  '3 Services': '3 大核心服务',
  'Nacos Orchestrated': 'Nacos 服务编排',

  'Board-Certified': '认证',
  'Clinic Specialists.': '专科医生。',
  'Doctors Available': '可预约医生',
  'Open Slots Today': '今日剩余号源',
  'Clinic booking is OPEN!': '诊所预约已开放！',
  'Clinic booking is open.': '诊所预约已开放。',
  'Clinic booking is PAUSED': '诊所预约已暂停',
  'Ask AI': '咨询 AI',
  'Thinking...': '思考中...',
  'Sentinel Fallback': 'Sentinel 降级',
  'All': '全部',
  'Refresh': '刷新',
  '+ Add Doctor': '+ 添加医生',
  'Close': '关闭',
  'Search doctor or specialty...': '搜索医生或科室...',
  'Describe symptoms (e.g. skin rash, chest pain, child fever)...':
    '请描述症状（例如：皮疹、胸痛、儿童发热）...',
  'Doctor Name (e.g. Dr. Ali)': '医生姓名（例如：Dr. Ali）',
  'Department': '科室',
  'Date (2026-11-25)': '日期 (2026-11-25)',
  'Time (09:00-11:00)': '时间 (09:00-11:00)',
  'Slots': '号源数',
  'Fee (¥)': '挂号费 (¥)',
  'Save Schedule': '保存排班',
  'Loading specialists...': '正在加载专家...',
  'Available Quota': '剩余号源',
  'Booking...': '预约中...',
  'Fully Booked': '已满号',
  'Book Appointment': '预约挂号',
  'Failed to add': '添加失败',

  'Patient Records': '患者就诊记录',
  'Your upcoming': '您的待就诊',
  '& past bookings.': '与历史预约记录。',
  'Total Bookings': '预约总数',
  'Active': '有效',
  'Cancelled': '已取消',
  'Active Fees': '有效预约费用',
  'Loading appointments...': '正在加载预约...',
  'BOOKED': '已预约',
  'CANCELLED': '已取消',
  'EXPIRED': '已过期',
  'View Slip': '查看凭证',
  'Cancel': '取消预约',
  'No appointments yet. Visit Specialists to book your first visit.':
    '暂无预约。前往“专家列表”预约您的首次就诊。',
  'N4 CLINIC MEDICAL CENTER': 'N4 诊所医疗中心',
  'OUTPATIENT REGISTRATION RECEIPT': '门诊挂号凭证',
  'NO:': '预约号：',
  'PATIENT': '患者',
  'CONTACT': '联系方式',
  'PHYSICIAN': '医生',
  'DEPT': '科室',
  'VISIT DATE': '就诊日期',
  'TIME': '时间',
  'TOTAL FEE': '总费用',
  '*** PLEASE ARRIVE 10 MINS EARLY ***': '*** 请提前 10 分钟到达 ***',
  'Print Receipt': '打印凭证',
  'Appointment cancelled and quota released.': '预约已取消，号源已释放。',

  'Admin Governance Suite': '管理员治理套件',
  'Built around': '以',
  'reliability & speed.': '可靠与速度为核心。',
  'Trigger live Spring Cloud Alibaba checks directly from the dashboard.':
    '直接从仪表盘触发 Spring Cloud Alibaba 实时检查。',
  'LoadBalancer': '负载均衡',
  'Switch between 8071 & 8072': '在 8071 与 8072 之间切换',
  'Simulate error → 503 degrade': '模拟错误 → 503 降级',
  'Nacos Config': 'Nacos 配置',
  'Read live @RefreshScope state': '读取实时 @RefreshScope 状态',
  'Gateway Auth': '网关鉴权',
  'Verify 401 block without JWT': '验证无 JWT 时的 401 拦截',
  'Select any governance card above to run a live verification...':
    '点击上方任意卡片以运行实时验证...',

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

  '· Fee: ¥': '· 费用：¥',
  'Fee: ¥': '费用：¥',
  'Patient:': '患者：',
  'Slots:': '号源：',
  'DeepSeek AI:': 'DeepSeek AI：'
}

const patterns = [
  [/^Network error: (.+)$/, '网络错误：$1'],
  [/^Failed to load: (.+)$/, '加载失败：$1'],
  [/^Error: (.+)$/, '错误：$1'],
  [/^Added (.+)!$/, '已添加 $1！'],
  [/^Confirmed! Appointment No: (.+)$/, '预约成功！预约号：$1'],
  [/^LoadBalancer → service-patient responded from port (.+)$/, '负载均衡 → service-patient 响应来自端口 $1'],
  [/^Sentinel \(\/degrade\/(.+)\) → code (\d+): (.+)$/, 'Sentinel（/degrade/$1）→ 状态码 $2：$3'],
  [/^Nacos Config → open=(.+), notice="(.*)"$/, 'Nacos 配置 → 开放=$1，公告="$2"'],
  [/^Gateway Auth \(no token\) → HTTP (\d+): (.+)$/, '网关鉴权（无 token）→ HTTP $1：$2']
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
  'Invalid username or password': '用户名或密码错误',
  'Username already exists': '用户名已存在',
  'Username, password, and name are required': '用户名、密码和姓名为必填项',
  'Invalid credentials': '用户名或密码错误',
  'Registration failed': '注册失败',
  'Clinic booking is open.': '诊所预约已开放。'
}

const inlineKeys = [
  '· Fee: ¥',
  'Fee: ¥',
  'Patient:',
  'Slots:',
  'NO:',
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
  localStorage.setItem('n4_lang', lang.value)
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
