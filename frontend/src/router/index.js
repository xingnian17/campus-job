import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const routes = [
  { path: '/', redirect: '/login' },
  {
    path: '/login',
    component: () => import('@/views/auth/login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/register',
    component: () => import('@/views/auth/register.vue'),
    meta: { public: true, title: '注册' }
  },
  {
    path: '/forget',
    component: () => import('@/views/auth/forget.vue'),
    meta: { public: true, title: '找回密码' }
  },
  {
    path: '/student',
    component: () => import('@/layout/FrontLayout.vue'),
    meta: { role: 1 },
    redirect: '/student/home',
    children: [
      { path: 'home', component: () => import('@/views/student/home.vue'), meta: { role: 1, title: '学生首页' } },
      { path: 'jobs', component: () => import('@/views/student/jobs.vue'), meta: { role: 1, title: '岗位列表' } },
      { path: 'job/:id', component: () => import('@/views/student/jobDetail.vue'), meta: { role: 1, title: '岗位详情' } },
      { path: 'resume', component: () => import('@/views/student/resume.vue'), meta: { role: 1, title: '我的简历' } },
      { path: 'profile', component: () => import('@/views/student/profile.vue'), meta: { role: 1, title: '个人中心' } },
      { path: 'delivery', component: () => import('@/views/student/delivery.vue'), meta: { role: 1, title: '我的投递' } },
      { path: 'message', component: () => import('@/views/student/message.vue'), meta: { role: 1, title: '消息中心' } }
    ]
  },
  {
    path: '/enterprise',
    component: () => import('@/layout/FrontLayout.vue'),
    meta: { role: 2 },
    redirect: '/enterprise/home',
    children: [
      { path: 'home', component: () => import('@/views/enterprise/home.vue'), meta: { role: 2, title: '企业工作台' } },
      { path: 'info', component: () => import('@/views/enterprise/info.vue'), meta: { role: 2, title: '企业资料' } },
      { path: 'job/edit', component: () => import('@/views/enterprise/jobEdit.vue'), meta: { role: 2, title: '发布岗位' } },
      { path: 'jobs', component: () => import('@/views/enterprise/jobs.vue'), meta: { role: 2, title: '岗位管理' } },
      { path: 'delivery', component: () => import('@/views/enterprise/delivery.vue'), meta: { role: 2, title: '投递管理' } },
      { path: 'message', component: () => import('@/views/enterprise/message.vue'), meta: { role: 2, title: '企业消息' } }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    meta: { role: 3 },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: () => import('@/views/admin/dashboard.vue'), meta: { role: 3, title: '管理仪表盘' } },
      { path: 'enterprise', component: () => import('@/views/admin/enterpriseAudit.vue'), meta: { role: 3, title: '企业审核' } },
      { path: 'job', component: () => import('@/views/admin/jobAudit.vue'), meta: { role: 3, title: '岗位审核' } },
      { path: 'user', component: () => import('@/views/admin/userManage.vue'), meta: { role: 3, title: '用户管理' } },
      { path: 'notice', component: () => import('@/views/admin/noticeManage.vue'), meta: { role: 3, title: '公告管理' } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/common/NotFound.vue'),
    meta: { public: true, title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const store = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 校园兼职招聘系统` : '校园兼职招聘系统'

  if (to.meta.public) {
    if (store.isLogin && to.path === '/login') {
      return store.homePath
    }
    return true
  }
  if (!store.isLogin) {
    return '/login'
  }
  if (to.meta.role && to.meta.role !== store.role) {
    ElMessage.warning('无权访问该页面，已返回你的首页')
    return store.homePath
  }
  return true
})

export default router