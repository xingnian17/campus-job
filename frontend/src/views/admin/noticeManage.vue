<template>
  <div>
    <div class="cj-page-head">
      <h1>公告管理</h1>
      <span class="sub">草稿保存后手动发布</span>
    </div>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="公告标题" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="公告状态" clearable style="width: 150px" @change="search">
        <el-option label="已发布" :value="1" />
        <el-option label="草稿" :value="0" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button type="primary" @click="openEdit(null)">新增公告</el-button>
    </SearchBar>

    <PageTable
      v-model:current="page.current"
      v-model:size="page.size"
      :data="list"
      :loading="loading"
      :total="page.total"
      @change="load"
    >
      <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
      <el-table-column prop="content" label="正文" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="88">
        <template #default="{ row }"><StatusTag type="notice" :value="row.status" /></template>
      </el-table-column>
      <el-table-column label="更新时间" width="148">
        <template #default="{ row }">{{ shortDateTime(row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </PageTable>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '新增公告'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="60" show-word-limit />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">直接发布</el-radio>
            <el-radio :value="0">存为草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createNotice, deleteNotice, getNoticePage, updateNotice } from '@/api/notice'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'

const query = reactive({ keyword: '', status: null })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', content: '', status: 1 })

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告正文', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getNoticePage({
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

const openEdit = (row) => {
  form.id = row?.id || null
  form.title = row?.title || ''
  form.content = row?.content || ''
  form.status = row?.status ?? 1
  dialogVisible.value = true
}

const submit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) {
      await updateNotice(form.id, { title: form.title, content: form.content, status: form.status })
      ElMessage.success('公告已更新')
    } else {
      await createNotice({ title: form.title, content: form.content, status: form.status })
      ElMessage.success('公告已保存')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确认删除公告《${row.title}》？`, '操作确认', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('公告已删除')
  load()
}

onMounted(load)
</script>