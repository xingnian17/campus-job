<template>
  <AuthLayout title="把课余时间，<br>换成靠谱的一份收入。" :desc="desc" :features="features">
    <h2>登录</h2>
    <div class="sub">选择身份后使用手机号 / 账号登录</div>

    <div class="role-tabs">
      <div
        v-for="r in roles"
        :key="r.value"
        class="role-tab"
        :class="{ on: form.role === r.value }"
        @click="form.role = r.value"
      >
        <b>{{ r.label }}</b>{{ r.tip }}
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
      <el-form-item :label="form.role === 'admin' ? '管理员账号' : '手机号'" prop="username">
        <el-input v-model="form.username" :placeholder="form.role === 'admin' ? '请输入管理员账号' : '请输入 11 位手机号'" clearable size="large" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" />
      </el-form-item>
      <div class="foot">
        <span>演示密码 123456</span>
        <span class="links">
          <router-link to="/forget">忘记密码</router-link>
          <router-link to="/register">注册新账号</router-link>
        </span>
      </div>
      <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">登录</el-button>
    </el-form>

    <div class="demo-tip">
      一键体验（密码都是 <code>123456</code>）：
      <div class="btn-row">
        <el-button size="small" @click="quick('student')">学生 13800000011</el-button>
        <el-button size="small" @click="quick('company')">企业 13900000001</el-button>
        <el-button size="small" @click="quick('admin')">管理员 admin</el-button>
      </div>
    </div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'
import AuthLayout from '@/layout/AuthLayout.vue'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)

const roles = [
  { value: 'student', label: '学生', tip: '找兼职' },
  { value: 'company', label: '企业', tip: '招人' },
  { value: 'admin', label: '管理员', tip: '管平台' }
]

const desc = '学生填一份简历就能找兼职，企业发布岗位经平台审核后上线，投递、录用、互评全流程都在这里完成。'

const features = [
  { title: '校内岗位，就近兼职', desc: '家教、校内勤工、餐饮促销，通勤可控' },
  { title: '企业资质先审核', desc: '营业执照经平台核验后才对外展示' },
  { title: '投递有回音', desc: '随时查看进度，录用后可互相评价' },
  { title: '全程不收费', desc: '投递与沟通免费，遇到收费可直接举报' }
]

const form = reactive({ username: '', password: '', role: 'student' })
const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const quick = (role) => {
  form.role = role
  form.username = role === 'admin' ? 'admin' : role === 'company' ? '13900000001' : '13800000011'
  form.password = '123456'
}

const onSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login({ username: form.username, password: form.password })
    store.setLogin(res.data)
    ElMessage.success(`欢迎回来，${res.data.name}`)
    router.push(store.homePath)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.foot .links {
  display: flex;
  gap: 14px;
}

.foot a {
  color: var(--cj-text-2);
}

.foot a:last-child {
  color: var(--cj-primary);
}
</style>