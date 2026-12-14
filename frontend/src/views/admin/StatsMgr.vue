<template>
  <div class="stats-mgr">
    <h2 class="page-title">数据统计</h2>

    <el-card shadow="never" class="chart-card">
      <template #header><span class="card-head">近 30 天订单与营收</span></template>
      <div ref="trendRef" class="chart-box"></div>
    </el-card>

    <el-card shadow="never" class="chart-card">
      <template #header><span class="card-head">热门营地 Top 10</span></template>
      <div ref="hotRef" class="chart-box"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDaily, getHotCamps } from '../../api/stats'

const trendRef = ref(null)
const hotRef = ref(null)
let trendChart, hotChart

async function load() {
  const [d, h] = await Promise.all([getDaily(30), getHotCamps(10)])
  await nextTick()
  renderTrend(d.data || [])
  renderHot(h.data || [])
}

function renderTrend(data) {
  trendChart = echarts.init(trendRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '营收(元)'], textStyle: { color: '#2F3E2E' } },
    grid: { left: 50, right: 60, top: 40, bottom: 40 },
    xAxis: { type: 'category', data: data.map(i => i.date), axisLine: { lineStyle: { color: '#C5D9BE' } } },
    yAxis: [
      { type: 'value', name: '订单数', splitLine: { lineStyle: { color: '#EFF4ED' } } },
      { type: 'value', name: '营收(元)', splitLine: { show: false } }
    ],
    dataZoom: [{ type: 'inside' }, { type: 'slider', height: 16, bottom: 8 }],
    series: [
      { name: '订单数', type: 'line', smooth: true, data: data.map(i => i.orderCount), itemStyle: { color: '#5B8C5A' }, lineStyle: { width: 3 } },
      { name: '营收(元)', type: 'bar', yAxisIndex: 1, data: data.map(i => i.revenue), itemStyle: { color: '#B08D4F', borderRadius: [4, 4, 0, 0] } }
    ]
  })
}

function renderHot(data) {
  hotChart = echarts.init(hotRef.value)
  hotChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 140, right: 60, top: 24, bottom: 40 },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#EFF4ED' } } },
    yAxis: { type: 'category', data: data.map(i => i.campName).reverse(), axisLine: { lineStyle: { color: '#C5D9BE' } } },
    series: [{
      name: '预约数',
      type: 'bar',
      data: data.map(i => i.orderCount).reverse(),
      barWidth: 20,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#9BBE94' },
          { offset: 1, color: '#5B8C5A' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  })
}

function resize() {
  trendChart?.resize()
  hotChart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', resize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  trendChart?.dispose()
  hotChart?.dispose()
})
</script>

<style scoped>
.page-title { margin: 0 0 20px; color: #2F3E2E; font-size: 22px; font-weight: 700; }
.chart-card { border-radius: 12px; border: 1px solid #EFF4ED; margin-bottom: 20px; }
.card-head { color: #2F3E2E; font-weight: 600; font-size: 15px; }
.chart-box { height: 360px; }
</style>
