<template>
  <div>
    <h2 class="cj-page-title">岗位管理</h2>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="岗位名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 150px" @change="search">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="router.push('/enterprise/job/edit')">发布新岗位</el-button>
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
      <el-table-column prop="category" label="类别" width="80" />
      <el-table-column label="薪酬" width="100">
        <template #default="{ row }">{{ salaryText(row) }}</template>
      </el-table-column>
      <el-table-column label="审核" width="88">
        <template #default="{ row }"><StatusTag type="audit" :value="row.auditStatus" /></template>
      </el-table-column>
      <el-table-column label="状态" width="88">
        <template #default="{ row }"><StatusTag type="job" :value="row.status" /></template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核意见" min-width="110" show-overflow-tooltip>
        <template #default="{ row }">{{ row.auditRemark || '—' }}</template>
      </el-table-column>
      <el-table-column label="发布时间" width="148">
        <template #default="{ row }">{{ shortDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="176">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push({ path: '/enterprise/job/edit', query: { id: row.id } })">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '关闭' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </PageTable>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyJobPage, updateJobStatus } from '@/api/job'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { salaryText, shortDateTime } from '@/utils/format'

const router = useRouter()
const query = reactive({ keyword: '', auditStatus: null })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await getMyJobPage({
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

const toggleStatus = async (row) => {
  const target = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    target === 1 ? `确认上架岗位《${row.title}》？` : `确认关闭岗位《${row.title}》？关闭后学生端不再展示。`,
    '操作确认',
    { type: 'warning' }
  )
  await updateJobStatus(row.id, target)
  ElMessage.success(target === 1 ? '岗位已上架' : '岗位已关闭')
  load()
}

onMounted(load)
</script>