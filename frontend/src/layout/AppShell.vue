<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="side-brand" @click="router.push(store.homePath)">
        <span class="brand-logo">兼</span>
        <span class="brand-txt">
          <b>校园兼职招聘</b>
          <span>CAMPUS PART-TIME</span>
        </span>
      </div>

      <div class="role-pill">
        <i />
        {{ roleLabel }} · {{ displayName }}
      </div>

      <nav class="side-nav">
        <template v-for="group in navGroups" :key="group.title">
          <div class="nav-group">{{ group.title }}</div>
          <div
            v-for="item in group.items"
            :key="item.path"
            class="nav-item"
            :class="{ active: isActive(item) }"
            @click="router.push(item.path)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
            <span v-if="item.badge && unread" class="nb">{{ unread }}</span>
          </div>
        </template>
      </nav>

      <div class="side-foot">数据来自 MySQL · 实时落库</div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">
          <b>{{ pageTitle }}</b>
          <span v-if="pageSub"> · {{ pageSub }}</span>
        </div>
        <div class="top-right">
          <button class="icon-btn" title="消息中心" @click="router.push(messagePath)">
            <el-icon><Bell /></el-icon>
            <span v-if="unread" class="dot">{{ unread > 99 ? '99+' : unread }}</span>
          </button>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="userbox">
              <span class="avatar">{{ avatarText }}</span>
              <span class="uinfo">
                <span class="uname">{{ displayName }}</span>
                <span class="urole">{{ roleLabel }}</span>
              </span>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">返回首页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="page">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getMessagePage } from '@/api/message'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const unread = ref(0)

const studentGroups = [
  {
    title: '求职',
    items: [
      { path: '/student/home', label: '首页 · 推荐岗位', icon: 'HomeFilled', match: ['/student/home'] },
      { path: '/student/jobs', label: '岗位列表', icon: 'Search', match: ['/student/jobs', '/student/job/'] },
      { path: '/student/delivery', label: '我的投递', icon: 'Promotion', match: ['/student/delivery'] }
    ]
  },
  {
    title: '我的',
    items: [
      { path: '/student/resume', label: '我的简历', icon: 'Document', match: ['/student/resume'] },
      { path: '/student/profile', label: '个人中心', icon: 'User', match: ['/student/profile'] },
      { path: '/student/message', label: '消息中心', icon: 'ChatDotRound', match: ['/student/message'], badge: true }
    ]
  }
]

const enterpriseGroups = [
  {
    title: '招聘管理',
    items: [
      { path: '/enterprise/home', label: '企业工作台', icon: 'HomeFilled', match: ['/enterprise/home'] },
      { path: '/enterprise/job/edit', label: '发布岗位', icon: 'EditPen', match: ['/enterprise/job/edit'] },
      { path: '/enterprise/jobs', label: '岗位管理', icon: 'Suitcase', match: ['/enterprise/jobs'] },
      { path: '/enterprise/delivery', label: '投递管理', icon: 'Tickets', match: ['/enterprise/delivery'] }
    ]
  },
  {
    title: '我的',
    items: [
      { path: '/enterprise/info', label: '企业资料', icon: 'OfficeBuilding', match: ['/enterprise/info'] },
      { path: '/enterprise/message', label: '消息中心', icon: 'ChatDotRound', match: ['/enterprise/message'], badge: true }
    ]
  }
]

const adminGroups = [
  {
    title: '审核',
    items: [
      { path: '/admin/dashboard', label: '数据仪表盘', icon: 'DataLine', match: ['/admin/dashboard'] },
      { path: '/admin/enterprise', label: '企业资质审核', icon: 'OfficeBuilding', match: ['/admin/enterprise'] },
      { path: '/admin/job', label: '岗位审核', icon: 'Tickets', match: ['/admin/job'] }
    ]
  },
  {
    title: '运营',
    items: [
      { path: '/admin/user', label: '用户管理', icon: 'User', match: ['/admin/user'] },
      { path: '/admin/notice', label: '公告管理', icon: 'Bell', match: ['/admin/notice'] }
    ]
  }
]

const navGroups = computed(() => {
  if (store.isAdmin) return adminGroups
  if (store.isEnterprise) return enterpriseGroups
  return studentGroups
})

const roleLabel = computed(() => (store.isAdmin ? '管理员' : store.isEnterprise ? '企业端' : '学生端'))
const displayName = computed(() => store.name || store.username || '未登录')
const avatarText = computed(() => (displayName.value || 'U').slice(0, 1))

const messagePath = computed(() => (store.isAdmin ? '/admin/dashboard' : store.isEnterprise ? '/enterprise/message' : '/student/message'))

const subs = {
  '/student/home': '按技能标签相似度推荐',
  '/student/jobs': '全部在招岗位',
  '/student/resume': '简历完整度影响推荐排序',
  '/student/profile': '账号与联系方式',
  '/student/delivery': '投递进度与状态',
  '/student/message': '系统通知 · 投递进展 · 公告提醒',
  '/enterprise/home': '岗位与投递概览',
  '/enterprise/job/edit': '填写岗位信息并提交审核',
  '/enterprise/jobs': '岗位上下架与状态跟踪',
  '/enterprise/delivery': '简历筛选与录用处理',
  '/enterprise/info': '资质信息与认证状态',
  '/enterprise/message': '系统通知 · 投递进展 · 公告提醒',
  '/admin/dashboard': '平台运行数据总览',
  '/admin/enterprise': '企业资质审核队列',
  '/admin/job': '岗位发布审核队列',
  '/admin/user': '账号状态与角色管理',
  '/admin/notice': '公告草稿与发布'
}

const pageTitle = computed(() => route.meta.title || '校园兼职招聘')
const pageSub = computed(() => {
  if (route.path.startsWith('/student/job/')) return '岗位详情'
  return subs[route.path] || ''
})

const isActive = (item) => item.match.some((p) => route.path === p || route.path.startsWith(p))

const loadUnread = async () => {
  if (!store.isLogin || store.isAdmin) return
  try {
    const res = await getMessagePage({ current: 1, size: 50 })
    const records = res.data.records || []
    unread.value = records.filter((m) => Number(m.isRead) === 0).length
  } catch (e) {
    unread.value = 0
  }
}

const onCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    router.push('/login')
    return
  }
  router.push(store.homePath)
}

onMounted(loadUnread)
watch(() => route.fullPath, loadUnread)
</script>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background: var(--cj-bg);
}

/* ---------- 侧栏 ---------- */
.sidebar {
  width: 220px;
  flex: 0 0 220px;
  background: #12312b;
  color: #cfe0dc;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
}

.side-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px 16px;
  cursor: pointer;
}

.brand-logo {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  flex: 0 0 34px;
  background: linear-gradient(135deg, #2f7a6b, #6fb7a7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 16px;
}

.brand-txt {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.brand-txt b {
  color: #fff;
  font-size: 14px;
  letter-spacing: 0.3px;
}

.brand-txt span {
  font-size: 11px;
  color: #7c89a6;
}

.role-pill {
  margin: 0 14px 12px;
  padding: 8px 10px;
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.06);
  font-size: 12px;
  color: #a9b6d0;
  display: flex;
  align-items: center;
  gap: 6px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.role-pill i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4ade80;
  display: inline-block;
  flex: none;
}

.side-nav {
  flex: 1;
  overflow: auto;
  padding: 4px 10px 10px;
}

.nav-group {
  font-size: 11px;
  color: #5f6d8a;
  padding: 12px 8px 6px;
  letter-spacing: 0.6px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 9px 10px;
  border-radius: 9px;
  color: #c2cde3;
  font-size: 13px;
  margin-bottom: 2px;
  cursor: pointer;
  transition: 0.15s;
  border: 1px solid transparent;
}

.nav-item .el-icon {
  font-size: 16px;
  opacity: 0.85;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(47, 122, 107, 0.55), rgba(47, 122, 107, 0.18));
  color: #fff;
  border-color: rgba(111, 183, 167, 0.45);
}

.nav-item .nb {
  margin-left: auto;
  background: #ff4d4f;
  color: #fff;
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}

.side-foot {
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
  font-size: 12px;
  color: #6d7a96;
}

/* ---------- 主体 ---------- */
.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--cj-line);
  padding: 0 22px;
  height: 56px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.crumb {
  font-size: 12px;
  color: var(--cj-text-3);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.crumb b {
  color: var(--cj-text);
  font-weight: 600;
  font-size: 15px;
}

.top-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 10px;
}

.icon-btn {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  border: 1px solid var(--cj-line);
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  color: var(--cj-text-2);
  font-size: 16px;
}

.icon-btn:hover {
  border-color: #c9d4ea;
  color: var(--cj-primary);
}

.icon-btn .dot {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ff4d4f;
  color: #fff;
  font-size: 10px;
  height: 16px;
  min-width: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}

.userbox {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 5px 10px 5px 5px;
  border: 1px solid var(--cj-line);
  border-radius: 999px;
  background: #fff;
  cursor: pointer;
  outline: none;
}

.userbox:hover {
  border-color: #c9d4ea;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2f7a6b, #6fb7a7);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex: none;
}

.uinfo {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.uname {
  font-size: 13px;
  font-weight: 500;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.urole {
  font-size: 11px;
  color: var(--cj-text-3);
}

.caret {
  font-size: 12px;
  color: var(--cj-text-3);
}

.page {
  padding: 22px;
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
  flex: 1;
}

@media (max-width: 1100px) {
  .sidebar {
    width: 190px;
    flex: 0 0 190px;
  }

  .page {
    padding: 16px;
  }
}
</style>