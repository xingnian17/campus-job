<template>
  <div>
    <div class="cj-page-head">
      <h1>企业资质审核</h1>
      <span class="sub">待核验营业执照与门店信息</span>
    </div>
    <SearchBar>
      <el-input v-model="query.keyword" placeholder="企业名称" clearable style="width: 220px" @keyup.enter="search" />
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
      <el-table-column prop="entName" label="企业名称" min-width="140" />
      <el-table-column prop="contactName" label="联系人" width="82" />
      <el-table-column prop="contactPhone" label="联系电话" width="118" />
      <el-table-column prop="address" label="经营地址" min-width="140" show-overflow-tooltip />
      <el-table-column label="资质图片" width="96">
        <template #default="{ row }">
          <el-image
            v-if="row.licenseImg"
            :src="row.licenseImg"
            :preview-src-list="[row.licenseImg]"
            preview-teleported
            fit="cover"
            class="license-thumb"
            :title="row.licenseImg"
          >
            <template #error>
              <span class="thumb-fallback">图片失效</span>
            </template>
            <template #placeholder>
              <span class="thumb-fallback">加载中</span>
            </template>
          </el-image>
          <span v-else class="thumb-fallback empty">未上传</span>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" width="88">
        <template #default="{ row }"><StatusTag type="audit" :value="row.auditStatus" /></template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核意见" min-width="110" show-overflow-tooltip>
        <template #default="{ row }">{{ row.auditRemark || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="112">
        <template #default="{ row }">
          <el-button link type="success" @click="openAudit(row, 1)">通过</el-button>
          <el-button link type="danger" @click="openAudit(row, 2)">驳回</el-button>
        </template>
      </el-table-column>
    </PageTable>

    <el-dialog v-model="dialogVisible" :title="form.auditStatus === 1 ? '通过企业审核' : '驳回企业审核'" width="460px">
      <el-form ref="auditFormRef" :model="form" :rules="auditRules" label-width="88px">
        <el-form-item label="企业">{{ current?.entName }}</el-form-item>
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
import { auditEnterprise, getEnterpriseAuditPage } from '@/api/admin'
import PageTable from '@/components/PageTable.vue'
import SearchBar from '@/components/SearchBar.vue'
import StatusTag from '@/components/StatusTag.vue'
import { notBlankRule, validateForm } from '@/utils/rules'

const query = reactive({ keyword: '', auditStatus: 0 })
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const current = ref(null)
const form = reactive({ auditStatus: 1, auditRemark: '' })
const auditFormRef = ref()

/** 驳回时审核意见必填，通过时选填 */
const auditRules = computed(() => ({
  auditRemark: form.auditStatus === 2 ? notBlankRule('请填写驳回原因，企业会收到该说明') : []
}))

const load = async () => {
  loading.value = true
  try {
    const res = await getEnterpriseAuditPage({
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
    await auditEnterprise(current.value.id, { ...form })
    ElMessage.success('审核结果已保存，并已通知企业')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.license-thumb {
  width: 64px;
  height: 34px;
  border-radius: 4px;
  overflow: hidden;
  background: #f2f3f5;
}

/* 占位文案固定单行（4 个字 11px ≈ 44px，64px 内不会折行） */
.thumb-fallback {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 34px;
  border-radius: 4px;
  background: #f2f3f5;
  color: var(--cj-text-3);
  font-size: 11px;
  line-height: 1;
  letter-spacing: 0;
  white-space: nowrap;
  overflow: hidden;
  word-break: keep-all;
}

.thumb-fallback.empty {
  color: #b0b6bf;
}
</style>