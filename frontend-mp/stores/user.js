import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '../utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(uni.getStorageSync('userInfo') || null)
  const isLoggedIn = ref(!!token.value)

  const checkLogin = () => {
    const savedToken = uni.getStorageSync('token')
    if (savedToken) {
      token.value = savedToken
      userInfo.value = uni.getStorageSync('userInfo')
      isLoggedIn.value = true
    }
  }

  const login = async (username, password) => {
    const res = await request('/api/driver/login', {
      method: 'POST',
      data: { username, password }
    })
    if (res.code === 200) {
      token.value = res.data.token
      userInfo.value = res.data.driver
      isLoggedIn.value = true
      uni.setStorageSync('token', res.data.token)
      uni.setStorageSync('userInfo', res.data.driver)
      return true
    }
    return false
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    isLoggedIn.value = false
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    uni.reLaunch({ url: '/pages/login/login' })
  }

  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    uni.setStorageSync('userInfo', userInfo.value)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    checkLogin,
    login,
    logout,
    updateUserInfo
  }
})
