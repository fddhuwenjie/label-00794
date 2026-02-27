const app = getApp()

Page({
  data: {
    driverInfo: {
      name: '张师傅',
      plateNo: '粤G-A12345',
      rating: '4.8'
    },
    stats: {
      totalOrders: 156,
      totalIncome: '12,580',
      totalHours: '320'
    }
  },

  onLoad() {
    this.loadDriverInfo()
    this.loadStats()
  },

  onShow() {
    this.loadDriverInfo()
  },

  loadDriverInfo() {
    // 从全局获取用户信息
    const userInfo = app.globalData.userInfo
    if (userInfo) {
      this.setData({
        'driverInfo.name': userInfo.realName || '张师傅',
        'driverInfo.plateNo': '粤G-A12345',
        'driverInfo.rating': '4.8'
      })
    }

    // 从后端获取司机详情
    const driverId = app.globalData.driverId || 1
    app.request({
      url: `/driver/${driverId}`,
      method: 'GET'
    }).then(res => {
      if (res.code === 200 && res.data) {
        this.setData({
          'driverInfo.name': res.data.name || '司机',
          'driverInfo.rating': res.data.rating || '4.8',
          'stats.totalOrders': res.data.totalOrders || 0
        })
      }
    }).catch(() => {
      // 使用默认数据
    })
  },

  loadStats() {
    // 模拟统计数据
    this.setData({
      stats: {
        totalOrders: 156,
        totalIncome: '12,580',
        totalHours: '320'
      }
    })
  },

  goIncome() {
    wx.switchTab({ url: '/pages/income/income' })
  },

  goOrders() {
    wx.switchTab({ url: '/pages/orders/orders' })
  },

  showAbout() {
    wx.showModal({
      title: '关于我们',
      content: '湛江出租车管理系统\n为司机提供便捷的接单服务\n\n版本: 1.0.0\n开发团队: 出行科技',
      showCancel: false,
      confirmText: '知道了'
    })
  },

  callService() {
    wx.showActionSheet({
      itemList: ['拨打客服电话: 400-123-4567'],
      success: (res) => {
        if (res.tapIndex === 0) {
          wx.makePhoneCall({
            phoneNumber: '4001234567',
            fail: () => {
              wx.showToast({ title: '拨号失败', icon: 'none' })
            }
          })
        }
      }
    })
  },

  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          // 清除登录信息
          app.globalData.token = ''
          app.globalData.userInfo = null
          app.globalData.driverId = null
          
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          wx.removeStorageSync('current_order')
          
          wx.redirectTo({
            url: '/pages/login/login'
          })
        }
      }
    })
  }
})
