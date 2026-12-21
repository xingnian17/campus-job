<template>
  <AuthLayout
    wide
    title="30 秒注册，<br>开始接第一单兼职。"
    desc="注册学生账号后完善技能标签与求职意向即可收到推荐；企业账号需填写企业名称与行业，岗位发布后由管理员审核上线。"
    :features="features"
  >
    <h2>注册</h2>
    <div class="sub">已在平台注册过？<router-link to="/login">直接登录</router-link></div>

    <div class="role-tabs two">
      <div class="role-tab" :class="{ on: form.role === 1 }" @click="switchRole(1)">
        <b>学生</b>找兼职
      </div>
      <div class="role-tab" :class="{ on: form.role === 2 }" @click="switchRole(2)">
        <b>企业</b>招人
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="登录账号" prop="username">
            <el-input v-model="form.username" placeholder="4-20 位，登录使用" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="6-20 位" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="用于找回密码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="选填" />
          </el-form-item>
        </el-col>

        <template v-if="form.role === 1">
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学院">
              <el-input v-model="form.college" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="form.major" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年级">
              <el-input v-model="form.grade" placeholder="如 2023级" />
            </el-form-item>
          </el-col>
        </template>

        <template v-else>
          <el-col :span="24">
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
          <el-col :span="24">
            <el-form-item label="经营地址">
              <el-input v-model="form.address" />
            </el-form-item>
          </el-col>
        </template>
      </el-row>

      <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">提交注册</el-button>
    </el-form>

    <div class="demo-tip">注册成功后用刚填写的账号密码登录；企业账号首次登录需先上传营业执照等待平台审核。</div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'
import { emailRule, phoneRequiredRule } from '@/utils/rules'
import AuthLayout from '@/layout/AuthLayout.vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const features = [
  { title: '学生', desc: '填技能标签 → 看推荐 → 投递 → 互评' },
  { title: '企业', desc: '发岗位 → 审投递 → 录用 → 评价学生' }
]

const form = reactive({
  role: 1,
  username: '',
  password: '',
  phone: '',
  email: '',
  realName: '',
  studentNo: '',
  college: '',
  major: '',
  grade: '',
  entName: '',
  contactName: '',
  contactPhone: '',
  address: ''
})

const rules = {
  username: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { min: 4, max: 20, message: '账号长度 4 到 20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6 到 20 位', trigger: 'blur' }
  ],
  phone: phoneRequiredRule,
  email: emailRule,
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  entName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: phoneRequiredRule
}

// 切换学生 / 企业时清掉上一身份留下的校验红字（字段本身保留，方便来回切换）
const switchRole = (role) => {
  if (form.role === role) return
  form.role = role
  nextTick(() => formRef.value?.clearValidate())
}

const onSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.role-tabs.two {
  grid-template-columns: repeat(2, 1fr);
  margin-bottom: 12px;
}

.sub {
  margin-bottom: 12px;
}

.sub a {
  color: var(--cj-primary);
}

.submit {
  width: 100%;
  height: 40px;
}

.demo-tip {
  margin-top: 10px;
}

/* 注册项比登录多，收紧行距与标签，让整页在常见屏幕高度内不用上下滚动 */
:deep(.el-form-item) {
  margin-bottom: 10px;
}

:deep(.el-form-item__label) {
  font-size: 12.5px;
  line-height: 18px;
  padding-bottom: 3px;
}

/* 校验红字放在输入框正下方（行距里已经预留了这行空间，出现红字时页面不会下移） */
:deep(.el-form-item__error) {
  position: absolute;
  top: 100%;
  left: 0;
  right: auto;
  opacity: 1 !important;
  transform: none !important;
  padding-top: 1px;
  font-size: 11px;
  line-height: 14px;
  white-space: nowrap;
}

@media (max-height: 780px) {
  /* 行距固定预留 15px 给红字，有没有红字都不改变布局 */
  :deep(.el-form-item) {
    margin-bottom: 15px;
  }

  :deep(.el-form-item__label) {
    line-height: 15px;
    padding-bottom: 2px;
  }

  :deep(.el-form-item__error) {
    padding-top: 0;
    line-height: 13px;
  }

  /* 输入框压到 30px 高，腾出红字占的那点高度 */
  :deep(.el-input__wrapper) {
    min-height: 30px;
    padding: 1px 11px;
  }

  .role-tabs.two {
    margin-bottom: 10px;
  }

  :deep(.role-tab) {
    padding: 4px;
  }

  .sub {
    margin-bottom: 6px;
  }

  .submit {
    height: 32px;
  }

  .demo-tip {
    margin-top: 3px;
    padding: 5px 10px;
  }
}
</style>