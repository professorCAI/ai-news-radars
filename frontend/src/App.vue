<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const router = useRouter()
const auth = useAuthStore()

onMounted(() => {
  if (auth.isLoggedIn) {
    auth.fetchMe().catch(() => {})
  }
})

function onLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="layout">
    <header class="header">
      <div class="left">
        <div class="brand" @click="router.push('/')">星阅 StarRead</div>
        <nav class="nav">
          <router-link to="/">资讯</router-link>
          <router-link v-if="auth.isLoggedIn" to="/me">我的</router-link>
          <router-link v-if="auth.user?.role === 'ADMIN'" to="/admin">管理后台</router-link>
        </nav>
      </div>
      <div class="right">
        <template v-if="auth.isLoggedIn">
          <span class="hello">
            {{ auth.user?.nickname || auth.user?.username }}
            （{{ auth.user?.role === 'ADMIN' ? '管理员' : '用户' }}）
          </span>
          <el-button size="small" @click="onLogout">退出登录</el-button>
        </template>
        <template v-else>
          <el-button size="small" @click="router.push('/login')">登录</el-button>
          <el-button size="small" type="primary" @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.layout { min-height: 100vh; display: flex; flex-direction: column; }
.header {
  height: 56px; padding: 0 24px; background: #fff; border-bottom: 1px solid #e5e7eb;
  display: flex; align-items: center; justify-content: space-between;
}
.left { display: flex; align-items: center; gap: 28px; }
.brand { font-size: 18px; font-weight: 600; cursor: pointer; }
.nav { display: flex; gap: 18px; }
.nav a { color: #4b5563; font-size: 14px; }
.nav a.router-link-active { color: #409eff; font-weight: 600; }
.right { display: flex; align-items: center; gap: 10px; }
.hello { font-size: 13px; color: #6b7280; }
.main { flex: 1; padding: 24px; max-width: 1180px; width: 100%; margin: 0 auto; }
</style>
