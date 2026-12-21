<template>
  <div v-loading="loading">
    <el-page-header content="岗位详情" @back="router.back()" class="back" />

    <div v-if="job" class="cj-card">
      <div class="cj-between head">
        <div>
          <h2 class="title">{{ job.title }}</h2>
          <div class="cj-gap">
            <el-tag v-if="job.category" size="small" effect="plain">{{ job.category }}</el-tag>
            <el-tag v-for="tag in splitTags(job.tag)" :key="tag" size="small" type="info">{{ tag }}</el-tag>
          </div>
        </div>
        <div class="right">
          <div class="cj-salary big">{{ salaryText(job) }}</div>
          <el-button type="primary" :disabled="applied" @click="openApply">
            {{ applied ? '已投递' : '立即投递' }}
          </el-button>
        </div>
      </div>

      <el-descriptions :column="2" border class="desc">
        <el-descriptions-item label="企业名称">{{ job.entName }}</el-descriptions-item>
        <el-descriptions-item label="招聘人数">{{ job.headCount }} 人</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ job.workPlace || '待定' }}</el-descriptions-item>
        <el-descriptions-item label="工作时间">{{ job.workTime || '待定' }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <StatusTag type="audit" :value="job.auditStatus" />
        </el-descriptions-item>
        <el-descriptions-item label="岗位状态">
          <StatusTag type="job" :value="job.status" />
        </el-descriptions-item>
      </el-descriptions>

      <div class="cj-section">
        <h3 class="cj-card-title">岗位描述</h3>
        <p class="text">{{ job.description || '暂无描述' }}</p>
      </div>
      <div class="cj-section">
        <h3 class="cj-card-title">任职要求</h3>
        <p class="text">{{ job.requireText || '暂无要求' }}</p>
      </div>
      <div class="cj-section">
        <h3 class="cj-card-title">企业简介</h3>
        <p class="text">{{ job.entIntro || '暂无简介' }}</p>
        <p class="cj-muted">企业地址：{{ job.entAddress || '未填写' }}</p>
      </div>
    </div>

    <el-dialog v-model="applyVisible" title="投递岗位" width="480px">
      <el-form label-width="88px">
        <el-form-item label="岗位">{{ job?.title }}</el-form-item>
        <el-form-item label="投递留言">
          <el-input v-model="applyRemark" type="textarea" :rows="4" maxlength="120" show-word-limit placeholder="简单介绍自己的优势，方便企业快速了解" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doApply">确认投递</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJobDetail } from '@/api/job'
import { applyJob, getMyDeliveryPage } from '@/api/delivery'
import StatusTag from '@/components/StatusTag.vue'
import { salaryText } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const job = ref(null)
const loading = ref(false)
const applied = ref(false)
const applyVisible = ref(false)
const applyRemark = ref('')
const submitting = ref(false)

const splitTags = (tags) => (tags ? tags.split(',').map((t) => t.trim()).filter(Boolean) : [])

const load = async () => {
  loading.value = true
  try {
    const res = await getJobDetail(route.params.id)
    job.value = res.data
    const my = await getMyDeliveryPage({ current: 1, size: 100 })
    applied.value = (my.data.records || []).some((item) => item.jobId === Number(route.params.id))
  } finally {
    loading.value = false
  }
}

const openApply = () => {
  applyVisible.value = true
}

const doApply = async () => {
  submitting.value = true
  try {
    await applyJob(job.value.id, applyRemark.value)
    ElMessage.success('投递成功，请留意消息通知')
    applyVisible.value = false
    applied.value = true
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.back {
  margin-bottom: 16px;
}

.head {
  align-items: flex-start;
  margin-bottom: 24px;
}

.title {
  margin: 0 0 8px;
  font-size: 20px;
}

.right {
  text-align: right;
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: flex-end;
}

.big {
  font-size: 22px;
}

.text {
  color: var(--cj-text-2);
  line-height: 1.8;
  margin: 0;
  white-space: pre-wrap;
}
</style>