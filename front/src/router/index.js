import { createRouter, createWebHistory } from 'vue-router'
import AuthPage from '../views/AuthPage.vue'
import Manager from '../views/ManagerShow.vue'
import UserShow from "@/views/UserShow.vue";
import SearchPage from '../views/SearchPage.vue'
import Personal from "@/views/personal.vue";
import { useUserStore } from '@/store/userStore'
import PatentApplication from "@/views/PatentApplication.vue";
import CopyrightApplication from "@/views/CopyrightApplication.vue";
import IpRenewPage from "@/views/IpRenewPage.vue";
import IpRenewRecordPage from "@/views/IpRenewRecordPage.vue";
import TrademarkApplication from "@/views/TrademarkApplication.vue";
import Message from '@/views/Message.vue';
import IpDetailPage from '../views/IpDetailPage.vue'
import ApprovalProcess from "@/views/ApprovalProcess.vue";

const routes = [
  {
    path: '/personal',
    name: 'Personal',
    component: Personal,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/search',
    name: 'Search',
    component: SearchPage,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/userShow',
    name: 'UserShow',
    component: UserShow,
    meta: { requiresAuth: true } // 普通用户页面需要登录
  },
  {
    path: '/manager',
    name: 'Manager',
    component: Manager,
    meta: { requiresAuth: true } // 管理员页面需要登录
  },
  {
    path: '/PatentApplication',
    name: 'PatentApplication',
    component: PatentApplication,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/TrademarkApplication',
    name: 'TrademarkApplication',
    component: TrademarkApplication,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/CopyrightApplication',
    name: 'CopyrightApplication',
    component: CopyrightApplication,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/ApprovalProcess',
    name: 'ApprovalProcess',
    component: ApprovalProcess,
    // props: route => ({ applicationId: route.params.id, ipType: route.params.ipType }),
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/patent/detail/:id',
    name: 'PatentDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 1 }),
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/trademark/detail/:id',
    name: 'TrademarkDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 2 }),
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/copyright/detail/:id',
    name: 'CopyrightDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 3 }),
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/message',
    name: 'Message',
    component: Message,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/ipRenew',
    name: 'IpRenew',
    component: IpRenewPage,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/ipRenewRecord',
    name: 'IpRenewRecord',
    component: IpRenewRecordPage,
    meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/auth',
    name: 'Auth',
    component: AuthPage,
    props: route => ({ type: route.query.type || 'login' }) // 传递登录/注册类型
  },
  // 根路径重定向到登录页
  {
    path: '/',
    redirect: '/auth?type=login'
  },
  // 404 页面：已登录则跳对应首页，未登录跳登录页
  {
    path: '/:pathMatch(.*)*',
    redirect: (to) => {
      const userStore = useUserStore()
      if (userStore.token) {
        // 已登录：根据角色跳转
        return userStore.userInfo.role === 'admin' ? '/manager' : '/userShow'
      } else {
        // 未登录：跳登录页
        return '/auth?type=login'
      }
    }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫：验证登录状态 + 登录后根据角色跳转对应首页
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const needLogin = to.meta.requiresAuth // 是否需要登录

  // 1. 需要登录的页面：验证 token
  if (needLogin) {
    if (userStore.token) {
      next()
    } else {
      next('/auth?type=login')
    }
  } else {
    // 2. 不需要登录的页面（仅 auth 页）：如果已登录，自动跳对应角色首页
    if (to.name === 'Auth' && userStore.token) {
      // 根据 role 判断跳转：admin 跳 manager，其他（normal）跳 userShow
      const targetPath = userStore.userInfo.role === 'admin' ? '/manager' : '/userShow'
      next(targetPath)
    } else {
      next()
    }
  }
})

export default router