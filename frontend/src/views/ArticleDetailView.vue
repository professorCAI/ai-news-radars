<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const article = ref(null)
const favorited = ref(false)

async function load() {
  try {
    article.value = await http.get(`/articles/${route.params.id}`)
  } catch (e) { /* 拦截器已提示 */ }
  if (article.value && auth.isLoggedIn) {
    try {
      const favs = await http.get('/favorites')
      favorited.value = favs.some(a => a.id === article.value.id)
    } catch (e) { /* ignore */ }
  }
}

async function toggleFav() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    if (favorited.value) {
      await http.delete(`/favorites/${article.value.id}`)
      favorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await http.post(`/favorites/${article.value.id}`)
      favorited.value = true
      ElMessage.success('已收藏')
    }
  } catch (e) { /* 拦截器已提示 */ }
}

function fmt(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

onMounted(load)
</script>

<template>
  <div v-if="article" class="detail">
    <el-button text @click="router.back()">← 返回</el-button>
    <h1 class="title">{{ article.title }}</h1>
    <div class="meta">
      <el-tag v-if="article.category" size="small">{{ article.category }}</el-tag>
      <span>{{ article.sourceName || '未知来源' }}</span>
      <span>发布于 {{ fmt(article.publishedAt) }}</span>
      <span>浏览 {{ article.viewCount }}</span>
    </div>
    <el-divider />
    <p class="summary">{{ article.summary || '暂无摘要，点下方按钮看原文。' }}</p>
    <div class="actions">
      <el-button type="primary" @click="toggleFav">{{ favorited ? '取消收藏' : '收藏' }}</el-button>
      <a class="orig-link" :href="article.url" target="_blank" rel="noopener">阅读原文 ↗</a>
    </div>
  </div>
  <el-empty v-else description="加载中..." />
</template>

<style scoped>
.detail { background: #fff; border-radius: 10px; padding: 24px 28px; }
.title { font-size: 24px; margin: 12px 0 8px; line-height: 1.4; }
.meta { display: flex; align-items: center; gap: 14px; color: #6b7280; font-size: 13px; }
.summary { font-size: 15px; line-height: 1.8; color: #374151; }
.actions { display: flex; align-items: center; gap: 16px; margin-top: 20px; }
.orig-link { color: #409eff; font-size: 14px; }
</style>
