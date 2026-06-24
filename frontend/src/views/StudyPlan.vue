<template>
  <div class="study-plan">
    <div class="page-header">
      <h2>学习计划</h2>
      <p>基于JD分析生成的个性化学习计划</p>
    </div>

    <div class="page-card">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" style="font-size: 32px"><Loading /></el-icon>
      </div>

      <div v-else-if="plans.length">
        <div
          v-for="plan in plans"
          :key="plan.id"
          class="plan-item"
        >
          <div class="plan-header">
            <div class="plan-title">
              <h3>{{ plan.title }}</h3>
              <el-tag :type="getStatusType(plan.status)">
                {{ getStatusText(plan.status) }}
              </el-tag>
            </div>
            <div class="plan-meta">
              <span v-if="plan.estimatedHours">
                <el-icon><Clock /></el-icon>
                预计 {{ plan.estimatedHours }} 小时
              </span>
              <span>{{ formatTime(plan.createdAt) }}</span>
            </div>
          </div>

          <!-- 学习计划内容 -->
          <div class="plan-content" v-if="plan.planJson">
            <div v-for="phase in parsePlan(plan.planJson).phases" :key="phase.phase" class="phase-item">
              <div class="phase-header">
                <span class="phase-num">阶段 {{ phase.phase }}</span>
                <span class="phase-title">{{ phase.title }}</span>
                <span class="phase-duration">{{ phase.duration_weeks }} 周</span>
              </div>
              <div class="phase-skills">
                <el-tag
                  v-for="skill in phase.skills"
                  :key="skill"
                  size="small"
                  style="margin: 2px"
                >
                  {{ skill }}
                </el-tag>
              </div>
              <div class="phase-tasks" v-if="phase.tasks">
                <div v-for="(task, index) in phase.tasks" :key="index" class="task-item">
                  <el-icon><CircleCheck /></el-icon>
                  <span>{{ task.task }}</span>
                  <span class="task-hours">{{ task.hours }}h</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="plan-actions">
            <el-button-group>
              <el-button
                v-if="plan.status === 'pending'"
                type="primary"
                size="small"
                @click="updateStatus(plan.id, 'in_progress')"
              >
                开始学习
              </el-button>
              <el-button
                v-if="plan.status === 'in_progress'"
                type="success"
                size="small"
                @click="updateStatus(plan.id, 'completed')"
              >
                完成计划
              </el-button>
              <el-button
                v-if="plan.status === 'completed'"
                type="info"
                size="small"
                disabled
              >
                已完成
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="handleDelete(plan.id)"
              >
                删除
              </el-button>
            </el-button-group>
          </div>
        </div>
      </div>

      <el-empty v-else description="暂无学习计划">
        <el-button type="primary" @click="$router.push('/jd-analyze')">
          先分析JD
        </el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPlanList, updatePlanStatus, deletePlan } from '@/api/plan'

const loading = ref(false)
const plans = ref([])

const getStatusType = (status) => {
  const types = {
    'pending': 'info',
    'in_progress': 'warning',
    'completed': 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'pending': '待开始',
    'in_progress': '学习中',
    'completed': '已完成'
  }
  return texts[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}

const parsePlan = (planJson) => {
  try {
    return typeof planJson === 'string' ? JSON.parse(planJson) : planJson
  } catch {
    return { phases: [] }
  }
}

const updateStatus = async (id, status) => {
  try {
    await updatePlanStatus(id, status)
    ElMessage.success('状态更新成功')
    fetchPlans()
  } catch (error) {
    console.error('更新状态失败:', error)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个学习计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePlan(id)
    ElMessage.success('删除成功')
    fetchPlans()
  } catch {
    // 取消操作
  }
}

const fetchPlans = async () => {
  loading.value = true
  try {
    const res = await getPlanList()
    plans.value = res.data || []
  } catch (error) {
    console.error('获取学习计划失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(fetchPlans)
</script>

<style scoped>
.plan-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 20px;
}

.plan-header {
  margin-bottom: 20px;
}

.plan-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.plan-title h3 {
  font-size: 18px;
  color: #303133;
}

.plan-meta {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 14px;
}

.plan-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.phase-item {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
}

.phase-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.phase-num {
  background: #409eff;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.phase-title {
  font-weight: 600;
  color: #303133;
}

.phase-duration {
  color: #909399;
  font-size: 12px;
}

.phase-skills {
  margin-bottom: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  color: #606266;
}

.task-item .el-icon {
  color: #67c23a;
}

.task-hours {
  margin-left: auto;
  color: #909399;
  font-size: 12px;
}

.plan-actions {
  margin-top: 16px;
  text-align: right;
}
</style>
