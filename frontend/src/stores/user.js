import { defineStore } from 'pinia'
import { login as apiLogin, getMe } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/token'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || null,
    user: null,
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => !!state.user && state.user.role === 'ADMIN',
  },
  actions: {
    async login(credentials) {
      const data = await apiLogin(credentials)
      this.token = data.token
      this.user = data.user
      setToken(data.token)
      return data
    },
    async fetchMe() {
      if (!this.token) return
      try {
        this.user = await getMe()
      } catch (e) {
        this.logout()
      }
    },
    setUser(user) {
      this.user = user
    },
    logout() {
      this.token = null
      this.user = null
      removeToken()
    },
  },
})
