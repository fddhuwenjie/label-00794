<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="bg-blob blob-1"></div>
      <div class="bg-blob blob-2"></div>
      <div class="bg-blob blob-3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-container">
      <!-- 顶部品牌 -->
      <div class="brand-section">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z"/>
          </svg>
        </div>
        <h1 class="brand-name">出租车出行</h1>
        <p class="brand-slogan">安全·便捷·舒适</p>
      </div>

      <!-- 登录表单 -->
      <div class="login-card">
        <h2 class="card-title">欢迎回来</h2>
        <p class="card-subtitle">登录您的账号开始叫车</p>

        <van-form @submit="onSubmit">
          <div class="input-wrapper">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
              </svg>
            </div>
            <van-field
              v-model="form.username"
              name="username"
              placeholder="请输入手机号/用户名"
              :rules="[{ required: true, message: '请输入用户名' }]"
              class="custom-input"
            />
          </div>

          <div class="input-wrapper">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"/>
              </svg>
            </div>
            <van-field
              v-model="form.password"
              type="password"
              name="password"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
              class="custom-input"
            />
          </div>

          <div class="form-footer">
            <van-checkbox v-model="rememberMe" shape="square" icon-size="16px">
              记住我
            </van-checkbox>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <van-button 
            block 
            type="primary" 
            native-type="submit"
            :loading="loading"
            class="submit-btn"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </van-button>
        </van-form>

        <!-- 测试账号 -->
        <div class="demo-section">
          <div class="demo-divider">
            <span>测试账号</span>
          </div>
          <div class="demo-accounts">
            <div class="demo-account" @click="fillDemo('passenger001', '123456')">
              <span class="demo-role">乘客</span>
              <span class="demo-info">passenger001</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="footer-info">
        <p>登录即表示您同意我们的 <a href="#">服务条款</a> 和 <a href="#">隐私政策</a></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const fillDemo = (username, password) => {
  form.username = username
  form.password = password
}

const onSubmit = async () => {
  loading.value = true
  
  try {
    const res = await authApi.login(form)
    if (res.code === 200 && res.data) {
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data)
      showToast({ message: '登录成功', type: 'success' })
      router.push('/')
    } else {
      showToast(res.message || '登录失败')
    }
  } catch (error) {
    // 模拟登录
    if (form.username === 'passenger001' && form.password === '123456') {
      userStore.setToken('mock_token')
      userStore.setUserInfo({ username: form.username, realName: '乘客A' })
      showToast({ message: '登录成功', type: 'success' })
      router.push('/')
    } else {
      showToast('用户名或密码错误')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.bg-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.5;
}

.blob-1 {
  width: 400px;
  height: 400px;
  background: #a855f7;
  top: -100px;
  right: -100px;
}

.blob-2 {
  width: 300px;
  height: 300px;
  background: #3b82f6;
  bottom: -50px;
  left: -50px;
}

.blob-3 {
  width: 200px;
  height: 200px;
  background: #ec4899;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 登录容器 */
.login-container {
  width: 100%;
  max-width: 400px;
  position: relative;
  z-index: 1;
}

/* 品牌区域 */
.brand-section {
  text-align: center;
  margin-bottom: 32px;
  color: #fff;
}

.brand-logo {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.brand-logo svg {
  width: 44px;
  height: 44px;
  color: #fff;
}

.brand-name {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.brand-slogan {
  font-size: 14px;
  opacity: 0.85;
}

/* 登录卡片 */
.login-card {
  background: #fff;
  border-radius: 24px;
  padding: 36px 28px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

.card-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
  text-align: center;
}

.card-subtitle {
  font-size: 14px;
  color: #64748b;
  text-align: center;
  margin-bottom: 32px;
}

/* 输入框样式 */
.input-wrapper {
  display: flex;
  align-items: center;
  background: #f8fafc;
  border-radius: 14px;
  margin-bottom: 16px;
  border: 2px solid transparent;
  transition: all 0.3s;
  overflow: hidden;
}

.input-wrapper:focus-within {
  border-color: #667eea;
  background: #fff;
}

.input-icon {
  width: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.input-icon svg {
  width: 22px;
  height: 22px;
  color: #94a3b8;
}

.input-wrapper:focus-within .input-icon svg {
  color: #667eea;
}

:deep(.custom-input) {
  flex: 1;
}

:deep(.custom-input .van-cell) {
  padding: 14px 16px 14px 0;
  background: transparent;
}

:deep(.custom-input .van-field__control) {
  font-size: 15px;
}

/* 表单底部 */
.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

:deep(.van-checkbox__label) {
  font-size: 13px;
  color: #64748b;
}

.forgot-link {
  font-size: 13px;
  color: #667eea;
  text-decoration: none;
}

/* 提交按钮 */
.submit-btn {
  height: 52px;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

:deep(.submit-btn.van-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* 测试账号 */
.demo-section {
  margin-top: 28px;
}

.demo-divider {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.demo-divider::before,
.demo-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e2e8f0;
}

.demo-divider span {
  padding: 0 16px;
  font-size: 12px;
  color: #94a3b8;
}

.demo-accounts {
  display: flex;
  gap: 12px;
}

.demo-account {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14px;
  background: #f8fafc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.demo-account:hover {
  background: #f1f5f9;
  transform: translateY(-2px);
}

.demo-role {
  font-size: 13px;
  font-weight: 600;
  color: #667eea;
  margin-bottom: 4px;
}

.demo-info {
  font-size: 11px;
  color: #94a3b8;
  font-family: monospace;
}

/* 底部信息 */
.footer-info {
  text-align: center;
  margin-top: 24px;
}

.footer-info p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.footer-info a {
  color: #fff;
  text-decoration: underline;
}
</style>
