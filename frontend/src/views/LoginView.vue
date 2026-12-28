<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(form.username.trim(), form.password)
    ElMessage.success('登录成功')
    router.replace(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-card">
    <h2>登录</h2>
    <el-form label-position="top" @submit.prevent="onSubmit">
      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请输入密码"
          @keyup.enter="onSubmit"
        />
      </el-form-item>
      <el-button type="primary" style="width: 100%" :loading="loading" @click="onSubmit">登录</el-button>
    </el-form>
    <div class="tip">
      还没有账号？<router-link to="/register">去注册</router-link>
    </div>
  </div>
</template>

<style scoped>
.auth-card {
  max-width: 380px; margin: 48px auto; padding: 28px 24px;
  background: #fff; border-radius: 10px; box-shadow: 0 2px 12px rgba(0, 0, 0, .06);
}
h2 { margin: 0 0 18px; font-size: 20px; }
.tip { margin-top: 14px; font-size: 13px; color: #6b7280; text-align: center; }
</style>
