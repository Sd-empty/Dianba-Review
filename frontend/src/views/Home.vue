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
      
      <div class="module-card" @click="navigateTo('coupons')" :class="{'new-user-card': isNewUser}">
        <div class="module-icon">🎁</div>
        <h3>领取神券</h3>
        <p>新人专享优惠，限时限量抢购</p>
        <div v-if="isNewUser" class="new-user-badge">新人专享</div>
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
      isLoggedIn: false,
      isNewUser: false
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.checkNewUserStatus();
  },
  methods: {
    async checkLoginStatus() {
      try {
        const response = await axios.get('/api/auth/check', {
          withCredentials: true,
          timeout: 5000
        });
        
        if (response.data.code === 200 && response.data.data) {
          this.isLoggedIn = response.data.data.isLoggedIn;
          this.username = response.data.data.username || '用户';
        } else {
          this.isLoggedIn = false;
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('获取登录状态失败:', error.response?.data || error.message);
        this.isLoggedIn = false;
        this.$router.push('/login');
      }
    },
    async checkNewUserStatus() {
      let retryCount = 0;
      const maxRetries = 3;
      
      const tryCheckNewUser = async () => {
        try {
          const response = await axios.get('/api/coupons/check-new-user', {
            withCredentials: true,
            timeout: 5000
          });
          
          if (response.data.code === 200) {
            this.isNewUser = response.data.data.isNewUser;
          } else {
            console.warn('检查新用户状态返回非成功状态:', response.data.message);
            this.isNewUser = false; // 默认设置为非新用户
          }
        } catch (error) {
          console.warn('检查新用户状态失败:', error.response?.data || error.message);
          
          if (error.response?.status === 500) {
            if (retryCount < maxRetries) {
              retryCount++;
              console.log(`重试检查新用户状态 (${retryCount}/${maxRetries})...`);
              await new Promise(resolve => setTimeout(resolve, 1000));
              return tryCheckNewUser();
            } else {
              console.warn('新用户检查功能暂时不可用，默认设置为非新用户');
              this.isNewUser = false; // 在多次重试失败后，默认设置为非新用户
            }
          } else {
            this.isNewUser = false; // 其他错误也默认设置为非新用户
          }
        }
      };
      
      await tryCheckNewUser();
    },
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
        case 'coupons':
          this.$router.push('/coupons');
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
  position: relative;
  overflow: hidden;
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

.new-user-card {
  background: linear-gradient(135deg, #fff8f0 0%, #fff0f0 100%);
  border: 2px solid #ff6b6b;
  animation: pulse 2s infinite;
}

.new-user-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: #ff6b6b;
  color: white;
  padding: 5px 10px;
  font-size: 0.8rem;
  border-bottom-left-radius: 8px;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(255, 107, 107, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(255, 107, 107, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(255, 107, 107, 0);
  }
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