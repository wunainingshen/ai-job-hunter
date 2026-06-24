<template>
  <div class="profile">
    <div class="page-header">
      <h2>个人中心</h2>
      <p>管理个人信息和技能栈</p>
    </div>

    <el-row :gutter="24">
      <!-- 基本信息 -->
      <el-col :span="12">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">基本信息</h3>
          <el-form :model="form" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="学历">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
            <el-form-item label="学校">
              <el-input v-model="form.school" placeholder="请输入学校" />
            </el-form-item>
            <el-form-item label="专业">
              <el-input v-model="form.major" placeholder="请输入专业" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">
                保存信息
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 技能栈 -->
      <el-col :span="12">
        <div class="page-card">
          <h3 style="margin-bottom: 16px">我的技能栈</h3>
          <p style="color: #909399; margin-bottom: 16px">
            添加你掌握的技术技能，用于JD匹配度分析
          </p>

          <div class="skills-list">
            <el-tag
              v-for="skill in skills"
              :key="skill"
              closable
              style="margin: 4px"
              @close="removeSkill(skill)"
            >
              {{ skill }}
            </el-tag>
          </div>

          <div class="add-skill" style="margin-top: 16px">
            <el-input
              v-model="newSkill"
              placeholder="输入技能名称"
              style="width: 200px; margin-right: 8px"
              @keyup.enter="addSkill"
            />
            <el-button type="primary" @click="addSkill">添加</el-button>
          </div>

          <!-- 推荐技能 -->
          <div class="recommended-skills" style="margin-top: 24px">
            <h4 style="margin-bottom: 12px">常用技能（点击添加）</h4>
            <div class="skill-tags">
              <el-tag
                v-for="skill in recommendedSkills"
                :key="skill"
                :type="skills.includes(skill) ? 'success' : 'info'"
                style="margin: 4px; cursor: pointer"
                @click="addRecommendedSkill(skill)"
              >
                {{ skill }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- 修改密码 -->
        <div class="page-card" style="margin-top: 20px">
          <h3 style="margin-bottom: 16px">修改密码</h3>
          <el-form :model="passwordForm" label-width="80px">
            <el-form-item label="原密码">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                show-password
                placeholder="请输入原密码"
              />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" :loading="changingPwd" @click="changePassword">
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, updatePassword, updateSkills } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const saving = ref(false)
const changingPwd = ref(false)
const skills = ref([])
const newSkill = ref('')

const form = reactive({
  username: '',
  email: '',
  phone: '',
  education: '',
  school: '',
  major: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
})

const recommendedSkills = [
  'Java', 'Python', 'Go', 'C++', 'JavaScript', 'TypeScript',
  'MySQL', 'Redis', 'MongoDB', 'PostgreSQL',
  'Spring', 'Spring Boot', 'MyBatis', 'MyBatis-Plus',
  'Docker', 'Kubernetes', 'Linux', 'Nginx',
  'Kafka', 'RocketMQ', 'RabbitMQ',
  'Git', 'Maven', 'Gradle',
  'HTML', 'CSS', 'Vue', 'React',
  'TCP/IP', 'HTTP', 'WebSocket'
]

const addSkill = () => {
  const skill = newSkill.value.trim()
  if (!skill) return
  if (skills.value.includes(skill)) {
    ElMessage.warning('该技能已存在')
    return
  }
  skills.value.push(skill)
  newSkill.value = ''
  saveSkills()
}

const addRecommendedSkill = (skill) => {
  if (skills.value.includes(skill)) return
  skills.value.push(skill)
  saveSkills()
}

const removeSkill = (skill) => {
  skills.value = skills.value.filter(s => s !== skill)
  saveSkills()
}

const saveSkills = async () => {
  try {
    await updateSkills(skills.value)
    ElMessage.success('技能栈更新成功')
  } catch (error) {
    console.error('更新技能栈失败:', error)
  }
}

const saveProfile = async () => {
  saving.value = true
  try {
    const res = await updateProfile(form)
    userStore.setUserInfo(res.data)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度至少6位')
    return
  }

  changingPwd.value = true
  try {
    await updatePassword(passwordForm)
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    changingPwd.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getProfile()
    const data = res.data
    form.username = data.username
    form.email = data.email
    form.phone = data.phone
    form.education = data.education
    form.school = data.school
    form.major = data.major
    skills.value = data.skills || []
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})
</script>

<style scoped>
.skills-list {
  min-height: 60px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.recommended-skills h4 {
  font-size: 14px;
  color: #606266;
}
</style>
