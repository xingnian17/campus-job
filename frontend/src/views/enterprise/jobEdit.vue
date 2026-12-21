<template>
  <div>
    <h2 class="cj-page-title">{{ isEdit ? '编辑岗位' : '发布岗位' }}</h2>
    <div class="cj-card" v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="title">
              <el-input v-model="form.title" maxlength="40" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位类别" prop="category">
              <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%">
                <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪酬" prop="salary">
              <div class="salary-row">
                <el-input-number v-model="form.salary" :min="0" :step="10" :precision="2" />
                <el-select v-model="form.salaryUnit" style="width: 120px">
                  <el-option label="元/小时" :value="1" />
                  <el-option label="元/天" :value="2" />
                  <el-option label="元/月" :value="3" />
                </el-select>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数">
              <el-input-number v-model="form.headCount" :min="1" :max="99" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作地点">
              <el-input v-model="form.workPlace" placeholder="如 校南门商业街 12 号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作时间">
              <el-input v-model="form.workTime" placeholder="如 周末 10:00-20:00" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="岗位标签" prop="tag">
              <el-input v-model="form.tag" placeholder="英文逗号分隔，如 客服,沟通,收银（推荐算法依据）" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位描述">
              <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任职要求">
              <el-input v-model="form.requireText" type="textarea" :rows="4" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSubmit">
                {{ isEdit ? '保存并重新送审' : '提交审核' }}
              </el-button>
              <el-button @click="router.push('/enterprise/jobs')">返回列表</el-button>
              <span class="cj-muted hint">提交后进入平台审核队列，审核通过才会出现在学生端岗位广场</span>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createJob, getMyJobPage, updateJob } from '@/api/job'
import { positiveNumberRule } from '@/utils/rules'

const route = useRoute()
const router = useRouter()
// 与 job_info.category 的实际取值保持一致
const categories = ['家教辅导', '校内勤工', '文案设计', '程序开发', '活动执行', '快递配送', '促销导购']

const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive({
  title: '',
  category: '',
  salary: 100,
  salaryUnit: 2,
  workPlace: '',
  workTime: '',
  headCount: 1,
  tag: '',
  description: '',
  requireText: ''
})

const rules = {
  title: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择岗位类别', trigger: 'change' }],
  salary: positiveNumberRule('请填写有效薪酬，需大于 0'),
  tag: [{ required: true, message: '请填写岗位标签，推荐算法需要用到', trigger: 'blur' }]
}

const loadEdit = async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const res = await getMyJobPage({ current: 1, size: 200 })
    const job = (res.data.records || []).find((item) => item.id === Number(route.query.id))
    if (!job) {
      ElMessage.error('岗位不存在或不属于当前企业')
      router.push('/enterprise/jobs')
      return
    }
    Object.assign(form, {
      title: job.title,
      category: job.category,
      salary: Number(job.salary),
      salaryUnit: job.salaryUnit,
      workPlace: job.workPlace,
      workTime: job.workTime,
      headCount: job.headCount,
      tag: job.tag,
      description: job.description,
      requireText: job.requireText
    })
  } finally {
    loading.value = false
  }
}

const onSubmit = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    if (isEdit.value) {
      await updateJob(Number(route.query.id), { ...form })
      ElMessage.success('岗位已修改，重新进入审核')
    } else {
      await createJob({ ...form })
      ElMessage.success('岗位已提交，等待平台审核')
    }
    router.push('/enterprise/jobs')
  } finally {
    saving.value = false
  }
}

onMounted(loadEdit)
</script>

<style scoped>
.form {
  max-width: 760px;
}

.salary-row {
  display: flex;
  gap: 8px;
}

.hint {
  margin-left: 12px;
}
</style>