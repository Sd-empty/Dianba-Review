<template>
  <div class="page-container">
    <!-- 导航栏 -->
    <Navbar 
      :isLoggedIn="isLoggedIn" 
      :username="username" 
      @logout="logout"
    />

    <!-- 主体内容 -->
    <div class="main-content">
      <slot></slot>
      
      <!-- 装饰元素 -->
      <DecorationBubbles />
    </div>

    <!-- 页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import Navbar from './Navbar.vue';
import DecorationBubbles from './DecorationBubbles.vue';
import AppFooter from './Footer.vue';

export default {
  name: 'PageLayout',
  components: {
    Navbar,
    DecorationBubbles,
    AppFooter
  },
  props: {
    isLoggedIn: {
      type: Boolean,
      default: false
    },
    username: {
      type: String,
      default: ''
    }
  },
  emits: ['logout'],
  methods: {
    logout() {
      this.$emit('logout');
    }
  }
}
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  width: 100%;
  background-color: #f8f9fa;
  position: relative;
  overflow-x: hidden;
}

.main-content {
  flex: 1;
  padding: 30px 5%;
  position: relative;
}
</style>