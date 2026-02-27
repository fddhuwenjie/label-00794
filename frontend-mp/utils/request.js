// API配置
const BASE_URL = 'http://localhost:8080'

export const request = (url, options = {}) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    
    uni.request({
      url: BASE_URL + url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data)
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.reLaunch({ url: '/pages/login/login' })
          reject(new Error('登录已过期'))
        } else {
          reject(new Error(res.data?.message || '请求失败'))
        }
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}

export const get = (url, params = {}) => {
  return request(url, { method: 'GET', data: params })
}

export const post = (url, data = {}) => {
  return request(url, { method: 'POST', data })
}

export const put = (url, data = {}) => {
  return request(url, { method: 'PUT', data })
}

export const del = (url) => {
  return request(url, { method: 'DELETE' })
}
