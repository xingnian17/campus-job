<template>
  <el-tag :type="meta.tag" :size="size" effect="light" disable-transitions>
    {{ meta.text }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: { type: String, required: true },
  value: { type: [Number, String], default: null },
  size: { type: String, default: 'small' }
})

/**
 * 状态文字与配色的唯一来源，对应说明书 5.5 节枚举字典
 */
const DICT = {
  audit: {
    0: { text: '待审核', tag: 'warning' },
    1: { text: '已通过', tag: 'success' },
    2: { text: '已驳回', tag: 'danger' }
  },
  job: {
    1: { text: '招聘中', tag: 'success' },
    0: { text: '已关闭', tag: 'info' }
  },
  delivery: {
    0: { text: '待查看', tag: 'warning' },
    1: { text: '已查看', tag: 'info' },
    2: { text: '已录用', tag: 'success' },
    3: { text: '已拒绝', tag: 'danger' }
  },
  user: {
    1: { text: '正常', tag: 'success' },
    0: { text: '禁用', tag: 'danger' }
  },
  direction: {
    1: { text: '学生评企业', tag: 'primary' },
    2: { text: '企业评学生', tag: 'success' }
  },
  msgType: {
    1: { text: '系统消息', tag: 'info' },
    2: { text: '投递消息', tag: 'primary' },
    3: { text: '审核消息', tag: 'warning' }
  },
  read: {
    0: { text: '未读', tag: 'warning' },
    1: { text: '已读', tag: 'info' }
  },
  notice: {
    1: { text: '已发布', tag: 'success' },
    0: { text: '草稿', tag: 'info' }
  },
  role: {
    1: { text: '学生', tag: 'primary' },
    2: { text: '企业', tag: 'success' },
    3: { text: '管理员', tag: 'warning' }
  },
  salaryUnit: {
    1: { text: '元/小时', tag: 'info' },
    2: { text: '元/天', tag: 'info' },
    3: { text: '元/月', tag: 'info' }
  }
}

const meta = computed(() => {
  const group = DICT[props.type] || {}
  return group[props.value] || { text: '未定义', tag: 'info' }
})
</script>