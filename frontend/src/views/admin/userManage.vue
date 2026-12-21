<template>
  <div>
    <div class="cj-page-head">
      <h1>用户管理</h1>
      <span class="sub">账号状态与角色维护</span>
    </div>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="账号或手机号" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.role" placeholder="角色" clearable style="width: 140px" @change="search">
        <el-option label="学生" :value="1" />
        <el-option label="企业" :value="2" />
        <el-option label="管理员" :value="3" />
      </el-select>
      <el-select v-model="query.status" placeholder="账号状态" clearable style="width: 140px" @change="search">
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="openEvaluation">评价查看</el-button>
    </SearchBar>

    <PageTable
      v-model:current="page.current"
      v-model:size="page.size"
      :data="list"
      :loading="loading"
      :total="page.total"
      @change="load"
    >
      <el-table-column prop="username" label="登录账号" min-width="120" />
      <el-table-column label="角色" width="88">
        <template #default="{ row }"><StatusTag type="role" :value="row.role" /></template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="118" />
      <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="88">
        <template #default="{ row }"><StatusTag type="user" :value="row.status" /></template>
      </el-table-column>
      <el-table-column label="注册时间" width="148">
        <template #default="{ row }">{{ shortDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-switch
            v-if="row.role !== 3"
            :model-value="row.status === 1"
            inline-prompt
            active-text="启用"
            inactive-text="禁用"
            @change="(val) => toggleStatus(row, val)"
          />
          <span v-else class="cj-muted">预置账号</span>
        </template>
      </el-table-column>
    </PageTable>

    <el-dialog v-model="evalVisible" title="评价查看" width="880px">
      <div class="cj-flex" style="margin-bottom: 16px">
        <el-input v-model="evalQuery.toUserId" placeholder="被评价人用户ID（可空）" style="width: 240px" />
        <el-button type="primary" @click="loadEvaluations">查询</el-button>
        <span class="cj-muted">按被评价人筛选，留空查看全部评价</span>
      </div>
      <el-table :data="evaluations" stripe>
        <el-table-column label="方向" width="96">
          <template #default="{ row }"><StatusTag type="direction" :value="row.direction" /></template>
        </el-table-column>
        <el-table-column prop="fromName" label="评价人" width="96" />
        <el-table-column prop="toName" label="被评价人" width="96" />
        <el-table-column prop="jobTitle" label="关联岗位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="score" label="评分" width="72" />
        <el-table-column prop="content" label="评价内容" min-width="150" show-overflow-tooltip />
        <el-table-column label="时间" width="142">
          <template #default="{ row }">{{ shortDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="evalPage.total"
          :current-page="evalPage.current"
          :page-size="evalPage.size"
          @current-change="onEvalPageChange"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserPage, updateUserStatus } from '@/api/admin'
import { getEvaluationPage } from '@/api/evaluation'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'

const query = reactive({ keyword: '', role: null, status: null })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)

const evalVisible = ref(false)
const evaluations = ref([])
const evalQuery = reactive({ toUserId: '' })
const evalPage = reactive({ current: 1, size: 10, total: 0 })

const load = async () => {
  loading.value = true
  try {
    const res = await getUserPage({
      current: page.current,
      size: page.size,
      keyword: query.keyword || undefined,
      role: query.role === null || query.role === '' ? undefined : query.role,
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

const toggleStatus = async (row, enabled) => {
  const target = enabled ? 1 : 0
  await ElMessageBox.confirm(
    enabled ? `确认启用账号 ${row.username}？` : `确认禁用账号 ${row.username}？禁用后无法登录。`,
    '操作确认',
    { type: 'warning' }
  )
  await updateUserStatus(row.id, target)
  ElMessage.success(target === 1 ? '账号已启用' : '账号已禁用')
  load()
}

const openEvaluation = () => {
  evalVisible.value = true
  evalPage.current = 1
  loadEvaluations()
}

const loadEvaluations = async () => {
  const res = await getEvaluationPage({
    current: evalPage.current,
    size: evalPage.size,
    toUserId: evalQuery.toUserId ? Number(evalQuery.toUserId) : undefined
  })
  evaluations.value = res.data.records
  evalPage.total = res.data.total
}

const onEvalPageChange = (val) => {
  evalPage.current = val
  loadEvaluations()
}

onMounted(load)
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>