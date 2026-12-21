<template>
  <div v-loading="loading">
    <div class="cj-page-head">
      <h1>数据仪表盘</h1>
      <span class="sub">平台运行数据总览 · 数据来自 MySQL 实时统计</span>
    </div>
    <div class="cj-kpi-grid">
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon"><el-icon><User /></el-icon></span>
          <span>注册学生</span>
        </div>
        <div class="cj-kpi-value">{{ stat.studentCount || 0 }}</div>
        <div class="cj-kpi-sub">其中受限账号 {{ stat.disabledUser || 0 }} 个</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon success"><el-icon><Suitcase /></el-icon></span>
          <span>在招岗位</span>
        </div>
        <div class="cj-kpi-value">{{ stat.openJobCount || 0 }}</div>
        <div class="cj-kpi-sub">岗位总数 {{ stat.jobCount || 0 }} 个</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon info"><el-icon><Promotion /></el-icon></span>
          <span>累计投递</span>
        </div>
        <div class="cj-kpi-value">{{ stat.deliveryCount || 0 }}</div>
        <div class="cj-kpi-sub">今日新增 {{ stat.todayDelivery || 0 }} 条 · 已录用 {{ stat.hireCount || 0 }}</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon purple"><el-icon><Star /></el-icon></span>
          <span>评价总数</span>
        </div>
        <div class="cj-kpi-value">{{ stat.evaluationCount || 0 }}</div>
        <div class="cj-kpi-sub">平均评分 {{ stat.avgScore || 0 }} 分</div>
      </div>
    </div>

    <div class="cj-todo">
      <div class="cj-todo-title">
        <el-icon color="#C47B00"><Bell /></el-icon>
        待办事项
      </div>
      <div v-for="item in todos" :key="item.key" class="cj-todo-item">
        <div class="cj-todo-left">
          <span class="cj-todo-dot" :class="{ none: !item.count }"></span>
          {{ item.label }}
          <span class="cj-todo-count" :class="{ none: !item.count }">{{ item.count }} 个</span>
        </div>
        <el-button v-if="item.path" size="small" plain @click="router.push(item.path)">
          {{ item.action }}
        </el-button>
        <span v-else class="cj-muted">由企业端处理</span>
      </div>
    </div>

    <div class="grid-2">
      <div class="cj-card">
        <h3 class="cj-card-title">近 7 日平台趋势</h3>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="cj-card">
        <h3 class="cj-card-title">
          投递状态分布
          <span class="cj-muted">共 {{ stat.deliveryCount || 0 }} 条投递</span>
        </h3>
        <div ref="statusRef" class="chart"></div>
      </div>
    </div>

    <div class="grid-2">
      <div class="cj-card">
        <h3 class="cj-card-title">
          各分类在招岗位
          <span class="cj-muted">仅统计已过审且在架</span>
        </h3>
        <EmptyBox
          v-if="!stat.categoryJobs || stat.categoryJobs.length === 0"
          title="还没有在招岗位"
          desc="企业发布并通过审核后，这里会显示分类分布"
        />
        <div v-else>
          <div v-for="item in stat.categoryJobs" :key="item.name" class="cj-bar-row">
            <span class="cj-bar-label">{{ item.name }}</span>
            <span class="cj-bar-track">
              <span class="cj-bar-fill" :style="{ width: barWidth(item.value) }"></span>
            </span>
            <span class="cj-bar-value">{{ item.value }}</span>
          </div>
        </div>
      </div>
      <div class="cj-card">
        <h3 class="cj-card-title">
          企业投递量 TOP5
          <span class="cj-muted">按收到的投递条数</span>
        </h3>
        <EmptyBox
          v-if="!stat.topEnterprise || stat.topEnterprise.length === 0"
          title="还没有投递数据"
          desc="学生投递后，这里会显示收到投递最多的企业"
        />
        <div v-else>
          <div v-for="(item, index) in stat.topEnterprise" :key="item.name" class="cj-rank-item">
            <span class="cj-rank-no" :class="{ top: index < 3 }">{{ index + 1 }}</span>
            <span class="cj-rank-name">{{ item.name }}</span>
            <span class="cj-rank-value">{{ item.value }} 条</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Bell, Promotion, Star, Suitcase, User } from '@element-plus/icons-vue'
import { getStatDashboard, getStatTrend } from '@/api/admin'
import EmptyBox from '@/components/EmptyBox.vue'

const router = useRouter()
const loading = ref(false)
const stat = ref({})
const trendRef = ref()
const statusRef = ref()
let trendChart = null
let statusChart = null

const todos = computed(() => [
  { key: 'ent', label: '待审核企业', count: stat.value.pendingEnterprise || 0, path: '/admin/enterprise', action: '去审核' },
  { key: 'job', label: '待审核岗位', count: stat.value.pendingJob || 0, path: '/admin/job', action: '去审核' },
  { key: 'delivery', label: '待处理投递', count: stat.value.pendingDelivery || 0, path: '', action: '' },
  { key: 'user', label: '受限账号', count: stat.value.disabledUser || 0, path: '/admin/user', action: '去查看' }
])

const barWidth = (value) => {
  const list = stat.value.categoryJobs || []
  const max = Math.max(...list.map((i) => i.value), 1)
  return `${Math.max(Math.round((value / max) * 100), 4)}%`
}

const renderTrend = (trend) => {
  if (!trendRef.value) return
  if (!trendChart) trendChart = echarts.init(trendRef.value)
  trendChart.setOption({
    color: ['#2F7A6B', '#2F6FD0', '#C47B00'],
    tooltip: { trigger: 'axis' },
    legend: { data: ['岗位数', '投递数', '录用数'], right: 0, itemHeight: 8 },
    grid: { left: 36, right: 16, top: 44, bottom: 28 },
    xAxis: { type: 'category', data: trend.dates, boundaryGap: false, axisLine: { lineStyle: { color: '#E5E8EB' } }, axisLabel: { color: '#9CA3AF' } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#F1F3F6' } }, axisLabel: { color: '#9CA3AF' } },
    series: [
      { name: '岗位数', type: 'line', smooth: true, showSymbol: true, symbolSize: 6, data: trend.jobCount },
      { name: '投递数', type: 'line', smooth: true, showSymbol: true, symbolSize: 6, data: trend.deliveryCount },
      { name: '录用数', type: 'line', smooth: true, showSymbol: true, symbolSize: 6, data: trend.hireCount }
    ]
  })
}

const renderStatus = () => {
  if (!statusRef.value) return
  if (!statusChart) statusChart = echarts.init(statusRef.value)
  const data = (stat.value.deliveryStatus || []).map((item) => ({ name: item.name, value: item.value }))
  const colors = { 待查看: '#C47B00', 已查看: '#2F6FD0', 已录用: '#12A262', 已拒绝: '#DC3B3B' }
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 条（{d}%）' },
    legend: { orient: 'vertical', right: 8, top: 'center', itemHeight: 8, textStyle: { color: '#6B7280', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['56%', '78%'],
        center: ['38%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        label: {
          show: true,
          position: 'center',
          formatter: () => `${stat.value.deliveryCount || 0}\n总投递`,
          color: '#1F2329',
          fontSize: 13,
          lineHeight: 20
        },
        emphasis: { label: { show: true } },
        labelLine: { show: false },
        data: data.map((item) => ({ ...item, itemStyle: { color: colors[item.name] || '#2F7A6B' } }))
      }
    ]
  })
}

const load = async () => {
  loading.value = true
  try {
    const [dashRes, trendRes] = await Promise.all([getStatDashboard(), getStatTrend()])
    stat.value = dashRes.data || {}
    renderTrend(trendRes.data)
    renderStatus()
  } finally {
    loading.value = false
  }
}

const resize = () => {
  trendChart?.resize()
  statusChart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  trendChart?.dispose()
  statusChart?.dispose()
})
</script>

<style scoped>
.grid-2 {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(420px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.chart {
  height: 280px;
}
</style>