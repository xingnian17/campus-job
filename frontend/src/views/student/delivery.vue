<template>
  <div>
    <h2 class="cj-page-title">我的投递</h2>
    <SearchBar>
      <el-select v-model="query.status" placeholder="投递状态" clearable style="width: 160px" @change="search">
        <el-option label="待查看" :value="0" />
        <el-option label="已查看" :value="1" />
        <el-option label="已录用" :value="2" />
        <el-option label="已拒绝" :value="3" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </SearchBar>

    <PageTable
      v-model:current="page.current"
      v-model:size="page.size"
      :data="list"
      :loading="loading"
      :total="page.total"
      @change="load"
    >
      <el-table-column prop="jobTitle" label="岗位" min-width="130" />
      <el-table-column prop="entName" label="企业" min-width="130" />
      <el-table-column label="薪酬" width="100">
        <template #default="{ row }">{{ row.salaryText }}</template>
      </el-table-column>
      <el-table-column label="状态" width="88">
        <template #default="{ row }">
          <StatusTag type="delivery" :value="row.status" />
        </template>
      </el-table-column>
      <el-table-column prop="handleRemark" label="企业反馈" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.handleRemark || '—' }}</template>
      </el-table-column>
      <el-table-column label="投递时间" width="148">
        <template #default="{ row }">{{ shortDateTime(row.applyTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 2 && !row.studentEvaluated"
            link
            type="primary"
            @click="openEval(row)"
          >
            评价企业
          </el-button>
          <span v-else-if="row.status === 2" class="cj-muted">已评价</span>
          <el-button v-else link type="primary" @click="router.push(`/student/job/${row.jobId}`)">查看岗位</el-button>
        </template>
      </el-table-column>
    </PageTable>

    <el-dialog v-model="evalVisible" title="评价企业" width="460px">
      <el-form ref="evalFormRef" :model="evalForm" :rules="evalRules" label-width="80px">
        <el-form-item label="岗位">{{ current?.jobTitle }}</el-form-item>
        <el-form-item label="评分" prop="score">
          <el-rate v-model="evalForm.score" show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input v-model="evalForm.content" type="textarea" :rows="4" maxlength="120" show-word-limit placeholder="说说工作环境、结算是否准时，帮同学避坑" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEval">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyDeliveryPage } from '@/api/delivery'
import { createEvaluation } from '@/api/evaluation'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'
import { notBlankRule, validateForm } from '@/utils/rules'

const router = useRouter()
const query = reactive({ status: null })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)

const evalVisible = ref(false)
const submitting = ref(false)
const current = ref(null)
const evalForm = reactive({ deliveryId: null, score: 5, content: '' })
const evalFormRef = ref()
const evalRules = { content: notBlankRule('评价内容不能为空，请写一句话') }

const load = async () => {
  loading.value = true
  try {
    const res = await getMyDeliveryPage({
      current: page.current,
      size: page.size,
      status: query.status === null || query.status === '' ? undefined : query.status
    })
    list.value = res.data.records
    page.total = res.data.total
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.current = 1
  load()
}

const openEval = (row) => {
  current.value = row
  evalForm.deliveryId = row.id
  evalForm.score = 5
  evalForm.content = ''
  evalVisible.value = true
}

const submitEval = async () => {
  if (!(await validateForm(evalFormRef.value))) return
  submitting.value = true
  try {
    await createEvaluation({ ...evalForm })
    ElMessage.success('评价已提交')
    evalVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>