<template>
  <div class="my-orders">
    <!-- 固定的返回按钮 -->
    <div class="fixed-action-buttons">
      <button @click="goBack" class="action-button secondary">返回首页</button>
    </div>
    
    <!-- 其他内容保持不变 -->
    <h1 class="page-title">我的订单</h1>
    <div v-if="orders.length === 0" class="no-orders">
      <div class="empty-icon">🍜</div>
      <p class="empty-tip">您还没有订单，快去发现美食吧！</p>
      <button @click="goToExplore" class="explore-button">去探索</button>
    </div>
    <div v-else class="orders-list">
      <div 
        v-for="order in orders" 
        :key="order.id" 
        class="order-item"
        @click="viewOrderDetail(order.id)"
      >
        <div class="order-header">
          <span class="merchant-name">{{ order.merchantName }}</span>
          <span class="order-status" :class="getStatusClass(order.status)">
            {{ getStatusText(order.status) }}
          </span>
        </div>
        <div class="order-content">
          <div class="package-info">
            <h3 class="package-title">{{ order.packageTitle }}</h3>
            <p class="order-time">
              <i class="iconfont icon-time"></i>
              下单时间：{{ formatDate(order.createTime) }}
            </p>
          </div>
          <div class="order-price">
            <span class="price">¥{{ order.finalAmount }}</span>
            <button class="view-detail-button" @click.stop="viewOrderDetail(order.id)">查看详情</button>
          </div>
        </div>
      </div>
    </div>
    <!-- 券码详情弹窗 -->
    <voucher-display
      v-if="showVoucherModal && selectedOrder && selectedOrder.voucher"
      :voucher="selectedOrder.voucher"
      :order="selectedOrder"
      :merchant="getMerchantById(selectedOrder.merchantId)"
      @close="closeVoucherModal"
    />
  </div>
</template>

<script>
import { getOrders, getOrderById, OrderStatus, merchants } from '../mock/merchants';
import VoucherDisplay from '../components/VoucherDisplay.vue';

export default {
  name: 'MyOrders',
  components: {
    VoucherDisplay
  },
  data() {
    return {
      orders: [],
      showVoucherModal: false,
      selectedOrder: null
    }
  },
  mounted() {
    this.loadOrders();
  },
  methods: {
    loadOrders() {
      this.orders = getOrders();
      // 按时间倒序排列，最新的订单在前面
      this.orders.sort((a, b) => new Date(b.createTime) - new Date(a.createTime));
    },
    formatDate(dateString) {
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    },
    getStatusText(status) {
      switch (status) {
        case OrderStatus.PENDING: return '待支付';
        case OrderStatus.PAID: return '已支付';
        case OrderStatus.USED: return '已使用';
        case OrderStatus.REFUNDED: return '已退款';
        case OrderStatus.EXPIRED: return '已过期';
        default: return '未知状态';
      }
    },
    getStatusClass(status) {
      switch (status) {
        case OrderStatus.PAID: return 'status-paid';
        case OrderStatus.USED: return 'status-used';
        case OrderStatus.REFUNDED: return 'status-refunded';
        case OrderStatus.EXPIRED: return 'status-expired';
        default: return 'status-pending';
      }
    },
    viewOrderDetail(orderId) {
      this.selectedOrder = getOrderById(orderId);
      if (this.selectedOrder) {
        this.showVoucherModal = true;
      }
    },
    closeVoucherModal() {
      this.showVoucherModal = false;
      this.selectedOrder = null;
    },
    goToExplore() {
      this.$router.push('/explore');
    },
    getMerchantById(merchantId) {
      return merchants.find(m => m.id === merchantId) || {};
    },
    goBack() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.my-orders {
  padding: 120px 20px 40px 20px;
  max-width: 100%;
  width: 100%;
  margin: 0 auto;
  background: #f7f8fa;
  min-height: 100vh;
  box-sizing: border-box;
  position: relative;
}

.page-title {
  padding-top: 200px;  /* 增加标题的顶部内边距 */
  margin-top: 0;
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 40px;
  color: #222;
  text-align: center;
  letter-spacing: 2px;
}

.no-orders {
  text-align: center;
  padding: 80px 0 60px 0;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin: 60px auto;
  max-width: 80%;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 24px;
}

.empty-tip {
  color: #888;
  font-size: 20px;
  margin-bottom: 24px;
}

.explore-button {
  padding: 14px 40px;
  background: linear-gradient(90deg,#ff6b6b,#ffb86b);
  color: #fff;
  border: none;
  border-radius: 28px;
  font-size: 18px;
  cursor: pointer;
  margin-top: 16px;
  transition: background 0.2s;
}

.explore-button:hover {
  background: linear-gradient(90deg,#ffb86b,#ff6b6b);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 40px;
  width: 90%;
  margin: 40px auto 0;  /* 增加顶部外边距 */
  padding-top: 100px;   /* 增加顶部内边距 */
}

.order-item {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border-left: 8px solid #ffb86b;
  padding-bottom: 10px;
}

.order-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 30px rgba(255,107,107,0.15);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  background: #f9f9f9;
  border-bottom: 1px solid #f2f2f2;
}

.merchant-name {
  font-weight: bold;
  color: #333;
  font-size: 20px;
}

.order-status {
  font-size: 16px;
  padding: 4px 18px;
  border-radius: 20px;
  font-weight: 500;
  letter-spacing: 1px;
  background: #eee;
  color: #888;
  margin-left: 10px;
}

.status-paid { background: #e6f7e6; color: #3bb77e; }
.status-used { background: #e6f0ff; color: #3b6aff; }
.status-refunded { background: #fff3e6; color: #ffb86b; }
.status-expired { background: #f7e6e6; color: #ff6b6b; }
.status-pending { background: #f0f0f0; color: #aaa; }

.order-content {
  padding: 24px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.package-info {
  flex: 1;
}

.package-title {
  font-size: 22px;
  margin: 0 0 16px 0;
  color: #222;
  font-weight: 500;
}

.order-time {
  color: #aaa;
  font-size: 16px;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.order-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 16px;
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 8px;
}

.view-detail-button {
  padding: 10px 24px;
  background: linear-gradient(90deg,#4CAF50,#06b9b6);
  color: #fff;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.2s;
}

.view-detail-button:hover {
  background: linear-gradient(90deg,#06b9b6,#4CAF50);
}

@media (max-width: 768px) {
  .orders-list {
    width: 100%;
  }
  
  .order-content {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .order-price {
    margin-top: 20px;
    align-items: flex-start;
    width: 100%;
  }
  
  .view-detail-button {
    width: 100%;
    text-align: center;
  }
}
</style>

<style scoped>
/* 修改返回按钮样式 */
.fixed-action-buttons {
  position: fixed;
  left: 20px;
  top: 20px;
  z-index: 1000;
}

.action-button {
  padding: 8px 20px;
  background: linear-gradient(90deg,#4CAF50,#06b9b6);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.action-button.secondary {
  background: #fff;
  color: #666;
  border: 1px solid #ddd;
}

.action-button.secondary:hover {
  background: #f5f5f5;
  color: #333;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transform: translateY(-2px);
}

/* 修改订单列表容器样式 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 40px;
  width: 90%;
  margin: 20px auto 0; /* 增加顶部外边距 */
  padding-top: 1800px; /* 添加顶部内边距，避免被固定按钮遮挡 */
}

/* 修改页面标题样式 */
.page-title {
  padding-top: 20px; /* 增加顶部内边距 */
  margin-top: 0;
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 40px;
  color: #222;
  text-align: center;
  letter-spacing: 2px;
}

.no-orders {
  text-align: center;
  padding: 80px 0 60px 0;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  margin: 60px auto;
  max-width: 80%;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 24px;
}

.empty-tip {
  color: #888;
  font-size: 20px;
  margin-bottom: 24px;
}

.explore-button {
  padding: 14px 40px;
  background: linear-gradient(90deg,#ff6b6b,#ffb86b);
  color: #fff;
  border: none;
  border-radius: 28px;
  font-size: 18px;
  cursor: pointer;
  margin-top: 16px;
  transition: background 0.2s;
}

.explore-button:hover {
  background: linear-gradient(90deg,#ffb86b,#ff6b6b);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 40px;
  width: 90%;
  margin: 0 auto;
}

.order-item {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border-left: 8px solid #ffb86b;
  padding-bottom: 10px;
}

.order-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 30px rgba(255,107,107,0.15);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  background: #f9f9f9;
  border-bottom: 1px solid #f2f2f2;
}

.merchant-name {
  font-weight: bold;
  color: #333;
  font-size: 20px;
}

.order-status {
  font-size: 16px;
  padding: 4px 18px;
  border-radius: 20px;
  font-weight: 500;
  letter-spacing: 1px;
  background: #eee;
  color: #888;
  margin-left: 10px;
}

.status-paid { background: #e6f7e6; color: #3bb77e; }
.status-used { background: #e6f0ff; color: #3b6aff; }
.status-refunded { background: #fff3e6; color: #ffb86b; }
.status-expired { background: #f7e6e6; color: #ff6b6b; }
.status-pending { background: #f0f0f0; color: #aaa; }

.order-content {
  padding: 24px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.package-info {
  flex: 1;
}

.package-title {
  font-size: 22px;
  margin: 0 0 16px 0;
  color: #222;
  font-weight: 500;
}

.order-time {
  color: #aaa;
  font-size: 16px;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.order-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 16px;
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 8px;
}

.view-detail-button {
  padding: 10px 24px;
  background: linear-gradient(90deg,#4CAF50,#06b9b6);
  color: #fff;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.2s;
}

.view-detail-button:hover {
  background: linear-gradient(90deg,#06b9b6,#4CAF50);
}

@media (max-width: 768px) {
  .orders-list {
    width: 100%;
  }
  
  .order-content {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .order-price {
    margin-top: 20px;
    align-items: flex-start;
    width: 100%;
  }
  
  .view-detail-button {
    width: 100%;
    text-align: center;
  }
}
</style>