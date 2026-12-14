<template>
  <div>
    <h2 class="page-title">评论管理</h2>

    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" clearable style="width: 140px" @change="loadList">
        <el-option label="已通过" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="loadList">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="campName" label="所属营地" width="160" />
      <el-table-column label="评分" width="120">
        <template #default="{ row }">
          <el-rate :model-value="row.rating" disabled size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="用户评论" min-width="240" show-overflow-tooltip />
      <el-table-column prop="merchantReply" label="商户回复" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.merchantReply">{{ row.merchantReply }}</span>
          <span v-else style="color:#C0563F">未回复</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success" effect="light">正常</el-tag>
          <el-tag v-else type="danger" effect="light">下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发表时间" width="160">
        <template #default="{ row }">{{ row.createTime?.substring(0, 16).replace('T', ' ') }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openReply(row)">
            {{ row.merchantReply ? '修改回复' : '回复' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" v-model:current-page="page" @current-change="loadList" />
    </div>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复评论" width="500px" destroy-on-close>
      <div v-if="replyingTo" class="reply-meta">
        <el-rate :model-value="replyingTo.rating" disabled size="small" style="vertical-align:middle" />
        <span style="margin-left:8px;color:#6B7A66">{{ replyingTo.campName }}</span>
      </div>
      <div v-if="replyingTo" class="user-comment">「{{ replyingTo.content }}」</div>
      <el-input
        v-model="replyText"
        type="textarea"
        :rows="4"
        maxlength="300"
        show-word-limit
        :placeholder="replyingTo?.merchantReply ? '修改回复内容' : '请输入回复内容'"
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchantComment } from '../../api/merchant'

const list = ref([])
const total = ref(0)
const page = ref(1)
const status = ref(null)
const loading = ref(false)

const replyVisible = ref(false)
const replyText = ref('')
const replying = ref(false)
const replyingTo = ref(null)

async function loadList() {
  loading.value = true
  try {
    const res = await merchantComment.list({ page: page.value, pageSize: 10, status: status.value })
    list.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openReply(row) {
  replyingTo.value = row
  replyText.value = row.merchantReply || ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyText.value.trim()) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  replying.value = true
  try {
    await merchantComment.reply(replyingTo.value.id, replyText.value.trim())
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadList()
  } finally {
    replying.value = false
  }
}

onMounted(loadList)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; align-items: center; }
.pager { margin-top: 20px; text-align: center; }
.reply-meta { margin-bottom: 8px; }
.user-comment { background: #F5F7F3; border-radius: 6px; padding: 10px 14px; color: #6B7A66; font-size: 14px; margin-bottom: 14px; }
</style>
