<template>
  <div class="questions">
    <div class="page-header">
      <h2>八股文题库</h2>
      <p>按技术分类浏览和练习面试题</p>
    </div>

    <!-- 分类筛选 -->
    <div class="page-card" style="margin-bottom: 20px">
      <div class="filter-section">
        <span class="filter-label">技术分类：</span>
        <span
          class="category-tag"
          :class="{ active: !selectedCategory }"
          style="background: #409eff; color: #fff"
          @click="selectedCategory = ''"
        >
          全部
        </span>
        <span
          v-for="cat in categories"
          :key="cat.category"
          class="category-tag"
          :class="{ active: selectedCategory === cat.category }"
          :style="{
            background: selectedCategory === cat.category ? getCategoryColor(cat.category) : '#f0f0f0',
            color: selectedCategory === cat.category ? '#fff' : '#606266'
          }"
          @click="selectedCategory = cat.category"
        >
          {{ cat.category }} ({{ cat.count }})
        </span>
      </div>
      <div class="filter-section" style="margin-top: 12px">
        <span class="filter-label">难度：</span>
        <el-radio-group v-model="selectedDifficulty" size="small">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="1">简单</el-radio-button>
          <el-radio-button label="2">中等</el-radio-button>
          <el-radio-button label="3">困难</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 题目列表 -->
    <div class="page-card">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" style="font-size: 32px"><Loading /></el-icon>
      </div>

      <div v-else-if="questions.length">
        <div
          v-for="question in questions"
          :key="question.id"
          class="question-item"
          @click="viewDetail(question.id)"
        >
          <div class="question-header">
            <el-tag size="small" :type="getCategoryType(question.category)">
              {{ question.category }}
            </el-tag>
            <span v-if="question.subCategory" class="sub-category">
              {{ question.subCategory }}
            </span>
            <span class="difficulty-tag" :class="getDifficultyClass(question.difficulty)">
              {{ getDifficultyText(question.difficulty) }}
            </span>
            <el-icon v-if="question.isCollected" style="color: #e6a23c"><Star /></el-icon>
          </div>
          <div class="question-text">{{ question.question }}</div>
          <div class="question-footer">
            <div class="tags">
              <el-tag
                v-for="tag in (question.tags || []).slice(0, 3)"
                :key="tag"
                size="small"
                type="info"
                style="margin: 2px"
              >
                {{ tag }}
              </el-tag>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="fetchQuestions"
            @current-change="fetchQuestions"
          />
        </div>
      </div>

      <el-empty v-else description="暂无题目" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getQuestions, getCategories } from '@/api/question'

const router = useRouter()
const loading = ref(false)
const questions = ref([])
const categories = ref([])
const selectedCategory = ref('')
const selectedDifficulty = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const getCategoryColor = (category) => {
  const colors = {
    'Java': '#409eff',
    'MySQL': '#67c23a',
    'Redis': '#f56c6c',
    'Spring': '#e6a23c',
    'SpringBoot': '#909399',
    '网络': '#00bcd4',
    '操作系统': '#9c27b0',
    '项目': '#ff9800'
  }
  return colors[category] || '#409eff'
}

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

const viewDetail = (id) => {
  router.push(`/questions/${id}`)
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchQuestions = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (selectedCategory.value) params.category = selectedCategory.value
    if (selectedDifficulty.value) params.difficulty = selectedDifficulty.value

    const res = await getQuestions(params)
    questions.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取题目失败:', error)
  } finally {
    loading.value = false
  }
}

watch([selectedCategory, selectedDifficulty], () => {
  currentPage.value = 1
  fetchQuestions()
})

onMounted(() => {
  fetchCategories()
  fetchQuestions()
})
</script>

<style scoped>
.filter-section {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  margin-right: 8px;
}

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

.sub-category {
  color: #909399;
  font-size: 12px;
}

.question-text {
  font-size: 16px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.question-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.arrow {
  color: #c0c4cc;
  font-size: 16px;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}
</style>
