<template>
  <div class="page-card">
    <div class="page-title">用户管理</div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索用户名/昵称" style="width:240px" clearable @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <el-table :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column label="角色" width="150">
        <template #default="{ row }">
          <el-select :model-value="row.role" size="small" @change="(v) => changeRole(row, v)">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="(v) => changeStatus(row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="180">
        <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ') }}</template>
      </el-table-column>
      <el-table-column label="操作" width="130">
        <template #default="{ row }">
          <el-button link type="primary" @click="resetPwd(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top:14px" background layout="total, prev, pager, next"
                   :total="total" :page-size="query.size" :current-page="query.current"
                   @current-change="(p) => { query.current = p; load() }" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../api'

const query = reactive({ current: 1, size: 10, keyword: '' })
const rows = ref([])
const total = ref(0)

async function load() {
  const data = await adminApi.users(query)
  rows.value = data.records
  total.value = data.total
}

async function changeStatus(row, val) {
  await adminApi.status(row.id, val ? 1 : 0)
  row.status = val ? 1 : 0
  ElMessage.success('状态已更新')
}

async function changeRole(row, role) {
  await adminApi.role(row.id, role)
  row.role = role
  ElMessage.success('角色已更新')
}

async function resetPwd(row) {
  const { value } = await ElMessageBox.prompt('请输入新密码（至少 6 位）', `重置 ${row.username} 的密码`, {
    inputPattern: /^.{6,}$/,
    inputErrorMessage: '密码至少 6 位'
  })
  await adminApi.password(row.id, value)
  ElMessage.success('密码已重置')
}

onMounted(load)
</script>
