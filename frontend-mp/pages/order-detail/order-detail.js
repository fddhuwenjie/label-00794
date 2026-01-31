// pages/order-detail/order-detail.js
const app = getApp()

Page({
  data: {
    order: null,
    canOperate: false
  },

  onLoad(options) {
    if (!app.checkLogin()) return
    this.orderId = options.id
    this.loadOrder()
  },

  loadOrder() {
    app.request({
      url: `/order/${this.orderId}`
    }).then(res => {
      const order = res.data
      order.statusText = this.getStatusText(order.status)
      const canOperate = ['ACCEPTED', 'ARRIVED', 'IN_PROGRESS'].includes(order.status)
      this.setData({ order, canOperate })
    })
  },

  getStatusText(status) {
    const map = {
      PENDING: '待接单',
      ACCEPTED: '已接单',
      ARRIVED: '已到达',
      IN_PROGRESS: '进行中',
      COMPLETED: '已完成',
      CANCELLED: '已取消'
    }
    return map[status] || status
  },

  callPassenger() {
    const phone = this.data.order?.passengerPhone
    if (phone) {
      wx.makePhoneCall({ phoneNumber: phone })
    }
  },

  handleArrive() {
    app.request({
      url: `/order/${this.orderId}/arrive`,
      method: 'POST'
    }).then(() => {
      wx.showToast({ title: '已通知乘客', icon: 'success' })
      this.loadOrder()
    })
  },

  handleStart() {
    app.request({
      url: `/order/${this.orderId}/start`,
      method: 'POST'
    }).then(() => {
      wx.showToast({ title: '行程开始', icon: 'success' })
      this.loadOrder()
    })
  },

  handleComplete() {
    app.request({
      url: `/order/${this.orderId}/complete`,
      method: 'POST'
    }).then(() => {
      wx.showToast({ title: '订单完成', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 1500)
    })
  }
})
