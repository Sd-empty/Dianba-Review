<template>
  <div class="page-container">
    <!-- 导航栏 -->
    <Navbar :isLoggedIn="false" username="" />

    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <h2>欢迎回来</h2>
          <p>登录您的点霸点评账号</p>
        </div>
        
        <form @submit.prevent="login" class="auth-form">
          <div class="form-group">
            <label for="username">用户名</label>
            <div class="input-container">
              <span class="input-icon">👤</span>
              <input 
                type="text" 
                id="username" 
                v-model="username" 
                required 
                placeholder="请输入用户名"
                autocomplete="username"
              >
            </div>
          </div>
          
          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-container">
              <span class="input-icon">🔒</span>
              <input 
                type="password" 
                id="password" 
                v-model="password" 
                required 
                placeholder="请输入密码"
                autocomplete="current-password"
              >
            </div>
          </div>
          
          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" v-model="rememberMe">
              <span>记住我</span>
            </label>
            <a href="#" class="forgot-password">忘记密码?</a>
          </div>
          
          <button type="submit" class="btn-submit" :disabled="isLoading">
            <span v-if="isLoading" class="loading-spinner"></span>
            <span v-else>登录</span>
          </button>
          
          <div class="message" :class="messageType" v-if="message">
            {{ message }}
          </div>
        </form>
        
        <div class="auth-footer">
          <p>还没有账号? <router-link to="/register" class="auth-link">立即注册</router-link></p>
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
  name: 'Login',
  components: {
    Navbar,
    DecorationBubbles,
    AppFooter
  },
  data() {
    return {
      username: '',
      password: '',
      rememberMe: false,
      message: '',
      messageType: '',
      isLoading: false
    }
  },
  methods: {
    // 在 methods 对象中的 login 方法中修改
    async login() {
      if (!this.username || !this.password) {
        this.message = '请输入用户名和密码';
        this.messageType = 'error';
        return;
      }
      
      this.isLoading = true;
      this.message = '';
      
      try {
        // 使用 URLSearchParams 发送表单数据
        const params = new URLSearchParams();
        params.append('username', this.username);
        params.append('password', this.password);
        params.append('rememberMe', this.rememberMe); // 添加记住我参数
        
        const response = await axios.post('/api/auth/login', params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          },
          withCredentials: true // 允许跨域请求携带cookie
        });

        if (response.data.code === 200) {
          this.message = '登录成功，即将跳转到首页';
          this.messageType = 'success';
          
          // 确保在跳转前有足够的时间让 Cookie 被设置
          setTimeout(() => {
            console.log('准备跳转到首页');
            this.$router.push('/').catch(err => {
              console.error('路由跳转错误:', err);
            });
          }, 1500); // 增加延迟时间到1.5秒
        } else {
          // 处理后端返回的非200状态码
          this.message = response.data.msg || '登录失败，请稍后再试';
          this.messageType = 'error';
        }
      } catch (error) {
        console.error('登录错误:', error);
        // 更详细地处理错误信息
        if (error.response) {
          // 服务器响应了，但状态码不是2xx
          this.message = error.response.data.msg || '登录失败: ' + error.response.status;
        } else if (error.request) {
          // 请求已发送但没有收到响应
          this.message = '服务器无响应，请检查网络连接';
        } else {
          // 请求设置时出错
          this.message = '请求错误: ' + error.message;
        }
        this.messageType = 'error';
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取cookie的辅助方法
    getCookie(name) {
      const value = `; ${document.cookie}`;
      const parts = value.split(`; ${name}=`);
      if (parts.length === 2) return parts.pop().split(';').shift();
      return null;
    }
  },
  mounted() {
    // 从cookie中获取记住的用户名，而不是localStorage
    const rememberedUser = this.getCookie('remembered_user');
    if (rememberedUser) {
      this.username = rememberedUser;
      this.rememberMe = true;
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
  max-width: 450px;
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

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.remember-me {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.remember-me input {
  margin-right: 8px;
}

.forgot-password {
  color: #6a11cb;
  text-decoration: none;
  font-size: 0.9rem;
}

.forgot-password:hover {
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

@media (max-width: 500px) {
  .auth-card {
    max-width: 100%;
  }
  
  .form-options {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .forgot-password {
    margin-top: 10px;
  }
}
</style>