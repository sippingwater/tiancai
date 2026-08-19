<template>
  <div class="chat-container">
    <!-- 主聊天区域 -->
    <main class="chat-main">
      <!-- 头部 -->
      <header class="chat-header">
        <div class="header-left">
          <span class="logo-icon">🤖</span>
          <div>
            <h3>智能知识库客服</h3>
            <span class="sub-status">随时为您解答</span>
          </div>
        </div>
        <div class="header-right">
          <span class="status-dot"></span>
          <span class="status-text">在线</span>
        </div>
      </header>

      <!-- 消息列表 -->
      <div class="message-list" ref="messageListRef">
        <div v-for="(msg, index) in messages" :key="index" class="message-wrapper">
          <div class="message" :class="msg.role">
            <div class="avatar" :class="msg.role">
              {{ msg.role === 'user' ? '👤' : '🤖' }}
            </div>
            <div class="bubble" :class="msg.role">
              <div class="content" v-html="formatMessage(msg.content)"></div>
              <span class="time">{{ getCurrentTime() }}</span>
            </div>
          </div>
        </div>
        <!-- 加载中占位 -->
        <div v-if="isLoading" class="message-wrapper">
          <div class="message assistant">
            <div class="avatar assistant">🤖</div>
            <div class="bubble assistant">
              <div class="content typing">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>
        <div ref="bottomRef"></div>
      </div>

      <!-- 输入区 -->
      <div class="input-area">
        <div class="input-wrapper">
          <textarea
            v-model="inputText"
            placeholder="请输入您的问题，按 Enter 发送..."
            rows="1"
            @keydown.ctrl.enter="sendMessage"
            @keydown.enter.prevent="sendMessage"
            @input="autoResize"
            :disabled="isLoading"
            ref="textareaRef"
          />
          <button class="send-btn" @click="sendMessage" :disabled="isLoading || !inputText.trim()">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
              <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z"/>
            </svg>
          </button>
        </div>
        <div class="input-tip">Ctrl + Enter 换行</div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { getToken } from '../utils/auth'

const messages = ref([
  {
    role: 'assistant',
    content: '您好！我是CRM智能助手，请问有什么可以帮您？'
  }
])
const inputText = ref('')
const isLoading = ref(false)
const bottomRef = ref(null)
const textareaRef = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (bottomRef.value) {
    bottomRef.value.scrollIntoView({ behavior: 'smooth' })
  }
}

const formatMessage = (text) => {
  return text.replace(/\n/g, '<br>')
}

const getCurrentTime = () => {
  const now = new Date()
  return now.getHours().toString().padStart(2, '0') + ':' + now.getMinutes().toString().padStart(2, '0')
}

const autoResize = () => {
  if (textareaRef.value) {
    textareaRef.value.style.height = 'auto'
    textareaRef.value.style.height = Math.min(textareaRef.value.scrollHeight, 120) + 'px'
  }
}

const sendMessage = async () => {
  const question = inputText.value.trim()
  if (!question || isLoading.value) return

  messages.value.push({ role: 'user', content: question })
  inputText.value = ''
  if (textareaRef.value) {
    textareaRef.value.style.height = 'auto'
  }
  await scrollToBottom()

  isLoading.value = true
  const aiMsgIndex = messages.value.length
  messages.value.push({ role: 'assistant', content: '' })

  try {
    const response = await fetch(`http://192.168.79.100:8080/api/chat/ask/stream?question=${encodeURIComponent(question)}`, {
      headers: {
        token: getToken()
      }
    })
    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split(/\r?\n/)
      buffer = lines.pop() || ''

      for (const line of lines) {
        let content = line.trim()
        if (content.startsWith('data: ')) {
          content = content.substring(6).trim()
        }
        if (content === '[START]' || content === '[END]') continue
        if (content) {
          const cleaned = content.replace(/data:/gi, '')
          messages.value[aiMsgIndex].content += cleaned
          await scrollToBottom()
        }
      }
    }
  } catch (error) {
    console.error('请求失败:', error)
    messages.value[aiMsgIndex].content = '❌ 请求失败，请稍后重试。'
  } finally {
    isLoading.value = false
    await scrollToBottom()
  }
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.chat-container {
  display: flex;
  height: 100vh;
  background: linear-gradient(135deg, #e8f0fe 0%, #f5f7fa 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', sans-serif;
  padding: 20px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.08), 0 8px 24px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

/* ===== 头部 ===== */
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 28px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.logo-icon {
  font-size: 32px;
  line-height: 1;
  filter: drop-shadow(0 2px 8px rgba(52, 152, 219, 0.2));
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a2332;
  letter-spacing: -0.3px;
}

.sub-status {
  font-size: 12px;
  color: #8899aa;
  display: block;
  margin-top: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(39, 174, 96, 0.08);
  padding: 6px 14px 6px 10px;
  border-radius: 20px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #27ae60;
  animation: pulse-dot 2s infinite;
}

.status-text {
  font-size: 13px;
  color: #27ae60;
  font-weight: 500;
}

@keyframes pulse-dot {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.8); }
}

/* ===== 消息列表 ===== */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px 28px;
  background: transparent;
}

.message-list::-webkit-scrollbar {
  width: 4px;
}

.message-list::-webkit-scrollbar-thumb {
  background: #d0d7e2;
  border-radius: 10px;
}

.message-wrapper {
  margin-bottom: 20px;
}

.message {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  max-width: 85%;
  animation: fadeIn 0.35s ease;
}

.message.user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.message.assistant {
  margin-right: auto;
}

/* ===== 头像 ===== */
.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
  transition: transform 0.2s;
}

.avatar.user {
  background: linear-gradient(135deg, #4f7df3, #6c5ce7);
  color: white;
  box-shadow: 0 4px 12px rgba(79, 125, 243, 0.3);
}

.avatar.assistant {
  background: linear-gradient(135deg, #00b894, #00cec9);
  color: white;
  box-shadow: 0 4px 12px rgba(0, 184, 148, 0.3);
}

.avatar:hover {
  transform: scale(1.05);
}

/* ===== 气泡 ===== */
.bubble {
  padding: 12px 18px;
  border-radius: 16px;
  max-width: 100%;
  position: relative;
  word-break: break-word;
  line-height: 1.6;
  font-size: 14px;
}

.bubble.user {
  background: linear-gradient(135deg, #4f7df3, #6c5ce7);
  color: white;
  border-bottom-right-radius: 4px;
  box-shadow: 0 4px 16px rgba(79, 125, 243, 0.2);
}

.bubble.assistant {
  background: white;
  color: #1a2332;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04), 0 0 0 1px rgba(0, 0, 0, 0.02);
}

.bubble .content {
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble .time {
  font-size: 10px;
  opacity: 0.5;
  display: block;
  text-align: right;
  margin-top: 4px;
}

.bubble.user .time {
  color: rgba(255, 255, 255, 0.7);
}

.bubble.assistant .time {
  color: #8899aa;
}

/* ===== 打字动画 ===== */
.typing span {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #b0c4d9;
  margin: 0 2px;
  animation: typing 1.4s infinite both;
}

.typing span:nth-child(2) {
  animation-delay: 0.2s;
}
.typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.3; }
  40% { transform: scale(1); opacity: 1; }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(12px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* ===== 输入区 ===== */
.input-area {
  padding: 16px 28px 20px;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  flex-shrink: 0;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: white;
  border-radius: 16px;
  padding: 4px 4px 4px 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04), 0 0 0 1px rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
}

.input-wrapper:focus-within {
  box-shadow: 0 4px 20px rgba(79, 125, 243, 0.12), 0 0 0 2px rgba(79, 125, 243, 0.15);
}

.input-wrapper textarea {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 0;
  font-size: 14px;
  font-family: inherit;
  resize: none;
  max-height: 120px;
  min-height: 44px;
  line-height: 1.6;
  background: transparent;
  color: #1a2332;
}

.input-wrapper textarea::placeholder {
  color: #b0c4d9;
}

.input-wrapper textarea:disabled {
  opacity: 0.6;
}

.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #4f7df3, #6c5ce7);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s ease;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(79, 125, 243, 0.25);
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05) translateY(-1px);
  box-shadow: 0 6px 20px rgba(79, 125, 243, 0.35);
}

.send-btn:active:not(:disabled) {
  transform: scale(0.95);
}

.send-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
  transform: none;
}

.send-btn svg {
  width: 20px;
  height: 20px;
}

.input-tip {
  font-size: 11px;
  color: #b0c4d9;
  margin-top: 8px;
  padding-left: 4px;
  user-select: none;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .chat-container {
    padding: 0;
  }

  .chat-main {
    border-radius: 0;
    backdrop-filter: none;
    background: #f5f7fa;
  }

  .chat-header {
    padding: 14px 18px;
  }

  .message-list {
    padding: 16px 16px;
  }

  .message {
    max-width: 92%;
  }

  .input-area {
    padding: 12px 16px 16px;
  }

  .input-wrapper {
    padding: 2px 2px 2px 12px;
  }

  .header-left h3 {
    font-size: 16px;
  }
}
</style>
