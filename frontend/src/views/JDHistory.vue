<template>
  <div class="jd-history">
    <div class="page-header">
      <h2>JD分析历史</h2>
      <p>查看过往的JD分析记录</p>
    </div>

    <div class="page-card">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" style="font-size: 32px"><Loading /></el-icon>
      </div>

      <div v-else-if="history.length">
        <div
          v-for="item in history"
          :key="item.id"
          class="history-item"
          @click="viewDetail(item)"
        >
          <div class="history-header">
            <div>
              <span class="company">{{ item.company || '未知公司' }}</span>
              <span class="position">{{ item.position || '未知岗位' }}</span>
            </div>
            <div class="score" :style="{ color: getScoreColor(item.matchScore) }">
              {{ item.matchScore || 0 }}%
            </div>
          </div>
          <div class="history-skills">
            <el-tag
              v-for="skill in (item.requiredSkills || []).slice(0, 5)"
              :key="skill"
              size="small"
              style="margin: 2px"
            >
              {{ skill }}
            </el-tag>
            <span v-if="(item.requiredSkills || []).length > 5" class="more">
              +{{ item.requiredSkills.length - 5 }}
            </span>
          </div>
          <div class="history-footer">
            <span class="time">{{ formatTime(item.createdAt) }}</span>
            <el-button
              type="danger"
              size="small"
              text
              @click.stop="handleDelete(item.id)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-else description="暂无分析记录">
        <el-button type="primary" @click="$router.push('/jd-analyze')">
          去分析JD
        </el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJDHistory, deleteJD } from '@/api/jd'

const router = useRouter()
const loading = ref(false)
const history = ref([])

const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const viewDetail = (item) => {
  router.push(`/jd-analyze?id=${item.id}`)
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条分析记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteJD(id)
    ElMessage.success('删除成功')
    fetchHistory()
  } catch {
    // 取消操作
  }
}

const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await getJDHistory()
    history.value = res.data || []
  } catch (error) {
    console.error('获取历史记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(fetchHistory)
</script>

<style scoped>
.history-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.company {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-right: 12px;
}

.position {
  font-size: 14px;
  color: #606266;
}

.score {
  font-size: 24px;
  font-weight: 600;
}

.history-skills {
  margin-bottom: 12px;
}

.more {
  color: #909399;
  font-size: 12px;
  margin-left: 4px;
}

.history-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time {
  color: #909399;
  font-size: 12px;
}
</style>
