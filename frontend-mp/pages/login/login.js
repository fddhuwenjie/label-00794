const app = getApp()

Page({
  data: {
    username: '',
    password: '',
    showPassword: false,
    loading: false
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value })
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  togglePassword() {
    this.setData({ showPassword: !this.data.showPassword })
  },

  fillDemo(e) {
    const { user, pass } = e.currentTarget.dataset
    this.setData({
      username: user,
      password: pass
    })
  },

  goRegister() {
    wx.navigateTo({ url: '/pages/register/register' })
  },

  handleLogin() {
    const { username, password } = this.data
    
    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' })
      return
    }
    
    if (!password.trim()) {
      wx.showToast({ title: '请输入密码', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    app.request({
      url: '/auth/login',
      method: 'POST',
      data: { username, password }
    }).then(res => {
      if (res.code === 200 && res.data) {
        // 保存登录信息
        app.globalData.token = res.data.token
        app.globalData.userInfo = res.data
        app.globalData.driverId = res.data.driver?.id || 1
        
        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data)
        
        wx.showToast({ 
          title: '登录成功', 
          icon: 'success',
          duration: 1500
        })
        
        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' })
        }, 1500)
      } else {
        wx.showToast({ 
          title: res.message || '登录失败', 
          icon: 'none' 
        })
      }
    }).catch(err => {
      console.error('登录失败:', err)
      // 模拟登录成功
      if (username === 'driver001' && password === '123456') {
        app.globalData.token = 'mock_token'
        app.globalData.userInfo = {
          username: 'driver001',
          realName: '张师傅',
          role: 'DRIVER'
        }
        app.globalData.driverId = 1
        
        wx.setStorageSync('token', 'mock_token')
        
        wx.showToast({ 
          title: '登录成功', 
          icon: 'success',
          duration: 1500
        })
        
        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' })
        }, 1500)
      } else {
        wx.showToast({ 
          title: '用户名或密码错误', 
          icon: 'none' 
        })
      }
    }).finally(() => {
      this.setData({ loading: false })
    })
  }
})
