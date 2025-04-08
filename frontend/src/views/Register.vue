<template>
  <div class="page-container">
    <!-- 导航栏 -->
    <Navbar :isLoggedIn="false" username="" />

    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <h2>创建账号</h2>
          <p>加入点霸点评，发现美食好去处</p>
        </div>
        
        <form @submit.prevent="register" class="auth-form">
          <div class="form-group">
            <label for="username">用户名</label>
            <div class="input-container">
              <span class="input-icon">👤</span>
              <input 
                type="text" 
                id="username" 
                v-model="username" 
                @input="validateUsername"
                required 
                placeholder="请输入用户名"
                autocomplete="username"
              >
            </div>
            <div class="validation-message" v-if="usernameMessage">{{ usernameMessage }}</div>
          </div>
          
          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-container">
              <span class="input-icon">🔒</span>
              <input 
                type="password" 
                id="password" 
                v-model="password" 
                @input="checkPasswordStrength"
                required 
                placeholder="请输入密码"
                autocomplete="new-password"
              >
            </div>
            <div class="password-strength" v-if="passwordStrength">
              <div class="strength-text">密码强度: 
                <span :class="passwordStrength">
                  {{ passwordStrength === 'weak' ? '弱' : passwordStrength === 'medium' ? '中' : '强' }}
                </span>
              </div>
              <div class="strength-bar">
                <div 
                  class="strength-indicator" 
                  :class="passwordStrength"
                  :style="{width: passwordStrength === 'weak' ? '33.3%' : passwordStrength === 'medium' ? '66.6%' : '100%'}"
                ></div>
              </div>
            </div>
            <!-- 添加密码要求提示 -->
            <div class="password-requirements">
              <small>密码要求：长度不小于6位，必须包含数字和字母</small>
            </div>
          </div>
          
          <div class="form-group">
            <label for="captcha">验证码</label>
            <div class="captcha-container">
              <div class="input-container">
                <span class="input-icon">🔐</span>
                <input 
                  type="text" 
                  id="captcha" 
                  v-model="captcha" 
                  required 
                  placeholder="请输入验证码"
                >
              </div>
              <img 
                :src="captchaUrl" 
                @click="refreshCaptcha" 
                alt="验证码" 
                class="captcha-image"
              >
            </div>
          </div>
          
          <div class="form-group terms">
            <label class="checkbox-container">
              <input type="checkbox" v-model="agreeTerms" @change="checkFormValidity">
              <span class="checkmark"></span>
              我已阅读并同意 <a href="#" class="terms-link">服务条款</a> 和 <a href="#" class="terms-link">隐私政策</a>
            </label>
          </div>
          
          <button type="submit" class="btn-submit" :disabled="!isFormValid || isLoading">
            <span v-if="isLoading" class="loading-spinner"></span>
            <span v-else>注册</span>
          </button>
          
          <div class="message" :class="messageType" v-if="message">
            {{ message }}
          </div>
        </form>
        
        <div class="auth-footer">
          <p>已有账号? <router-link to="/login" class="auth-link">立即登录</router-link></p>
        </div>
      </div>
    </div>

    <!-- 装饰元素 -->
    <DecorationBubbles />

    <!-- 页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import axios from 'axios';
import Navbar from '../components/Navbar.vue';
import DecorationBubbles from '../components/DecorationBubbles.vue';
import AppFooter from '../components/Footer.vue';

export default {
  name: 'Register',
  components: {
    Navbar,
    DecorationBubbles,
    AppFooter
  },
  data() {
    return {
      username: '',
      password: '',
      captcha: '',
      captchaUrl: '/api/captcha?t=' + Date.now(),
      agreeTerms: false,
      usernameMessage: '',
      passwordStrength: '',
      message: '',
      messageType: '',
      isLoading: false,
      isFormValid: false
    }
  },
  mounted() {
    this.refreshCaptcha();
  },
  methods: {
    refreshCaptcha() {
      console.log('刷新验证码');
      this.captchaUrl = '/api/captcha?t=' + Date.now();
    },
    validateUsername() {
      if (!this.username) {
        this.usernameMessage = '';
        this.isFormValid = false;
        return;
      }
      
      if (this.username.length < 4) {
        this.usernameMessage = '用户名至少需要4个字符';
        this.isFormValid = false;
      } else if (this.username.length > 20) {
        this.usernameMessage = '用户名不能超过20个字符';
        this.isFormValid = false;
      } else {
        this.usernameMessage = '';
        this.checkFormValidity();
      }
    },
    checkPasswordStrength() {
      if (!this.password) {
        this.passwordStrength = '';
        this.isFormValid = false;
        return;
      }
      
      let strength = 0;
      
      // 密码长度检查
      if (this.password.length >= 8) strength++;
      
      // 密码复杂度检查
      if (/[a-z]/.test(this.password)) strength++; // 包含小写字母
      if (/[A-Z]/.test(this.password)) strength++; // 包含大写字母
      if (/[0-9]/.test(this.password)) strength++; // 包含数字
      if (/[^a-zA-Z0-9]/.test(this.password)) strength++; // 包含特殊字符
      
      if (strength <= 2) this.passwordStrength = 'weak';
      else if (strength === 3) this.passwordStrength = 'medium';
      else this.passwordStrength = 'strong';
      
      this.checkFormValidity();
    },
    checkFormValidity() {
      // 修改密码验证逻辑：长度不小于6位，必须包含数字和字母
      const hasLetterAndNumber = /[a-zA-Z]/.test(this.password) && /[0-9]/.test(this.password);
      
      this.isFormValid = this.username.length >= 4 && 
                         this.username.length <= 20 && 
                         this.password.length >= 6 && 
                         hasLetterAndNumber &&
                         this.captcha.length > 0 &&
                         this.agreeTerms;
    },
    async register() {
      if (!this.isFormValid) return;
      
      this.isLoading = true;
      this.message = '';
      
      try {
        // 使用 URLSearchParams 而不是 FormData
        const params = new URLSearchParams();
        params.append('username', this.username);
        params.append('password', this.password);
        params.append('captcha', this.captcha);
        
        const response = await axios.post('/api/auth/register', params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          }
        });
        
        if (response.data.code === 200) {
          this.message = '注册成功，即将跳转到登录页面';
          this.messageType = 'success';
          
          setTimeout(() => {
            this.$router.push('/login');
          }, 2000);
        } else {
          // 处理后端返回的非200状态码
          this.message = response.data.msg || '注册失败，请稍后再试';
          this.messageType = 'error';
          this.refreshCaptcha();
        }
      } catch (error) {
        console.error('注册错误:', error);
        // 更详细地处理错误信息
        if (error.response) {
          // 服务器响应了，但状态码不是2xx
          this.message = error.response.data.msg || '注册失败: ' + error.response.status;
        } else if (error.request) {
          // 请求已发送但没有收到响应
          this.message = '服务器无响应，请检查网络连接';
        } else {
          // 请求设置时出错
          this.message = '请求错误: ' + error.message;
        }
        this.messageType = 'error';
        this.refreshCaptcha();
      } finally {
        this.isLoading = false;
      }
    }
  }
}
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
}

.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 140px); /* 减去导航栏和页脚的高度 */
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
  flex: 1;
}

.auth-card {
  background: white;
  border-radius: 10px;
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 500px;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.auth-header {
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  padding: 30px;
  text-align: center;
}

.auth-header h2 {
  font-size: 1.8rem;
  margin-bottom: 10px;
}

.auth-header p {
  opacity: 0.9;
}

.auth-form {
  padding: 30px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.input-container {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 12px;
  font-size: 16px;
  color: #6a11cb;
}

.input-container input {
  width: 100%;
  padding: 12px 12px 12px 40px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.input-container input:focus {
  border-color: #6a11cb;
  outline: none;
  box-shadow: 0 0 0 2px rgba(106, 17, 203, 0.1);
}

.validation-message {
  color: #dc3545;
  font-size: 0.85rem;
  margin-top: 5px;
}

.password-strength {
  margin-top: 10px;
}

.strength-text {
  font-size: 0.85rem;
  margin-bottom: 5px;
}

.strength-text .weak {
  color: #dc3545;
}

.strength-text .medium {
  color: #ffc107;
}

.strength-text .strong {
  color: #28a745;
}

.strength-bar {
  height: 5px;
  background-color: #e9ecef;
  border-radius: 3px;
  overflow: hidden;
}

.strength-indicator {
  height: 100%;
  transition: width 0.3s;
}

.strength-indicator.weak {
  background-color: #dc3545;
}

.strength-indicator.medium {
  background-color: #ffc107;
}

.strength-indicator.strong {
  background-color: #28a745;
}

.captcha-container {
  display: flex;
  gap: 10px;
}

.captcha-image {
  height: 44px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #ddd;
}

.terms {
  margin-top: 25px;
}

.checkbox-container {
  display: flex;
  align-items: flex-start;
  position: relative;
  padding-left: 30px;
  cursor: pointer;
  font-size: 0.9rem;
  user-select: none;
  line-height: 1.5;
}

.checkbox-container input {
  position: absolute;
  opacity: 0;
  cursor: pointer;
  height: 0;
  width: 0;
}

.checkmark {
  position: absolute;
  top: 0;
  left: 0;
  height: 20px;
  width: 20px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 3px;
}

.checkbox-container:hover input ~ .checkmark {
  border-color: #6a11cb;
}

.checkbox-container input:checked ~ .checkmark {
  background-color: #6a11cb;
  border-color: #6a11cb;
}

.checkmark:after {
  content: "";
  position: absolute;
  display: none;
}

.checkbox-container input:checked ~ .checkmark:after {
  display: block;
}

.checkbox-container .checkmark:after {
  left: 7px;
  top: 3px;
  width: 5px;
  height: 10px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.terms-link {
  color: #6a11cb;
  text-decoration: none;
}

.terms-link:hover {
  text-decoration: underline;
}

.btn-submit {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  position: relative;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(106, 17, 203, 0.3);
}

.btn-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  border-top-color: white;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.message {
  margin-top: 20px;
  padding: 10px;
  border-radius: 4px;
  text-align: center;
}

.success {
  background-color: #d4edda;
  color: #155724;
}

.error {
  background-color: #f8d7da;
  color: #721c24;
}

.auth-footer {
  padding: 20px;
  text-align: center;
  border-top: 1px solid #eee;
}

.auth-link {
  color: #6a11cb;
  text-decoration: none;
  font-weight: 500;
}

.auth-link:hover {
  text-decoration: underline;
}

@media (max-width: 576px) {
  .captcha-container {
    flex-direction: column;
  }
  
  .captcha-image {
    margin-top: 10px;
    width: 100%;
    height: auto;
  }
}

/* 添加密码要求提示的样式 */
.password-requirements {
  font-size: 0.8rem;
  color: #6c757d;
  margin-top: 5px;
}
</style>