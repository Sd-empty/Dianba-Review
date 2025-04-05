import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ExploreRestaurants from '../views/ExploreRestaurants.vue'
import MerchantDetail from '../views/MerchantDetail.vue'
import RateMerchant from '../views/RateMerchant.vue'
import Feedback from '../views/Feedback.vue'
import FeatureDevelopment from '../views/FeatureDevelopment.vue'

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
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 添加路由守卫
router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if (to.meta.requiresGuest && isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router