import request from '@/utils/request'

// 认证相关
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/current')
}

// 司机相关
export const driverApi = {
  page: (params) => request.get('/driver/page', { params }),
  getById: (id) => request.get(`/driver/${id}`),
  audit: (data) => request.post('/driver/audit', data),
  updateStatus: (id, workStatus) => request.put(`/driver/${id}/status`, null, { params: { workStatus } }),
  getOnline: () => request.get('/driver/online'),
  getPendingCount: () => request.get('/driver/pending/count')
}

// 车辆相关
export const vehicleApi = {
  page: (params) => request.get('/vehicle/page', { params }),
  getById: (id) => request.get(`/vehicle/${id}`),
  add: (data) => request.post('/vehicle', data),
  update: (data) => request.put('/vehicle', data),
  delete: (id) => request.delete(`/vehicle/${id}`),
  bind: (vehicleId, driverId) => request.post(`/vehicle/${vehicleId}/bind/${driverId}`),
  unbind: (vehicleId) => request.post(`/vehicle/${vehicleId}/unbind`),
  getAvailable: () => request.get('/vehicle/available')
}

// 订单相关
export const orderApi = {
  page: (params) => request.get('/order/page', { params }),
  getById: (id) => request.get(`/order/${id}`),
  cancel: (id, reason) => request.post(`/order/${id}/cancel`, null, { params: { reason } }),
  getPendingAll: () => request.get('/order/pending/all'),
  getAvailableDrivers: () => request.get('/order/drivers/available'),
  dispatch: (orderId, driverId) => request.post(`/order/${orderId}/dispatch`, null, { params: { driverId } })
}

// 地图相关
export const mapApi = {
  getOnlineDrivers: () => request.get('/map/drivers/online'),
  getNearbyDrivers: (lng, lat, radiusKm) => request.get('/map/drivers/nearby', { params: { lng, lat, radiusKm } }),
  getDriverLocation: (driverId) => request.get(`/map/driver/${driverId}/location`),
  getOrderTrack: (orderId) => request.get(`/map/order/${orderId}/track`),
  getDriverTrack: (driverId, startTime, endTime) => request.get(`/map/driver/${driverId}/track`, { params: { startTime, endTime } }),
  getHeatmap: (startTime, endTime) => request.get('/map/heatmap', { params: { startTime, endTime } }),
  getGeofences: () => request.get('/map/geofences')
}

// 统计相关
export const statisticsApi = {
  getDashboard: () => request.get('/statistics/dashboard'),
  getDaily: (startDate, endDate) => request.get('/statistics/orders/daily', { params: { startDate, endDate } }),
  getMonthly: (year) => request.get('/statistics/orders/monthly', { params: { year } }),
  getDistrict: (startDate, endDate) => request.get('/statistics/orders/district', { params: { startDate, endDate } }),
  getStatusStats: () => request.get('/statistics/orders/status')
}

// 系统相关
export const systemApi = {
  getConfigs: () => request.get('/system/configs'),
  saveConfig: (data) => request.post('/system/config', data),
  saveConfigs: (data) => request.post('/system/configs', data),
  getDistricts: () => request.get('/system/districts'),
  addGeofence: (data) => request.post('/system/geofence', data),
  updateGeofence: (data) => request.put('/system/geofence', data),
  deleteGeofence: (id) => request.delete(`/system/geofence/${id}`),
  updateGeofenceStatus: (id, status) => request.put(`/system/geofence/${id}/status`, null, { params: { status } })
}

// 统一导出便于使用
export const api = {
  // Dashboard
  getDashboard: () => statisticsApi.getDashboard(),
  getOnlineDrivers: () => driverApi.getOnline(),
  getOrderPage: (params) => orderApi.page(params),
  
  // Driver
  getDriverPage: (params) => driverApi.page(params),
  getDriverById: (id) => driverApi.getById(id),
  auditDriver: (data) => driverApi.audit(data),
  
  // Vehicle
  getVehiclePage: (params) => vehicleApi.page(params),
  addVehicle: (data) => vehicleApi.add(data),
  updateVehicle: (data) => vehicleApi.update(data),
  deleteVehicle: (id) => vehicleApi.delete(id),
  getAvailableVehicles: () => vehicleApi.getAvailable(),
  bindVehicle: (vehicleId, driverId) => vehicleApi.bind(vehicleId, driverId),
  unbindVehicle: (vehicleId) => vehicleApi.unbind(vehicleId),
  
  // Order
  getOrderById: (id) => orderApi.getById(id),
  cancelOrder: (id, reason) => orderApi.cancel(id, reason),
  
  // Statistics
  getDailyStats: (startDate, endDate) => statisticsApi.getDaily(startDate, endDate),
  getMonthlyStats: (year) => statisticsApi.getMonthly(year),
  getDistrictStats: (startDate, endDate) => statisticsApi.getDistrict(startDate, endDate),
  getStatusStats: () => statisticsApi.getStatusStats(),
  
  // System
  getConfigs: () => systemApi.getConfigs(),
  saveConfig: (data) => systemApi.saveConfig(data),
  getDistricts: () => systemApi.getDistricts(),
  addGeofence: (data) => systemApi.addGeofence(data),
  updateGeofence: (data) => systemApi.updateGeofence(data),
  deleteGeofence: (id) => systemApi.deleteGeofence(id),
  
  // Map
  getHeatmap: (startTime, endTime) => mapApi.getHeatmap(startTime, endTime),
  getGeofences: () => mapApi.getGeofences()
}
