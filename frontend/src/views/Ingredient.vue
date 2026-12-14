<template>
  <div class="page-card">
    <div class="page-title">食材库</div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="按名称搜索" style="width:220px" clearable @keyup.enter="load" />
      <el-select v-model="query.category" placeholder="类别" clearable style="width:150px">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="openEdit()">新增食材</el-button>
    </div>

    <el-table :data="rows" border stripe>
      <el-table-column prop="name" label="名称" width="140" />
      <el-table-column prop="category" label="类别" width="110" />
      <el-table-column prop="calorie" label="热量/100g" width="110" />
      <el-table-column prop="protein" label="蛋白质(g)" width="110" />
      <el-table-column prop="fat" label="脂肪(g)" width="100" />
      <el-table-column prop="carb" label="碳水(g)" width="100" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top:14px" background layout="total, prev, pager, next"
                   :total="total" :page-size="query.size" :current-page="query.current"
                   @current-change="(p) => { query.current = p; load() }" />

    <el-dialog v-model="dialog" :title="form.id ? '编辑食材' : '新增食材'" width="460px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类别">
          <el-select v-model="form.category" allow-create filterable style="width:100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="热量"><el-input-number v-model="form.calorie" :min="0" :precision="1" /></el-form-item>
        <el-form-item label="蛋白质"><el-input-number v-model="form.protein" :min="0" :precision="1" /></el-form-item>
        <el-form-item label="脂肪"><el-input-number v-model="form.fat" :min="0" :precision="1" /></el-form-item>
        <el-form-item label="碳水"><el-input-number v-model="form.carb" :min="0" :precision="1" /></el-form-item>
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
import { ingredientApi } from '../api'

const categories = ['谷物', '肉类', '蛋奶', '蔬菜', '水果', '豆类', '油脂', '水产']
const query = reactive({ current: 1, size: 10, keyword: '', category: '' })
const rows = ref([])
const total = ref(0)
const dialog = ref(false)
const form = reactive({ id: null, name: '', category: '蔬菜', calorie: 0, protein: 0, fat: 0, carb: 0 })

async function load() {
  const data = await ingredientApi.page(query)
  rows.value = data.records
  total.value = data.total
}

function openEdit(row) {
  Object.assign(form, row || { id: null, name: '', category: '蔬菜', calorie: 0, protein: 0, fat: 0, carb: 0 })
  dialog.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('请填写名称')
    return
  }
  if (form.id) {
    await ingredientApi.update(form)
  } else {
    await ingredientApi.save(form)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除食材「${row.name}」？`, '提示', { type: 'warning' })
  await ingredientApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
