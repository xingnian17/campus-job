<template>
  <div>
    <h2 class="cj-page-title">个人中心</h2>

    <div class="cj-card" v-loading="loading">
      <h3 class="cj-card-title">基本资料</h3>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="登录账号">
              <el-input :model-value="profile.username" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色">
              <StatusTag type="role" :value="profile.role" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="找回密码使用" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="选填" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="头像">
              <UploadImage v-model="form.avatar" tip="上传头像" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSave">保存资料</el-button>
              <el-button @click="passwordVisible = true">修改密码</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-width="88px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwd.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwd.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdSaving" @click="onChangePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, changePassword } from '@/api/user'
import UploadImage from '@/components/UploadImage.vue'
import StatusTag from '@/components/StatusTag.vue'
import { useUserStore } from '@/store/user'
import { emailRule, phoneRule, validateForm } from '@/utils/rules'

const store = useUserStore()
const loading = ref(false)
const saving = ref(false)
const profile = ref({})
const form = reactive({ avatar: '', phone: '', email: '' })
const formRef = ref()
const rules = { phone: phoneRule, email: emailRule }

const passwordVisible = ref(false)
const pwdRef = ref()
const pwdSaving = ref(false)
const pwd = reactive({ oldPassword: '', newPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码至少 6 位', trigger: 'blur' }
  ]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getProfile()
    profile.value = res.data
    form.avatar = res.data.avatar || ''
    form.phone = res.data.phone || ''
    form.email = res.data.email || ''
  } finally {
    loading.value = false
  }
}

const onSave = async () => {
  if (!(await validateForm(formRef.value))) return
  saving.value = true
  try {
    await updateProfile({ ...form })
    store.updateAvatar(form.avatar)
    ElMessage.success('资料已保存')
    load()
  } finally {
    saving.value = false
  }
}

const onChangePassword = async () => {
  await pwdRef.value.validate()
  pwdSaving.value = true
  try {
    await changePassword(pwd)
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    store.logout()
    window.location.href = '/login'
  } finally {
    pwdSaving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.form {
  max-width: 660px;
}
</style>