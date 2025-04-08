<template>
  <div class="coming-soon-container">
    <div class="coming-soon-icon">{{ icon }}</div>
    <h2>{{ title }}</h2>
    <div class="coming-soon-message">功能开发中，敬请期待</div>
    <slot></slot>
  </div>
</template>

<script>
export default {
  name: 'ComingSoonMessage',
  props: {
    title: {
      type: String,
      required: true
    },
    icon: {
      type: String,
      default: '🚀'
    }
  }
}
</script>

<style scoped>
.coming-soon-container {
  background: white;
  border-radius: 20px;
  padding: 50px;
  text-align: center;
  max-width: 500px;
  width: 100%;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  margin: 0 auto;
}

.coming-soon-icon {
  font-size: 5rem;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  display: inline-block;
}

.coming-soon-container h2 {
  font-size: 2rem;
  margin-bottom: 20px;
  color: #333;
}

.coming-soon-message {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 30px;
}
</style>