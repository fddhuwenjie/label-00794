/**
 * 小程序配置文件
 * 
 * 使用说明：
 * 1. 将 API_BASE_URL 中的 IP 地址改为你电脑的局域网 IP
 * 2. 获取 IP 方法：
 *    - Mac: 终端执行 ifconfig | grep "inet " | grep -v 127.0.0.1
 *    - Windows: cmd 执行 ipconfig，查看 IPv4 地址
 * 3. 确保手机和电脑在同一局域网
 */

module.exports = {
  // ============ 请修改这里的 IP 地址 ============
  API_BASE_URL: 'http://192.168.31.141:8080/api',
  // =============================================
  
  // WebSocket 地址（自动从 API_BASE_URL 生成，无需修改）
  get WS_URL() {
    return this.API_BASE_URL
      .replace('http://', 'ws://')
      .replace('https://', 'wss://')
      .replace('/api', '') + '/api/ws/order'
  },

  // 高德地图小程序 Key
  AMAP_KEY: '59cbac96dc8a145d96279ffff1f62152'
}
