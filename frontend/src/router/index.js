import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据看板' } },
      { path: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '健康档案' } },
      { path: 'ingredients', component: () => import('../views/Ingredient.vue'), meta: { title: '食材管理' } },
      { path: 'recipes', component: () => import('../views/Recipe.vue'), meta: { title: '食谱库' } },
      { path: 'records', component: () => import('../views/Record.vue'), meta: { title: '饮食记录' } },
      { path: 'plans', component: () => import('../views/Plan.vue'), meta: { title: '饮食计划' } },
      { path: 'admin', component: () => import('../views/Admin.vue'), meta: { title: '用户管理', admin: true } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

// 路由守卫：未登录跳登录页，非管理员不能进用户管理
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
  if (to.meta.admin) {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    if (user.role !== 'ADMIN') {
      return '/dashboard'
    }
  }
  return true
})

export default router
