<template>
  <div class="login-wrap">
    <div class="login-card">
      <h2 class="title">个性化健康饮食系统</h2>
      <p class="sub">按身体数据生成食谱与一周饮食计划</p>
      <el-form :model="form" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" @keyup.enter="login" />
        </el-form-item>
        <el-button type="primary" style="width:100%" :loading="loading" @click="login">登 录</el-button>
        <div class="foot">
          <span>还没有账号？</span>
          <el-button link type="primary" @click="dialog = true">立即注册</el-button>
        </div>
      </el-form>
      <div class="hint">演示账号：admin / admin123　user1 / 123456</div>
    </div>

    <el-dialog v-model="dialog" title="注册账号" width="380px">
      <el-form :model="reg" label-position="top">
        <el-form-item label="用户名"><el-input v-model="reg.username" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="reg.nickname" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="reg.password" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="register">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const loading = ref(false)
const dialog = ref(false)
const form = reactive({ username: '', password: '' })
const reg = reactive({ username: '', nickname: '', password: '' })

async function login() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await authApi.login(form)
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}

async function register() {
  if (!reg.username || reg.password.length < 6) {
    ElMessage.warning('用户名必填，密码至少 6 位')
    return
  }
  await authApi.register(reg)
  ElMessage.success('注册成功，请登录')
  dialog.value = false
  form.username = reg.username
}
</script>

<style scoped>
.login-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #2b5876, #4e4376);
}
.login-card {
  width: 380px;
  background: #fff;
  border-radius: 14px;
  padding: 30px 28px 22px;
  box-shadow: 0 20px 50px rgba(0,0,0,.25);
}
.title { margin: 0 0 6px; font-size: 20px; text-align: center; }
.sub { margin: 0 0 18px; text-align: center; color: #909399; font-size: 12px; }
.foot { margin-top: 14px; text-align: center; font-size: 13px; color: #909399; }
.hint { margin-top: 10px; font-size: 12px; color: #c0c4cc; text-align: center; }
</style>
