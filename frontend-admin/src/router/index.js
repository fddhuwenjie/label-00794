import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'dispatch/map',
        name: 'DispatchMap',
        component: () => import('@/views/dispatch/MapMonitor.vue'),
        meta: { title: '实时监控' }
      },
      {
        path: 'dispatch/orders',
        name: 'DispatchOrders',
        component: () => import('@/views/dispatch/DispatchOrders.vue'),
        meta: { title: '派单管理' }
      },
      {
        path: 'map/heatmap',
        name: 'Heatmap',
        component: () => import('@/views/map/Heatmap.vue'),
        meta: { title: '热力图' }
      },
      {
        path: 'map/track',
        name: 'VehicleTrack',
        component: () => import('@/views/map/VehicleTrack.vue'),
        meta: { title: '车辆轨迹' }
      },
      {
        path: 'driver/list',
        name: 'DriverList',
        component: () => import('@/views/driver/DriverList.vue'),
        meta: { title: '司机列表' }
      },
      {
        path: 'driver/audit',
        name: 'DriverAudit',
        component: () => import('@/views/driver/DriverAudit.vue'),
        meta: { title: '资质审核' }
      },
      {
        path: 'vehicle/list',
        name: 'VehicleList',
        component: () => import('@/views/vehicle/VehicleList.vue'),
        meta: { title: '车辆管理' }
      },
      {
        path: 'order/list',
        name: 'OrderList',
        component: () => import('@/views/order/OrderList.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/Statistics.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: { title: '系统设置' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 检查登录状态
router.beforeEach((to, from, next) => {
  // 不需要认证的页面直接放行
  if (to.meta.requiresAuth === false) {
    next()
    return
  }
  
  // 检查 localStorage 中的 token
  const token = localStorage.getItem('token')
  
  if (!token) {
    // 未登录，跳转到登录页
    next('/login')
  } else {
    next()
  }
})

export default router
