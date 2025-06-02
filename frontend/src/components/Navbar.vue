<template>
  <nav class="navbar">
    <div class="navbar-left">
      <div v-if="isLoggedIn" class="user-info">
        <div class="avatar">{{ username.charAt(0).toUpperCase() }}</div>
        <span class="welcome-text">欢迎您，{{ username }}</span>
      </div>
      <div v-else class="guest-info">
        <span>游客，您好！</span>
      </div>
    </div>
    <div class="logo">
      <img src="../assets/logo.png" alt="点霸点评" />
      <h1>点霸点评</h1>
    </div>
    <div class="navbar-right">
      <template v-if="isLoggedIn">
        <router-link to="/my-orders" class="nav-button">我的订单</router-link>
        <router-link to="/my-invitations" class="nav-button">我的邀请</router-link> 
        <router-link to="/my-coupons" class="nav-button">我的卡包</router-link>
        <button @click="logout" class="nav-button">退出登录</button>
      </template>
      <template v-else>
        <router-link to="/login" class="nav-button">登录</router-link>
        <router-link to="/register" class="nav-button">注册</router-link>
      </template>
    </div>
  </nav>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Navbar',
  props: {
    isLoggedIn: {
      type: Boolean,
      default: false
    },
    username: {
      type: String,
      default: ''
    }
  },
  methods: {
    async logout() {
      try {
        // 调用登出API
        await axios.post('/api/auth/logout', {}, {
          withCredentials: true
        });
        
        // 通知父组件用户已登出
        this.$emit('logout');
      } catch (error) {
        console.error('登出错误:', error);
      }
    }
  }
}
</script>

<style scoped>
/* 导航栏样式 */
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 5%;
  height: 70px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.navbar-left, .navbar-right {
  display: flex;
  align-items: center;
  flex: 1;
}

.navbar-right {
  justify-content: flex-end;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 1.5rem;
  font-weight: bold;
}

.logo img {
  height: 40px;
  margin-right: 10px;
}

.user-info, .guest-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #fff;
  color: #6a11cb;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  margin-right: 10px;
}

.welcome-text {
  font-size: 0.9rem;
}

.nav-button {
  padding: 8px 16px;
  margin-left: 10px;
  border-radius: 20px;
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  cursor: pointer;
  text-decoration: none;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.nav-button:hover {
  background-color: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    padding: 0 3%;
    height: auto;
    flex-wrap: wrap;
  }
  
  .logo {
    order: -1;
    width: 100%;
    justify-content: center;
    margin-bottom: 10px;
  }
  
  .navbar-left, .navbar-right {
    flex: none;
    width: 50%;
  }
}
</style>