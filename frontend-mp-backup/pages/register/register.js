const app = getApp()

Page({
  data: {
    currentStep: 1,
    loading: false,
    licenseTypes: ['A1', 'A2', 'A3', 'B1', 'B2', 'C1', 'C2'],
    licenseTypeIndex: 5, // 默认C1
    formData: {
      username: '',
      password: '',
      confirmPassword: '',
      realName: '',
      phone: '',
      idCard: '',
      licenseNo: '',
      licenseType: 'C1',
      drivingYears: '',
      idCardFront: '',
      idCardBack: '',
      licensePhoto: ''
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({
      [`formData.${field}`]: e.detail.value
    })
  },

  onLicenseTypeChange(e) {
    const index = e.detail.value
    this.setData({
      licenseTypeIndex: index,
      'formData.licenseType': this.data.licenseTypes[index]
    })
  },

  uploadImage(e) {
    const type = e.currentTarget.dataset.type
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        this.setData({
          [`formData.${type}`]: res.tempFilePaths[0]
        })
      }
    })
  },

  goBack() {
    const pages = getCurrentPages()
    if (pages.length > 1) {
      wx.navigateBack()
    } else {
      // 如果没有上一页，直接跳转到登录页
      wx.redirectTo({ url: '/pages/login/login' })
    }
  },

  prevStep() {
    if (this.data.currentStep > 1) {
      this.setData({
        currentStep: this.data.currentStep - 1
      })
    }
  },

  nextStep() {
    const { currentStep, formData } = this.data

    // 验证步骤1
    if (currentStep === 1) {
      if (!formData.username.trim()) {
        wx.showToast({ title: '请输入用户名', icon: 'none' })
        return
      }
      if (formData.username.length < 4) {
        wx.showToast({ title: '用户名至少4位', icon: 'none' })
        return
      }
      if (!formData.password.trim()) {
        wx.showToast({ title: '请输入密码', icon: 'none' })
        return
      }
      if (formData.password.length < 6) {
        wx.showToast({ title: '密码至少6位', icon: 'none' })
        return
      }
      if (formData.password !== formData.confirmPassword) {
        wx.showToast({ title: '两次密码不一致', icon: 'none' })
        return
      }
      if (!formData.realName.trim()) {
        wx.showToast({ title: '请输入真实姓名', icon: 'none' })
        return
      }
      if (!formData.phone.trim() || formData.phone.length !== 11) {
        wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
        return
      }

      this.setData({ currentStep: 2 })
      return
    }

    // 验证步骤2并提交
    if (currentStep === 2) {
      if (!formData.idCard.trim() || formData.idCard.length !== 18) {
        wx.showToast({ title: '请输入正确的身份证号', icon: 'none' })
        return
      }
      if (!formData.licenseNo.trim()) {
        wx.showToast({ title: '请输入驾驶证号', icon: 'none' })
        return
      }
      if (!formData.drivingYears) {
        wx.showToast({ title: '请输入驾龄', icon: 'none' })
        return
      }

      this.submitRegister()
    }
  },

  submitRegister() {
    this.setData({ loading: true })

    const { formData } = this.data
    const registerData = {
      username: formData.username,
      password: formData.password,
      name: formData.realName,  // 后端字段名是 name
      phone: formData.phone,
      idCard: formData.idCard,
      licenseNo: formData.licenseNo,
      licenseType: formData.licenseType,
      drivingYears: parseInt(formData.drivingYears)
    }

    app.request({
      url: '/auth/register/driver',
      method: 'POST',
      data: registerData
    }).then(res => {
      if (res.code === 200) {
        this.setData({ currentStep: 3 })
        wx.showToast({ title: '注册成功', icon: 'success' })
      } else {
        wx.showToast({ title: res.message || '注册失败', icon: 'none' })
      }
    }).catch(err => {
      console.error('注册失败:', err)
      wx.showToast({ title: '网络错误，请重试', icon: 'none' })
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
