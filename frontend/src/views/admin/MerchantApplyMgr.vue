<template>
  <div class="apply-mgr">
    <h2 class="page-title">商户入驻审核</h2>

    <div class="stat-row">
      <div class="stat-card">
        <span class="stat-num warn">{{ stats.pending || 0 }}</span>
        <span class="stat-label">待审核</span>
      </div>
      <div class="stat-card">
        <span class="stat-num ok">{{ stats.approved || 0 }}</span>
        <span class="stat-label">已通过</span>
      </div>
      <div class="stat-card">
        <span class="stat-num bad">{{ stats.rejected || 0 }}</span>
        <span class="stat-label">已驳回</span>
      </div>
    </div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索营地名称 / 联系人 / 电话" clearable style="width: 260px" @keyup.enter="search" />
      <el-select v-model="status" placeholder="审核状态" clearable style="width: 140px" @change="search">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="campName" label="营地名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="contactName" label="联系人" width="110" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column label="所在地区" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          {{ [row.province, row.city, row.district].filter(Boolean).join(' · ') || row.regionName || '—' }}
          <span v-if="row.address" style="color:#9AA899"> / {{ row.address }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="licenseNo" label="执照号" min-width="150" show-overflow-tooltip />
      <el-table-column prop="reason" label="入驻说明" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" width="160">
        <template #default="{ row }">{{ row.createTime ? row.createTime.substring(0, 16).replace('T', ' ') : '' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="190" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button type="success" size="small" @click="approve(row)">通过</el-button>
            <el-button type="danger" size="small" plain @click="reject(row)">驳回</el-button>
          </template>
          <span v-else-if="row.status === 2" class="reject-text">{{ row.rejectReason || '已驳回' }}</span>
          <span v-else class="muted">已处理</span>
          <el-button type="danger" size="small" link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApplyList, approveApply, rejectApply, adminApplyStats, deleteApply } from '../../api/merchant'

const list = ref([])
const total = ref(0)
const page = ref(1)
const keyword = ref('')
const status = ref(null)
const loading = ref(false)
const stats = reactive({ pending: 0, approved: 0, rejected: 0 })

function statusText(s) {
  return s === 0 ? '待审核' : s === 1 ? '已通过' : '已驳回'
}
function statusType(s) {
  return s === 0 ? 'warning' : s === 1 ? 'success' : 'danger'
}

async function loadList() {
  loading.value = true
  try {
    const res = await adminApplyList({ page: page.value, pageSize: 10, status: status.value, keyword: keyword.value })
    list.value = (res.data && res.data.records) || []
    total.value = (res.data && res.data.total) || 0
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  const res = await adminApplyStats()
  Object.assign(stats, res.data || {})
}

function search() {
  page.value = 1
  loadList()
}

async function approve(row) {
  await ElMessageBox.confirm(`确认通过「${row.campName}」的入驻申请？`, '提示', { type: 'success' })
  await approveApply(row.id)
  ElMessage.success('已通过')
  loadList()
  loadStats()
}

async function reject(row) {
  const { value } = await ElMessageBox.prompt('请填写驳回原因', `驳回「${row.campName}」`, {
    confirmButtonText: '确定驳回',
    cancelButtonText: '取消',
    inputType: 'textarea'
  })
  if (!value) {
    ElMessage.warning('驳回原因不能为空')
    return
  }
  await rejectApply(row.id, value)
  ElMessage.success('已驳回')
  loadList()
  loadStats()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除这条申请记录吗？', '提示', { type: 'warning' })
  await deleteApply(row.id)
  ElMessage.success('已删除')
  loadList()
  loadStats()
}

onMounted(() => {
  loadList()
  loadStats()
})
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.stat-row { display: flex; gap: 16px; margin-bottom: 18px; }
.stat-card {
  background: #fff; border: 1px solid #EFF4ED; border-radius: 12px;
  padding: 16px 28px; display: flex; flex-direction: column; gap: 4px; min-width: 140px;
}
.stat-num { font-size: 26px; font-weight: 800; }
.stat-num.warn { color: #B08D4F; }
.stat-num.ok { color: #5B8C5A; }
.stat-num.bad { color: #C0563F; }
.stat-label { color: #6B7A66; font-size: 13px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.reject-text { color: #C0563F; font-size: 12px; margin-right: 8px; }
.muted { color: #9AA899; font-size: 12px; margin-right: 8px; }
.pager { margin-top: 20px; text-align: center; }
</style>
