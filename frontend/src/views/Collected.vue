<template>
  <div class="collected">
    <div class="page-header">
      <h2>我的收藏</h2>
      <p>收藏的面试题</p>
    </div>

    <div class="page-card">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" style="font-size: 32px"><Loading /></el-icon>
      </div>

      <div v-else-if="questions.length">
        <div
          v-for="question in questions"
          :key="question.id"
          class="question-item"
          @click="$router.push(`/questions/${question.id}`)"
        >
          <div class="question-header">
            <el-tag size="small">{{ question.category }}</el-tag>
            <span class="difficulty-tag" :class="getDifficultyClass(question.difficulty)">
              {{ getDifficultyText(question.difficulty) }}
            </span>
          </div>
          <div class="question-text">{{ question.question }}</div>
        </div>
      </div>

      <el-empty v-else description="暂无收藏题目">
        <el-button type="primary" @click="$router.push('/questions')">
          去刷题
        </el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCollectedQuestions } from '@/api/question'

const loading = ref(false)
const questions = ref([])

const getDifficultyClass = (difficulty) => {
  return ['difficulty-easy', 'difficulty-medium', 'difficulty-hard'][difficulty - 1] || ''
}

const getDifficultyText = (difficulty) => {
  return ['简单', '中等', '困难'][difficulty - 1] || ''
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getCollectedQuestions()
    questions.value = res.data || []
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.question-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.question-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.question-text {
  font-size: 16px;
  color: #303133;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
