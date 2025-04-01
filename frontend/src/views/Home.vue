<template>
  <div class="container">
    <h2>欢迎使用</h2>
    <div v-if="isLoggedIn">
      <p>您已登录，用户名：{{ username }}</p>
      <button @click="logout">退出登录</button>
    </div>
    <div v-else>
      <p>您尚未登录</p>
      <div class="link">
        <router-link to="/login">去登录</router-link> | 
        <router-link to="/register">去注册</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Home',
  data() {
    return {
      isLoggedIn: false,
      username: ''
    }
  },
  mounted() {
    this.checkLoginStatus();
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token');
      if (token) {
        this.isLoggedIn = true;
        // 这里可以添加验证token的逻辑，从token中解析用户名
        // 简化处理，实际应用中应该从后端获取用户信息
        this.username = 'User';
      }
    },
    logout() {
      localStorage.removeItem('token');
      this.isLoggedIn = false;
      this.username = '';
      this.$router.push('/login');
    }
  }
}
</script>

<style scoped>
@import '../assets/css/style.css';
</style>