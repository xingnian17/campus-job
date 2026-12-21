import { defineStore } from 'pinia'

const defaultUser = () => ({
  token: localStorage.getItem('cj_token') || '',
  userId: Number(localStorage.getItem('cj_userId') || 0),
  role: Number(localStorage.getItem('cj_role') || 0),
  username: localStorage.getItem('cj_username') || '',
  name: localStorage.getItem('cj_name') || '',
  avatar: localStorage.getItem('cj_avatar') || ''
})

export const useUserStore = defineStore('user', {
  state: () => defaultUser(),
  getters: {
    isLogin: (state) => !!state.token,
    isStudent: (state) => state.role === 1,
    isEnterprise: (state) => state.role === 2,
    isAdmin: (state) => state.role === 3,
    homePath: (state) => {
      if (state.role === 1) return '/student/home'
      if (state.role === 2) return '/enterprise/home'
      if (state.role === 3) return '/admin/dashboard'
      return '/login'
    }
  },
  actions: {
    setLogin(payload) {
      this.token = payload.token
      this.userId = payload.userId
      this.role = payload.role
      this.username = payload.username
      this.name = payload.name || payload.username
      this.avatar = payload.avatar || ''
      localStorage.setItem('cj_token', this.token)
      localStorage.setItem('cj_userId', String(this.userId))
      localStorage.setItem('cj_role', String(this.role))
      localStorage.setItem('cj_username', this.username)
      localStorage.setItem('cj_name', this.name)
      localStorage.setItem('cj_avatar', this.avatar)
    },
    updateAvatar(url) {
      this.avatar = url
      localStorage.setItem('cj_avatar', url)
    },
    logout() {
      // 先清 localStorage 再重置 state：state() 会从 localStorage 初始化，
      // 顺序反过来会把刚清掉的 token 又读回内存，导致 router 守卫仍认为已登录
      localStorage.removeItem('cj_token')
      localStorage.removeItem('cj_userId')
      localStorage.removeItem('cj_role')
      localStorage.removeItem('cj_username')
      localStorage.removeItem('cj_name')
      localStorage.removeItem('cj_avatar')
      this.$reset()
    }
  }
})