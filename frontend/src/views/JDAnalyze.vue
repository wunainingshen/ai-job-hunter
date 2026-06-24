<template>
  <div class="jd-analyze">
    <div class="page-header">
      <h2>JD智能分析</h2>
      <p>粘贴岗位JD，AI自动提取技能要求、分析匹配度、生成学习计划</p>
    </div>

    <el-row :gutter="24">
      <!-- 输入区域 -->
      <el-col :span="10">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">输入JD内容</h3>
          <el-form :model="form" label-position="top">
            <el-form-item label="公司名称（选填）">
              <el-input v-model="form.company" placeholder="如：字节跳动" />
            </el-form-item>
            <el-form-item label="岗位名称（选填）">
              <el-input v-model="form.position" placeholder="如：后端开发实习生" />
            </el-form-item>
            <el-form-item label="JD内容">
              <el-input
                v-model="form.jdText"
                type="textarea"
                :rows="12"
                placeholder="请粘贴完整的岗位JD内容..."
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                style="width: 100%"
                @click="handleAnalyze"
              >
                <el-icon><MagicStick /></el-icon>
                AI智能分析
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 分析结果 -->
      <el-col :span="14">
        <div class="page-card" v-if="result">
          <h3 style="margin-bottom: 16px">分析结果</h3>

          <!-- 基本信息 -->
          <el-descriptions :column="2" border style="margin-bottom: 20px">
            <el-descriptions-item label="公司">{{ result.company || '-' }}</el-descriptions-item>
            <el-descriptions-item label="岗位">{{ result.position || '-' }}</el-descriptions-item>
            <el-descriptions-item label="地点">{{ result.location || '-' }}</el-descriptions-item>
            <el-descriptions-item label="学历要求">{{ result.educationRequirement || '-' }}</el-descriptions-item>
          </el-descriptions>

          <!-- 匹配度 -->
          <div class="match-score">
            <h4>技能匹配度</h4>
            <div class="score-circle">
              <el-progress
                type="dashboard"
                :percentage="result.matchScore || 0"
                :color="getScoreColor(result.matchScore)"
                :width="120"
              />
            </div>
          </div>

          <!-- 技能分析 -->
          <el-row :gutter="16" style="margin-top: 20px">
            <el-col :span="12">
              <h4 style="margin-bottom: 12px">必须技能</h4>
              <div class="skill-tags">
                <el-tag
                  v-for="skill in result.requiredSkills"
                  :key="skill"
                  :type="isSkillMatched(skill) ? 'success' : 'danger'"
                  style="margin: 4px"
                >
                  {{ skill }}
                </el-tag>
                <span v-if="!result.requiredSkills?.length" class="empty-text">暂无</span>
              </div>
            </el-col>
            <el-col :span="12">
              <h4 style="margin-bottom: 12px">加分技能</h4>
              <div class="skill-tags">
                <el-tag
                  v-for="skill in result.preferredSkills"
                  :key="skill"
                  :type="isSkillMatched(skill) ? 'success' : 'warning'"
                  style="margin: 4px"
                >
                  {{ skill }}
                </el-tag>
                <span v-if="!result.preferredSkills?.length" class="empty-text">暂无</span>
              </div>
            </el-col>
          </el-row>

          <!-- 差距分析 -->
          <div style="margin-top: 20px">
            <h4 style="margin-bottom: 12px">差距分析</h4>
            <el-row :gutter="16">
              <el-col :span="12">
                <div class="gap-section success">
                  <h5>已掌握</h5>
                  <el-tag
                    v-for="skill in result.matchedSkills"
                    :key="skill"
                    type="success"
                    style="margin: 4px"
                  >
                    {{ skill }}
                  </el-tag>
                  <span v-if="!result.matchedSkills?.length" class="empty-text">暂无</span>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="gap-section danger">
                  <h5>需提升</h5>
                  <el-tag
                    v-for="skill in result.missingSkills"
                    :key="skill"
                    type="danger"
                    style="margin: 4px"
                  >
                    {{ skill }}
                  </el-tag>
                  <span v-if="!result.missingSkills?.length" class="empty-text">暂无</span>
                </div>
              </el-col>
            </el-row>
          </div>

          <!-- AI分析总结 -->
          <div style="margin-top: 20px" v-if="result.aiAnalysis">
            <h4 style="margin-bottom: 12px">AI分析总结</h4>
            <div class="analysis-text">{{ result.aiAnalysis }}</div>
          </div>

          <!-- 操作按钮 -->
          <div style="margin-top: 24px; text-align: center">
            <el-button type="primary" @click="generatePlan">
              <el-icon><Calendar /></el-icon>
              生成学习计划
            </el-button>
            <el-button @click="$router.push('/jd-history')">
              <el-icon><Clock /></el-icon>
              查看历史
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <div class="page-card" v-else>
          <el-empty description="请在左侧输入JD内容，点击分析按钮开始">
            <template #image>
              <el-icon style="font-size: 64px; color: #c0c4cc"><Document /></el-icon>
            </template>
          </el-empty>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { analyzeJD } from '@/api/jd'
import { generatePlan as apiGeneratePlan } from '@/api/plan'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const result = ref(null)

const form = reactive({
  company: '',
  position: '',
  jdText: ''
})

const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const isSkillMatched = (skill) => {
  if (!result.value?.matchedSkills) return false
  return result.value.matchedSkills.some(s =>
    s.toLowerCase().includes(skill.toLowerCase()) ||
    skill.toLowerCase().includes(s.toLowerCase())
  )
}

const handleAnalyze = async () => {
  if (!form.jdText || form.jdText.length < 10) {
    ElMessage.warning('请输入至少10个字符的JD内容')
    return
  }

  loading.value = true
  try {
    const res = await analyzeJD(form)
    result.value = res.data
    ElMessage.success('分析完成')
  } catch (error) {
    console.error('分析失败:', error)
  } finally {
    loading.value = false
  }
}

const generatePlan = async () => {
  if (!result.value?.id) return
  try {
    const res = await apiGeneratePlan(result.value.id)
    ElMessage.success('学习计划生成成功')
    router.push('/study-plan')
  } catch (error) {
    console.error('生成学习计划失败:', error)
  }
}
</script>

<style scoped>
.match-score {
  text-align: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.match-score h4 {
  margin-bottom: 16px;
  color: #303133;
}

.score-circle {
  display: flex;
  justify-content: center;
}

.gap-section {
  padding: 16px;
  border-radius: 8px;
  min-height: 100px;
}

.gap-section.success {
  background: #f0f9eb;
}

.gap-section.danger {
  background: #fef0f0;
}

.gap-section h5 {
  margin-bottom: 12px;
  color: #606266;
}

.analysis-text {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  line-height: 1.8;
  color: #606266;
}

.empty-text {
  color: #c0c4cc;
  font-size: 14px;
}

.skill-tags {
  min-height: 60px;
}
</style>
