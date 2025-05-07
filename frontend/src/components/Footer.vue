<template>
  <footer class="footer">
    <p>© 2025 点霸点评 - 发现城市好味道</p>
    <div class="footer-links">
      <a href="#">关于我们</a>
      <a href="#">联系我们</a>
      <a href="#">用户协议</a>
      <a href="#">隐私政策</a>
    </div>
  </footer>
</template>

<script>
export default {
  name: 'AppFooter'
}
</script>

<style scoped>
.footer {
  background-color: #333;
  color: white;
  padding: 20px 5%;
  text-align: center;
}

.footer-links {
  margin-top: 10px;
}

.footer-links a {
  color: #ddd;
  margin: 0 10px;
  text-decoration: none;
}

.footer-links a:hover {
  color: white;
  text-decoration: underline;
}
</style>