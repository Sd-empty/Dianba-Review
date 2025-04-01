<template>
  <div class="container">
    <h2>用户注册</h2>
    <div id="message" class="message" v-if="message" :class="messageType">{{ message }}</div>
    
    <form @submit.prevent="register">
      <div class="form-group">
        <label for="username">用户名</label>
        <input type="text" id="username" v-model="username" @input="validateUsername" required>
      </div>
      
      <div class="form-group">
        <label for="password">密码</label>
        <input type="password" id="password" v-model="password" @input="checkPasswordStrength" required>
        <div v-if="passwordStrength" class="password-strength" :class="'strength-' + passwordStrength">
          {{ strengthText }}
        </div>
      </div>
      
      <div class="form-group">
        <label for="captcha">验证码</label>
        <div class="captcha-container">
          <input type="text" id="captcha" v-model="captcha" required>
          <img :src="captchaUrl" class="captcha-image" @click="refreshCaptcha" alt="验证码">
        </div>
      </div>
      
      <button type="submit" :disabled="!isFormValid">注册</button>
    </form>
    
    <div class="link">
      已有账号？<router-link to="/login">立即登录</router-link>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Register',
  data() {
    return {
      username: '',
      password: '',
      captcha: '',
      captchaUrl: 'http://localhost:8080/api/captcha',
      message: '',
      messageType: '',
      passwordStrength: '',
      isUsernameValid: false
    }
  },
  computed: {
    strengthText() {
      const strengthMap = {
        'weak': '弱',
        'medium': '中',
        'strong': '强',
        'invalid': '不符合要求'
      };
      return strengthMap[this.passwordStrength] || '';
    },
    isFormValid() {
      return this.isUsernameValid && this.passwordStrength && this.passwordStrength !== 'invalid' && this.captcha;
    }
  },
  mounted() {
    this.refreshCaptcha();
  },
  methods: {
    refreshCaptcha() {
      this.captchaUrl = `http://localhost:8080/api/captcha?t=${new Date().getTime()}`;
    },
    validateUsername() {
      const usernameRegex = /^[a-zA-Z0-9_]{4,20}$/;
      this.isUsernameValid = usernameRegex.test(this.username);
      
      if (!this.isUsernameValid && this.username) {
        this.message = '用户名只能包含字母、数字和下划线，长度在4-20之间';
        this.messageType = 'error';
      } else {
        this.message = '';
      }
    },
    checkPasswordStrength() {
      if (!this.password) {
        this.passwordStrength = '';
        return;
      }
      
      // 密码长度至少为8位
      if (this.password.length < 8) {
        this.passwordStrength = 'invalid';
        return;
      }
      
      // 检查密码强度
      let strength = 0;
      if (/[a-z]/.test(this.password)) strength++; // 包含小写字母
      if (/[A-Z]/.test(this.password)) strength++; // 包含大写字母
      if (/[0-9]/.test(this.password)) strength++; // 包含数字
      if (/[^a-zA-Z0-9]/.test(this.password)) strength++; // 包含特殊字符
      
      if (strength <= 2) this.passwordStrength = 'weak';
      else if (strength === 3) this.passwordStrength = 'medium';
      else this.passwordStrength = 'strong';
    },
    async register() {
      try {
        const formData = new FormData();
        formData.append('username', this.username);
        formData.append('password', this.password);
        formData.append('captcha', this.captcha);
        
        const response = await axios.post('http://localhost:8080/api/auth/register', formData);
        
        if (response.data.code === 200) {
          this.message = '注册成功，即将跳转到登录页面';
          this.messageType = 'success';
          
          // 跳转到登录页面
          setTimeout(() => {
            this.$router.push('/login');
          }, 2000);
        }
      } catch (error) {
        this.message = error.response?.data?.msg || '注册失败，请稍后再试';
        this.messageType = 'error';
        this.refreshCaptcha();
      }
    }
  }
}
</script>

<style scoped>
@import '../assets/css/style.css';
</style>