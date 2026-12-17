import { defineStore } from 'pinia'
import http from '../api/http'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('sw_user') || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('sw_token') || '',
    user: readUser(),
  }),
  getters: {
    isLogin: (state) => !!state.token,
    role: (state) => state.user?.role || '',
    isConsumer: (state) => state.user?.role === 'CONSUMER',
    isFarmer: (state) => state.user?.role === 'FARMER',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    displayName: (state) => state.user?.nickname || state.user?.username || '游客',
  },
  actions: {
    setLogin(payload) {
      this.token = payload.token
      this.user = payload.user
      localStorage.setItem('sw_token', payload.token)
      localStorage.setItem('sw_user', JSON.stringify(payload.user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem('sw_user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('sw_token')
      localStorage.removeItem('sw_user')
    },
    async fetchMe() {
      const user = await http.get('/auth/me')
      this.setUser(user)
      return user
    },
  },
})
