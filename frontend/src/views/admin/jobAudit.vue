<template>
  <div>
    <div class="cj-page-head">
      <h1>岗位审核</h1>
      <span class="sub">企业提交的岗位需审核后上线</span>
    </div>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="岗位名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 150px" @change="search">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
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
      <el-table-column prop="title" label="岗位名称" min-width="140" />
      <el-table-column prop="entName" label="发布企业" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.entName || '—' }}</template>
      </el-table-column>
      <el-table-column prop="category" label="类别" width="80" />
      <el-table-column label="薪酬" width="104">
        <template #default="{ row }">{{ salaryText(row) }}</template>
      </el-table-column>
      <el-table-column prop="workPlace" label="工作地点" min-width="120" show-overflow-tooltip />
      <el-table-column prop="tag" label="岗位标签" min-width="120" show-overflow-tooltip />
      <el-table-column label="审核状态" width="88">
        <template #default="{ row }"><StatusTag type="audit" :value="row.auditStatus" /></template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核意见" min-width="110" show-overflow-tooltip>
        <template #default="{ row }">{{ row.auditRemark || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="152">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="success" @click="openAudit(row, 1)">通过</el-button>
          <el-button link type="danger" @click="openAudit(row, 2)">驳回</el-button>
        </template>
      </el-table-column>
    </PageTable>

    <el-drawer v-model="detailVisible" title="岗位详情" size="480px">
      <template v-if="current">
        <h3 style="margin-top: 0">{{ current.title }}</h3>
        <p class="cj-muted">{{ current.category }} · {{ salaryText(current) }} · 招聘 {{ current.headCount }} 人</p>
        <p><b>发布企业：</b>{{ current.entName || '—' }}</p>
        <el-divider />
        <p><b>工作地点：</b>{{ current.workPlace || '待定' }}</p>
        <p><b>工作时间：</b>{{ current.workTime || '待定' }}</p>
        <p><b>岗位标签：</b>{{ current.tag || '—' }}</p>
        <p><b>岗位描述：</b>{{ current.description || '—' }}</p>
        <p><b>任职要求：</b>{{ current.requireText || '—' }}</p>
      </template>
    </el-drawer>

    <el-dialog v-model="dialogVisible" :title="form.auditStatus === 1 ? '通过岗位审核' : '驳回岗位审核'" width="460px">
      <el-form ref="auditFormRef" :model="form" :rules="auditRules" label-width="88px">
        <el-form-item label="岗位">{{ current?.title }}</el-form-item>
        <el-form-item label="审核意见" prop="auditRemark">
          <el-input v-model="form.auditRemark" type="textarea" :rows="3" maxlength="120" show-word-limit :placeholder="form.auditStatus === 2 ? '驳回必须填写原因，将通知企业' : '选填'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auditJob, getJobAuditPage } from '@/api/admin'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { salaryText } from '@/utils/format'
import { notBlankRule, validateForm } from '@/utils/rules'

const query = reactive({ keyword: '', auditStatus: 0 })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const detailVisible = ref(false)
const dialogVisible = ref(false)
const current = ref(null)
const form = reactive({ auditStatus: 1, auditRemark: '' })
const auditFormRef = ref()

/** 驳回时审核意见必填 */
const auditRules = computed(() => ({
  auditRemark: form.auditStatus === 2 ? notBlankRule('请填写驳回原因，企业会收到该说明') : []
}))

const load = async () => {
  loading.value = true
  try {
    const res = await getJobAuditPage({
      current: page.current,
      size: page.size,
      keyword: query.keyword || undefined,
      auditStatus: query.auditStatus === null || query.auditStatus === '' ? undefined : query.auditStatus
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

const openDetail = (row) => {
  current.value = row
  detailVisible.value = true
}

const openAudit = (row, status) => {
  current.value = row
  form.auditStatus = status
  form.auditRemark = ''
  dialogVisible.value = true
}

const submit = async () => {
  if (!(await validateForm(auditFormRef.value))) return
  submitting.value = true
  try {
    await auditJob(current.value.id, { ...form })
    ElMessage.success('审核结果已保存，并已通知企业')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>