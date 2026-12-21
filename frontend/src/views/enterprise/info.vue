<template>
  <div>
    <h2 class="cj-page-title">企业资料</h2>
    <div class="cj-card" v-loading="loading">
      <el-alert
        v-if="info.auditStatus !== undefined"
        :type="auditType"
        :closable="false"
        show-icon
        class="alert"
        :title="auditTitle"
        :description="info.auditRemark || ''"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="企业名称" prop="entName">
              <el-input v-model="form.entName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经营地址">
              <el-input v-model="form.address" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="资质图片">
              <div>
                <UploadImage v-model="form.licenseImg" tip="上传营业执照或门店照片" />
                <div class="cj-muted">保存后企业资质将重新进入待审核状态</div>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="企业简介">
              <el-input v-model="form.intro" type="textarea" :rows="5" maxlength="300" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSave">保存资料</el-button>
              <el-button @click="load">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getEnterpriseInfo, saveEnterpriseInfo } from '@/api/enterprise'
import { phoneRequiredRule } from '@/utils/rules'
import UploadImage from '@/components/UploadImage.vue'

const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const info = ref({})
const form = reactive({
  entName: '',
  contactName: '',
  contactPhone: '',
  address: '',
  licenseImg: '',
  intro: ''
})

const rules = {
  entName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: phoneRequiredRule
}

const auditType = computed(() => {
  if (info.value.auditStatus === 1) return 'success'
  if (info.value.auditStatus === 2) return 'error'
  return 'warning'
})

const auditTitle = computed(() => {
  if (info.value.auditStatus === 1) return '企业资质已通过审核'
  if (info.value.auditStatus === 2) return '企业资质被驳回'
  return '企业资质待审核'
})

const load = async () => {
  loading.value = true
  try {
    const res = await getEnterpriseInfo()
    info.value = res.data
    Object.assign(form, {
      entName: res.data.entName,
      contactName: res.data.contactName,
      contactPhone: res.data.contactPhone,
      address: res.data.address,
      licenseImg: res.data.licenseImg,
      intro: res.data.intro
    })
  } finally {
    loading.value = false
  }
}

const onSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveEnterpriseInfo({ ...form })
    ElMessage.success('资料已保存，等待平台重新审核')
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.form {
  max-width: 720px;
}

.alert {
  margin-bottom: 24px;
}
</style>