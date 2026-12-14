<template>
  <div class="page-card">
    <div class="page-title">饮食计划</div>
    <div class="toolbar">
      <el-input v-model="gen.planName" placeholder="计划名称" style="width:200px" />
      <el-date-picker v-model="gen.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
      <el-input-number v-model="gen.days" :min="1" :max="14" />
      <span class="muted">天</span>
      <el-button type="primary" :loading="generating" @click="generate">按我的目标热量生成</el-button>
    </div>

    <el-empty v-if="!plans.length" description="还没有计划，先完善健康档案再点上面的按钮生成" />

    <el-table v-else :data="plans" border stripe>
      <el-table-column label="计划名称" prop="plan.planName" />
      <el-table-column label="周期" width="220">
        <template #default="{ row }">{{ row.plan.startDate }} ~ {{ row.plan.endDate }}</template>
      </el-table-column>
      <el-table-column label="目标热量" width="120">
        <template #default="{ row }">{{ row.plan.targetCalorie }} kcal</template>
      </el-table-column>
      <el-table-column label="完成情况" width="140">
        <template #default="{ row }">{{ row.doneCount }} / {{ row.itemCount }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetail(row.plan.id)">查看</el-button>
          <el-button link type="danger" @click="remove(row.plan)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" title="计划明细" width="700px">
      <el-table :data="items" border size="small" max-height="460">
        <el-table-column prop="planDate" label="日期" width="120" />
        <el-table-column label="餐次" width="90">
          <template #default="{ row }">{{ mealText(row.mealType) }}</template>
        </el-table-column>
        <el-table-column prop="recipeName" label="食谱" />
        <el-table-column prop="calorie" label="热量" width="100" />
        <el-table-column label="打卡" width="90">
          <template #default="{ row }">
            <el-button :type="row.done ? 'success' : 'info'" size="small" @click="toggle(row)">
              {{ row.done ? '已完成' : '未完成' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { planApi } from '../api'

const today = new Date().toISOString().slice(0, 10)
const plans = ref([])
const items = ref([])
const detailVisible = ref(false)
const generating = ref(false)
const gen = reactive({ planName: '一周健康饮食计划', startDate: today, days: 7 })

const mealText = (m) => ({ BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐' }[m] || m)

async function load() {
  plans.value = await planApi.list()
}

async function generate() {
  generating.value = true
  try {
    await planApi.generate(gen)
    ElMessage.success('计划已生成')
    load()
  } finally {
    generating.value = false
  }
}

async function showDetail(id) {
  const data = await planApi.detail(id)
  items.value = data.items
  detailVisible.value = true
}

async function toggle(row) {
  await planApi.toggle(row.id)
  row.done = row.done ? 0 : 1
}

async function remove(plan) {
  await ElMessageBox.confirm(`确认删除计划「${plan.planName}」？`, '提示', { type: 'warning' })
  await planApi.remove(plan.id)
  load()
}

onMounted(load)
</script>

<style scoped>
.muted { color: #909399; font-size: 13px; }
</style>
