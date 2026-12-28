<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const tab = ref('sources')

// ---------- 资讯源 ----------
const sources = ref([])
const srcVisible = ref(false)
const editingSrcId = ref(null)
const srcForm = reactive({ name: '', kind: 'RSS', url: '', useProxy: false, enabled: true })

async function loadSources() { sources.value = await http.get('/admin/sources') }
function openCreateSrc() {
  editingSrcId.value = null
  Object.assign(srcForm, { name: '', kind: 'RSS', url: '', useProxy: false, enabled: true })
  srcVisible.value = true
}
function openEditSrc(s) {
  editingSrcId.value = s.id
  Object.assign(srcForm, { name: s.name, kind: s.kind, url: s.url, useProxy: !!s.useProxy, enabled: !!s.enabled })
  srcVisible.value = true
}
async function saveSrc() {
  if (!srcForm.name.trim() || !srcForm.url.trim()) { ElMessage.warning('名称和地址不能为空'); return }
  try {
    if (editingSrcId.value) await http.put(`/admin/sources/${editingSrcId.value}`, { ...srcForm })
    else await http.post('/admin/sources', { ...srcForm })
    srcVisible.value = false
    ElMessage.success('已保存')
    await loadSources()
  } catch (e) { /* 拦截器已提示 */ }
}
async function fetchOne(s) {
  try {
    const log = await http.post(`/admin/fetch/run?sourceId=${s.id}`)
    ElMessage.success(`[${s.name}] ${log.status}：${log.message || ''}`)
    await loadSources()
    loadLogs().catch(() => {})
  } catch (e) { /* 拦截器已提示 */ }
}
async function fetchAll() {
  try {
    const r = await http.post('/admin/fetch/run')
    ElMessage.success(`抓取完成：${r.sources} 个源，成功 ${r.success}，失败 ${r.failed}，新增 ${r.newArticles} 条`)
    await loadSources()
    loadLogs().catch(() => {})
  } catch (e) { /* 拦截器已提示 */ }
}

// ---------- 抓取记录 ----------
const logs = ref([])
const logTotal = ref(0)
const logPage = ref(1)
const logSize = 10
async function loadLogs() {
  const data = await http.get('/admin/fetch/logs', { params: { page: logPage.value - 1, size: logSize } })
  logs.value = data.content
  logTotal.value = data.total
}
function changeLogPage(p) { logPage.value = p; loadLogs().catch(() => {}) }

// ---------- 用户 ----------
const users = ref([])
const userTotal = ref(0)
const userPage = ref(1)
const userKeyword = ref('')
async function loadUsers() {
  const data = await http.get('/admin/users', {
    params: { page: userPage.value - 1, size: 10, keyword: userKeyword.value || undefined }
  })
  users.value = data.content
  userTotal.value = data.total
}
function searchUsers() { userPage.value = 1; loadUsers().catch(() => {}) }
function changeUserPage(p) { userPage.value = p; loadUsers().catch(() => {}) }
async function toggleUser(u) {
  const target = u.status === 1 ? 0 : 1
  try {
    await http.put(`/admin/users/${u.id}/status`, { status: target })
    u.status = target
    ElMessage.success(target === 1 ? '已启用' : '已禁用')
  } catch (e) { /* 拦截器已提示 */ }
}

function fmt(dt) { return dt ? String(dt).replace('T', ' ').slice(0, 16) : '' }

onMounted(() => {
  loadSources().catch(() => {})
  loadLogs().catch(() => {})
  loadUsers().catch(() => {})
})
</script>

<template>
  <div class="admin">
    <el-tabs v-model="tab">
      <el-tab-pane label="资讯源管理" name="sources">
        <div class="bar">
          <el-button type="primary" @click="openCreateSrc">+ 新增资讯源</el-button>
          <el-button type="success" @click="fetchAll">立即抓取全部</el-button>
          <span class="tip">useProxy=开 的源会走 application.yml 里 app-proxy 配的代理（GitHub 需要）</span>
        </div>
        <el-table :data="sources" size="small">
          <el-table-column prop="id" label="ID" width="50" />
          <el-table-column prop="name" label="名称" width="150" />
          <el-table-column prop="kind" label="类型" width="100" />
          <el-table-column prop="url" label="地址" min-width="240" show-overflow-tooltip />
          <el-table-column label="代理" width="70">
            <template #default="{ row }">{{ row.useProxy ? '是' : '否' }}</template>
          </el-table-column>
          <el-table-column label="启用" width="70">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'" size="small">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="最近抓取" width="150">
            <template #default="{ row }">{{ fmt(row.lastFetchAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditSrc(row)">编辑</el-button>
              <el-button link type="success" @click="fetchOne(row)">抓取</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="抓取记录" name="logs">
        <div class="bar">
          <el-button size="small" @click="loadLogs().catch(() => {})">刷新</el-button>
        </div>
        <el-table :data="logs" size="small">
          <el-table-column prop="id" label="ID" width="50" />
          <el-table-column prop="sourceId" label="源ID" width="60" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="newCount" label="新增" width="60" />
          <el-table-column label="开始时间" width="150">
            <template #default="{ row }">{{ fmt(row.startedAt) }}</template>
          </el-table-column>
          <el-table-column label="结束时间" width="150">
            <template #default="{ row }">{{ fmt(row.finishedAt) }}</template>
          </el-table-column>
          <el-table-column prop="message" label="信息" min-width="200" show-overflow-tooltip />
        </el-table>
        <div class="pager">
          <el-pagination background layout="total, prev, pager, next" :total="logTotal"
                         :page-size="logSize" :current-page="logPage" @current-change="changeLogPage" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="用户管理" name="users">
        <div class="bar">
          <el-input v-model="userKeyword" placeholder="搜用户名 / 昵称" style="width: 220px" clearable
                    @keyup.enter="searchUsers" />
          <el-button @click="searchUsers">搜索</el-button>
        </div>
        <el-table :data="users" size="small">
          <el-table-column prop="id" label="ID" width="50" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="nickname" label="昵称" width="120" />
          <el-table-column prop="role" label="角色" width="80" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="注册时间" width="160">
            <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="toggleUser(row)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pager">
          <el-pagination background layout="total, prev, pager, next" :total="userTotal"
                         :page-size="10" :current-page="userPage" @current-change="changeUserPage" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="srcVisible" :title="editingSrcId ? '编辑资讯源' : '新增资讯源'" width="520px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="srcForm.name" placeholder="比如：少数派" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="srcForm.kind" style="width: 100%">
            <el-option label="RSS（普通订阅源）" value="RSS" />
            <el-option label="GITHUB_API（GitHub 搜索接口）" value="GITHUB_API" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址"><el-input v-model="srcForm.url" placeholder="https://..." /></el-form-item>
        <el-form-item label="走代理"><el-switch v-model="srcForm.useProxy" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="srcForm.enabled" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="srcVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSrc">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.admin { background: #fff; border-radius: 10px; padding: 16px 24px 28px; }
.bar { display: flex; align-items: center; flex-wrap: wrap; gap: 10px; margin-bottom: 12px; }
.tip { color: #9ca3af; font-size: 12px; }
.pager { display: flex; justify-content: center; margin-top: 10px; }
</style>
