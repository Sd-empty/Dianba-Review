import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ExploreRestaurants from '../views/ExploreRestaurants.vue'
import MerchantDetail from '../views/MerchantDetail.vue'
import RateMerchant from '../views/RateMerchant.vue'
import Feedback from '../views/Feedback.vue'
import FeatureDevelopment from '../views/FeatureDevelopment.vue'
import axios from 'axios'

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

// 添加路由守卫 - 使用API检查登录状态，而不是localStorage
router.beforeEach(async (to, from, next) => {
  // 调试信息
  console.log('路由守卫触发:', to.path);
  
  if (to.meta.requiresAuth) {
    try {
      // 调用后端API检查登录状态
      const response = await axios.get('/api/auth/check', {
        withCredentials: true // 确保发送cookie
      });
      
      console.log('登录状态检查响应:', response.data);
      
      // 修改判断条件，适应可能的不同响应结构
      const isLoggedIn = response.data.code === 200 && 
                        ((response.data.data && response.data.data.isLoggedIn) || 
                         response.data.isLoggedIn);
      
      if (isLoggedIn) {
        // 用户已登录，允许访问
        console.log('用户已登录，允许访问:', to.path);
        next();
      } else {
        // 用户未登录，重定向到登录页
        console.log('用户未登录，重定向到登录页');
        next('/login');
      }
    } catch (error) {
      console.error('验证登录状态错误:', error);
      next('/login');
    }
  } else if (to.meta.requiresGuest) {
    try {
      // 调用后端API检查登录状态
      const response = await axios.get('/api/auth/check', {
        withCredentials: true
      });
      
      console.log('访客页面登录状态检查:', response.data);
      
      // 修改判断条件，适应可能的不同响应结构
      const isLoggedIn = response.data.code === 200 && 
                        ((response.data.data && response.data.data.isLoggedIn) || 
                         response.data.isLoggedIn);
      
      if (isLoggedIn) {
        // 用户已登录，重定向到首页
        console.log('用户已登录，重定向到首页');
        next('/');
      } else {
        // 用户未登录，允许访问
        console.log('用户未登录，允许访问访客页面:', to.path);
        next();
      }
    } catch (error) {
      console.error('验证登录状态错误:', error);
      // 出错时假设用户未登录
      next();
    }
  } else {
    // 不需要验证的路由
    next();
  }
})

export default router