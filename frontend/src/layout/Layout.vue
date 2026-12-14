<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">健康饮食 · DietCare</div>
      <el-menu :default-active="$route.path" router class="menu" background-color="#1f2d3d" text-color="#c0c4cc" active-text-color="#ffd04b">
        <el-menu-item index="/dashboard"><el-icon><DataBoard /></el-icon><span>数据看板</span></el-menu-item>
        <el-menu-item index="/profile"><el-icon><User /></el-icon><span>健康档案</span></el-menu-item>
        <el-menu-item index="/ingredients"><el-icon><Apple /></el-icon><span>食材管理</span></el-menu-item>
        <el-menu-item index="/recipes"><el-icon><Bowl /></el-icon><span>食谱库</span></el-menu-item>
        <el-menu-item index="/records"><el-icon><Notebook /></el-icon><span>饮食记录</span></el-menu-item>
        <el-menu-item index="/plans"><el-icon><Calendar /></el-icon><span>饮食计划</span></el-menu-item>
        <el-menu-item v-if="isAdmin" index="/admin"><el-icon><Setting /></el-icon><span>用户管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="header-title">{{ $route.meta.title || '首页' }}</span>
        <div class="header-right">
          <el-tag :type="isAdmin ? 'danger' : 'success'" size="small">{{ isAdmin ? '管理员' : '普通用户' }}</el-tag>
          <span class="nickname">{{ user.nickname || user.username }}</span>
          <el-button link type="primary" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { DataBoard, User, Apple, Bowl, Notebook, Calendar, Setting } from '@element-plus/icons-vue'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.role === 'ADMIN')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #1f2d3d; }
.logo { color: #fff; font-size: 16px; font-weight: 600; padding: 20px 18px; }
.menu { border-right: none; }
.header { background: #fff; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 6px rgba(0,0,0,.06); }
.header-title { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 10px; }
.nickname { color: #606266; font-size: 14px; }
.main { padding: 18px; }
</style>
