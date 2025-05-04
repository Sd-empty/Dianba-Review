<template>
  <div class="voucher-code-container">
    <h3>券码信息</h3>
    <div class="code-display">
      <div class="code-number">
        <span v-for="(digit, index) in formattedCode" :key="index" class="digit">
          {{ digit }}
        </span>
      </div>
      <div class="qrcode">
        <img :src="qrCodeUrl" alt="券码二维码" />
      </div>
    </div>
    <p class="expiry-info" v-if="expiryDate">有效期至: {{ formatDate(expiryDate) }}</p>
    <div class="actions">
      <button @click="copyCode" class="copy-button">复制券码</button>
      <button @click="saveQrCode" class="save-button">保存二维码</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'VoucherCode',
  props: {
    code: {
      type: String,
      required: true
    },
    qrCodeUrl: {
      type: String,
      required: true
    },
    expiryDate: {
      type: String,
      default: null
    }
  },
  computed: {
    formattedCode() {
      // 将16位券码格式化为4组，每组4位数字
      return this.code.match(/.{1,4}/g) || [];
    }
  },
  methods: {
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    },
    copyCode() {
      navigator.clipboard.writeText(this.code)
        .then(() => {
          this.$emit('copied', true);
          alert('券码已复制到剪贴板');
        })
        .catch(err => {
          console.error('复制失败:', err);
          this.$emit('copied', false);
          alert('复制失败，请手动复制');
        });
    },
    saveQrCode() {
      // 创建一个临时链接来下载图片
      const link = document.createElement('a');
      link.href = this.qrCodeUrl;
      link.download = `voucher-${this.code}.png`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      this.$emit('saved');
    }
  }
}
</script>

<style scoped>
.voucher-code-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  text-align: center;
}

h3 {
  margin-top: 0;
  color: #333;
  font-size: 18px;
}

.code-display {
  margin: 20px 0;
}

.code-number {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.digit {
  display: inline-block;
  width: 30px;
  height: 40px;
  line-height: 40px;
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  background-color: #f5f5f5;
  border-radius: 4px;
  margin: 0 2px;
}

.qrcode {
  width: 200px;
  height: 200px;
  margin: 0 auto;
}

.qrcode img {
  width: 100%;
  height: 100%;
}

.expiry-info {
  color: #ff4d4f;
  font-size: 14px;
  margin: 15px 0;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

button {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.copy-button {
  background-color: #1890ff;
  color: white;
}

.copy-button:hover {
  background-color: #40a9ff;
}

.save-button {
  background-color: #52c41a;
  color: white;
}

.save-button:hover {
  background-color: #73d13d;
}
</style>