import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => 
    userInfo.value?.role === 'SUPER_ADMIN' || userInfo.value?.role === 'COMPANY_ADMIN'
  )

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  async function login(username, password) {
    const res = await request.post('/auth/login', { username, password })
    setToken(res.data.token)
    setUserInfo(res.data)
    return res.data
  }

  async function fetchUserInfo() {
    const res = await request.get('/auth/current')
    setUserInfo(res.data)
    return res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    setToken,
    setUserInfo,
    login,
    fetchUserInfo,
    logout
  }
})
