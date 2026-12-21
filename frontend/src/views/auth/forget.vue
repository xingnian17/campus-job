<template>
  <AuthLayout title="忘记密码？<br>验证手机号就能重置。" :desc="desc" :features="features">
    <h2>找回密码</h2>
    <div class="sub">课程演示环境，短信验证码固定为 123456</div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="注册时填写的手机号" size="large" />
      </el-form-item>
      <el-form-item label="验证码" prop="code">
        <el-input v-model="form.code" placeholder="请输入 123456" size="large" />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="form.newPassword" type="password" show-password placeholder="至少 6 位" size="large" />
      </el-form-item>
      <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">重置密码</el-button>
    </el-form>

    <div class="foot">
      <span>想起密码了？</span>
      <span class="links">
        <router-link to="/login">返回登录</router-link>
        <router-link to="/register">注册新账号</router-link>
      </span>
    </div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resetPassword } from '@/api/auth'
import AuthLayout from '@/layout/AuthLayout.vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const desc = '验证码会发送到注册时填写的手机号，课程演示环境固定为 123456，5 分钟内有效。'

const features = [
  { title: '验证手机号', desc: '只对注册手机号发起重置' },
  { title: '设置新密码', desc: '6 位以上，重置后立即生效' },
  { title: '回到登录', desc: '重置完成直接用新密码登录' },
  { title: '仍有问题', desc: '联系平台管理员协助处理' }
]

const form = reactive({ phone: '', code: '', newPassword: '' })
const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入 11 位手机号', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码至少 6 位', trigger: 'blur' }
  ]
}

const onSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await resetPassword(form)
    ElMessage.success('密码已重置，请重新登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.submit {
  width: 100%;
  height: 40px;
}

.foot .links {
  display: flex;
  gap: 14px;
}

.foot a {
  color: var(--cj-primary);
}
</style>
