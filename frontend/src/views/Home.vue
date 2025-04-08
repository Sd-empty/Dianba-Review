<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <!-- 模块导航 -->
    <div class="modules-container">
      <div class="module-card" @click="navigateTo('explore')">
        <div class="module-icon">🍽️</div>
        <h3>探索商家</h3>
        <p>发现附近美食，寻找心仪餐厅</p>
      </div>
      
      <div class="module-card" @click="navigateTo('rate')">
        <div class="module-icon">⭐</div>
        <h3>来点点霸</h3>
        <p>为商家评分，分享您的用餐体验</p>
      </div>
      
      <div class="module-card" @click="navigateTo('feedback')">
        <div class="module-icon">💬</div>
        <h3>提点建议</h3>
        <p>分享您的体验，帮助我们改进</p>
      </div>
      
      <div class="module-card" @click="navigateTo('feature')">
        <div class="module-icon">🚀</div>
        <h3>功能开发</h3>
        <p>探索新功能，体验更多可能</p>
      </div>
    </div>
  </PageLayout>
</template>

<script>
import PageLayout from '../components/PageLayout.vue';
import Navbar from '../components/Navbar.vue';
import axios from 'axios';

export default {
  name: 'Home',
  components: {
    PageLayout,
    Navbar
  },
  data() {
    return {
      username: '',
      isLoggedIn: false
    }
  },
  mounted() {
    this.checkLoginStatus();
  },
  methods: {
    // 修改登录状态检查方法，使用API而不是localStorage
    async checkLoginStatus() {
      try {
        // 调用后端API检查登录状态
        const response = await axios.get('/api/auth/check', {
          withCredentials: true // 确保发送cookie
        });
        
        console.log('Home页面登录状态检查:', response.data);
        
        if (response.data.code === 200 && response.data.data) {
          this.isLoggedIn = response.data.data.isLoggedIn;
          this.username = response.data.data.username || '用户';
        } else {
          this.isLoggedIn = false;
          // 如果未登录，重定向到登录页
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('获取登录状态失败:', error);
        this.isLoggedIn = false;
        this.$router.push('/login');
      }
    },
    // 修改登出方法，使用API而不是直接清除localStorage
    async logout() {
      try {
        await axios.post('/api/auth/logout', {}, {
          withCredentials: true
        });
        this.isLoggedIn = false;
        this.$router.push('/login');
      } catch (error) {
        console.error('登出错误:', error);
      }
    },
    navigateTo(route) {
      switch(route) {
        case 'explore':
          this.$router.push('/explore');
          break;
        case 'rate':
          this.$router.push('/rate');
          break;
        case 'feedback':
          this.$router.push('/feedback');
          break;
        case 'feature':
          this.$router.push('/feature');
          break;
      }
    }
  }
}
</script>

<style scoped>
.modules-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  max-width: 1200px;
  margin: 40px auto;
}

.module-card {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 250px;
}

.module-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 35px rgba(106, 17, 203, 0.1);
}

.module-icon {
  font-size: 3rem;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  display: inline-block;
}

.module-card h3 {
  font-size: 1.5rem;
  margin-bottom: 10px;
  color: #333;
}

.module-card p {
  color: #666;
  font-size: 1rem;
}

@media (max-width: 768px) {
  .modules-container {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .module-card {
    min-height: 200px;
  }
}
</style>