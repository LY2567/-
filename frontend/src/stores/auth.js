import { defineStore } from 'pinia'
import { authApi } from '../api'

const readUser = () => {
  try {
    return JSON.parse(localStorage.getItem('pet_user') || 'null')
  } catch (e) {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('pet_token') || '',
    user: readUser()
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    role: (state) => state.user?.role || '',
    displayName: (state) => state.user?.nickname || state.user?.username || '同学'
  },
  actions: {
    setSession(payload) {
      this.token = payload.token
      this.user = payload.user
      localStorage.setItem('pet_token', payload.token)
      localStorage.setItem('pet_user', JSON.stringify(payload.user))
    },
    async login(form) {
      const data = await authApi.login(form)
      this.setSession(data)
      return data
    },
    async register(form) {
      const data = await authApi.register(form)
      this.setSession(data)
      return data
    },
    async refresh() {
      const user = await authApi.me()
      this.user = user
      localStorage.setItem('pet_user', JSON.stringify(user))
      return user
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('pet_token')
      localStorage.removeItem('pet_user')
    }
  }
})
