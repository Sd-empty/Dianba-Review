<template>
  <button class="back-button" @click="goBack">{{ text }}</button>
</template>

<script>
export default {
  name: 'BackButton',
  props: {
    text: {
      type: String,
      default: '返回主页'
    }
  },
  methods: {
    goBack() {
      this.$emit('click');
    }
  }
}
</script>

<style scoped>
.back-button {
  padding: 12px 25px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  border: none;
  border-radius: 30px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 5px 15px rgba(106, 17, 203, 0.2);
}

.back-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(106, 17, 203, 0.3);
}
</style>