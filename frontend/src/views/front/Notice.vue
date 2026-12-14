<template>
  <div class="notice-page container">
    <div class="page-head">
      <h2>平台公告与露营须知</h2>
      <p>出行前请仔细阅读，安全露营更安心</p>
    </div>
    <el-tabs v-model="activeType" @tab-change="loadList">
      <el-tab-pane label="平台公告" name="公告" />
      <el-tab-pane label="露营须知" name="须知" />
    </el-tabs>
    <div class="list" v-loading="loading">
      <el-card v-for="n in list" :key="n.id" class="item" shadow="hover">
        <h3 @click="viewDetail(n.id)">{{ n.title }}</h3>
        <p class="time">{{ formatDate(n.createTime) }}</p>
        <p class="preview">{{ n.content ? n.content.substring(0, 80) + '...' : '' }}</p>
      </el-card>
    </div>

    <el-dialog v-model="detailVisible" :title="detail ? detail.title : ''" width="640px">
      <div v-if="detail" style="line-height: 1.8; white-space: pre-wrap">{{ detail.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList, getNoticeDetail } from '../../api/camp'

const activeType = ref('公告')
const list = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)

function formatDate(t) { return t ? t.substring(0, 10) : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await getNoticeList(activeType.value)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function viewDetail(id) {
  const res = await getNoticeDetail(id)
  detail.value = res.data
  detailVisible.value = true
}

onMounted(loadList)
</script>

<style scoped>
.notice-page { padding: 32px 20px 60px; }
.page-head { text-align: center; margin-bottom: 12px; }
.page-head h2 { margin: 0 0 8px; color: #2F3E2E; font-size: 24px; font-weight: 800; }
.page-head p { margin: 0; color: #9AA899; font-size: 13px; }
.item { margin-bottom: 16px; cursor: pointer; border-radius: 12px; border-left: 3px solid #5B8C5A; }
.item h3 { color: #2F3E2E; margin: 0 0 8px; font-size: 16px; font-weight: 700; transition: color .2s; }
.item:hover h3 { color: #5B8C5A; }
.time { color: #9AA899; font-size: 13px; margin-bottom: 8px; }
.preview { color: #6B7A66; font-size: 14px; margin: 0; line-height: 1.7; }
</style>
