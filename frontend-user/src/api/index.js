import request from '@/utils/request'

// 认证相关
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/current')
}

// 订单相关
export const orderApi = {
  create: (data) => request.post('/order', data),
  getById: (id) => request.get(`/order/${id}`),
  getCurrentOrder: () => request.get('/order/passenger/current'),
  page: (params) => request.get('/order/page', { params }),
  cancel: (id, reason) => request.post(`/order/${id}/cancel`, null, { params: { reason } }),
  rate: (id, rating, comment) => request.post(`/order/${id}/rate`, null, { params: { rating, comment } })
}

// 地图相关
export const mapApi = {
  getNearbyDrivers: (lng, lat, radiusKm) => request.get('/map/drivers/nearby', { params: { lng, lat, radiusKm } }),
  getOrderTrack: (orderId) => request.get(`/map/order/${orderId}/track`)
}

// 系统相关
export const systemApi = {
  getDistricts: () => request.get('/system/districts')
}
