<template>
  <div v-loading="loading">
    <h2 class="cj-page-title">企业工作台</h2>

    <div class="cj-kpi-grid">
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon success"><el-icon><Suitcase /></el-icon></span>
          <span>在招岗位</span>
        </div>
        <div class="cj-kpi-value">{{ openJobs }}</div>
        <div class="cj-kpi-sub">
          <el-button link type="primary" @click="router.push('/enterprise/jobs')">去管理</el-button>
        </div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon info"><el-icon><Promotion /></el-icon></span>
          <span>待处理投递</span>
        </div>
        <div class="cj-kpi-value">{{ pendingDeliveries }}</div>
        <div class="cj-kpi-sub">
          <el-button link type="primary" @click="router.push('/enterprise/delivery')">去处理</el-button>
        </div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon purple"><el-icon><OfficeBuilding /></el-icon></span>
          <span>企业资质状态</span>
        </div>
        <div class="cj-kpi-value small">
          <StatusTag type="audit" :value="info.auditStatus" size="default" />
        </div>
        <div class="cj-kpi-sub">
          <el-button link type="primary" @click="router.push('/enterprise/info')">查看资料</el-button>
        </div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon warning"><el-icon><Tickets /></el-icon></span>
          <span>待审核岗位</span>
        </div>
        <div class="cj-kpi-value">{{ pendingJobs }}</div>
        <div class="cj-kpi-sub">
          <el-button link type="primary" @click="router.push('/enterprise/job/edit')">发布新岗位</el-button>
        </div>
      </div>
    </div>

    <el-alert
      v-if="info.auditStatus === 2"
      type="error"
      show-icon
      :closable="false"
      class="alert"
      title="企业资质已被驳回"
      :description="info.auditRemark || '请修改企业资料后重新提交审核'"
    />
    <el-alert
      v-else-if="info.auditStatus === 0"
      type="warning"
      show-icon
      :closable="false"
      class="alert"
      title="企业资质待审核，审核通过后岗位才能被学生看到"
    />

    <div class="cj-card">
      <h3 class="cj-card-title">
        最新投递
        <el-button link type="primary" @click="router.push('/enterprise/delivery')">全部投递</el-button>
      </h3>
      <el-table :data="recent" stripe>
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="college" label="学院" width="140" />
        <el-table-column prop="jobTitle" label="岗位" min-width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><StatusTag type="delivery" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="投递时间" width="160">
          <template #default="{ row }">{{ shortDateTime(row.applyTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getEnterpriseInfo } from '@/api/enterprise'
import { getMyJobPage } from '@/api/job'
import { getReceivedDeliveryPage } from '@/api/delivery'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'

const router = useRouter()
const loading = ref(false)
const info = ref({})
const openJobs = ref(0)
const pendingJobs = ref(0)
const pendingDeliveries = ref(0)
const recent = ref([])

const load = async () => {
  loading.value = true
  try {
    const infoRes = await getEnterpriseInfo()
    info.value = infoRes.data

    const jobRes = await getMyJobPage({ current: 1, size: 200 })
    const jobs = jobRes.data.records || []
    openJobs.value = jobs.filter((job) => job.status === 1).length
    pendingJobs.value = jobs.filter((job) => job.auditStatus === 0).length

    const pendingRes = await getReceivedDeliveryPage({ current: 1, size: 1, status: 0 })
    pendingDeliveries.value = pendingRes.data.total

    const recentRes = await getReceivedDeliveryPage({ current: 1, size: 5 })
    recent.value = recentRes.data.records || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.cj-kpi-value.small {
  font-size: 18px;
  display: flex;
  align-items: center;
  min-height: 34px;
}

.alert {
  margin-top: 16px;
}

.cj-card {
  margin-top: 16px;
}
</style>