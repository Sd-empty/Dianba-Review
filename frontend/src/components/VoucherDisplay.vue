<template>
  <div class="voucher-display-modal">
    <div class="modal-content">
      <div class="modal-header">
        <h2>购买成功</h2>
        <span class="close-btn" @click="$emit('close')">&times;</span>
      </div>
      
      <div class="modal-body">
        <div class="success-message">
          <div class="success-icon">✓</div>
          <h3>恭喜您，订单已完成！</h3>
          <p>您可以使用以下券码到店消费</p>
        </div>
        
        <div class="voucher-card">
          <div class="merchant-info">
            <h3>{{ merchant.name }}</h3>
            <p>{{ merchant.address }}</p>
          </div>
          
          <div class="package-info">
            <h4>{{ order.packageTitle }}</h4>
            <p>订单号: {{ order.id }}</p>
          </div>
          
          <div class="voucher-code">
            <h4>券码</h4>
            <div class="code">{{ formatVoucherCode(voucher.code) }}</div>
            <button @click="copyCode" class="copy-button">复制</button>
          </div>
          
          <div class="qr-code">
            <h4>扫码验证</h4>
            <canvas ref="qrCanvas"></canvas>
            <p>扫描二维码使用</p>
          </div>
          
          <div class="validity">
            <p>有效期至: {{ formatDate(voucher.expiryTime) }}</p>
          </div>
        </div>
        
        <div class="tips">
          <h4>使用说明</h4>
          <ul>
            <li>到店出示券码或二维码即可使用</li>
            <li>每个券码仅限使用一次</li>
            <li>请在有效期内使用，过期作废</li>
          </ul>
        </div>
      </div>
      
      <div class="modal-footer">
        <button class="view-orders-button" @click="viewOrders">查看我的订单</button>
        <button class="close-button" @click="$emit('close')">关闭</button>
      </div>
    </div>
  </div>
</template>

<script>
import QRCode from 'qrcode';

export default {
  name: 'VoucherDisplay',
  props: {
    voucher: {
      type: Object,
      required: true
    },
    order: {
      type: Object,
      required: true
    },
    merchant: {
      type: Object,
      required: true
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.generateQRCode();
    });
  },
  methods: {
    generateQRCode() {
      const canvas = this.$refs.qrCanvas;
      if (canvas && this.voucher && this.voucher.code) {
        QRCode.toCanvas(canvas, this.voucher.code, {
          width: 200,
          margin: 1,
          color: {
            dark: '#6a11cb',
            light: '#ffffff'
          }
        }, (error) => {
          if (error) console.error('生成二维码失败:', error);
        });
      } else {
        console.error('无法生成二维码：缺少画布元素或券码');
      }
    },
    formatVoucherCode(code) {
      // 格式化券码，每4位添加一个空格
      if (!code) return '';
      return code.replace(/(.{4})/g, '$1 ').trim();
    },
    formatDate(dateString) {
      if (!dateString) return '永久有效';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    },
    viewOrders() {
      // 跳转到我的订单页面
      this.$router.push('/my-orders');
    },
    copyCode() {
      if (this.voucher && this.voucher.code) {
        navigator.clipboard.writeText(this.voucher.code)
          .then(() => {
            alert('券码已复制到剪贴板');
          })
          .catch(err => {
            console.error('复制失败:', err);
          });
      }
    }
  }
}
</script>

<style scoped>
.voucher-display-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.close-btn {
  font-size: 24px;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
  flex: 1;
}

.success-message {
  text-align: center;
  margin-bottom: 20px;
}

.success-icon {
  width: 60px;
  height: 60px;
  background-color: #52c41a;
  color: white;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 30px;
  margin: 0 auto 15px;
}

.success-message h3 {
  font-size: 18px;
  margin-bottom: 5px;
  color: #333;
}

.success-message p {
  color: #666;
  font-size: 14px;
}

.voucher-card {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.merchant-info {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
}

.merchant-info h3 {
  font-size: 18px;
  margin: 0 0 5px 0;
  color: #333;
}

.merchant-info p {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.package-info {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
}

.package-info h4 {
  font-size: 16px;
  margin: 0 0 5px 0;
  color: #333;
}

.package-info p {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.voucher-code {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
}

.voucher-code h4 {
  font-size: 16px;
  margin: 0 0 10px 0;
  color: #333;
}

.code {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b6b;
  text-align: center;
  letter-spacing: 2px;
}

.qr-code {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.qr-code h4 {
  font-size: 16px;
  margin: 0 0 10px 0;
  color: #333;
  align-self: flex-start;
}

.qr-image {
  width: 200px;
  height: 200px;
  background-color: #fff;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.validity {
  text-align: center;
}

.validity p {
  color: #ff6b6b;
  font-size: 14px;
  margin: 0;
}

.tips {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
}

.tips h4 {
  font-size: 16px;
  margin: 0 0 10px 0;
  color: #333;
}

.tips ul {
  padding-left: 20px;
  margin: 0;
}

.tips li {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

.view-orders-button {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.close-button {
  padding: 10px 20px;
  background-color: #f1f1f1;
  color: #666;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.copy-button {
  background-color: #6a11cb;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-left: 10px;
}

.copy-button:hover {
  background-color: #5a0cb2;
}

.qr-code canvas {
  width: 200px;
  height: 200px;
  background-color: #fff;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}
</style>