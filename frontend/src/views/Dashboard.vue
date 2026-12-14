<template>
  <div>
    <el-row :gutter="14">
      <el-col :xs="12" :sm="6" v-for="card in cards" :key="card.label">
        <div class="stat-card" style="margin-bottom:14px">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :class="card.color">{{ card.value }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <div class="page-title">近七天热量摄入（kcal）</div>
      <div class="chart">
        <div class="bar-item" v-for="p in trend" :key="p.date">
          <div class="bar-wrap">
            <div class="bar" :style="{ height: barHeight(p.calorie), background: p.date === today ? '#67c23a' : '#409eff' }"></div>
          </div>
          <div class="bar-value">{{ Math.round(p.calorie) }}</div>
          <div class="bar-label">{{ p.date.slice(5) }}</div>
        </div>
      </div>
      <el-alert v-if="Number(data.today.calorie) > Number(data.target)" type="warning" :closable="false"
                title="今日摄入已超过目标热量，建议下一餐减量或增加运动" show-icon style="margin-top:12px" />
    </div>

    <div class="page-card" style="margin-top:14px">
      <div class="page-title">今天怎么吃</div>
      <el-steps :active="stepActive" align-center>
        <el-step title="完善档案" :description="data.bmi ? '已完成' : '填写身高体重' " />
        <el-step title="生成计划" :description="data.planCount ? '已有计划' : '还没有计划'" />
        <el-step title="记录饮食" :description="data.today.calorie ? '今日已记录' : '还没记录'" />
      </el-steps>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { statsApi } from '../api'

const data = ref({ today: { calorie: 0 }, target: 2000, bmi: null, planCount: 0, trend: [] })
const today = new Date().toISOString().slice(0, 10)

const trend = computed(() => data.value.trend || [])
const stepActive = computed(() => {
  if (!data.value.today.calorie) return data.value.planCount ? 2 : 1
  return 3
})

const cards = computed(() => [
  { label: '今日摄入', value: Math.round(data.value.today.calorie || 0) + ' kcal', color: 'green' },
  { label: '目标热量', value: (data.value.target || 0) + ' kcal', color: 'blue' },
  { label: '完成度', value: Math.round(((data.value.today.calorie || 0) / (data.value.target || 1)) * 100) + '%', color: 'orange' },
  { label: 'BMI', value: data.value.bmi || '--', color: '' }
])

function barHeight(v) {
  const max = Math.max(...trend.value.map((t) => Number(t.calorie) || 0), 1)
  return Math.max(6, Math.round(((Number(v) || 0) / max) * 160)) + 'px'
}

onMounted(async () => {
  data.value = await statsApi.dashboard()
})
</script>

<style scoped>
.chart { display: flex; align-items: flex-end; gap: 12px; padding: 10px 4px 0; }
.bar-item { flex: 1; text-align: center; }
.bar-wrap { height: 170px; display: flex; align-items: flex-end; justify-content: center; }
.bar { width: 60%; border-radius: 6px 6px 0 0; transition: height .3s; }
.bar-value { font-size: 12px; color: #606266; margin-top: 4px; }
.bar-label { font-size: 12px; color: #909399; }
</style>
