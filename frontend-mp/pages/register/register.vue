<template>
  <view class="register-page">
    <view class="register-header">
      <text class="title">司机注册</text>
      <text class="subtitle">填写信息完成注册，等待管理员审核</text>
    </view>
    
    <view class="register-form">
      <view class="form-item">
        <text class="label">手机号 <text class="required">*</text></text>
        <input v-model="form.phone" type="number" placeholder="请输入手机号" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">用户名 <text class="required">*</text></text>
        <input v-model="form.username" type="text" placeholder="请输入用户名" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">密码 <text class="required">*</text></text>
        <input v-model="form.password" type="password" placeholder="请输入密码" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">确认密码 <text class="required">*</text></text>
        <input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">真实姓名 <text class="required">*</text></text>
        <input v-model="form.realName" type="text" placeholder="请输入真实姓名" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">身份证号 <text class="required">*</text></text>
        <input v-model="form.idCard" type="idcard" placeholder="请输入身份证号" class="input" />
      </view>
      
      <view class="form-item">
        <text class="label">驾驶证号 <text class="required">*</text></text>
        <input v-model="form.licenseNo" type="text" placeholder="请输入驾驶证号" class="input" />
      </view>
      
      <button class="btn-register" :loading="loading" @click="handleRegister">
        提交注册
      </button>
      
      <view class="login-link" @click="goLogin">
        <text>已有账号？</text>
        <text class="link">立即登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { post } from '../../utils/request'

const loading = ref(false)

const form = reactive({
  phone: '',
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  idCard: '',
  licenseNo: ''
})

const handleRegister = async () => {
  if (!form.phone || !form.username || !form.password || !form.realName || !form.idCard || !form.licenseNo) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  
  if (form.password !== form.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }
  
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return
  }
  
  loading.value = true
  try {
    const res = await post('/api/driver/register', {
      phone: form.phone,
      username: form.username,
      password: form.password,
      realName: form.realName,
      idCard: form.idCard,
      licenseNo: form.licenseNo
    })
    
    if (res.code === 200) {
      uni.showModal({
        title: '注册成功',
        content: '您的注册申请已提交，请等待管理员审核',
        showCancel: false,
        success: () => {
          uni.navigateBack()
        }
      })
    } else {
      uni.showToast({ title: res.message || '注册失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: e.message || '注册失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const goLogin = () => {
  uni.navigateBack()
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: #f8fafc;
  padding: 40rpx;
}

.register-header {
  margin-bottom: 40rpx;
}

.title {
  display: block;
  font-size: 44rpx;
  font-weight: bold;
  color: #1f2937;
  margin-bottom: 12rpx;
}

.subtitle {
  font-size: 28rpx;
  color: #6b7280;
}

.register-form {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.form-item {
  margin-bottom: 28rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  color: #374151;
  margin-bottom: 12rpx;
  font-weight: 500;
}

.required {
  color: #ef4444;
}

.input {
  width: 100%;
  height: 88rpx;
  background: #f3f4f6;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 30rpx;
  box-sizing: border-box;
}

.btn-register {
  width: 100%;
  height: 96rpx;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 500;
  border-radius: 12rpx;
  margin-top: 32rpx;
  border: none;
}

.login-link {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 32rpx;
  font-size: 28rpx;
  color: #6b7280;
}

.link {
  color: #6366f1;
  margin-left: 8rpx;
}
</style>
