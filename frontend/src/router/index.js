import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/article/:id', name: 'article', component: () => import('../views/ArticleDetailView.vue') },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue') },
  { path: '/me', name: 'me', component: () => import('../views/MeView.vue'), meta: { requiresAuth: true } },
  { path: '/admin', name: 'admin', component: () => import('../views/AdminView.vue'), meta: { requiresAuth: true, requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：需要登录的页面没 token 就跳登录页；/admin 还要求 ADMIN 角色
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if ((to.path === '/login' || to.path === '/register') && token) {
    return '/'
  }
  if (to.meta.requiresAdmin) {
    let role = ''
    try { role = JSON.parse(localStorage.getItem('user') || '{}').role } catch (e) { role = '' }
    if (role !== 'ADMIN') return '/'
  }
})

export default router
