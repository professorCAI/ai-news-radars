<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'

const router = useRouter()
const tab = ref('subs')
const categories = ['AI', '开发', '商业', '其他']

// ---------- 订阅 ----------
const subs = ref([])
const newKeyword = ref('')
async function loadSubs() { subs.value = await http.get('/subscriptions') }
async function addSub() {
  const kw = newKeyword.value.trim()
  if (!kw) { ElMessage.warning('请输入关键词'); return }
  try {
    await http.post('/subscriptions', { keyword: kw })
    newKeyword.value = ''
    ElMessage.success('订阅成功')
    await loadSubs()
  } catch (e) { /* 拦截器已提示 */ }
}
async function delSub(row) {
  try { await http.delete(`/subscriptions/${row.id}`); await loadSubs() } catch (e) { /* ignore */ }
}

// ---------- 收藏 ----------
const favs = ref([])
async function loadFavs() { favs.value = await http.get('/favorites') }
async function delFav(row) {
  try { await http.delete(`/favorites/${row.id}`); await loadFavs() } catch (e) { /* ignore */ }
}

// ---------- 规则哨兵 ----------
const rules = ref([])
const sources = ref([])
const ruleVisible = ref(false)
const editingId = ref(null)
const ruleForm = reactive({ name: '', keyword: '', sourceId: null, category: '', autoFavorite: true, notify: true, enabled: true })

async function loadRules() { rules.value = await http.get('/rules') }
function openCreateRule() {
  editingId.value = null
  Object.assign(ruleForm, { name: '', keyword: '', sourceId: null, category: '', autoFavorite: true, notify: true, enabled: true })
  ruleVisible.value = true
}
function openEditRule(r) {
  editingId.value = r.id
  Object.assign(ruleForm, {
    name: r.name, keyword: r.keyword || '', sourceId: r.sourceId, category: r.category || '',
    autoFavorite: !!r.autoFavorite, notify: !!r.notify, enabled: !!r.enabled
  })
  ruleVisible.value = true
}
async function saveRule() {
  if (!ruleForm.name.trim()) { ElMessage.warning('请输入规则名称'); return }
  const body = {
    name: ruleForm.name.trim(),
    keyword: ruleForm.keyword.trim() || null,
    sourceId: ruleForm.sourceId || null,
    category: ruleForm.category || null,
    autoFavorite: ruleForm.autoFavorite,
    notify: ruleForm.notify,
    enabled: ruleForm.enabled
  }
  try {
    if (editingId.value) await http.put(`/rules/${editingId.value}`, body)
    else await http.post('/rules', body)
    ruleVisible.value = false
    ElMessage.success('已保存')
    await loadRules()
  } catch (e) { /* 拦截器已提示 */ }
}
async function delRule(r) {
  try {
    await ElMessageBox.confirm(`删除规则「${r.name}」？`, '提示', { type: 'warning' })
  } catch (e) { return }
  try { await http.delete(`/rules/${r.id}`); await loadRules() } catch (e) { /* ignore */ }
}
function ruleCondition(r) {
  const parts = []
  if (r.keyword) parts.push(`标题含「${r.keyword}」`)
  if (r.sourceId) {
    const s = sources.value.find(x => x.id === r.sourceId)
    parts.push(`来源：${s ? s.name : '#' + r.sourceId}`)
  }
  if (r.category) parts.push(`分类：${r.category}`)
  return parts.join(' + ') || '（无条件）'
}

// ---------- 通知 ----------
const notices = ref([])
const unread = ref(0)
async function loadNotices() {
  notices.value = await http.get('/notifications')
  unread.value = await http.get('/notifications/unread-count')
}
async function readOne(n) {
  if (!n.readFlag) {
    try { await http.put(`/notifications/${n.id}/read`); await loadNotices() } catch (e) { /* ignore */ }
  }
  if (n.articleId) router.push(`/article/${n.articleId}`)
}
async function readAll() {
  try { await http.put('/notifications/read-all'); await loadNotices() } catch (e) { /* ignore */ }
}

function fmt(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

onMounted(async () => {
  try { sources.value = await http.get('/sources') } catch (e) { /* ignore */ }
  loadSubs().catch(() => {})
  loadFavs().catch(() => {})
  loadRules().catch(() => {})
  loadNotices().catch(() => {})
})
</script>

<template>
  <div class="me">
    <el-tabs v-model="tab">
      <el-tab-pane label="我的订阅" name="subs">
        <div class="bar">
          <el-input v-model="newKeyword" placeholder="订阅关键词，如 AI、大模型" style="width: 260px"
                    @keyup.enter="addSub" />
          <el-button type="primary" @click="addSub">订阅</el-button>
          <span class="tip">订阅词会参与热词统计；想让「命中就通知」，去「规则哨兵」配规则</span>
        </div>
        <el-table :data="subs" size="small" empty-text="还没有订阅">
          <el-table-column prop="keyword" label="关键词" width="220" />
          <el-table-column label="订阅时间" width="200">
            <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button link type="danger" @click="delSub(row)">取消订阅</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="我的收藏" name="favs">
        <el-table :data="favs" size="small" empty-text="还没有收藏">
          <el-table-column label="标题">
            <template #default="{ row }">
              <router-link :to="`/article/${row.id}`">{{ row.title }}</router-link>
            </template>
          </el-table-column>
          <el-table-column prop="sourceName" label="来源" width="130" />
          <el-table-column label="发布时间" width="170">
            <template #default="{ row }">{{ fmt(row.publishedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="danger" @click="delFav(row)">取消收藏</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane name="rules">
        <template #label>规则哨兵</template>
        <div class="bar">
          <el-button type="primary" @click="openCreateRule">+ 新建规则</el-button>
          <span class="tip">你自己立的哨兵：每天抓取时，命中条件的资讯自动收藏 / 发通知给你</span>
        </div>
        <el-table :data="rules" size="small" empty-text="还没有规则，点上面按钮新建一条">
          <el-table-column prop="name" label="规则名称" width="140" />
          <el-table-column label="条件">
            <template #default="{ row }">{{ ruleCondition(row) }}</template>
          </el-table-column>
          <el-table-column label="命中动作" width="180">
            <template #default="{ row }">
              <el-tag v-if="row.autoFavorite" size="small" type="success" style="margin-right: 4px">自动收藏</el-tag>
              <el-tag v-if="row.notify" size="small" type="warning">站内通知</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="70">
            <template #default="{ row }">{{ row.enabled ? '启用' : '停用' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="130">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditRule(row)">编辑</el-button>
              <el-button link type="danger" @click="delRule(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane name="notices">
        <template #label>通知{{ unread ? `（${unread} 条未读）` : '' }}</template>
        <div class="bar">
          <el-button size="small" :disabled="!unread" @click="readAll">全部标为已读</el-button>
        </div>
        <el-empty v-if="!notices.length" description="还没有通知：去「规则哨兵」建一条规则，下次抓取命中就会通知你" />
        <div v-for="n in notices" :key="n.id" class="notice-row" :class="{ unread: !n.readFlag }" @click="readOne(n)">
          <span v-if="!n.readFlag" class="dot"></span>
          <span class="content">{{ n.content }}</span>
          <span class="time">{{ fmt(n.createdAt) }}</span>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="ruleVisible" :title="editingId ? '编辑规则' : '新建规则'" width="480px">
      <el-form label-width="84px">
        <el-form-item label="规则名称">
          <el-input v-model="ruleForm.name" placeholder="比如：AI 动态" />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="ruleForm.keyword" placeholder="标题包含该词才命中（可空）" />
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="ruleForm.sourceId" clearable placeholder="不限来源" style="width: 100%">
            <el-option v-for="s in sources" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="ruleForm.category" clearable placeholder="不限分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动收藏"><el-switch v-model="ruleForm.autoFavorite" /></el-form-item>
        <el-form-item label="站内通知"><el-switch v-model="ruleForm.notify" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="ruleForm.enabled" /></el-form-item>
      </el-form>
      <div class="tip">至少设置一个条件（关键词 / 来源 / 分类），否则保存不了。</div>
      <template #footer>
        <el-button @click="ruleVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.me { background: #fff; border-radius: 10px; padding: 16px 24px 28px; }
.bar { display: flex; align-items: center; flex-wrap: wrap; gap: 10px; margin-bottom: 12px; }
.tip { color: #9ca3af; font-size: 12px; }
.notice-row { display: flex; align-items: center; gap: 8px; padding: 10px 6px; border-bottom: 1px solid #f1f5f9; cursor: pointer; }
.notice-row:hover { background: #f8fafc; }
.notice-row .content { flex: 1; font-size: 14px; color: #4b5563; }
.notice-row.unread .content { color: #1f2937; font-weight: 600; }
.notice-row .time { font-size: 12px; color: #9ca3af; }
.dot { width: 8px; height: 8px; border-radius: 50%; background: #ef4444; flex: none; }
</style>
