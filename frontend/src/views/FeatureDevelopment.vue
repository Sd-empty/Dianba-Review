<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <div class="centered-content">
      <ComingSoonMessage title="功能开发" icon="🚀">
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
  name: 'FeatureDevelopment',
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
</style>