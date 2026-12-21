<template>
  <div class="cj-job-card" @click="$emit('view', job)">
    <div class="cj-between">
      <span class="cj-job-title">{{ job.title }}</span>
      <span class="cj-salary">{{ salaryText(job) }}</span>
    </div>
    <p class="cj-job-ent">{{ job.entName }} · {{ job.workPlace || '工作地点待定' }}</p>

    <div class="cj-gap">
      <el-tag v-if="job.category" size="small" effect="plain">{{ job.category }}</el-tag>
      <el-tag
        v-for="tag in tags"
        :key="tag"
        size="small"
        :type="hitTags.includes(tag.toLowerCase()) ? 'success' : 'info'"
        effect="light"
      >
        {{ tag }}{{ hitTags.includes(tag.toLowerCase()) ? ' ✓' : '' }}
      </el-tag>
    </div>

    <div class="cj-job-meta">
      <span v-if="job.workTime">工作时间 {{ job.workTime }}</span>
      <span v-if="job.headCount">招 {{ job.headCount }} 人</span>
      <span v-if="job.category">{{ job.category }}</span>
    </div>

    <div class="cj-between footer">
      <span v-if="showMatch" class="cj-match-pill" :class="{ weak: (job.matchScore || 0) < 0.3 }">
        匹配度 {{ scoreText(job.matchScore) }}
        <template v-if="hitTags.length"> · 命中 {{ hitTags.join('、') }}</template>
      </span>
      <span v-else class="cj-muted">{{ shortDateTime(job.createTime) }} 发布</span>
      <span v-if="applied" class="cj-applied">已投递</span>
      <el-button v-else type="primary" size="small" @click.stop="$emit('apply', job)">投递</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { salaryText, scoreText, shortDateTime } from '@/utils/format'

const props = defineProps({
  job: { type: Object, required: true },
  applied: { type: Boolean, default: false },
  showMatch: { type: Boolean, default: false }
})

defineEmits(['view', 'apply'])

const tags = computed(() => (props.job.tag ? props.job.tag.split(',').map((t) => t.trim()).filter(Boolean) : []))
const hitTags = computed(() => (props.job.matchTags || []).map((t) => String(t).toLowerCase()))
</script>

<style scoped>
.cj-job-card {
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer {
  border-top: 1px solid var(--cj-line-soft);
  padding-top: 12px;
  margin-top: auto;
}
</style>