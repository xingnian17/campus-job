<template>
  <div class="cj-empty">
    <el-icon :size="30"><DocumentDelete /></el-icon>
    <div class="cj-empty-title">{{ title || text }}</div>
    <div v-if="desc" class="cj-empty-desc">{{ desc }}</div>
    <slot>
      <el-button v-if="actionText" type="primary" plain size="small" @click="$emit('action')">
        {{ actionText }}
      </el-button>
    </slot>
  </div>
</template>

<script setup>
import { DocumentDelete } from '@element-plus/icons-vue'

defineProps({
  title: { type: String, default: '' },
  text: { type: String, default: '' },
  desc: { type: String, default: '' },
  actionText: { type: String, default: '' }
})
defineEmits(['action'])
</script>