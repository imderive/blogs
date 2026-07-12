import { defineStore } from 'pinia'
import { login, getInfo } from '@/api/admin'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    nickname: '',
    avatar: ''
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    async login(username, password) {
      const res = await login({ username, password })
      this.token = res.data.token
      this.nickname = res.data.nickname
      this.avatar = res.data.avatar
      return res
    },
    async fetchInfo() {
      const res = await getInfo()
      this.nickname = res.data.nickname
      this.avatar = res.data.avatar
    },
    logout() {
      this.token = ''
      this.nickname = ''
      this.avatar = ''
    }
  },
  persist: {
    pick: ['token', 'nickname', 'avatar']
  }
})
