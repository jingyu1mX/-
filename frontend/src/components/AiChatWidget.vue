<template>
  <div class="ai-chat-wrap">
    <!-- 悬浮按钮 -->
    <div class="ai-fab" :class="{ open: open }" @click="toggle">
      <span v-if="!open" class="fab-icon">🤖</span>
      <span v-else class="fab-icon">✕</span>
    </div>

    <!-- 聊天弹框 -->
    <div v-if="open" class="ai-panel">
      <div class="ai-header">
        <div class="ai-title">🤖 露营地智能客服</div>
        <div class="ai-sub">有什么可以帮你的？</div>
      </div>

      <!-- 未登录提示 -->
      <div v-if="!loggedIn" class="ai-login-required">
        <p>请先登录后使用智能客服</p>
        <el-button type="primary" size="small" @click="goLogin">前往登录</el-button>
      </div>

      <!-- 已登录：左侧会话 + 右侧对话 -->
      <template v-else>
        <div class="ai-body">
          <!-- 左侧会话列表 -->
          <aside class="ai-sessions">
            <div class="ai-session-new" @click="newSession">
              <span>＋ 新对话</span>
            </div>
            <div class="ai-session-list">
              <div
                v-for="s in sessions"
                :key="s.id"
                class="ai-session-item"
                :class="{ active: s.id === currentSessionId }"
                @click="selectSession(s.id)"
              >
                <div class="ai-session-title">{{ s.title }}</div>
                <div class="ai-session-preview">{{ s.lastMessage || '' }}</div>
                <div class="ai-session-del" @click.stop="confirmDelete(s.id)">🗑</div>
              </div>
              <div v-if="sessions.length === 0" class="ai-session-empty">
                暂无对话记录，开始聊点什么吧～
              </div>
            </div>
          </aside>

          <!-- 右侧对话区 -->
          <main class="ai-messages" ref="messagesEl">
            <div
              v-for="m in messages"
              :key="m.id"
              class="ai-msg"
              :class="m.role"
            >
              <div class="ai-msg-bubble">
                <div class="ai-role-tag">{{ m.role === 'assistant' ? '🤖 小助手' : '🙂 你' }}</div>
                <div class="ai-msg-content">{{ m.content }}</div>
              </div>
            </div>
            <div v-if="loading" class="ai-msg assistant">
              <div class="ai-msg-bubble">
                <div class="ai-role-tag">🤖 小助手</div>
                <div class="ai-typing">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
            <div v-if="messages.length === 0 && !loading" class="ai-msg-empty">
              <p>👋 嗨，我是小助手，可以帮你：</p>
              <div class="ai-quick-grid">
                <div class="ai-quick-btn" @click="sendQuick('查看我的个人信息')">👤 查看我的个人信息</div>
                <div class="ai-quick-btn" @click="sendQuick('查看我的订单')">📋 查看我的订单</div>
                <div class="ai-quick-btn" @click="sendQuick('帮我推荐几个浙江地区的森林营地')">🌲 推荐浙江森林营地</div>
                <div class="ai-quick-btn" @click="sendQuick('推荐一个价位 300 左右的亲子营地')">👨‍👩‍👧 300 元亲子营地</div>
              </div>
            </div>
          </main>
        </div>

        <!-- 底部输入区 -->
        <div class="ai-input-area">
          <el-input
            v-model="input"
            type="textarea"
            :autosize="{ minRows: 1, maxRows: 3 }"
            :disabled="loading"
            placeholder="输入你的问题…（Enter 发送，Shift+Enter 换行）"
            resize="none"
            @keydown.enter.exact.prevent="submit"
          />
          <el-button type="primary" :loading="loading" @click="submit">发送</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { aiChat } from '../api/ai'

const router = useRouter()
const userStore = useUserStore()

const open = ref(false)
const input = ref('')
const loading = ref(false)
const sessions = ref([])
const currentSessionId = ref(null)
const messages = ref([])
const messagesEl = ref(null)

const loggedIn = computed(() => !!userStore.token)

watch(open, (v) => {
  if (v && loggedIn.value) {
    loadSessions()
    if (!currentSessionId.value) newSession()
    else loadMessages(currentSessionId.value)
  }
})

function toggle() { open.value = !open.value }
function goLogin() { open.value = false; router.push('/login') }

async function loadSessions() {
  try {
    const r = await aiChat.listSessions()
    sessions.value = r.data || []
  } catch {}
}

async function newSession() {
  try {
    const r = await aiChat.createSession()
    currentSessionId.value = r.data.id
    messages.value = []
    await loadSessions()
  } catch (e) {
    ElMessage.error('新建会话失败')
  }
}

async function selectSession(id) {
  currentSessionId.value = id
  await loadMessages(id)
}

async function loadMessages(id) {
  try {
    const r = await aiChat.listMessages(id)
    // 后端包含 system 消息，前端只显示 user + assistant
    messages.value = (r.data || []).filter((m) => m.role !== 'system')
    scrollBottom()
  } catch {}
}

async function confirmDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除该对话？', '提示', { type: 'warning' })
    await aiChat.deleteSession(id)
    await loadSessions()
    if (currentSessionId.value === id) {
      await newSession()
    }
  } catch {}
}

function sendQuick(text) {
  if (loading.value) return
  input.value = text
  submit()
}

async function submit() {
  const text = input.value.trim()
  if (!text || loading.value) return
  input.value = ''
  loading.value = true

  // 先把用户消息立即显示出来（乐观更新）
  messages.value.push({ role: 'user', content: text, id: Date.now() })
  scrollBottom()

  try {
    const r = await aiChat.send(currentSessionId.value, text)
    const data = JSON.parse(r.data)
    currentSessionId.value = data.sessionId
    // 重新拉完整历史，保证顺序正确
    await loadMessages(data.sessionId)
    await loadSessions()
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '抱歉，请求失败了，请稍后再试。', id: Date.now() + 1 })
  } finally {
    loading.value = false
    scrollBottom()
  }
}

function scrollBottom() {
  nextTick(() => {
    if (messagesEl.value) {
      messagesEl.value.scrollTop = messagesEl.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.ai-chat-wrap {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 2000;
  font-family: "PingFang SC", system-ui, sans-serif;
}

/* 悬浮按钮 */
.ai-fab {
  width: 54px;
  height: 54px;
  border-radius: 50%;
  background: #5B8C5A;
  color: #fff;
  box-shadow: 0 6px 20px rgba(91, 140, 90, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s;
}
.ai-fab:hover { transform: scale(1.08); }
.ai-fab.open { background: #3d5e3c; }
.fab-icon { font-size: 24px; }

/* 弹框 */
.ai-panel {
  position: absolute;
  right: 0;
  bottom: 64px;
  width: 480px;
  height: 620px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 12px 40px rgba(0,0,0,0.18);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: aiIn 0.2s ease-out;
}
@keyframes aiIn {
  from { opacity: 0; transform: translateY(12px) scale(0.96); }
  to   { opacity: 1; transform: translateY(0)    scale(1); }
}

.ai-header {
  padding: 14px 18px;
  background: linear-gradient(135deg, #5B8C5A, #7FA87A);
  color: #fff;
}
.ai-title { font-size: 16px; font-weight: 600; }
.ai-sub { font-size: 12px; opacity: 0.85; margin-top: 3px; }

/* 登录拦截 */
.ai-login-required {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #666;
}

/* 主体 */
.ai-body { flex: 1; display: flex; overflow: hidden; }

/* 会话侧栏 */
.ai-sessions {
  width: 160px;
  background: #f6f8f6;
  border-right: 1px solid #e6ebe6;
  display: flex;
  flex-direction: column;
}
.ai-session-new {
  padding: 12px 14px;
  color: #5B8C5A;
  font-size: 13px;
  cursor: pointer;
  border-bottom: 1px solid #e6ebe6;
  font-weight: 500;
}
.ai-session-new:hover { background: #ecf4ec; }
.ai-session-list { flex: 1; overflow-y: auto; padding: 6px; }
.ai-session-item {
  padding: 10px;
  border-radius: 8px;
  margin-bottom: 4px;
  cursor: pointer;
  position: relative;
}
.ai-session-item:hover { background: #e6ebe6; }
.ai-session-item.active { background: #dfeedd; }
.ai-session-title { font-size: 13px; font-weight: 500; color: #2F3E2E; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; padding-right: 20px; }
.ai-session-preview { font-size: 11px; color: #888; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-top: 2px; }
.ai-session-del {
  position: absolute;
  top: 8px; right: 8px;
  opacity: 0;
  font-size: 11px;
  transition: opacity 0.15s;
}
.ai-session-item:hover .ai-session-del { opacity: 0.6; }
.ai-session-del:hover { opacity: 1 !important; }
.ai-session-empty { font-size: 12px; color: #999; padding: 20px 10px; text-align: center; }

/* 对话区 */
.ai-messages {
  flex: 1;
  overflow-y: auto;
  padding: 14px 16px;
  background: #fbfdfb;
}
.ai-msg { margin-bottom: 12px; }
.ai-msg.user { display: flex; justify-content: flex-end; }
.ai-msg-bubble {
  max-width: 85%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
.ai-msg.assistant .ai-msg-bubble { background: #fff; border: 1px solid #e6ebe6; border-top-left-radius: 4px; }
.ai-msg.user .ai-msg-bubble { background: #5B8C5A; color: #fff; border-top-right-radius: 4px; }
.ai-role-tag { font-size: 11px; color: #999; margin-bottom: 4px; }
.ai-msg.user .ai-role-tag { text-align: right; color: rgba(255,255,255,0.8); }

/* 打字指示器 */
.ai-typing { display: inline-flex; gap: 4px; }
.ai-typing span {
  width: 6px; height: 6px; border-radius: 50%;
  background: #b8c6b6;
  animation: aiBlink 1.2s infinite;
}
.ai-typing span:nth-child(2) { animation-delay: 0.2s; }
.ai-typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes aiBlink {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

/* 空态快捷按钮 */
.ai-msg-empty { padding: 20px 10px; }
.ai-msg-empty p { color: #666; font-size: 13px; margin-bottom: 14px; }
.ai-quick-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.ai-quick-btn {
  padding: 10px 12px;
  font-size: 12px;
  border: 1px solid #cfe2cc;
  background: #f2faf1;
  color: #3d5e3c;
  border-radius: 8px;
  cursor: pointer;
  text-align: center;
  transition: background 0.15s;
}
.ai-quick-btn:hover { background: #e4f4e1; }

/* 底部输入区 */
.ai-input-area {
  display: flex;
  gap: 10px;
  padding: 12px 14px;
  border-top: 1px solid #e6ebe6;
  background: #fff;
}
.ai-input-area .el-input { flex: 1; }
</style>
