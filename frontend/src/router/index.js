import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/subscribe',
    meta: { requiresAuth: true },
    children: [
      {
        path: '/subscribe',
        name: 'Subscribe',
        component: () => import('../views/subscription/Subscribe.vue'),
        meta: { title: '订阅', requiresAuth: true }
      },
      {
        path: '/customer-query',
        name: 'CustomerQuery',
        component: () => import('../views/customer/CustomerQuery.vue'),
        meta: { title: '顾客事务处理', requiresAuth: true }
      },
      {
        path: '/my-orders',
        name: 'MyOrders',
        component: () => import('../views/order/MyOrders.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: '/orders',
        name: 'OrderList',
        component: () => import('../views/order/OrderList.vue'),
        meta: { title: '订单管理', requiresAuth: true }
      },
      {
        path: '/orders/summary',
        name: 'OrderSummary',
        component: () => import('../views/order/OrderSummary.vue'),
        meta: { title: '订单汇总统计', requiresAuth: true }
      },
      {
        path: '/deliveries',
        name: 'DeliveryList',
        component: () => import('../views/delivery/DeliveryList.vue'),
        meta: { title: '投递管理', requiresAuth: true }
      },
      {
        path: '/fees',
        name: 'FeeManagement',
        component: () => import('../views/fee/FeeManagement.vue'),
        meta: { title: '报费管理', requiresAuth: true }
      },
      {
        path: '/publications',
        name: 'PublicationMgr',
        component: () => import('../views/publication/PublicationMgr.vue'),
        meta: { title: '报刊杂志信息维护', requiresAuth: true }
      },
      {
        path: '/publishers',
        name: 'PublisherMgr',
        component: () => import('../views/publisher/PublisherMgr.vue'),
        meta: { title: '报社杂志社信息维护', requiresAuth: true }
      },
      {
        path: '/member',
        name: 'MemberCenter',
        component: () => import('../views/member/MemberCenter.vue'),
        meta: { title: '会员中心', requiresAuth: true }
      },
      {
        path: '/chatbot',
        name: 'Chatbot',
        component: () => import('../views/chatbot/Chatbot.vue'),
        meta: { title: '智能客服', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isLoggedIn = localStorage.getItem('token')

  if (to.meta.requiresAuth !== false && !isLoggedIn) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isLoggedIn) {
    next('/subscribe')
  } else {
    next()
  }
})

export default router