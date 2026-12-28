<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import http from '../api/http'

const router = useRouter()

// ---------- 资讯列表 ----------
const filters = reactive({ keyword: '', category: '', sourceId: '', page: 1, size: 10 })
const categories = ['AI', '开发', '商业', '其他']
const sources = ref([])
const articles = ref([])
const total = ref(0)
const loading = ref(false)

async function loadArticles() {
  loading.value = true
  try {
    const params = { page: filters.page - 1, size: filters.size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.category) params.category = filters.category
    if (filters.sourceId) params.sourceId = filters.sourceId
    const data = await http.get('/articles', { params })
    articles.value = data.content
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() { filters.page = 1; loadArticles() }
function resetFilters() {
  filters.keyword = ''; filters.category = ''; filters.sourceId = ''
  filters.page = 1; loadArticles()
}
function changePage(p) { filters.page = p; loadArticles() }
function goDetail(id) { router.push(`/article/${id}`) }
function fmt(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

// ---------- 热词雷达 ----------
const hot = ref([])
const activeKeyword = ref('')
const trend = ref([])
const chartRef = ref(null)
let chart = null

async function loadHot() {
  try {
    hot.value = await http.get('/stats/hot', { params: { days: 7 } })
    if (hot.value.length) showTrend(hot.value[0].keyword)
  } catch (e) { /* 忽略：没数据或接口异常不影响浏览 */ }
}

async function showTrend(kw) {
  activeKeyword.value = kw
  try {
    trend.value = await http.get('/stats/trend', { params: { keyword: kw, days: 7 } })
  } catch (e) { trend.value = [] }
  await nextTick()
  renderChart()
}

function renderChart() {
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption({
    grid: { left: 34, right: 12, top: 20, bottom: 24 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: trend.value.map(p => p.date.slice(5)) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '出现次数', type: 'line', smooth: true,
      data: trend.value.map(p => p.count),
      areaStyle: { opacity: 0.12 }, symbolSize: 6
    }]
  })
}

function pickHot(kw) {
  filters.keyword = kw
  search()
  showTrend(kw)
}

function onResize() { if (chart) chart.resize() }

onMounted(async () => {
  loadArticles()
  loadHot()
  try { sources.value = await http.get('/sources') } catch (e) { /* ignore */ }
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  if (chart) chart.dispose()
})
</script>

<template>
  <div class="home">
    <el-row :gutter="16">
      <el-col :xs="24" :md="17">
        <el-card shadow="never" class="filter-card">
          <div class="filter-bar">
            <el-input v-model="filters.keyword" placeholder="搜索标题关键词" clearable style="width: 220px"
                      @keyup.enter="search" />
            <el-select v-model="filters.category" placeholder="分类" clearable style="width: 110px" @change="search">
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
            <el-select v-model="filters.sourceId" placeholder="来源" clearable style="width: 160px" @change="search">
              <el-option v-for="s in sources" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
            <el-button type="primary" @click="search">搜索</el-button>
            <el-button @click="resetFilters">重置</el-button>
          </div>
        </el-card>

        <div v-loading="loading">
          <el-card v-for="a in articles" :key="a.id" shadow="hover" class="article-card" @click="goDetail(a.id)">
            <div class="a-title">{{ a.title }}</div>
            <div v-if="a.summary" class="a-summary">{{ a.summary }}</div>
            <div class="a-meta">
              <el-tag v-if="a.category" size="small">{{ a.category }}</el-tag>
              <span>{{ a.sourceName || '未知来源' }}</span>
              <span>{{ fmt(a.publishedAt) }}</span>
              <span>浏览 {{ a.viewCount }}</span>
            </div>
          </el-card>
          <el-empty v-if="!loading && !articles.length" description="暂无资讯" />
          <div class="pager">
            <el-pagination background layout="total, prev, pager, next" :total="total"
                           :page-size="filters.size" :current-page="filters.page"
                           @current-change="changePage" />
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :md="7">
        <el-card shadow="never">
          <template #header>
            <span class="card-title">热词雷达 · 近 7 天</span>
          </template>
          <div v-if="!hot.length" class="empty-tip">暂无热词数据，抓取资讯后自动统计</div>
          <div v-for="(h, i) in hot" :key="h.keyword" class="hot-row"
               :class="{ active: h.keyword === activeKeyword }" @click="pickHot(h.keyword)">
            <span class="rank">{{ i + 1 }}</span>
            <span class="kw">{{ h.keyword }}</span>
            <span class="cnt">{{ h.count }} 次</span>
            <span class="growth" :class="{ down: h.growth < 0 }">
              {{ h.growth >= 0 ? '+' : '' }}{{ h.growth }}%
            </span>
          </div>
        </el-card>

        <el-card v-if="activeKeyword" shadow="never" style="margin-top: 16px">
          <template #header>「{{ activeKeyword }}」近 7 天趋势</template>
          <div ref="chartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.filter-card { margin-bottom: 12px; }
.filter-bar { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.article-card { margin-bottom: 12px; cursor: pointer; }
.a-title { font-size: 16px; font-weight: 600; color: #1f2937; }
.a-summary { font-size: 13px; color: #6b7280; margin: 6px 0; line-height: 1.6; }
.a-meta { display: flex; align-items: center; gap: 12px; font-size: 12px; color: #9ca3af; }
.card-title { font-weight: 600; }
.hot-row { display: flex; align-items: center; gap: 8px; padding: 6px 4px; border-radius: 6px; cursor: pointer; }
.hot-row:hover, .hot-row.active { background: #f0f7ff; }
.rank { width: 16px; font-weight: 600; color: #9ca3af; }
.kw { flex: 1; font-size: 14px; }
.cnt { color: #6b7280; font-size: 12px; }
.growth { color: #16a34a; font-size: 12px; width: 46px; text-align: right; }
.growth.down { color: #dc2626; }
.chart { height: 200px; }
.empty-tip { color: #9ca3af; font-size: 13px; }
.pager { display: flex; justify-content: center; margin-top: 8px; }
</style>
