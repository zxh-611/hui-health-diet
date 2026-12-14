<template>
  <div class="page-card">
    <div class="page-title">食谱库</div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索食谱名称" style="width:220px" clearable @keyup.enter="load" />
      <el-select v-model="query.mealType" placeholder="餐次" clearable style="width:140px">
        <el-option label="早餐" value="BREAKFAST" />
        <el-option label="午餐" value="LUNCH" />
        <el-option label="晚餐" value="DINNER" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="openEdit()">新增食谱</el-button>
    </div>

    <el-row :gutter="14">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="r in rows" :key="r.id" style="margin-bottom:14px">
        <div class="recipe-card">
          <div class="recipe-head">
            <span class="recipe-name">{{ r.name }}</span>
            <el-tag size="small" :type="mealTagType(r.mealType)">{{ mealText(r.mealType) }}</el-tag>
          </div>
          <div class="recipe-meta">热量 {{ r.totalCalorie }} kcal · 蛋白 {{ r.protein }} g</div>
          <div class="recipe-desc">{{ r.description || '暂无简介' }}</div>
          <div class="recipe-actions">
            <el-button link type="primary" @click="showDetail(r.id)">查看</el-button>
            <el-button link type="primary" @click="openEdit(r.id)">编辑</el-button>
            <el-button link type="danger" @click="remove(r)">删除</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-pagination background layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.current"
                   @current-change="(p) => { query.current = p; load() }" />

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="食谱详情" width="560px">
      <template v-if="detail.recipe">
        <h3 style="margin-top:0">{{ detail.recipe.name }}</h3>
        <p class="muted">{{ detail.recipe.description }}</p>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="餐次">{{ mealText(detail.recipe.mealType) }}</el-descriptions-item>
          <el-descriptions-item label="热量">{{ detail.recipe.totalCalorie }} kcal</el-descriptions-item>
          <el-descriptions-item label="蛋白质">{{ detail.recipe.protein }} g</el-descriptions-item>
          <el-descriptions-item label="脂肪">{{ detail.recipe.fat }} g</el-descriptions-item>
          <el-descriptions-item label="碳水">{{ detail.recipe.carb }} g</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ detail.recipe.cookTime || 0 }} 分钟</el-descriptions-item>
        </el-descriptions>
        <p class="section">食材清单</p>
        <el-table :data="detail.ingredients" size="small" border>
          <el-table-column prop="name" label="食材" />
          <el-table-column prop="amount" label="用量(g)" width="100" />
          <el-table-column prop="calorie" label="热量/100g" width="110" />
        </el-table>
        <p class="section">做法</p>
        <p class="steps">{{ detail.recipe.steps || '暂无步骤说明' }}</p>
      </template>
    </el-dialog>

    <!-- 编辑 -->
    <el-dialog v-model="editVisible" :title="form.id ? '编辑食谱' : '新增食谱'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="餐次">
          <el-select v-model="form.mealType" style="width:180px">
            <el-option label="早餐" value="BREAKFAST" />
            <el-option label="午餐" value="LUNCH" />
            <el-option label="晚餐" value="DINNER" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tagIds" multiple style="width:100%">
            <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="食材">
          <div style="width:100%">
            <div v-for="(item, idx) in form.ingredients" :key="idx" class="ing-row">
              <el-select v-model="item.ingredientId" filterable placeholder="选择食材" style="flex:1">
                <el-option v-for="ing in ingredients" :key="ing.id" :label="`${ing.name}（${ing.calorie} kcal/100g）`" :value="ing.id" />
              </el-select>
              <el-input-number v-model="item.amount" :min="1" :max="2000" style="width:120px" />
              <span class="unit">g</span>
              <el-button link type="danger" @click="form.ingredients.splice(idx, 1)">删除</el-button>
            </div>
            <el-button size="small" @click="form.ingredients.push({ ingredientId: null, amount: 100 })">+ 添加食材</el-button>
          </div>
        </el-form-item>
        <el-form-item label="做法"><el-input v-model="form.steps" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="耗时"><el-input-number v-model="form.cookTime" :min="0" :max="300" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ingredientApi, recipeApi } from '../api'

const query = reactive({ current: 1, size: 8, keyword: '', mealType: '' })
const rows = ref([])
const total = ref(0)
const tags = ref([])
const ingredients = ref([])
const detailVisible = ref(false)
const detail = ref({})
const editVisible = ref(false)
const form = reactive({ id: null, name: '', mealType: 'LUNCH', description: '', steps: '', tagIds: [], cookTime: 20, ingredients: [] })

const mealText = (m) => ({ BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐' }[m] || m)
const mealTagType = (m) => ({ BREAKFAST: 'success', LUNCH: 'warning', DINNER: 'info' }[m] || '')

async function load() {
  const data = await recipeApi.page(query)
  rows.value = data.records
  total.value = data.total
}

async function showDetail(id) {
  detail.value = await recipeApi.detail(id)
  detailVisible.value = true
}

async function openEdit(id) {
  if (id) {
    const d = await recipeApi.detail(id)
    Object.assign(form, {
      id: d.recipe.id,
      name: d.recipe.name,
      mealType: d.recipe.mealType,
      description: d.recipe.description,
      steps: d.recipe.steps,
      cookTime: d.recipe.cookTime,
      tagIds: (d.tags || []).map((t) => t.id),
      ingredients: d.ingredients.map((i) => ({ ingredientId: i.ingredientId, amount: i.amount }))
    })
  } else {
    Object.assign(form, { id: null, name: '', mealType: 'LUNCH', description: '', steps: '', cookTime: 20, tagIds: [], ingredients: [{ ingredientId: null, amount: 100 }] })
  }
  editVisible.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('请填写食谱名称')
    return
  }
  const payload = { ...form, ingredients: form.ingredients.filter((i) => i.ingredientId) }
  if (form.id) {
    await recipeApi.update(payload)
  } else {
    await recipeApi.save(payload)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除食谱「${row.name}」？`, '提示', { type: 'warning' })
  await recipeApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  await load()
  tags.value = await recipeApi.tags()
  const data = await ingredientApi.all()
  ingredients.value = data
})
</script>

<style scoped>
.recipe-card { background: #fff; border: 1px solid #ebeef5; border-radius: 10px; padding: 14px; height: 100%; }
.recipe-head { display: flex; justify-content: space-between; align-items: center; }
.recipe-name { font-weight: 600; font-size: 15px; }
.recipe-meta { color: #909399; font-size: 12px; margin: 8px 0; }
.recipe-desc { color: #606266; font-size: 13px; min-height: 38px; line-height: 1.5; }
.recipe-actions { margin-top: 8px; }
.muted { color: #909399; font-size: 13px; }
.section { font-weight: 600; margin: 16px 0 8px; }
.steps { color: #606266; line-height: 1.7; white-space: pre-wrap; }
.ing-row { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.unit { color: #909399; font-size: 12px; }
</style>
