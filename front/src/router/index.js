import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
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
const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    //meta: { requiresAuth: true } // 需要登录才能访问
  },
  {
    path: '/personal',
    name: 'Personal',
    component: Personal,
  },
   {
     path: '/search',
     name: 'Search',
     component: SearchPage,
   },
  {
    path: '/manager',
    name: 'Manager',
    component: Manager,
  },
  {
    path: '/PatentApplication',
    name: 'PatentApplication',
    component: PatentApplication,
  },
  {
    path: '/TrademarkApplication',
    name: 'TrademarkApplication',
    component: TrademarkApplication,
  },
  {
    path: '/patent/detail/:id',
    name: 'PatentDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 1 })
  },
  {
    path: '/trademark/detail/:id',
    name: 'TrademarkDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 2 })
  },
  {
    path: '/copyright/detail/:id',
    name: 'CopyrightDetail',
    component: IpDetailPage,
    props: route => ({ applicationId: route.params.id, ipType: 3 })
  },
  {
    path: '/message',
    name: 'Message',
    component: Message,
  },
  {
    path: '/CopyrightApplication',
    name: 'CopyrightApplication',
    component: CopyrightApplication,
  },
  {
    path: '/ipRenew',
    name: 'IpRenew',
    component: IpRenewPage,
  },
  {
    path: '/ipRenewRecord',
    name: 'IpRenewRecord',
    component: IpRenewRecordPage,
  },
  {
    path: '/userShow',
    name: 'UserShow',
    component: UserShow,
  },
  {
    path: '/auth',
    name: 'Auth',
    component: AuthPage,
    props: route => ({ type: route.query.type || 'login' }) // 传递登录/注册类型
  },
  {
    path: '/:pathMatch(.*)*', // 404 页面
    redirect: '/auth?type=login'
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫：验证登录状态
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const needLogin = to.meta.requiresAuth // 是否需要登录

  if (needLogin) {
    // 有 Token 则放行，无则跳登录页
    if (userStore.token) {
      next()
    } else {
      next('/auth?type=login')
    }
  } else {
    next()
  }
})

export default router