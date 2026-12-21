<template>
  <div>
    <div class="cj-page-head">
      <h1>首页 · 推荐岗位</h1>
      <span class="sub">按技能标签相似度、意向岗位与期望薪酬计算匹配度，最多展示 8 条</span>
      <span class="spacer" />
      <el-input v-model="keyword" placeholder="搜索岗位名称、类别或地点" class="search" clearable @keyup.enter="goSearch">
        <template #append>
          <el-button @click="goSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="cj-kpi-grid">
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon"><el-icon><Star /></el-icon></span>
          <span>推荐岗位</span>
        </div>
        <div class="cj-kpi-value">{{ jobs.length }}</div>
        <div class="cj-kpi-sub">按匹配度排序展示</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon success"><el-icon><TrendCharts /></el-icon></span>
          <span>平均匹配度</span>
        </div>
        <div class="cj-kpi-value">{{ avgMatch }}%</div>
        <div class="cj-kpi-sub">技能标签命中越多越高</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon info"><el-icon><Promotion /></el-icon></span>
          <span>我的投递</span>
        </div>
        <div class="cj-kpi-value">{{ appliedIds.size }}</div>
        <div class="cj-kpi-sub">查看进度与结果</div>
      </div>
      <div class="cj-kpi">
        <div class="cj-kpi-head">
          <span class="cj-kpi-icon warning"><el-icon><Bell /></el-icon></span>
          <span>平台公告</span>
        </div>
        <div class="cj-kpi-value">{{ noticeTotal }}</div>
        <div class="cj-kpi-sub">审核结果与安全提示</div>
      </div>
    </div>

    <el-alert
      v-if="needResume"
      class="tip"
      type="warning"
      show-icon
      :closable="false"
      title="完善简历中的技能标签与意向岗位，可获得更精准的推荐"
    >
      <el-button link type="primary" @click="router.push('/student/resume')">去完善简历</el-button>
    </el-alert>

    <div class="cj-card block">
      <div class="cj-card-title">
        <span>为你推荐</span>
        <router-link to="/student/jobs" class="more">查看全部 →</router-link>
      </div>
      <div v-loading="loading" class="job-grid">
        <JobCard
          v-for="job in jobs"
          :key="job.id"
          :job="job"
          :applied="appliedIds.has(job.id)"
          show-match
          @view="openJob"
          @apply="openJob"
        />
        <EmptyBox
          v-if="!loading && jobs.length === 0"
          class="grid-empty"
          title="暂时没有推荐岗位"
          desc="平台暂无在招岗位，或你的简历还没填写技能标签"
          action-text="去完善简历"
          @action="router.push('/student/resume')"
        />
      </div>
    </div>

    <div class="cj-card block">
      <div class="cj-card-title">
        <span>平台公告</span>
        <span class="cj-muted">共 {{ noticeTotal }} 条</span>
      </div>
      <EmptyBox v-if="notices.length === 0" title="暂无公告" desc="管理员发布公告后会显示在这里" />
      <div v-for="notice in notices" :key="notice.id" class="cj-notice-item">
        <div class="cj-between">
          <b>{{ notice.title }}</b>
          <span class="cj-muted">{{ shortDateTime(notice.createTime) }}</span>
        </div>
        <p class="notice-content">{{ notice.content }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { recommendJobs } from '@/api/job'
import { getNoticePage } from '@/api/notice'
import { getMyDeliveryPage } from '@/api/delivery'
import { getProfile } from '@/api/user'
import EmptyBox from '@/components/EmptyBox.vue'
import JobCard from '@/components/JobCard.vue'
import { shortDateTime } from '@/utils/format'

const router = useRouter()
const jobs = ref([])
const notices = ref([])
const noticeTotal = ref(0)
const loading = ref(false)
const keyword = ref('')
const needResume = ref(false)
const appliedIds = ref(new Set())

const avgMatch = computed(() => {
  if (!jobs.value.length) return 0
  const sum = jobs.value.reduce((acc, j) => acc + Number(j.matchScore || 0), 0)
  return Math.round((sum / jobs.value.length) * 100)
})

const openJob = (job) => router.push(`/student/job/${job.id}`)

const loadJobs = async () => {
  loading.value = true
  try {
    const res = await recommendJobs(8)
    jobs.value = res.data || []
  } finally {
    loading.value = false
  }
}

const loadApplied = async () => {
  try {
    const res = await getMyDeliveryPage({ current: 1, size: 100 })
    appliedIds.value = new Set((res.data.records || []).map((item) => item.jobId))
  } catch (e) {
    appliedIds.value = new Set()
  }
}

const goSearch = () => {
  router.push({ path: '/student/jobs', query: keyword.value ? { keyword: keyword.value } : {} })
}

onMounted(async () => {
  await Promise.all([loadJobs(), loadApplied()])
  const noticeRes = await getNoticePage({ current: 1, size: 3 })
  notices.value = noticeRes.data.records || []
  noticeTotal.value = noticeRes.data.total || notices.value.length
  const profileRes = await getProfile()
  const student = profileRes.data.studentInfo || {}
  needResume.value = !student.skillTags || !student.expectJob
})
</script>

<style scoped>
.search {
  max-width: 320px;
}

.tip {
  margin-top: 14px;
}

.block {
  margin-top: 16px;
}

.more {
  font-size: 12.5px;
  font-weight: 400;
  color: var(--cj-primary);
}

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(330px, 1fr));
  gap: 14px;
  min-height: 100px;
}

.grid-empty {
  grid-column: 1 / -1;
}

.notice-content {
  color: var(--cj-text-2);
  font-size: 13px;
  margin: 6px 0 0;
  line-height: 1.75;
}
</style>