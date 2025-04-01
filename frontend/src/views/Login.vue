<template>
  <div class="container">
    <h2>用户登录</h2>
    <div id="message" class="message" v-if="message" :class="messageType">{{ message }}</div>
    
    <form @submit.prevent="login">
      <div class="form-group">
        <label for="username">用户名</label>
        <input type="text" id="username" v-model="username" required>
      </div>
      
      <div class="form-group">
        <label for="password">密码</label>
        <input type="password" id="password" v-model="password" required>
      </div>
      
      <button type="submit">登录</button>
    </form>
    
    <div class="link">
      没有账号？<router-link to="/register">立即注册</router-link>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Login',
  data() {
    return {
      username: '',
      password: '',
      message: '',
      messageType: ''
    }
  },
  methods: {
    async login() {
      try {
        const formData = new FormData();
        formData.append('username', this.username);
        formData.append('password', this.password);
        
        const response = await axios.post('http://localhost:8080/api/auth/login', formData);
        
        if (response.data.code === 200) {
          // 登录成功，保存token
          localStorage.setItem('token', response.data.token);
          this.message = '登录成功';
          this.messageType = 'success';
          
          // 跳转到首页
          setTimeout(() => {
            this.$router.push('/');
          }, 1000);
        }
      } catch (error) {
        this.message = error.response?.data?.msg || '登录失败，请稍后再试';
        this.messageType = 'error';
      }
    }
  }
}
</script>

<style scoped>
@import '../assets/css/style.css';
</style>