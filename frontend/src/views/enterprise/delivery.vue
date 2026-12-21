<template>
  <div>
    <h2 class="cj-page-title">投递管理</h2>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="岗位名称或学生姓名" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="投递状态" clearable style="width: 150px" @change="search">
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
      <el-table-column prop="studentName" label="学生" width="90" />
      <el-table-column prop="college" label="学院" width="120" show-overflow-tooltip />
      <el-table-column prop="jobTitle" label="投递岗位" min-width="130" />
      <el-table-column label="期望薪酬" width="100">
        <template #default="{ row }">{{ row.expectSalary ?? '—' }} 元/天</template>
      </el-table-column>
      <el-table-column label="状态" width="88">
        <template #default="{ row }"><StatusTag type="delivery" :value="row.status" /></template>
      </el-table-column>
      <el-table-column label="投递时间" width="148">
        <template #default="{ row }">{{ shortDateTime(row.applyTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="208">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">查看简历</el-button>
          <el-button
            v-if="row.status === 0 || row.status === 1"
            link
            type="success"
            @click="openHandle(row, 2)"
          >
            录用
          </el-button>
          <el-button
            v-if="row.status === 0 || row.status === 1"
            link
            type="danger"
            @click="openHandle(row, 3)"
          >
            拒绝
          </el-button>
          <el-button
            v-if="row.status === 2 && !row.entEvaluated"
            link
            type="warning"
            @click="openEval(row)"
          >
            评价学生
          </el-button>
        </template>
      </el-table-column>
    </PageTable>

    <el-drawer v-model="detailVisible" title="学生简历" size="480px">
      <el-descriptions :column="1" border v-if="current">
        <el-descriptions-item label="姓名">{{ current.studentName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ current.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="学院专业">{{ current.college }} / {{ current.major }}</el-descriptions-item>
        <el-descriptions-item label="年级">{{ current.grade || '—' }}</el-descriptions-item>
        <el-descriptions-item label="技能标签">{{ current.skillTags || '—' }}</el-descriptions-item>
        <el-descriptions-item label="意向岗位">{{ current.expectJob || '—' }}</el-descriptions-item>
        <el-descriptions-item label="期望薪酬">{{ current.expectSalary || '—' }} 元/天</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ current.phone || '—' }}</el-descriptions-item>
        <el-descriptions-item label="投递留言">{{ current.applyRemark || '—' }}</el-descriptions-item>
        <el-descriptions-item label="简历自述">{{ current.resume || '—' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <el-dialog v-model="handleVisible" :title="handleForm.status === 2 ? '录用确认' : '拒绝投递'" width="460px">
      <el-form ref="handleFormRef" :model="handleForm" :rules="handleRules" label-width="88px">
        <el-form-item label="学生">{{ current?.studentName }}</el-form-item>
        <el-form-item label="反馈说明" prop="handleRemark">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" maxlength="120" show-word-limit :placeholder="handleForm.status === 3 ? '拒绝必须说明原因，将通知学生' : '可填写录用说明，将通知学生'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="evalVisible" title="评价学生" width="460px">
      <el-form ref="evalFormRef" :model="evalForm" :rules="evalRules" label-width="88px">
        <el-form-item label="学生">{{ current?.studentName }}</el-form-item>
        <el-form-item label="评分" prop="score">
          <el-rate v-model="evalForm.score" show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input v-model="evalForm.content" type="textarea" :rows="3" maxlength="120" show-word-limit placeholder="写点具体表现，方便其他同学参考" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getReceivedDeliveryPage, handleDelivery } from '@/api/delivery'
import { createEvaluation } from '@/api/evaluation'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'
import { notBlankRule, validateForm } from '@/utils/rules'

const query = reactive({ keyword: '', status: null })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const current = ref(null)

const detailVisible = ref(false)
const handleVisible = ref(false)
const evalVisible = ref(false)
const handleForm = reactive({ status: 2, handleRemark: '' })
const handleFormRef = ref()
const evalFormRef = ref()

/** 拒绝时必须写明原因，录用时选填 */
const handleRules = computed(() => ({
  handleRemark: handleForm.status === 3 ? notBlankRule('请填写拒绝原因，学生会在消息中心看到') : []
}))
const evalRules = { content: notBlankRule('评价内容不能为空，请写一句话') }
const evalForm = reactive({ deliveryId: null, score: 5, content: '' })

const load = async () => {
  loading.value = true
  try {
    const res = await getReceivedDeliveryPage({
      current: page.current,
      size: page.size,
      keyword: query.keyword || undefined,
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

const openDetail = async (row) => {
  current.value = row
  detailVisible.value = true
  if (row.status === 0) {
    await handleDelivery(row.id, { status: 1 })
    load()
  }
}

const openHandle = (row, status) => {
  current.value = row
  handleForm.status = status
  handleForm.handleRemark = ''
  handleVisible.value = true
}

const submitHandle = async () => {
  if (!(await validateForm(handleFormRef.value))) return
  submitting.value = true
  try {
    await handleDelivery(current.value.id, { ...handleForm })
    ElMessage.success(handleForm.status === 2 ? '已录用并通知学生' : '已拒绝并通知学生')
    handleVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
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