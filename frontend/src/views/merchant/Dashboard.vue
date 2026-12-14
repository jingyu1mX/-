<template>
  <div>
    <h2 class="page-title">Dashboard</h2>

    <el-row :gutter="16">
      <el-col :span="6" v-for="item in statCards" :key="item.label">
        <el-card class="stat-card" shadow="never">
          <div class="stat-icon" :style="{ background: item.bg }">{{ item.icon }}</div>
          <div class="stat-text">
            <div class="stat-num">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="never" class="panel">
          <template #header><b>快速操作</b></template>
          <div class="actions">
            <el-button type="primary" plain @click="$router.push('/merchant/camps')">＋ 新增营地</el-button>
            <el-button plain @click="$router.push('/merchant/orders')">查看订单</el-button>
            <el-button plain @click="$router.push('/merchant/comments')">回复评论</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="panel">
          <template #header><b>最近概览</b></template>
          <ul class="tip-list">
            <li>共有营地 <b>{{ stats.campCount }}</b> 个，其中上架 <b>{{ stats.onlineCount }}</b> 个</li>
            <li>累计订单 <b>{{ stats.orderCount }}</b> 笔，待支付 <b>{{ stats.pendingOrderCount }}</b> 笔</li>
            <li>累计评论 <b>{{ stats.commentCount }}</b> 条，待回复 <b>{{ stats.pendingCommentCount }}</b> 条</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { merchantStats } from '../../api/merchant'

const stats = ref({
  campCount: 0, onlineCount: 0, offlineCount: 0,
  orderCount: 0, pendingOrderCount: 0,
  commentCount: 0, pendingCommentCount: 0
})

const statCards = computed(() => [
  { label: '营地总数', value: stats.value.campCount, icon: '🏕', bg: '#E8F0E5' },
  { label: '上架中', value: stats.value.onlineCount, icon: '✓', bg: '#DCEDE0' },
  { label: '累计订单', value: stats.value.orderCount, icon: '📦', bg: '#F0E6D4' },
  { label: '待回复评论', value: stats.value.pendingCommentCount, icon: '💬', bg: '#E5ECF0' }
])

async function load() {
  try {
    const res = await merchantStats.overview()
    stats.value = res.data
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.stat-card { display: flex; align-items: center; gap: 16px; border-radius: 12px; border: none; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 28px; }
.stat-num { font-size: 26px; font-weight: 800; color: #2F3E2E; }
.stat-label { color: #9AA899; font-size: 13px; margin-top: 2px; }
.panel { border-radius: 12px; border: 1px solid #EFF4ED; }
.actions { display: flex; gap: 12px; flex-wrap: wrap; }
.tip-list { margin: 0; padding-left: 20px; color: #6B7A66; }
.tip-list li { margin-bottom: 8px; }
.tip-list b { color: #2F3E2E; }
</style>
