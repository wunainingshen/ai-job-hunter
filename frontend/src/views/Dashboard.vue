<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>学习仪表盘</h2>
      <p>欢迎回来，{{ userStore.userInfo?.username }}！继续你的求职准备之旅</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value" style="color: #409eff">{{ data.totalQuestions }}</div>
          <div class="stat-label">题库总量</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value" style="color: #67c23a">{{ data.masteredQuestions }}</div>
          <div class="stat-label">已掌握</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value" style="color: #e6a23c">{{ data.analyzedJDs }}</div>
          <div class="stat-label">JD分析</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value" style="color: #f56c6c">{{ data.studyPlans }}</div>
          <div class="stat-label">学习计划</div>
        </div>
      </el-col>
    </el-row>

    <!-- 进度和活动 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">学习进度</h3>
          <div v-if="data.categoryProgress && data.categoryProgress.length">
            <div
              v-for="item in data.categoryProgress"
              :key="item.category"
              class="progress-item"
            >
              <div class="progress-header">
                <span>{{ item.category }}</span>
                <span>{{ item.mastered }}/{{ item.total }}</span>
              </div>
              <el-progress
                :percentage="item.percentage"
                :color="getProgressColor(item.percentage)"
              />
            </div>
          </div>
          <el-empty v-else description="暂无学习记录" />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">最近活动</h3>
          <div v-if="data.recentActivities && data.recentActivities.length">
            <div
              v-for="(activity, index) in data.recentActivities"
              :key="index"
              class="activity-item"
            >
              <el-icon
                :style="{ color: activity.isCorrect ? '#67c23a' : '#f56c6c' }"
              >
                <CircleCheck v-if="activity.isCorrect" />
                <CircleClose v-else />
              </el-icon>
              <div class="activity-content">
                <span class="activity-category">{{ activity.category }}</span>
                <span class="activity-question">{{ activity.question }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无活动记录" />
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <div class="page-card" style="margin-top: 20px">
      <h3 style="margin-bottom: 16px">快捷操作</h3>
      <el-row :gutter="16">
        <el-col :span="6">
          <el-button type="primary" size="large" @click="$router.push('/jd-analyze')">
            <el-icon><Document /></el-icon>
            分析JD
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="success" size="large" @click="$router.push('/questions')">
            <el-icon><Reading /></el-icon>
            开始刷题
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="warning" size="large" @click="$router.push('/study-plan')">
            <el-icon><Calendar /></el-icon>
            学习计划
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="danger" size="large" @click="$router.push('/interview')">
            <el-icon><ChatDotRound /></el-icon>
            模拟面试
          </el-button>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardData } from '@/api/dashboard'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const data = ref({
  totalQuestions: 0,
  masteredQuestions: 0,
  collectedQuestions: 0,
  analyzedJDs: 0,
  studyPlans: 0,
  overallProgress: 0,
  categoryProgress: [],
  recentActivities: []
})

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 50) return '#e6a23c'
  return '#f56c6c'
}

onMounted(async () => {
  try {
    const res = await getDashboardData()
    data.value = res.data
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
})
</script>

<style scoped>
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.progress-item {
  margin-bottom: 16px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-item .el-icon {
  font-size: 18px;
  margin-top: 2px;
}

.activity-content {
  flex: 1;
}

.activity-category {
  display: inline-block;
  padding: 2px 8px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 4px;
  font-size: 12px;
  margin-right: 8px;
}

.activity-question {
  font-size: 14px;
  color: #606266;
}

.el-button {
  width: 100%;
}
</style>
