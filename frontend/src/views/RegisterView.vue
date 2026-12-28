<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({ username: '', password: '', confirm: '', nickname: '' })
const loading = ref(false)

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('用户名和密码不能为空')
    return
  }
  if (form.username.trim().length < 3) {
    ElMessage.warning('用户名至少 3 个字符')
    return
  }
  if (form.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  if (form.password !== form.confirm) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    await auth.register({
      username: form.username.trim(),
      password: form.password,
      nickname: form.nickname.trim() || undefined
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-card">
    <h2>注册</h2>
    <el-form label-position="top" @submit.prevent="onSubmit">
      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="3~50 个字符" />
      </el-form-item>
      <el-form-item label="昵称（可选）">
        <el-input v-model="form.nickname" placeholder="不填就用用户名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
      </el-form-item>
      <el-form-item label="确认密码">
        <el-input v-model="form.confirm" type="password" show-password placeholder="再输一遍密码" />
      </el-form-item>
      <el-button type="primary" style="width: 100%" :loading="loading" @click="onSubmit">注册</el-button>
    </el-form>
    <div class="tip">
      已有账号？<router-link to="/login">去登录</router-link>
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
