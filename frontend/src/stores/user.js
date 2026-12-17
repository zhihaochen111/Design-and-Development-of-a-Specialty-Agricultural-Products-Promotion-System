import { defineStore } from 'pinia'
import http from '../api/http'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('sc_user') || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('sc_token') || '',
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
      localStorage.setItem('sc_token', payload.token)
      localStorage.setItem('sc_user', JSON.stringify(payload.user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem('sc_user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('sc_token')
      localStorage.removeItem('sc_user')
    },
    async fetchMe() {
      const user = await http.get('/auth/me')
      this.setUser(user)
      return user
    },
  },
})
