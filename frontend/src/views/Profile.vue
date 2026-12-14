<template>
  <div class="page-card">
    <div class="page-title">健康档案</div>
    <el-form :model="form" label-width="110px" style="max-width:620px">
      <el-form-item label="性别">
        <el-radio-group v-model="form.gender">
          <el-radio label="MALE">男</el-radio>
          <el-radio label="FEMALE">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="年龄"><el-input-number v-model="form.age" :min="10" :max="100" /></el-form-item>
      <el-form-item label="身高(cm)"><el-input-number v-model="form.height" :min="120" :max="220" :precision="1" /></el-form-item>
      <el-form-item label="体重(kg)"><el-input-number v-model="form.weight" :min="30" :max="200" :precision="1" /></el-form-item>
      <el-form-item label="活动量">
        <el-select v-model="form.activityLevel" style="width:220px">
          <el-option label="久坐少动" value="SEDENTARY" />
          <el-option label="轻度活动" value="LIGHT" />
          <el-option label="中度活动" value="MODERATE" />
          <el-option label="高强度" value="ACTIVE" />
        </el-select>
      </el-form-item>
      <el-form-item label="目标">
        <el-select v-model="form.goal" style="width:220px">
          <el-option label="减脂" value="LOSE" />
          <el-option label="维持" value="KEEP" />
          <el-option label="增肌" value="GAIN" />
        </el-select>
      </el-form-item>
      <el-form-item label="过敏/忌口"><el-input v-model="form.allergy" placeholder="如：海鲜、花生，用于计划避开" /></el-form-item>
      <el-form-item label="慢性病"><el-input v-model="form.disease" placeholder="如：高血压、糖尿病" /></el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存并重新计算</el-button>
      </el-form-item>
    </el-form>

    <el-divider />
    <el-row :gutter="14">
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">BMI</div><div class="stat-value blue">{{ profile.bmi || '--' }}</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">每日目标热量</div><div class="stat-value green">{{ profile.targetCalorie || '--' }}</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">蛋白质目标(g)</div><div class="stat-value">{{ profile.targetProtein || '--' }}</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">碳水目标(g)</div><div class="stat-value">{{ profile.targetCarb || '--' }}</div></div></el-col>
    </el-row>
    <p class="tip">热量按 Mifflin-St Jeor 公式计算基础代谢，乘活动系数，再按减脂 -400 / 增肌 +300 kcal 调整；蛋白质、脂肪、碳水按 25%、25%、50% 分配。</p>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileApi } from '../api'

const saving = ref(false)
const profile = ref({})
const form = reactive({
  gender: 'MALE', age: 20, height: 170, weight: 60,
  activityLevel: 'LIGHT', goal: 'KEEP', allergy: '', disease: ''
})

onMounted(async () => {
  const data = await profileApi.get()
  profile.value = data
  Object.assign(form, {
    gender: data.gender || 'MALE',
    age: data.age || 20,
    height: data.height || 170,
    weight: data.weight || 60,
    activityLevel: data.activityLevel || 'LIGHT',
    goal: data.goal || 'KEEP',
    allergy: data.allergy || '',
    disease: data.disease || ''
  })
})

async function save() {
  saving.value = true
  try {
    profile.value = await profileApi.save(form)
    ElMessage.success('已保存，目标热量已重新计算')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.tip { color: #909399; font-size: 12px; margin-top: 14px; line-height: 1.7; }
</style>
