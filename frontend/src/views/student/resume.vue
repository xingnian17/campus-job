<template>
  <div>
    <h2 class="cj-page-title">我的简历</h2>
    <div class="cj-card" v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名">
              <el-input :model-value="form.realName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学号">
              <el-input :model-value="form.studentNo" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学院">
              <el-input v-model="form.college" placeholder="如 计算机学院" />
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
          <el-col :span="12">
            <el-form-item label="意向岗位" prop="expectJob">
              <el-input v-model="form.expectJob" placeholder="如 家教、促销、客服" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="技能标签" prop="skillTags">
              <el-input v-model="form.skillTags" placeholder="英文逗号分隔，如 Java,Vue,客服" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望薪酬" prop="expectSalary">
              <el-input-number v-model="form.expectSalary" :min="0" :step="10" :precision="2" />
              <span class="unit">元/天</span>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="简历自述" prop="resume">
              <el-input v-model="form.resume" type="textarea" :rows="6" maxlength="500" show-word-limit placeholder="介绍你的优势、经历与可出勤时间" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSave">保存简历</el-button>
              <el-button @click="load">重置</el-button>
              <span class="cj-muted hint">技能标签越多，推荐匹配度越准；投递时需至少命中一个岗位标签</span>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getResume, saveResume } from '@/api/student'

const formRef = ref()
const loading = ref(false)
const saving = ref(false)
const form = reactive({
  realName: '',
  studentNo: '',
  college: '',
  major: '',
  grade: '',
  skillTags: '',
  expectJob: '',
  expectSalary: null,
  resume: ''
})

const rules = {
  skillTags: [{ required: true, message: '请填写技能标签，投递岗位时需校验', trigger: 'blur' }],
  expectJob: [{ required: true, message: '请填写意向岗位', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getResume()
    Object.assign(form, res.data)
    form.expectSalary = res.data.expectSalary ? Number(res.data.expectSalary) : null
  } finally {
    loading.value = false
  }
}

const onSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveResume(form)
    ElMessage.success('简历已保存')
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

.unit {
  margin-left: 8px;
  color: var(--cj-text-2);
}

.hint {
  margin-left: 12px;
}
</style>