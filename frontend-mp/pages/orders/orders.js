Page({
  data: {
    activeTab: 'all',
    orders: []
  },

  onLoad() {
    this.loadOrders()
  },

  onShow() {
    this.loadOrders()
  },

  onPullDownRefresh() {
    this.loadOrders()
    wx.stopPullDownRefresh()
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    this.loadOrders()
  },

  loadOrders() {
    // 模拟订单数据 - 使用中文
    const allOrders = [
      {
        id: 1,
        orderNo: 'ORD20240131001',
        status: 'COMPLETED',
        passengerName: '张先生',
        startAddress: '海滨大道168号',
        endAddress: '湛江火车站',
        estimatedFare: '28.50',
        actualFare: '32.00',
        orderTime: '今天 09:30'
      },
      {
        id: 2,
        orderNo: 'ORD20240131002',
        status: 'COMPLETED',
        passengerName: '李女士',
        startAddress: '万达广场',
        endAddress: '金沙湾',
        estimatedFare: '18.00',
        actualFare: '19.50',
        orderTime: '今天 14:20'
      },
      {
        id: 3,
        orderNo: 'ORD20240130001',
        status: 'COMPLETED',
        passengerName: '王先生',
        startAddress: '湛江西站',
        endAddress: '吴川机场',
        estimatedFare: '72.50',
        actualFare: '78.00',
        orderTime: '昨天 08:00'
      },
      {
        id: 4,
        orderNo: 'ORD20240129001',
        status: 'COMPLETED',
        passengerName: '赵女士',
        startAddress: '湛江中心医院',
        endAddress: '海滨公园',
        estimatedFare: '15.00',
        actualFare: '16.50',
        orderTime: '01月29日 16:45'
      }
    ]

    let orders = allOrders
    if (this.data.activeTab === 'today') {
      orders = allOrders.filter(o => o.orderTime.includes('今天'))
    } else if (this.data.activeTab === 'completed') {
      orders = allOrders.filter(o => o.status === 'COMPLETED')
    }

    this.setData({ orders })
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/order-detail/order-detail?id=${id}`
    })
  },

  getStatusText(status) {
    const map = {
      'PENDING': '待接单',
      'ACCEPTED': '已接单',
      'ARRIVED': '已到达',
      'IN_PROGRESS': '进行中',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    }
    return map[status] || status
  }
})
