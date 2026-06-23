<template>
  <div class="chatbot-container">
    <div class="chat-header">
      <div class="avatar-wrapper">
        <el-icon :size="32" color="#409eff"><ChatDotRound /></el-icon>
      </div>
      <div class="header-info">
        <h3>智能客服助手</h3>
        <p class="online-status">
          <span class="online-dot"></span>
          在线
        </p>
      </div>
    </div>

    <div class="chat-body" ref="chatBody">
      <div class="welcome-message">
        <div class="bot-avatar">🤖</div>
        <div class="message-content">
          <p>您好！我是邮局报刊订阅系统的智能客服。</p>
          <p>请问有什么可以帮您的？</p>
        </div>
      </div>

      <div v-for="(msg, index) in messages" :key="index" :class="['message-item', msg.type]">
        <div class="avatar">{{ msg.type === 'user' ? '👤' : '🤖' }}</div>
        <div class="message-content">
          <p>{{ msg.content }}</p>
        </div>
      </div>

      <div v-if="isTyping" class="typing-indicator">
        <div class="bot-avatar">🤖</div>
        <div class="typing-dots">
          <span></span><span></span><span></span>
        </div>
      </div>
    </div>

    <div class="faq-section">
      <div class="faq-header">
        <el-icon><HelpFilled /></el-icon>
        <span>常见问题</span>
      </div>
      <div class="faq-list">
        <el-button
          v-for="(faq, index) in faqs"
          :key="index"
          type="text"
          class="faq-btn"
          @click="sendFaq(faq)"
        >
          {{ faq.question }}
        </el-button>
      </div>
    </div>

    <div class="chat-footer">
      <el-input
        v-model="inputMessage"
        placeholder="输入您的问题..."
        @keyup.enter="sendMessage"
        clearable
      />
      <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ChatDotRound, HelpFilled } from '@element-plus/icons-vue'
import { sendMessage as sendChatMessage, getFaqs } from '@/api/chatbot'

const messages = ref([])
const inputMessage = ref('')
const isTyping = ref(false)
const faqs = ref([])
const chatBody = ref(null)

async function loadFaqs() {
  try {
    const res = await getFaqs()
    faqs.value = res.data
  } catch (error) {
    console.error('加载常见问题失败', error)
  }
}

async function handleSendMessage(message) {
  if (!message.trim()) return

  messages.value.push({
    type: 'user',
    content: message.trim()
  })

  inputMessage.value = ''
  isTyping.value = true
  scrollToBottom()

  try {
    const res = await sendChatMessage({
      message: message.trim(),
      subscriberId: 1
    })

    messages.value.push({
      type: 'bot',
      content: res.data.content
    })
  } catch (error) {
    messages.value.push({
      type: 'bot',
      content: '抱歉，我暂时无法回答您的问题，请稍后再试。'
    })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

function sendFaq(faq) {
  inputMessage.value = faq.question
  handleSendMessage(faq.question)
}

function sendMessage() {
  handleSendMessage(inputMessage.value)
}

function scrollToBottom() {
  nextTick(() => {
    if (chatBody.value) {
      chatBody.value.scrollTop = chatBody.value.scrollHeight
    }
  })
}

onMounted(() => {
  loadFaqs()
})
</script>

<style scoped>
.chatbot-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.avatar-wrapper {
  width: 50px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-info h3 {
  margin: 0;
  font-size: 18px;
}

.online-status {
  margin: 5px 0 0 0;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.online-dot {
  width: 8px;
  height: 8px;
  background: #4ade80;
  border-radius: 50%;
}

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 15px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
}

.message-item:not(.user) .message-content {
  background: white;
  color: #333;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-item.user .message-content {
  background: #409eff;
  color: white;
  border-top-right-radius: 4px;
}

.message-content p {
  margin: 0;
  white-space: pre-wrap;
}

.typing-indicator {
  display: flex;
  gap: 12px;
}

.typing-dots {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: white;
  border-radius: 16px;
  border-top-left-radius: 4px;
}

.typing-dots span {
  width: 8px;
  height: 8px;
  background: #409eff;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-dots span:nth-child(1) { animation-delay: 0s; }
.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.faq-section {
  padding: 15px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}

.faq-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #666;
}

.faq-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.faq-btn {
  padding: 6px 12px;
  background: #f5f7fa;
  border-radius: 20px;
  font-size: 13px;
  color: #409eff;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.faq-btn:hover {
  background: #ecf5ff;
  border-color: #b3d8ff;
}

.chat-footer {
  display: flex;
  gap: 10px;
  padding: 15px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}

.chat-footer .el-input {
  flex: 1;
}

.chat-footer .el-button {
  flex-shrink: 0;
}
</style>