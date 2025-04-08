import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import axios from 'axios'

// 配置axios默认设置
axios.defaults.withCredentials = true; // 确保所有请求都携带cookie

// 添加请求拦截器 - 不再从localStorage获取token
axios.interceptors.request.use(
  config => {
    // 不再需要从localStorage获取token
    // const token = localStorage.getItem('token')
    // if (token) {
    //   config.headers.Authorization = `Bearer ${token}`
    // }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 添加响应拦截器
axios.interceptors.response.use(
  response => {
    return response
  },
  error => {
    // 处理401未授权错误
    if (error.response && error.response.status === 401) {
      // 不再需要清除localStorage中的token
      // localStorage.removeItem('token')
      
      // 重定向到登录页
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

const app = createApp(App)
app.use(router)
app.mount('#app')
