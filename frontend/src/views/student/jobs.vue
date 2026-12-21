<template>
  <div>
    <div class="cj-between head">
      <h2 class="cj-page-title">岗位广场</h2>
      <span class="cj-muted">共 {{ page.total }} 个在招岗位</span>
    </div>

    <SearchBar>
      <el-input v-model="query.keyword" placeholder="岗位名称、类别、标签、地点" clearable style="width: 240px" @keyup.enter="search" />
      <el-select v-model="query.salarySort" placeholder="薪酬排序" clearable style="width: 150px">
        <el-option label="薪酬从低到高" value="asc" />
        <el-option label="薪酬从高到低" value="desc" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </SearchBar>

    <div class="chips">
      <span class="chip" :class="{ on: query.category === '' }" @click="pickCategory('')">全部</span>
      <span
        v-for="item in categories"
        :key="item"
        class="chip"
        :class="{ on: query.category === item }"
        @click="pickCategory(item)"
      >
        {{ item }}
      </span>
    </div>

    <div v-loading="loading" class="job-grid">
      <JobCard
        v-for="job in list"
        :key="job.id"
        :job="job"
        :applied="appliedIds.has(job.id)"
        @view="openJob"
        @apply="openJob"
      />
      <EmptyBox
        v-if="!loading && list.length === 0"
        class="grid-empty"
        title="没有找到匹配的岗位"
        desc="试试换一个关键字，或者清空筛选条件"
        action-text="清空筛选"
        @action="reset"
      />
    </div>

    <div v-if="page.total > page.size" class="pager">
      <el-pagination
        v-model:current-page="page.current"
        :page-size="page.size"
        :total="page.total"
        layout="prev, pager, next"
        background
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getJobPage } from '@/api/job'
import { getMyDeliveryPage } from '@/api/delivery'
import SearchBar from '@/components/SearchBar.vue'
import JobCard from '@/components/JobCard.vue'
import EmptyBox from '@/components/EmptyBox.vue'

const router = useRouter()
const route = useRoute()
// 与 job_info.category 的实际取值保持一致（02 演示数据与 DataInitializer 共用这套词）
const categories = ['家教辅导', '校内勤工', '文案设计', '程序开发', '活动执行', '快递配送', '促销导购']

const query = reactive({
  keyword: route.query.keyword || '',
  category: '',
  salarySort: ''
})
const page = reactive({ current: 1, size: 9, total: 0 })
const list = ref([])
const loading = ref(false)
const appliedIds = ref(new Set())

const openJob = (job) => router.push(`/student/job/${job.id}`)

const load = async () => {
  loading.value = true
  try {
    const res = await getJobPage({
      current: page.current,
      size: page.size,
      keyword: query.keyword || undefined,
      category: query.category || undefined,
      salarySort: query.salarySort || undefined
    })
    list.value = res.data.records
    page.total = res.data.total
  } finally {
    loading.value = false
  }
}

const loadApplied = async () => {
  try {
    const res = await getMyDeliveryPage({ current: 1, size: 100 })
    appliedIds.value = new Set((res.data.records || []).map((item) => item.jobId))
  } catch (e) {
    appliedIds.value = new Set()
  }
}

const search = () => {
  page.current = 1
  load()
}

const pickCategory = (value) => {
  query.category = value
  search()
}

const reset = () => {
  query.keyword = ''
  query.category = ''
  query.salarySort = ''
  search()
}

onMounted(async () => {
  await Promise.all([load(), loadApplied()])
})
</script>

<style scoped>
.head {
  margin-bottom: 12px;
}

.head .cj-page-title {
  margin: 0;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 4px 0 16px;
}

.chip {
  padding: 5px 14px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--cj-line);
  color: var(--cj-text-2);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.chip:hover {
  border-color: #cfe0da;
  color: var(--cj-primary);
}

.chip.on {
  background: var(--cj-primary-bg);
  border-color: #cfe0da;
  color: var(--cj-primary);
  font-weight: 600;
}

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  min-height: 120px;
}

.grid-empty {
  grid-column: 1 / -1;
  background: #fff;
  border: 1px solid var(--cj-line-soft);
  border-radius: var(--cj-radius);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>