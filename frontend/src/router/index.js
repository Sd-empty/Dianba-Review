import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ExploreRestaurants from '../views/ExploreRestaurants.vue'
import MerchantDetail from '../views/MerchantDetail.vue'
import RateMerchant from '../views/RateMerchant.vue'
import Feedback from '../views/Feedback.vue'
import FeatureDevelopment from '../views/FeatureDevelopment.vue'
import MyCoupons from '../views/MyCoupons.vue'
import axios from 'axios'
import Coupons from '../views/Coupons.vue'
import MyOrders from '../views/MyOrders.vue'
import MyInvitations from '../views/MyInvitations.vue';
const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { requiresAuth: true } // 需要登录
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresGuest: true } // 需要未登录
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { requiresGuest: true }
  },
  {
    path: '/explore',
    name: 'ExploreRestaurants',
    component: ExploreRestaurants,
    meta: { requiresAuth: true }
  },
  {
    path: '/merchant/:id',
    name: 'MerchantDetail',
    component: MerchantDetail,
    meta: { requiresAuth: true }
  },
  {
    path: '/rate',
    name: 'RateMerchant',
    component: RateMerchant,
    meta: { requiresAuth: true }
  },
  {
    path: '/feedback',
    name: 'Feedback',
    component: Feedback,
    meta: { requiresAuth: true }
  },
  {
    path: '/feature',
    name: 'FeatureDevelopment',
    component: FeatureDevelopment,
    meta: { requiresAuth: true }
  },
  {
    path: '/my-coupons',
    name: 'MyCoupons',
    component: () => import('../views/MyCoupons.vue'),
    meta: {
      keepAlive: true  // 添加这个属性来标记需要缓存的组件
    }
  }, 
  {
    path: '/coupons',
    name: 'Coupons',
    component: () => import('../views/Coupons.vue')
},
  {
    path: '/my-orders',
    name: 'MyOrders',
    component: MyOrders,
    meta: { requiresAuth: true }
  },
  {
    path: '/my-invitations', 
    name: 'MyInvitations',
    component: MyInvitations,
    meta: { requiresAuth: true }
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router