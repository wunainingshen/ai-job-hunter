<template>
  <div class="interview">
    <div class="page-header">
      <h2>模拟面试</h2>
      <p>AI面试官根据JD进行模拟面试</p>
    </div>

    <el-row :gutter="24">
      <!-- 面试设置 -->
      <el-col :span="8">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">面试设置</h3>
          <el-form label-position="top">
            <el-form-item label="选择JD">
              <el-select
                v-model="selectedJD"
                placeholder="请选择要面试的JD"
                style="width: 100%"
                :loading="jdLoading"
              >
                <el-option
                  v-for="jd in jdList"
                  :key="jd.id"
                  :label="`${jd.company} - ${jd.position}`"
                  :value="jd.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                style="width: 100%"
                :loading="starting"
                :disabled="!selectedJD"
                @click="startInterview"
              >
                <el-icon><VideoPlay /></el-icon>
                开始面试
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 面试提示 -->
          <div class="tips">
            <h4>面试提示</h4>
            <ul>
              <li>AI面试官会根据JD提问</li>
              <li>可以多轮对话，AI会追问</li>
              <li>回答后点击发送获取下一个问题</li>
              <li>建议先自我介绍，再回答技术问题</li>
            </ul>
          </div>
        </div>
      </el-col>

      <!-- 面试对话 -->
      <el-col :span="16">
        <div class="page-card chat-container">
          <!-- 消息列表 -->
          <div class="message-list" ref="messageList">
            <div v-if="!messages.length" class="empty-chat">
              <el-icon style="font-size: 48px; color: #c0c4cc"><ChatDotRound /></el-icon>
              <p>选择JD开始模拟面试</p>
            </div>
            <div
              v-for="(msg, index) in messages"
              :key="index"
              class="message-item"
              :class="msg.role"
            >
              <div class="message-avatar">
                <el-avatar v-if="msg.role === 'assistant'" :size="36" style="background: #409eff">
                  AI
                </el-avatar>
                <el-avatar v-else :size="36" style="background: #67c23a">
                  我
                </el-avatar>
              </div>
              <div class="message-content">
                <div class="message-text">{{ msg.content }}</div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="input-area" v-if="sessionId">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="3"
              placeholder="输入你的回答..."
              @keyup.ctrl.enter="sendMsg"
            />
            <div class="input-actions">
              <span class="tip">Ctrl + Enter 发送</span>
              <el-button
                type="primary"
                :loading="sending"
                :disabled="!inputText.trim()"
                @click="sendMsg"
              >
                发送
              </el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getJDHistory } from '@/api/jd'
import { startInterview as apiStartInterview, sendAnswer as apiSendAnswer } from '@/api/interview'

const jdList = ref([])
const selectedJD = ref('')
const jdLoading = ref(false)
const starting = ref(false)
const sending = ref(false)
const sessionId = ref(null)
const messages = ref([])
const inputText = ref('')
const messageList = ref(null)

const scrollToBottom = () => {
  nextTick(() => {
    if (messageList.value) {
      messageList.value.scrollTop = messageList.value.scrollHeight
    }
  })
}

const fetchJDList = async () => {
  jdLoading.value = true
  try {
    const res = await getJDHistory()
    jdList.value = res.data || []
  } catch (error) {
    console.error('获取JD列表失败:', error)
  } finally {
    jdLoading.value = false
  }
}

const startInterview = async () => {
  if (!selectedJD.value) return

  starting.value = true
  messages.value = []
  sessionId.value = null

  try {
    const res = await apiStartInterview(selectedJD.value)
    sessionId.value = res.data.sessionId
    messages.value.push({
      role: 'assistant',
      content: res.data.question
    })
    scrollToBottom()
  } catch (error) {
    console.error('开始面试失败:', error)
    ElMessage.error('开始面试失败，请检查JD是否已选择，或稍后重试')
  } finally {
    starting.value = false
  }
}

const sendMsg = async () => {
  if (!inputText.value.trim() || !sessionId.value) return

  const userMsg = inputText.value.trim()
  messages.value.push({
    role: 'user',
    content: userMsg
  })
  inputText.value = ''
  scrollToBottom()

  sending.value = true
  try {
    const res = await apiSendAnswer(sessionId.value, userMsg)
    messages.value.push({
      role: 'assistant',
      content: res.data.question
    })
    scrollToBottom()
  } catch (error) {
    console.error('发送回答失败:', error)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

onMounted(fetchJDList)
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.empty-chat {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #c0c4cc;
}

.empty-chat p {
  margin-top: 16px;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.message-item.assistant .message-text {
  background: #f0f0f0;
  color: #303133;
}

.message-item.user .message-text {
  background: #409eff;
  color: #fff;
}

.input-area {
  border-top: 1px solid #ebeef5;
  padding: 16px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.tip {
  color: #909399;
  font-size: 12px;
}

.tips {
  margin-top: 24px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.tips h4 {
  margin-bottom: 12px;
  color: #303133;
}

.tips ul {
  padding-left: 20px;
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}
</style>
