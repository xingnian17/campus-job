<template>
  <div>
    <div class="cj-page-head">
      <h1>{{ title }}</h1>
      <span class="sub">系统通知 · 投递进展 · 公告提醒</span>
      <span class="spacer" />
      <el-select v-model="isRead" placeholder="阅读状态" clearable style="width: 130px" @change="search">
        <el-option label="未读" :value="0" />
        <el-option label="已读" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <div class="cj-card" v-loading="loading">
      <div class="cj-card-title">
        <span>全部消息</span>
        <span class="cj-muted">未读 {{ unread }} 条 · 共 {{ page.total }} 条</span>
      </div>

      <EmptyBox
        v-if="!loading && list.length === 0"
        title="暂无消息"
        desc="投递被查看、面试邀请、审核结果都会在这里通知你"
      />

      <div v-for="row in list" :key="row.id" class="cj-msg-item" :class="{ unread: row.isRead === 0 }">
        <span class="m-ico">
          <el-icon><component :is="iconOf(row.msgType)" /></el-icon>
        </span>
        <div class="m-body">
          <div class="m-head">
            <StatusTag type="msgType" :value="row.msgType" />
            <b class="m-title">{{ row.title }}</b>
            <span class="cj-muted m-time">{{ shortDateTime(row.createTime) }}</span>
          </div>
          <p class="m-content">{{ row.content }}</p>
        </div>
        <div class="m-act">
          <el-button v-if="row.isRead === 0" link type="primary" @click="markRead(row)">标记已读</el-button>
          <span v-else class="cj-muted">已读</span>
        </div>
      </div>

      <el-pagination
        v-if="page.total > page.size"
        v-model:current-page="page.current"
        v-model:page-size="page.size"
        :total="page.total"
        :page-sizes="[10, 20, 50]"
        layout="total, prev, pager, next"
        @current-change="load"
        @size-change="search"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMessagePage, readMessage } from '@/api/message'
import EmptyBox from '@/components/EmptyBox.vue'
import StatusTag from '@/components/StatusTag.vue'
import { shortDateTime } from '@/utils/format'

defineProps({
  title: { type: String, default: '消息中心' }
})

const isRead = ref(null)
const page = reactive({ current: 1, size: 10, total: 0 })
const list = ref([])
const unread = ref(0)
const loading = ref(false)

const iconOf = (type) => {
  if (Number(type) === 1) return 'Promotion'
  if (Number(type) === 2) return 'ChatDotRound'
  return 'Bell'
}

const load = async () => {
  loading.value = true
  try {
    const res = await getMessagePage({
      current: page.current,
      size: page.size,
      isRead: isRead.value === null || isRead.value === '' ? undefined : isRead.value
    })
    list.value = res.data.records
    page.total = res.data.total
    unread.value = res.data.unread
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.current = 1
  load()
}

const markRead = async (row) => {
  await readMessage(row.id)
  ElMessage.success('已标记为已读')
  load()
}

onMounted(load)
</script>

<style scoped>
.m-ico {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 34px;
  background: var(--cj-primary-bg);
  color: var(--cj-primary);
  font-size: 16px;
}

.m-body {
  flex: 1;
  min-width: 0;
}

.m-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.m-title {
  font-size: 13.5px;
  font-weight: 600;
}

.m-time {
  margin-left: auto;
}

.m-content {
  margin: 4px 0 0;
  color: var(--cj-text-2);
  font-size: 12.5px;
  line-height: 1.75;
}

.m-act {
  flex: none;
  display: flex;
  align-items: center;
}
</style>