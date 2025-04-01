<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <div class="centered-content">
      <ComingSoonMessage title="探索商家" icon="🍽️">
        <p class="feature-description">发现附近美食，寻找心仪餐厅</p>
        <BackButton @click="goBack" />
      </ComingSoonMessage>
    </div>
  </PageLayout>
</template>

<script>
import PageLayout from '../components/PageLayout.vue';
import ComingSoonMessage from '../components/ComingSoonMessage.vue';
import BackButton from '../components/BackButton.vue';

export default {
  name: 'ExploreRestaurants',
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
    checkLoginStatus() {
      const token = localStorage.getItem('token');
      if (token) {
        this.isLoggedIn = true;
        // 从localStorage获取用户名，或者从token解析
        this.username = localStorage.getItem('rememberedUser') || '用户';
      } else {
        this.isLoggedIn = false;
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