import Vue from 'vue'
import Router from 'vue-router'
import { getStoredAuth } from '../utils/auth'

Vue.use(Router)

const routes = [
  {
    path: '/',
    component: () => import('../views/Home.vue'),
    redirect: {
      name: 'home'
    },
    children: [
      {
        name: 'home',
        path: 'home',
        meta: {
          title: '商城首页'
        },
        component: () => import('../views/HomePage.vue')
      },
      {
        path: 'kind/:id',
        name: 'category',
        meta: {
          title: '分类商品'
        },
        component: () => import('../views/Commodities.vue')
      },
      {
        path: 'searchOrder',
        name: 'searchOrder',
        meta: {
          title: '搜索结果'
        },
        component: () => import('../views/Commodities.vue')
      },
      {
        path: 'commodity/:id',
        name: 'commodity',
        meta: {
          title: '商品详情'
        },
        component: () => import('../views/Commodity.vue')
      },
      {
        path: 'cart',
        name: 'cart',
        meta: {
          title: '购物车',
          requiresAuth: true,
          roles: ['user']
        },
        component: () => import('../views/ShoppingCart.vue')
      },
      {
        path: 'account',
        name: 'account',
        meta: {
          title: '我的账户',
          requiresAuth: true,
          roles: ['user']
        },
        component: () => import('../views/Account.vue')
      },
      {
        path: 'check',
        name: 'check',
        meta: {
          title: '结算',
          requiresAuth: true,
          roles: ['user']
        },
        component: () => import('../views/Checkout.vue')
      },
      {
        path: 'order',
        name: 'order',
        meta: {
          title: '我的订单',
          requiresAuth: true,
          roles: ['user']
        },
        component: () => import('../views/Order.vue')
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    meta: {
      title: '登录'
    },
    component: () => import('../components/UserLogin.vue')
  },
  {
    path: '/register',
    name: 'register',
    meta: {
      title: '注册'
    },
    component: () => import('../components/UserRegister.vue')
  },
  {
    path: '/sellRegister',
    name: 'sellRegister',
    meta: {
      title: '商家注册'
    },
    component: () => import('../components/SellRegister.vue')
  },
  {
    path: '/shop',
    component: () => import('../views/sell/SellHome.vue'),
    redirect: {
      name: 'sellerDashboard'
    },
    meta: {
      requiresAuth: true,
      roles: ['sell']
    },
    children: [
      {
        path: 'dashboard',
        name: 'sellerDashboard',
        meta: {
          title: '商家数据看板',
          requiresAuth: true,
          roles: ['sell']
        },
        component: () => import('../views/sell/SellDashboard.vue')
      },
      {
        path: 'shopId/:id',
        name: 'shop',
        meta: {
          title: '店铺首页',
          requiresAuth: true,
          roles: ['sell']
        },
        component: () => import('../views/sell/Shop.vue')
      },
      {
        path: 'info',
        name: 'sellInfo',
        meta: {
          title: '商家信息',
          requiresAuth: true,
          roles: ['sell']
        },
        component: () => import('../views/sell/SellInfo.vue')
      },
      {
        path: 'order',
        name: 'sellOrder',
        meta: {
          title: '商家订单',
          requiresAuth: true,
          roles: ['sell']
        },
        component: () => import('../views/sell/SellOrder.vue')
      },
      {
        path: 'commodity/:id',
        name: 'shopCommodity',
        meta: {
          title: '商品详情',
          requiresAuth: true,
          roles: ['sell']
        },
        component: () => import('../views/Commodity.vue')
      }
    ]
  },
  {
    path: '/admin',
    redirect: {
      name: 'adminDashboard'
    },
    meta: {
      title: '管理员后台',
      requiresAuth: true,
      roles: ['admin']
    },
    component: () => import('../views/admin/AdminHome.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'adminDashboard',
        meta: {
          title: '管理员数据看板',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/AdminDashboard.vue')
      },
      {
        path: 'users',
        name: 'userManagement',
        meta: {
          title: '用户管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/UserManagement.vue')
      },
      {
        path: 'sellers',
        name: 'sellerManagement',
        meta: {
          title: '商家管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/SellerManagement.vue')
      },
      {
        path: 'commodities',
        name: 'commodityManagement',
        meta: {
          title: '商品管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/CommodityAudit.vue')
      },
      {
        path: 'orders',
        name: 'orderManagement',
        meta: {
          title: '订单管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/OrderManagement.vue')
      },
      {
        path: 'bargain',
        name: 'bargain',
        meta: {
          title: '交易管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/BargainManagement.vue')
      },
      {
        path: 'audit/commodity',
        name: 'commodityAudit',
        meta: {
          title: '商品审核',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/CommodityAudit.vue')
      },
      {
        path: 'audit/user',
        name: 'userAudit',
        meta: {
          title: '用户审核',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/UserAudit.vue')
      },
      {
        path: 'recharge',
        name: 'recharge',
        meta: {
          title: '充值管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/RechargeManagement.vue')
      },
      {
        path: 'sellRate',
        name: 'sellRate',
        meta: {
          title: '商家等级管理',
          requiresAuth: true,
          roles: ['admin']
        },
        component: () => import('../views/admin/SellRateManagement.vue')
      }
    ]
  }
]

const router = new Router({
  routes
})

router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)
  const requiredRoles = to.matched.flatMap((record) => record.meta.roles || [])
  const { role, payload } = getStoredAuth()

  if (!requiresAuth) {
    next()
    return
  }

  if (!payload) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  if (requiredRoles.length > 0 && !requiredRoles.includes(role)) {
    next('/')
    return
  }

  next()
})

router.afterEach((to) => {
  document.title = to.meta.title
})

export default router
