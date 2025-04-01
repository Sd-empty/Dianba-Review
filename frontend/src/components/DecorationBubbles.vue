<template>
  <div class="decoration-bubbles">
    <div class="decoration-bubble bubble-1"></div>
    <div class="decoration-bubble bubble-2"></div>
    <div class="decoration-bubble bubble-3"></div>
  </div>
</template>

<script>
export default {
  name: 'DecorationBubbles'
}
</script>

<style scoped>
.decoration-bubbles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
}

.decoration-bubble {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(106, 17, 203, 0.1) 0%, rgba(37, 117, 252, 0.1) 100%);
}

.bubble-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.bubble-2 {
  width: 200px;
  height: 200px;
  bottom: 100px;
  right: -50px;
}

.bubble-3 {
  width: 150px;
  height: 150px;
  top: 40%;
  left: 10%;
}
</style>