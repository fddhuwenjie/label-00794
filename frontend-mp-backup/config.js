/**
 * 小程序配置文件
 * 
 * ⚠️ 重要配置说明：
 * ===============================================
 * 1. 修改 LOCAL_IP 为你电脑的局域网 IP 地址
 * 
 * 2. 获取 IP 方法：
 *    - Mac:     终端执行 ifconfig | grep "inet " | grep -v 127.0.0.1
 *    - Windows: cmd 执行 ipconfig，查看 IPv4 地址
 * 
 * 3. 确保手机和电脑在同一局域网
 * 
 * 4. 小程序无法访问 localhost，必须使用局域网 IP
 * ===============================================
 */

// ========== 请修改这里的配置 ==========
const LOCAL_IP = '192.168.31.141'  // 你的电脑局域网 IP
const BACKEND_PORT = '8080'        // 后端服务端口
const AMAP_KEY = '59cbac96dc8a145d96279ffff1f62152' // 高德地图小程序 Key
// =====================================

module.exports = {
  // API 地址（自动生成，无需修改）
  API_BASE_URL: `http://${LOCAL_IP}:${BACKEND_PORT}/api`,
  
  // WebSocket 地址（自动生成，无需修改）
  get WS_URL() {
    return `ws://${LOCAL_IP}:${BACKEND_PORT}/api/ws/order`
  },

  // 高德地图小程序 Key
  AMAP_KEY: AMAP_KEY,
  
  // 导出配置变量供其他文件使用
  LOCAL_IP,
  BACKEND_PORT
}
