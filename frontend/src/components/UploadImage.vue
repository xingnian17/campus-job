<template>
  <div class="upload-image">
    <el-upload
      class="uploader"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="doUpload"
      accept="image/*"
    >
      <div v-if="modelValue && !failed" class="preview">
        <img :src="modelValue" alt="已上传图片" @error="failed = true" />
        <div class="mask">点击更换</div>
      </div>
      <div v-else class="placeholder">
        <el-icon><Plus /></el-icon>
        <span>{{ failed ? '图片失效，点击重新上传' : tip }}</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/user'

const props = defineProps({
  modelValue: { type: String, default: '' },
  tip: { type: String, default: '上传图片' }
})
const emit = defineEmits(['update:modelValue'])

// 图片地址失效（文件被删、路径写错）时退回上传占位，避免出现浏览器破图
const failed = ref(false)
watch(() => props.modelValue, () => { failed.value = false })

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size / 1024 / 1024 > 5) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const doUpload = async ({ file }) => {
  const res = await uploadImage(file)
  emit('update:modelValue', res.data)
  ElMessage.success('上传成功')
}
</script>

<style scoped>
.uploader :deep(.el-upload) {
  border: 1px dashed var(--cj-line);
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.preview {
  position: relative;
  width: 160px;
  height: 110px;
}

.preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.preview .mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.preview:hover .mask {
  opacity: 1;
}

.placeholder {
  width: 160px;
  height: 110px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--cj-text-2);
  font-size: 12px;
}
</style>