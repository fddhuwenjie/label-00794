const config = require('./config')

App({
  globalData: {
    userInfo: null,
    driverInfo: null,
    token: '',
    driverId: null,
    // 从配置文件读取，修改 config.js 中的 API_BASE_URL 即可
    baseUrl: config.API_BASE_URL
  },

  onLaunch() {
    // 检查登录状态
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    const driverInfo = wx.getStorageSync('driverInfo')
    
    if (token) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      this.globalData.driverInfo = driverInfo
    }
  },

  // 检查是否已登录
  checkLogin() {
    if (!this.globalData.token) {
      wx.redirectTo({ url: '/pages/login/login' })
      return false
    }
    return true
  },

  // 封装请求
  request(options) {
    const that = this
    return new Promise((resolve, reject) => {
      wx.request({
        url: that.globalData.baseUrl + options.url,
        method: options.method || 'GET',
        data: options.data || {},
        header: {
          'Content-Type': 'application/json',
          'Authorization': that.globalData.token ? 'Bearer ' + that.globalData.token : ''
        },
        success(res) {
          if (res.data.code === 200) {
            resolve(res.data)
          } else if (res.data.code === 401) {
            // token过期，清除登录状态
            that.globalData.token = ''
            that.globalData.userInfo = null
            wx.removeStorageSync('token')
            wx.removeStorageSync('userInfo')
            wx.redirectTo({ url: '/pages/login/login' })
            reject(res.data)
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            })
            reject(res.data)
          }
        },
        fail(err) {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          })
          reject(err)
        }
      })
    })
  },

  // 登录
  login(username, password) {
    const that = this
    return this.request({
      url: '/auth/login',
      method: 'POST',
      data: { username, password }
    }).then(res => {
      if (res.data.role !== 'DRIVER') {
        wx.showToast({
          title: '该账号不是司机账号',
          icon: 'none'
        })
        return Promise.reject('非司机账号')
      }
      that.globalData.token = res.data.token
      that.globalData.userInfo = res.data
      that.globalData.driverInfo = res.data.driver
      wx.setStorageSync('token', res.data.token)
      wx.setStorageSync('userInfo', res.data)
      wx.setStorageSync('driverInfo', res.data.driver)
      return res
    })
  },

  // 登出
  logout() {
    this.globalData.token = ''
    this.globalData.userInfo = null
    this.globalData.driverInfo = null
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('driverInfo')
    wx.redirectTo({ url: '/pages/login/login' })
  }
})
