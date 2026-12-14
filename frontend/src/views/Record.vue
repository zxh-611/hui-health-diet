<template>
  <div class="page-card">
    <div class="page-title">饮食记录</div>
    <div class="toolbar">
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" @change="load" />
      <el-button type="primary" @click="openAdd">记录一餐</el-button>
    </div>

    <el-row :gutter="14" style="margin-bottom:14px">
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">全天摄入</div><div class="stat-value green">{{ summary.total || 0 }} kcal</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">蛋白质</div><div class="stat-value">{{ summary.protein || 0 }} g</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">脂肪</div><div class="stat-value">{{ summary.fat || 0 }} g</div></div></el-col>
      <el-col :xs="12" :sm="6"><div class="stat-card"><div class="stat-label">碳水</div><div class="stat-value">{{ summary.carb || 0 }} g</div></div></el-col>
    </el-row>

    <el-table :data="rows" border stripe>
      <el-table-column prop="recordDate" label="日期" width="120" />
      <el-table-column label="餐次" width="100">
        <template #default="{ row }">{{ mealText(row.mealType) }}</template>
      </el-table-column>
      <el-table-column prop="foodName" label="食物" />
      <el-table-column prop="amount" label="份量" width="90" />
      <el-table-column prop="calorie" label="热量(kcal)" width="120" />
      <el-table-column prop="protein" label="蛋白质(g)" width="110" />
      <el-table-column prop="remark" label="备注" width="160" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top:14px" background layout="total, prev, pager, next"
                   :total="total" :page-size="query.size" :current-page="query.current"
                   @current-change="(p) => { query.current = p; load() }" />

    <el-dialog v-model="dialog" title="记录一餐" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="日期">
          <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="餐次">
          <el-select v-model="form.mealType" style="width:180px">
            <el-option label="早餐" value="BREAKFAST" />
            <el-option label="午餐" value="LUNCH" />
            <el-option label="晚餐" value="DINNER" />
            <el-option label="加餐" value="SNACK" />
          </el-select>
        </el-form-item>
        <el-form-item label="方式">
          <el-radio-group v-model="mode">
            <el-radio label="recipe">选食谱</el-radio>
            <el-radio label="manual">手填</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="mode === 'recipe'">
          <el-form-item label="食谱">
            <el-select v-model="form.recipeId" filterable style="width:100%" placeholder="选择食谱">
              <el-option v-for="r in recipes" :key="r.id" :label="`${r.name}（${r.totalCalorie} kcal/份）`" :value="r.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="份数"><el-input-number v-model="form.amount" :min="0.5" :max="5" :step="0.5" /></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="食物名称"><el-input v-model="form.foodName" /></el-form-item>
          <el-form-item label="热量"><el-input-number v-model="form.calorie" :min="0" :max="3000" /></el-form-item>
        </template>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { recipeApi, recordApi } from '../api'

const today = new Date().toISOString().slice(0, 10)
const date = ref(today)
const query = reactive({ current: 1, size: 10 })
const rows = ref([])
const total = ref(0)
const summary = ref({})
const recipes = ref([])
const dialog = ref(false)
const mode = ref('recipe')
const form = reactive({ recordDate: today, mealType: 'LUNCH', recipeId: null, amount: 1, foodName: '', calorie: 0, remark: '' })

const mealText = (m) => ({ BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐', SNACK: '加餐' }[m] || m)

async function load() {
  query.date = date.value
  const data = await recordApi.page(query)
  rows.value = data.records
  total.value = data.total
  summary.value = await recordApi.summary({ date: date.value })
}

function openAdd() {
  Object.assign(form, { recordDate: date.value, mealType: 'LUNCH', recipeId: null, amount: 1, foodName: '', calorie: 0, remark: '' })
  dialog.value = true
}

async function submit() {
  if (mode.value === 'recipe' && !form.recipeId) {
    ElMessage.warning('请选择食谱')
    return
  }
  if (mode.value === 'manual' && !form.foodName) {
    ElMessage.warning('请填写食物名称')
    return
  }
  const payload = mode.value === 'recipe' ? form : { ...form, recipeId: null }
  await recordApi.save(payload)
  ElMessage.success('已记录')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除这条记录？', '提示', { type: 'warning' })
  await recordApi.remove(row.id)
  load()
}

onMounted(async () => {
  await load()
  const data = await recipeApi.page({ current: 1, size: 100 })
  recipes.value = data.records
})
</script>
