<template>
  <div class="cj-login-bg">
    <div class="panel">
      <div class="code">404</div>
      <h1>页面不存在</h1>
      <p class="cj-muted">地址可能输入有误，或者该页面已下线。</p>
      <div class="actions">
        <el-button type="primary" @click="goHome">回到首页</el-button>
        <el-button @click="router.back()">返回上一页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()

const goHome = () => router.push(store.isLogin ? store.homePath : '/login')
</script>

<style scoped>
.panel {
  width: 420px;
  padding: 40px 32px;
  background: #fff;
  border-radius: var(--cj-radius);
  box-shadow: var(--cj-shadow);
  text-align: center;
}

.code {
  font-size: 56px;
  font-weight: 700;
  color: var(--cj-primary);
  letter-spacing: 2px;
  line-height: 1;
}

.panel h1 {
  font-size: 18px;
  margin: 16px 0 8px;
}

.actions {
  margin-top: 24px;
}
</style>