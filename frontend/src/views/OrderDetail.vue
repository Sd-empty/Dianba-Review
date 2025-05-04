<template>
  <div class="order-detail-container">
    <div class="page-header">
      <h2>订单详情</h2>
      <div class="back-button" @click="goBack">
        <i class="fas fa-arrow-left"></i> 返回
      </div>
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="fetchOrderDetail">重试</button>
    </div>

    <div v-else class="order-content">
      <div class="order-info">
        <h3>订单信息</h3>
        <div class="info-item">
          <span class="label">订单编号:</span>
          <span class="value">{{ order.id }}</span>
        </div>
        <div class="info-item">
          <span class="label">下单时间:</span>
          <span class="value">{{ formatDate(order.createTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单状态:</span>
          <span class="value" :class="'status-' + order.status">{{ getStatusText(order.status) }}</span>
        </div>
      </div>

      <div class="package-info">
        <h3>套餐信息</h3>
        <div class="package-card">
          <div class="package-title">{{ order.packageTitle }}</div>
          <div class="package-price">¥{{ order.packagePrice.toFixed(2) }}</div>
          <div class="package-merchant">使用门店: {{ order.merchantName }}</div>
          <div class="package-description">{{ order.packageDescription }}</div>
        </div>
      </div>

      <div class="payment-info">
        <h3>支付信息</h3>
        <div class="info-item">
          <span class="label">套餐原价:</span>
          <span class="value">¥{{ order.packagePrice.toFixed(2) }}</span>
        </div>
        <div class="info-item" v-if="order.couponDiscount > 0">
          <span class="label">优惠券抵扣:</span>
          <span class="value discount">-¥{{ order.couponDiscount.toFixed(2) }}</span>
        </div>
        <div class="info-item total">
          <span class="label">实付金额:</span>
          <span class="value">¥{{ order.actualAmount.toFixed(2) }}</span>
        </div>
      </div>

      <div class="voucher-section" v-if="voucher">
        <VoucherCode 
          :code="voucher.code" 
          :qrCodeUrl="voucher.qrCodeUrl" 
          :expiryDate="voucher.expiryDate"
          @copied="handleCopied"
          @saved="handleSaved"
        />
      </div>

      <div class="actions">
        <button class="primary-button" @click="goToMerchant">查看商家</button>
      </div>
    </div>
  </div>
</template>

<script>
import VoucherCode from '@/components/VoucherCode.vue';
import axios from 'axios';

export default {
  name: 'OrderDetail',
  components: {
    VoucherCode
  },
  data() {
    return {
      orderId: null,
      order: {},
      voucher: null,
      loading: true,
      error: null
    };
  },
  created() {
    this.orderId = this.$route.params.id;
    this.fetchOrderDetail();
  },
  methods: {
    fetchOrderDetail() {
      this.loading = true;
      this.error = null;
      
      // 获取订单详情
      axios.get(`/api/orders/${this.orderId}`)
        .then(response => {
          this.order = response.data;
          // 获取订单关联的券码
          return axios.get(`/vouchers/${this.orderId}`);
        })
        .then(response => {
          // 假设后端返回的券码数据结构包含code和qrCodeUrl
          this.voucher = {
            code: response.data.code,
            qrCodeUrl: response.data.qrCodeUrl,
            expiryDate: response.data.expiryDate
          };
          this.loading = false;
        })
        .catch(error => {
          console.error('获取订单详情失败:', error);
          this.error = '获取订单详情失败，请稍后重试';
          this.loading = false;
        });
    },
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    },
    getStatusText(status) {
      const statusMap = {
        'PENDING': '待支付',
        'PAID': '已支付',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      };
      return statusMap[status] || status;
    },
    goBack() {
      this.$router.go(-1);
    },
    goToMerchant() {
      this.$router.push(`/merchant/${this.order.merchantId}`);
    },
    handleCopied(success) {
      if (success) {
        console.log('券码复制成功');
      } else {
        console.error('券码复制失败');
      }
    },
    handleSaved() {
      console.log('二维码保存成功');
    }
  }
}
</script>

<style scoped>
.order-detail-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.back-button {
  cursor: pointer;
  color: #1890ff;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-message {
  text-align: center;
  color: #ff4d4f;
  padding: 20px;
}

.order-content > div {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.info-item {
  display: flex;
  margin-bottom: 10px;
}

.label {
  width: 100px;
  color: #666;
}

.value {
  flex: 1;
  color: #333;
}

.status-PAID {
  color: #52c41a;
}

.status-PENDING {
  color: #faad14;
}

.status-CANCELLED {
  color: #ff4d4f;
}

.package-card {
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  padding: 15px;
}

.package-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
}

.package-price {
  color: #ff4d4f;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 10px;
}

.package-merchant {
  color: #666;
  margin-bottom: 10px;
}

.package-description {
  color: #999;
  font-size: 14px;
}

.discount {
  color: #52c41a;
}

.total {
  margin-top: 10px;
  font-weight: bold;
}

.total .value {
  color: #ff4d4f;
  font-size: 18px;
}

.voucher-section {
  margin-top: 30px;
}

.actions {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.primary-button {
  background-color: #1890ff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.primary-button:hover {
  background-color: #40a9ff;
}
</style>