<template>
  <div class="ai-chat">
      <section v-if="open" class="chat-panel" aria-label="DeepSeek AI chat">
        <header class="chat-head">
          <span class="chat-avatar">
            <svg viewBox="0 0 64 64" fill="none" aria-hidden="true">
              <ellipse cx="27" cy="37" rx="17" ry="11" fill="#fff"/>
              <path d="M42 30l12-7v15l-12-7z" fill="#fff"/>
              <path d="M26 27c1-5 4-8 8-8-2 3-2 6-1 8z" fill="#fff"/>
              <circle cx="18" cy="35" r="2.4" fill="#3b5bff"/>
              <path d="M12 42c5 3 10 4 15 4" stroke="#3b5bff" stroke-opacity=".25" stroke-width="2" stroke-linecap="round"/>
              <circle cx="20" cy="18" r="2" fill="#fff" opacity=".9"/>
              <circle cx="25" cy="13" r="1.4" fill="#fff" opacity=".75"/>
            </svg>
          </span>
          <span class="chat-title">
            <b>DeepSeek AI</b>
            <small><i class="online"></i> Online</small>
          </span>
          <button class="chat-clear" @click="clearChat">Clear</button>
          <button class="chat-close" @click="open = false" aria-label="Close chat">×</button>
        </header>

        <div ref="logEl" class="chat-log">
          <div v-if="!messages.length" class="chat-empty">
            <span class="empty-avatar">
              <svg viewBox="0 0 64 64" fill="none" aria-hidden="true">
                <ellipse cx="27" cy="37" rx="17" ry="11" fill="#fff"/>
                <path d="M42 30l12-7v15l-12-7z" fill="#fff"/>
                <path d="M26 27c1-5 4-8 8-8-2 3-2 6-1 8z" fill="#fff"/>
                <circle cx="18" cy="35" r="2.4" fill="#3b5bff"/>
                <path d="M12 42c5 3 10 4 15 4" stroke="#3b5bff" stroke-opacity=".25" stroke-width="2" stroke-linecap="round"/>
                <circle cx="20" cy="18" r="2" fill="#fff" opacity=".9"/>
                <circle cx="25" cy="13" r="1.4" fill="#fff" opacity=".75"/>
              </svg>
            </span>
            <p>Describe your symptoms and I will suggest a department.</p>
          </div>

          <div v-for="(m, i) in messages" :key="i" :class="['bubble', m.role, { error: m.error }]">
            <div class="bubble-text">{{ m.text }}</div>
            <span v-if="m.source" class="bubble-source">{{ m.source }}</span>
          </div>
          <div v-if="sending" class="bubble ai typing"><span></span><span></span><span></span></div>
        </div>

        <form class="chat-input" @submit.prevent="sendMessage">
          <input v-model="draft" aria-label="Describe your symptoms" placeholder="Describe your symptoms..." :disabled="sending" />
          <button type="submit" :disabled="sending || !draft.trim()" aria-label="Send">→</button>
        </form>
      </section>

    <button class="chat-fab" :class="{ active: open }" @click="open = !open" :aria-label="open ? 'Close chat' : 'Open DeepSeek AI chat'" title="DeepSeek AI">
      <span class="fab-whale">
        <svg viewBox="0 0 64 64" fill="none" aria-hidden="true">
          <ellipse cx="27" cy="37" rx="17" ry="11" fill="#fff"/>
          <path d="M42 30l12-7v15l-12-7z" fill="#fff"/>
          <path d="M26 27c1-5 4-8 8-8-2 3-2 6-1 8z" fill="#fff"/>
          <circle cx="18" cy="35" r="2.4" fill="#18181b"/>
          <path d="M12 42c5 3 10 4 15 4" stroke="#18181b" stroke-opacity=".25" stroke-width="2" stroke-linecap="round"/>
          <circle cx="20" cy="18" r="2" fill="#fff" opacity=".9"/>
          <circle cx="25" cy="13" r="1.4" fill="#fff" opacity=".75"/>
        </svg>
      </span>
      <i class="fab-dot"></i>
    </button>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, onMounted } from 'vue'
import { lang } from '../i18n'
import { API_BASE } from '../../../shared/api.js'

const props = defineProps({
  token: { type: String, default: '' }
})
const STORAGE_KEY = 'n4_ai_chat_v1'

const open = ref(false)
const draft = ref('')
const sending = ref(false)
const messages = ref(load())
const logEl = ref(null)

function clean(text) {
  return String(text)
    .replace(/\*\*(.*?)\*\*/g, '$1')
    .replace(/\*(.*?)\*/g, '$1')
    .replace(/\s*DeepSeek AI\s*$/i, '')
    .trim()
}

function load() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    const parsed = raw ? JSON.parse(raw) : []
    return Array.isArray(parsed)
      ? parsed.slice(-40).map(m => (m.role === 'ai' ? { ...m, text: clean(m.text) } : m))
      : []
  } catch {
    return []
  }
}

watch(messages, (value) => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(value.slice(-40)))
  } catch {
    /* storage can be disabled; the chat still works for this session */
  }
}, { deep: true })

function clearChat() {
  messages.value = []
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch {
    /* ignore */
  }
}

async function scrollToEnd() {
  await nextTick()
  if (logEl.value) logEl.value.scrollTop = logEl.value.scrollHeight
}

watch(open, (isOpen) => { if (isOpen) scrollToEnd() })
watch(sending, () => scrollToEnd())

async function sendMessage() {
  const text = draft.value.trim()
  if (!text || sending.value) return

  messages.value.push({ role: 'user', text })
  draft.value = ''
  sending.value = true
  scrollToEnd()

  try {
    const res = await fetch(`${API_BASE}/appointment/ai/recommend`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${props.token}`
      },
      body: JSON.stringify({ symptoms: text, lang: lang.value })
    })
    const data = await res.json().catch(() => ({}))
    if (data.code === 200 && data.data && data.data.advice) {
      messages.value.push({ role: 'ai', text: clean(data.data.advice), source: data.data.source })
    } else {
      messages.value.push({
        role: 'ai',
        text: data.message || 'The assistant could not answer. Try again in a moment.',
        error: true
      })
    }
  } catch (e) {
    messages.value.push({ role: 'ai', text: 'Network error: ' + e.message, error: true })
  } finally {
    sending.value = false
    scrollToEnd()
  }
}

onMounted(scrollToEnd)
</script>

<style scoped>
.ai-chat {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 14px;
  isolation: isolate;
}

.chat-fab {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.42);
  background: linear-gradient(145deg, #ff8a3d, #e05600);
  box-shadow: 0 16px 38px rgba(212, 93, 32, 0.45), inset 0 1px 0 rgba(255,255,255,0.40);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.2s ease;
}
.chat-fab:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 22px 46px rgba(212, 93, 32, 0.55), inset 0 1px 0 rgba(255,255,255,0.50);
}
.chat-fab.active { transform: scale(0.94); }
.fab-whale {
  width: 38px;
  height: 38px;
  display: block;
  animation: whaleJump 2.8s ease-in-out infinite;
}
.fab-whale svg { width: 100%; height: 100%; display: block; }
.fab-dot {
  position: absolute;
  right: 5px;
  bottom: 6px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #4ade80;
  border: 2px solid #24368f;
  box-shadow: 0 0 8px rgba(74,222,128,0.8);
}
@keyframes whaleJump {
  0%, 58%, 100% { transform: translateY(0) rotate(-3deg); }
  66% { transform: translateY(-6px) rotate(-9deg); }
  74% { transform: translateY(1px) rotate(-1deg); }
}

.chat-panel {
  width: min(380px, calc(100vw - 32px));
  height: min(520px, calc(100vh - 150px));
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 24px;
  background:
    linear-gradient(150deg, rgba(255,255,255,0.10) 0%, rgba(255,255,255,0.03) 55%, rgba(255,255,255,0.01) 100%),
    rgba(12,10,9,0.98);
  border: 1px solid rgba(255,255,255,0.30);
  box-shadow: 0 32px 80px rgba(0,0,0,0.50), inset 0 1px 0 rgba(255,255,255,0.35);
  animation: chatIn 0.18s ease both;
}

.chat-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-bottom: 1px solid rgba(255,255,255,0.12);
}
.chat-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(145deg, #ff8a3d, #e05600);
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.35);
}
.chat-avatar svg { width: 24px; height: 24px; }
.chat-title { display: flex; flex-direction: column; gap: 2px; flex: 1; min-width: 0; }
.chat-title b { font-size: 14px; color: #fff; }
.chat-title small { font-size: 11px; color: rgba(255,255,255,0.65); display: flex; align-items: center; gap: 5px; }
.online { width: 7px; height: 7px; border-radius: 50%; background: #4ade80; box-shadow: 0 0 8px rgba(74,222,128,0.8); }
.chat-clear, .chat-close {
  border: 0;
  background: transparent;
  color: rgba(255,255,255,0.6);
  cursor: pointer;
  font-size: 12px;
  padding: 6px;
  border-radius: 999px;
}
.chat-clear:hover, .chat-close:hover { color: #fff; background: rgba(255,255,255,0.10); }
.chat-close { font-size: 20px; line-height: 1; width: 36px; height: 36px; }

.chat-log {
  flex: 1;
  overflow-y: auto;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  scroll-behavior: smooth;
}
.chat-empty { margin: auto; text-align: center; color: rgba(255,255,255,0.72); font-size: 13px; line-height: 1.5; max-width: 250px; }
.empty-avatar {
  width: 64px;
  height: 64px;
  margin: 0 auto 12px;
  border-radius: 50%;
  background: linear-gradient(145deg, #5b7cff, #2f49d6);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12px 28px rgba(47,73,214,0.40), inset 0 1px 0 rgba(255,255,255,0.40);
}
.empty-avatar svg { width: 40px; height: 40px; }

.bubble {
  max-width: 84%;
  padding: 10px 13px;
  border-radius: 16px;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
  color: #fff;
}
.bubble.ai { align-self: flex-start; background: rgba(255,255,255,0.10); border: 1px solid rgba(255,255,255,0.16); border-bottom-left-radius: 6px; }
.bubble.user { align-self: flex-end; background: linear-gradient(135deg, #ff6a12, #c85a1f); border-bottom-right-radius: 6px; box-shadow: 0 8px 20px rgba(255,106,18,0.25); }
.bubble.error { background: rgba(220,38,38,0.18); border-color: rgba(248,113,113,0.35); color: #fecaca; }
.bubble-source {
  display: inline-block;
  margin-top: 6px;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(91,124,255,0.25);
  color: #c7d2fe;
}
.bubble.typing { display: flex; gap: 5px; align-items: center; padding: 12px 15px; }
.bubble.typing span { width: 7px; height: 7px; border-radius: 50%; background: rgba(255,255,255,0.75); animation: typing 1.2s infinite ease-in-out; }
.bubble.typing span:nth-child(2) { animation-delay: 0.15s; }
.bubble.typing span:nth-child(3) { animation-delay: 0.30s; }
@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.5; }
  30% { transform: translateY(-4px); opacity: 1; }
}

.chat-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid rgba(255,255,255,0.12); }
.chat-input input {
  flex: 1;
  min-width: 0;
  padding: 11px 14px;
  border-radius: 999px;
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.22);
  color: #fff;
  font-size: 13px;
  outline: none;
}
.chat-input input:focus { border-color: rgba(255,255,255,0.45); box-shadow: 0 0 0 3px rgba(255,255,255,0.08); }
.chat-input input::placeholder { color: rgba(255,255,255,0.5); }
.chat-input button {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  border: none;
  background: #ff6a12;
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  flex: 0 0 auto;
}
.chat-input button:hover:not(:disabled) {
  background: #e05600;
  transform: translateY(-1px);
  box-shadow: 0 8px 18px rgba(255, 106, 18, 0.28);
}
.chat-input button:disabled { opacity: 0.45; cursor: default; }

@keyframes chatIn { from { opacity: 0; transform: translateY(10px) scale(0.98); } to { opacity: 1; transform: none; } }

@media (max-width: 560px) {
  .ai-chat { right: 12px; bottom: 12px; left: 12px; align-items: stretch; }
  .chat-panel { width: 100%; height: 68vh; }
  .chat-fab { align-self: flex-end; }
}
</style>
