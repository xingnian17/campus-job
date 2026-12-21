<template>
  <div class="page-table">
    <el-table
      :data="data"
      v-loading="loading"
      stripe
      :row-style="{ height: '48px' }"
      empty-text="暂无数据"
    >
      <slot />
      <template #empty>
        <EmptyBox :text="emptyText" />
      </template>
    </el-table>
    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next, sizes"
        :total="total"
        :current-page="current"
        :page-size="size"
        :page-sizes="[10, 20, 50]"
        @current-change="onCurrentChange"
        @size-change="onSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import EmptyBox from './EmptyBox.vue'

defineProps({
  data: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  total: { type: Number, default: 0 },
  current: { type: Number, default: 1 },
  size: { type: Number, default: 10 },
  emptyText: { type: String, default: '暂无数据' }
})

const emit = defineEmits(['update:current', 'update:size', 'change'])

const onCurrentChange = (val) => {
  emit('update:current', val)
  emit('change')
}

const onSizeChange = (val) => {
  emit('update:size', val)
  emit('update:current', 1)
  emit('change')
}
</script>

<style scoped>
.page-table {
  background: #ffffff;
  border-radius: 8px;
  padding: 8px 16px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>