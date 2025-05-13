<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <div class="coupons-container">
      <div class="page-header">
        <h1>新人专享优惠券</h1>
        <p class="subtitle">选择一张心仪的优惠券，开启美食之旅</p>
      </div>
      
      <div class="coupons-list">
        <div 
          v-for="coupon in availableCoupons" 
          :key="coupon.id" 
          class="coupon-card"
          :class="{'coupon-limited': coupon.remainingQuantity <= 5}"
        >
          <div class="coupon-content">
            <div class="coupon-header">
              <h3>{{ coupon.title }}</h3>
              <span class="coupon-type" :class="getCouponTypeClass(coupon)">
                {{ getCouponTypeText(coupon) }}
              </span>
            </div>
            
            <div class="coupon-details">
              <p class="coupon-description">{{ coupon.description }}</p>
              <p class="coupon-validity">
                <span class="validity-label">有效期：</span>
                <span>领取后{{ coupon.expiryValue }}{{ coupon.expiryType === 'DAYS' ? '天' : '小时' }}内有效</span>
              </p>
              <p class="coupon-quantity">
                <span class="quantity-label">剩余数量：</span>
                <span :class="{'quantity-low': coupon.remainingQuantity <= 5}">{{ coupon.remainingQuantity }}</span>
              </p>
            </div>
          </div>
          
          <div class="coupon-action">
            <button 
              @click="claimCoupon(coupon.id)" 
              class="claim-button"
              :disabled="claimedCouponIds.includes(coupon.id) || isClaimingCoupon"
            >
              <span v-if="claimedCouponIds.includes(coupon.id)">已领取</span>
              <span v-else-if="isClaimingCoupon && currentClaimingId === coupon.id">领取中...</span>
              <span v-else>立即领取</span>
            </button>
          </div>
        </div>
      </div>
      
      <div class="action-buttons">
        <button @click="goToMyCoupons" class="view-coupons-button">查看我的卡包</button>
        <button @click="goBack" class="back-button">返回首页</button>
      </div>
      
      <!-- 提示消息 -->
      <div v-if="message" class="message-container" :class="messageType">
        {{ message }}
      </div>
    </div>
  </PageLayout>
</template>

<script>
import PageLayout from '../components/PageLayout.vue';
import axios from 'axios';

export default {
  name: 'Coupons',
  components: {
    PageLayout
  },
  data() {
    return {
      username: '',
      isLoggedIn: false,
      availableCoupons: [],
      claimedCouponIds: [],
      isClaimingCoupon: false,
      currentClaimingId: null,
      message: '',
      messageType: 'info',
      coupons: [],
      isLoading: false,
      error: null
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.loadCoupons();
    this.loadUserCoupons();
  },
  methods: {
    async checkLoginStatus() {
      try {
        const response = await axios.get('/api/auth/check', {
          withCredentials: true
        });
        
        if (response.data.code === 200 && response.data.data) {
          this.isLoggedIn = response.data.data.isLoggedIn;
          this.username = response.data.data.username || '用户';
        } else {
          this.isLoggedIn = false;
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('获取登录状态失败:', error);
        this.isLoggedIn = false;
        this.$router.push('/login');
      }
    },
    async logout() {
      try {
        await axios.post('/api/auth/logout', {}, {
          withCredentials: true
        });
        this.isLoggedIn = false;
        this.$router.push('/login');
      } catch (error) {
        console.error('登出错误:', error);
      }
    },
    async loadCoupons() {
      try {
        // 获取新人优惠券的接口
        const response = await axios.get('/api/coupons/available', {
          withCredentials: true
        });
        if (response.data.code === 200) {
          // 处理优惠券数据
          this.availableCoupons = response.data.data.map(coupon => ({
            ...coupon,
            id: coupon.couponId || coupon.id, // 优先 couponId，没有则用 id
            expiryValue: coupon.validHours ? (coupon.validHours / 24) : 7,
            expiryType: 'DAYS',
            remainingQuantity: coupon.remainingQuantity, // 直接用后端字段
            type: coupon.type
          }));
        }
      } catch (error) {
        console.error('获取优惠券列表失败:', error);
        this.message = '获取优惠券列表失败，请稍后重试';
        this.messageType = 'error';
      }
    },

    async loadUserCoupons() {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('/api/coupons/my', {
          withCredentials: true
        });
        if (response.data.code === 200) {
          // 检查返回的数据类型，如果是字符串则解析，如果已经是对象则直接使用
          if (typeof response.data.data === 'string') {
            this.coupons = JSON.parse(response.data.data);
          } else {
            this.coupons = response.data.data;
          }
        } else {
          this.error = response.data.message || '获取优惠券失败';
        }
      } catch (error) {
        console.error('获取优惠券失败:', error);
        this.error = '获取优惠券失败，请稍后重试';
      } finally {
        this.isLoading = false;
      }
    },

    getCouponTypeClass(coupon) {
      switch (coupon.type) {
        case 'FIXED': return 'type-fixed';
        case 'DISCOUNT': return 'type-discount';
        case 'TARGET': return 'type-target';
        default: return '';
      }
    },

    getCouponTypeText(coupon) {
      if (coupon.type === 'DISCOUNT') {
        // 兼容 discountRate 和 discount 字段
        const rate = coupon.discountRate ?? coupon.discount;
        if (rate) {
          // 保留一位小数
          return `${(rate * 10).toFixed(1)}折券`;
        } else {
          return '折扣券';
        }
      } else if (coupon.type === 'FIXED_PRICE') {
        return `免单券`;
      } else if (coupon.type === 'CASH') {
        return `立减${coupon.amount}元`;
      } else if (coupon.type === 'FIXED') {
        if (coupon.threshold && coupon.threshold > 0) {
          return `满${coupon.threshold}减${coupon.maxDiscount}`;
        } else {
          return `最高减${coupon.maxDiscount}`;
        }
      } else if (coupon.type === 'TARGET') {
        return `${coupon.fixedPrice}元秒杀`;
      }
      return '优惠券';
    },

    async claimCoupon(couponId) {
      if (this.isClaimingCoupon) return;
      this.isClaimingCoupon = true;
      this.currentClaimingId = couponId;
      try {
        // 发送领取请求（改为按ID领取）
        const response = await axios.post('/api/coupons/claimById', null, {
          params: { couponId },
          withCredentials: true
        });
        if (response.data.code === 200) {
          this.message = '领取成功！';
          this.messageType = 'success';
          this.claimedCouponIds.push(couponId);
          // 本地减少剩余数量
          const index = this.availableCoupons.findIndex(c => c.id === couponId);
          if (index !== -1) {
            this.availableCoupons[index].remainingQuantity--;
          }
        } else {
          this.message = response.data.msg || '领取失败，请稍后重试';
          this.messageType = 'error';
        }
      } catch (error) {
        console.error('领取优惠券失败:', error);
        this.message = error.response?.data?.msg || '领取失败，请稍后重试';
        this.messageType = 'error';
      } finally {
        this.isClaimingCoupon = false;
        this.currentClaimingId = null;
        setTimeout(() => { this.message = ''; }, 3000);
      }
    },
    
    getCouponTypeClass(coupon) {
      if (coupon.type === 'DISCOUNT') {
        return 'discount';
      } else if (coupon.type === 'FIXED_PRICE') {
        return 'fixed-price';
      } else if (coupon.type === 'CASH') {
        return 'cash';
      }
      return '';
    },
    goToMyCoupons() {
      this.$router.push('/my-coupons');
    },
    goBack() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.coupons-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 10px;
}

.subtitle {
  color: #666;
  font-size: 16px;
}

.coupons-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.coupon-card {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  position: relative;
}

.coupon-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(106, 17, 203, 0.15);
}

.coupon-content {
  flex: 1;
  padding: 20px;
  position: relative;
}

.coupon-content::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  height: 100%;
  width: 20px;
  background-image: radial-gradient(circle at 0 50%, transparent 10px, white 10px);
  background-size: 20px 20px;
  background-repeat: repeat-y;
}

.coupon-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.coupon-header h3 {
  font-size: 18px;
  color: #333;
  margin: 0;
}

.coupon-type {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
}

.coupon-type.discount {
  background-color: #e6f7ff;
  color: #1890ff;
}

.coupon-type.fixed-price {
  background-color: #f6ffed;
  color: #52c41a;
}

.coupon-type.cash {
  background-color: #fff2e8;
  color: #fa541c;
}

.coupon-details {
  color: #666;
  font-size: 14px;
}

.coupon-description {
  margin-bottom: 10px;
}

.validity-label, .quantity-label {
  color: #999;
}

.quantity-low {
  color: #ff4d4f;
  font-weight: bold;
}

.coupon-action {
  width: 120px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.claim-button {
  background: white;
  color: #6a11cb;
  border: none;
  border-radius: 20px;
  padding: 8px 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.claim-button:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.claim-button:disabled {
  background: #f0f0f0;
  color: #999;
  cursor: not-allowed;
}

.coupon-limited {
  border: 2px dashed #ff4d4f;
}

.coupon-limited::before {
  content: '即将售罄';
  position: absolute;
  top: 10px;
  right: 130px;
  background: #ff4d4f;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  transform: rotate(0deg);
  z-index: 1;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

.view-coupons-button, .back-button {
  padding: 10px 20px;
  border-radius: 20px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.view-coupons-button {
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
}

.back-button {
  background: #f0f0f0;
  color: #666;
}

.view-coupons-button:hover, .back-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.message-container {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 10px 20px;
  border-radius: 4px;
  font-size: 14px;
  z-index: 1000;
  animation: fadeIn 0.3s;
}

.message-container.success {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
}

.message-container.error {
  background-color: #fff2f0;
  border: 1px solid #ffccc7;
  color: #ff4d4f;
}

.message-container.info {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  color: #1890ff;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translate(-50%, 10px); }
  to { opacity: 1; transform: translate(-50%, 0); }
}

@media (max-width: 768px) {
  .coupon-card {
    flex-direction: column;
  }
  
  .coupon-content::after {
    display: none;
  }
  
  .coupon-action {
    width: 100%;
    padding: 15px;
  }
  
  .coupon-limited::before {
    right: 10px;
    top: 10px;
  }
}
</style>