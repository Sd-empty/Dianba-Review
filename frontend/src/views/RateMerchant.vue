<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <div class="centered-content">
      <ComingSoonMessage title="来点点霸" icon="⭐">
        <p class="feature-description">为您喜爱的商家评分，分享您的用餐体验</p>
        <BackButton @click="goBack" />
      </ComingSoonMessage>
    </div>
  </PageLayout>
</template>

<script>
import PageLayout from '../components/PageLayout.vue';
import ComingSoonMessage from '../components/ComingSoonMessage.vue';
import BackButton from '../components/BackButton.vue';
import axios from 'axios';

export default {
  name: 'RateMerchant',
  components: {
    PageLayout,
    ComingSoonMessage,
    BackButton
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
    async checkLoginStatus() {
      try {
        const response = await axios.get('/api/auth/check', {
          withCredentials: true
        });
        
        if (response.data.code === 200 && response.data.data) {
          this.isLoggedIn = response.data.data.isLoggedIn;
          this.username = response.data.data.username || '用户';
        } else {
          this.isLoggedIn = false;
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('获取登录状态失败:', error);
        this.isLoggedIn = false;
        this.$router.push('/login');
      }
    },
    logout() {
      localStorage.removeItem('token');
      this.isLoggedIn = false;
      this.$router.push('/login');
    },
    goBack() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.centered-content {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.feature-description {
  font-size: 1rem;
  color: #666;
  margin-bottom: 20px;
}
</style>