import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('user_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user_info') || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('user_token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('user_info', JSON.stringify(info))
  }

  async function login(username, password) {
    const res = await request.post('/auth/login', { username, password })
    setToken(res.data.token)
    setUserInfo(res.data)
    return res.data
  }

  async function register(data) {
    await request.post('/auth/register', { ...data, role: 'PASSENGER' })
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('user_token')
    localStorage.removeItem('user_info')
  }

  return { token, userInfo, isLoggedIn, setToken, setUserInfo, login, register, logout }
})
