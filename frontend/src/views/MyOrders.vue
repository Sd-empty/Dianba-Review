<template>
  <div class="my-orders-container">
    <h1>我的订单</h1>
    
    <div v-if="loading" class="loading">
      <p>加载中...</p>
    </div>
    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
    </div>
    <div v-else-if="orders.length === 0" class="empty-orders">
      <p>您还没有订单，去看看有什么好吃的吧！</p>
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
          <h3>{{ order.dealPackage.title }}</h3>
          <span class="order-status">{{ getOrderStatusText(order.status) }}</span>
        </div>
        <div class="order-info">
          <p><span>订单编号:</span> {{ order.id }}</p>
          <p><span>下单时间:</span> {{ formatDate(order.createTime) }}</p>
          <p><span>使用门店:</span> {{ order.merchant.name }}</p>
          <p><span>实付金额:</span> ¥{{ order.payAmount.toFixed(2) }}</p>
        </div>
        <div class="order-action">
          <span class="view-detail">查看详情 ></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

export default {
  name: 'MyOrders',
  setup() {
    const router = useRouter();
    const orders = ref([]);
    const loading = ref(true);
    const error = ref(null);
    
    const fetchOrders = async () => {
      try {
        const response = await axios.get('/api/orders/my');
        orders.value = response.data;
        loading.value = false;
      } catch (err) {
        console.error('获取订单列表失败:', err);
        error.value = '获取订单列表失败，请稍后再试';
        loading.value = false;
      }
    };
    
    const formatDate = (dateString) => {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    };
    
    const getOrderStatusText = (status) => {
      const statusMap = {
        'PENDING': '待支付',
        'PAID': '已支付',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
      };
      return statusMap[status] || status;
    };
    
    const viewOrderDetail = (orderId) => {
      router.push(`/order/${orderId}`);
    };
    
    const goToExplore = () => {
      router.push('/explore');
    };
    
    onMounted(() => {
      fetchOrders();
    });
    
    return {
      orders,
      loading,
      error,
      formatDate,
      getOrderStatusText,
      viewOrderDetail,
      goToExplore
    };
  }
}
</script>

<style scoped>
.my-orders-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.my-orders-container h1 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.loading, .error, .empty-orders {
  text-align: center;
  padding: 40px 0;
}

.explore-button {
  margin-top: 15px;
  padding: 10px 20px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.explore-button:hover {
  background-color: #40a9ff;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-item {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.2s;
}

.order-item:hover {
  transform: translateY(-3px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.order-header h3 {
  font-size: 16px;
  margin: 0;
}

.order-status {
  padding: 3px 8px;
  background-color: #e6f7ff;
  color: #1890ff;
  border-radius: 4px;
  font-size: 12px;
}

.order-info {
  margin-bottom: 10px;
}

.order-info p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}

.order-info p span {
  color: #999;
  display: inline-block;
  width: 70px;
}

.order-action {
  text-align: right;
}

.view-detail {
  color: #1890ff;
  font-size: 14px;
}
</style>