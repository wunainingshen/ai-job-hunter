<template>
  <div class="question-detail">
    <div class="page-header">
      <el-button @click="$router.back()" text>
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading" style="font-size: 32px"><Loading /></el-icon>
    </div>

    <template v-else-if="question">
      <div class="page-card">
        <!-- 题目头部 -->
        <div class="question-header">
          <div class="header-left">
            <el-tag :type="getCategoryType(question.category)">
              {{ question.category }}
            </el-tag>
            <span v-if="question.subCategory" class="sub-category">
              {{ question.subCategory }}
            </span>
            <span class="difficulty-tag" :class="getDifficultyClass(question.difficulty)">
              {{ getDifficultyText(question.difficulty) }}
            </span>
          </div>
          <div class="header-right">
            <el-button
              :type="question.isCollected ? 'warning' : 'default'"
              @click="handleCollect"
            >
              <el-icon><Star /></el-icon>
              {{ question.isCollected ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </div>

        <!-- 问题 -->
        <div class="question-section">
          <h3>问题</h3>
          <div class="question-text">{{ question.question }}</div>
        </div>

        <!-- 答案 -->
        <div class="answer-section">
          <div class="answer-header" @click="showAnswer = !showAnswer">
            <h3>参考答案</h3>
            <el-icon>
              <ArrowDown v-if="!showAnswer" />
              <ArrowUp v-else />
            </el-icon>
          </div>
          <transition name="fade">
            <div v-show="showAnswer" class="answer-content">
              <div class="answer-text">{{ question.answer }}</div>
            </div>
          </transition>
        </div>

        <!-- 考察点 -->
        <div class="key-points" v-if="question.keyPoints?.length">
          <h3>考察点</h3>
          <div class="points-list">
            <el-tag
              v-for="point in question.keyPoints"
              :key="point"
              type="info"
              style="margin: 4px"
            >
              {{ point }}
            </el-tag>
          </div>
        </div>

        <!-- 常见追问 -->
        <div class="follow-ups" v-if="question.followUps?.length">
          <h3>常见追问</h3>
          <div class="follow-list">
            <div
              v-for="(follow, index) in question.followUps"
              :key="index"
              class="follow-item"
            >
              <span class="follow-num">{{ index + 1 }}.</span>
              <span>{{ follow }}</span>
            </div>
          </div>
        </div>

        <!-- 标签 -->
        <div class="tags-section" v-if="question.tags?.length">
          <h3>标签</h3>
          <div class="tags-list">
            <el-tag
              v-for="tag in question.tags"
              :key="tag"
              style="margin: 4px"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <!-- 答题记录 -->
        <div class="answer-record">
          <h3>答题记录</h3>
          <div class="record-actions">
            <el-button
              type="success"
              :class="{ active: question.isMastered === true }"
              @click="submitAnswer(true)"
            >
              <el-icon><CircleCheck /></el-icon>
              我答对了
            </el-button>
            <el-button
              type="danger"
              :class="{ active: question.isMastered === false }"
              @click="submitAnswer(false)"
            >
              <el-icon><CircleClose /></el-icon>
              我答错了
            </el-button>
          </div>
        </div>
      </div>
    </template>

    <el-empty v-else description="题目不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getQuestionDetail, submitAnswer as apiSubmitAnswer, toggleCollect } from '@/api/question'

const route = useRoute()
const loading = ref(false)
const question = ref(null)
const showAnswer = ref(false)

const getCategoryType = (category) => {
  const types = {
    'Java': '',
    'MySQL': 'success',
    'Redis': 'danger',
    'Spring': 'warning',
    'SpringBoot': 'info'
  }
  return types[category] || ''
}

const getDifficultyClass = (difficulty) => {
  return ['difficulty-easy', 'difficulty-medium', 'difficulty-hard'][difficulty - 1] || ''
}

const getDifficultyText = (difficulty) => {
  return ['简单', '中等', '困难'][difficulty - 1] || ''
}

const handleCollect = async () => {
  try {
    await toggleCollect(question.value.id)
    question.value.isCollected = !question.value.isCollected
    ElMessage.success(question.value.isCollected ? '收藏成功' : '已取消收藏')
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

const submitAnswer = async (isCorrect) => {
  try {
    await apiSubmitAnswer({
      questionId: question.value.id,
      isCorrect,
      answerText: ''
    })
    question.value.isMastered = isCorrect
    ElMessage.success(isCorrect ? '已标记为掌握' : '已标记为未掌握')
  } catch (error) {
    console.error('提交答案失败:', error)
  }
}

onMounted(async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getQuestionDetail(id)
    question.value = res.data
  } catch (error) {
    console.error('获取题目详情失败:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sub-category {
  color: #909399;
  font-size: 14px;
}

.question-section,
.answer-section,
.key-points,
.follow-ups,
.tags-section,
.answer-record {
  margin-bottom: 24px;
}

.question-section h3,
.answer-section h3,
.key-points h3,
.follow-ups h3,
.tags-section h3,
.answer-record h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 12px;
}

.question-text {
  font-size: 18px;
  color: #303133;
  line-height: 1.8;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  padding: 12px 0;
}

.answer-header h3 {
  margin-bottom: 0;
}

.answer-content {
  padding: 16px;
  background: #f0f9eb;
  border-radius: 8px;
  margin-top: 8px;
}

.answer-text {
  line-height: 1.8;
  white-space: pre-wrap;
  color: #303133;
}

.points-list,
.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.follow-list {
  padding-left: 20px;
}

.follow-item {
  margin-bottom: 8px;
  line-height: 1.6;
  color: #606266;
}

.follow-num {
  color: #409eff;
  font-weight: 600;
  margin-right: 8px;
}

.record-actions {
  display: flex;
  gap: 16px;
}

.record-actions .el-button.active {
  opacity: 0.8;
}

/* 动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  max-height: 0;
}
</style>
