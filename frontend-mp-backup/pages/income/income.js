Page({
  data: {
    periodType: 'day', // 'day' | 'month'
    currentPeriod: '',
    totalIncome: '0.00',
    totalOrders: 0,
    avgIncome: '0.00',
    onlineHours: 0,
    // 日结特有数据
    orderIncome: '0.00',
    bonusIncome: '0.00',
    peakHours: '--',
    totalDistance: 0,
    // 月结趋势图数据
    chartData: [],
    incomeList: []
  },

  onLoad() {
    this.initCurrentPeriod()
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData()
    wx.stopPullDownRefresh()
  },

  initCurrentPeriod() {
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    const day = now.getDate()
    
    this.setData({
      currentPeriod: this.data.periodType === 'day' 
        ? `${month}月${day}日` 
        : `${year}年${month}月`
    })
  },

  switchPeriod(e) {
    const type = e.currentTarget.dataset.type
    if (type === this.data.periodType) return
    
    this.setData({ periodType: type })
    this.initCurrentPeriod()
    this.loadData()
  },

  showDatePicker() {
    // 简单提示，实际可以用picker组件
    wx.showToast({ title: '日期选择功能', icon: 'none' })
  },

  loadData() {
    if (this.data.periodType === 'day') {
      this.loadDayData()
    } else {
      this.loadMonthData()
    }
  },

  loadDayData() {
    // 模拟今日数据
    const now = new Date()
    const month = now.getMonth() + 1
    const day = now.getDate()

    this.setData({
      currentPeriod: `${month}月${day}日`,
      totalIncome: '268.50',
      totalOrders: 8,
      avgIncome: '33.56',
      onlineHours: 9,
      orderIncome: '238.50',
      bonusIncome: '30.00',
      peakHours: '8-9点, 17-19点',
      totalDistance: 86,
      incomeList: [
        {
          id: 1,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 17:30',
          amount: 45.00
        },
        {
          id: 2,
          type: 'BONUS',
          title: '高峰期奖励',
          time: '今天 17:00',
          amount: 15.00
        },
        {
          id: 3,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 15:20',
          amount: 32.00
        },
        {
          id: 4,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 14:05',
          amount: 28.50
        },
        {
          id: 5,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 12:30',
          amount: 19.00
        },
        {
          id: 6,
          type: 'BONUS',
          title: '早高峰奖励',
          time: '今天 09:00',
          amount: 15.00
        },
        {
          id: 7,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 08:45',
          amount: 56.00
        },
        {
          id: 8,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 08:10',
          amount: 58.00
        }
      ]
    })
  },

  loadMonthData() {
    // 模拟月度数据
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1

    // 生成趋势图数据（最近7天）
    const chartData = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date()
      d.setDate(d.getDate() - i)
      const income = Math.floor(Math.random() * 200) + 150
      chartData.push({
        day: `${d.getDate()}日`,
        income: income,
        percent: Math.floor((income / 350) * 100)
      })
    }

    this.setData({
      currentPeriod: `${year}年${month}月`,
      totalIncome: '5,268.50',
      totalOrders: 156,
      avgIncome: '33.77',
      onlineHours: 186,
      chartData: chartData,
      incomeList: [
        {
          id: 1,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 17:30',
          amount: 45.00
        },
        {
          id: 2,
          type: 'ORDER',
          title: '行程订单收入',
          time: '今天 15:20',
          amount: 32.00
        },
        {
          id: 3,
          type: 'BONUS',
          title: '高峰期奖励',
          time: '今天 09:00',
          amount: 15.00
        },
        {
          id: 4,
          type: 'ORDER',
          title: '行程订单收入',
          time: '昨天 18:45',
          amount: 45.00
        },
        {
          id: 5,
          type: 'ORDER',
          title: '行程订单收入',
          time: '昨天 14:20',
          amount: 19.50
        },
        {
          id: 6,
          type: 'BONUS',
          title: '全勤奖励',
          time: '01月30日',
          amount: 100.00
        },
        {
          id: 7,
          type: 'ORDER',
          title: '行程订单收入',
          time: '01月29日 16:30',
          amount: 78.00
        },
        {
          id: 8,
          type: 'ORDER',
          title: '行程订单收入',
          time: '01月28日 09:15',
          amount: 35.00
        }
      ]
    })
  }
})
