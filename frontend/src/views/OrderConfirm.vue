<template>
  <div class="order-confirm">
    <div class="top-bar">
      <button class="back-button" @click="goBack">返回</button>
    </div>

    <div class="confirm-container" v-if="orderData">
      <h1 class="page-title">确认订单</h1>
      
      <!-- 商家信息 -->
      <div class="merchant-section">
        <h2>商家信息</h2>
        <div class="merchant-info">
          <h3>{{ orderData.merchantName }}</h3>
          <p>{{ orderData.merchantAddress }}</p>
        </div>
      </div>
      
      <!-- 套餐信息 -->
      <div class="package-section">
        <h2>套餐信息</h2>
        <div class="package-info">
          <h3>{{ orderData.packageTitle }}</h3>
          <p class="package-description">{{ orderData.packageDescription }}</p>
          <div class="package-price">¥{{ orderData.originalPrice }}</div>
        </div>
      </div>
      
      <!-- 优惠券选择 -->
      <div class="coupon-section">
        <h2>优惠券</h2>
        <div v-if="availableCoupons.length > 0" class="coupon-list">
          <div 
            v-for="coupon in availableCoupons" 
            :key="coupon.id"
            class="coupon-item"
            :class="{ 'selected': selectedCouponId === coupon.id }"
            @click="selectCoupon(coupon.id)"
          >
            <div class="coupon-info">
              <h4>{{ coupon.couponData.title }}</h4>
              <p>{{ coupon.couponData.description }}</p>
            </div>
            <div class="coupon-discount">
              省¥{{ calculateDiscount(coupon).toFixed(2) }}
            </div>
          </div>
        </div>
        <div v-else class="no-coupons">
          暂无可用优惠券
        </div>
      </div>

      <!-- 邀请码输入 -->
      <div class="form-group">
        <label for="invitationCode">邀请码 (可选)</label>
        <input type="text" id="invitationCode" class="form-control" v-model="invitationCode">
      </div>
      
      <!-- 订单金额 -->
      <div class="price-section">
        <h2>订单金额</h2>
        <div class="price-details">
          <div class="price-item">
            <span>套餐价格</span>
            <span>¥{{ orderData.originalPrice }}</span>
          </div>
          <div class="price-item" v-if="selectedCoupon">
            <span>优惠金额</span>
            <span>-¥{{ discount.toFixed(2) }}</span>
          </div>
          <div class="price-item total">
            <span>实付金额</span>
            <span>¥{{ finalPrice.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      
      <!-- 提交订单 -->
      <div class="submit-section">
        <button 
          class="submit-button" 
          @click="submitOrder"
          :disabled="isSubmitting"
        >
          {{ isSubmitting ? '提交中...' : '提交订单' }}
        </button>
      </div>
    </div>
    
    <div v-else class="loading">
      加载中...
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'OrderConfirm',
  data() {
    return {
      orderData: null,
      availableCoupons: [],
      selectedCouponId: null,
      isSubmitting: false,
      invitationCode: '', // 新增邀请码数据属性
      finalAmount: 0, // 确保 finalAmount 已定义
    }
  },
  computed: {
    selectedCoupon() {
      if (!this.selectedCouponId) return null;
      return this.availableCoupons.find(c => c.id === this.selectedCouponId);
    },
    discount() {
      if (!this.selectedCoupon) return 0;
      return this.calculateDiscount(this.selectedCoupon);
    },
    finalPrice() {
      return Math.max(0, this.orderData.originalPrice - this.discount);
    }
  },
  mounted() {
    this.loadOrderData();
  },
  methods: {
    async loadOrderData() {
      try {
        const packageId = this.$route.query.packageId;
        if (!packageId) {
          this.$router.push('/explore');
          return;
        }

        // 获取套餐信息
        const response = await axios.get(`/api/deal-packages/${packageId}`);
        if (response.data.code === 200) {
          this.orderData = response.data.data;
          await this.loadAvailableCoupons();
        }
      } catch (error) {
        console.error('加载订单数据失败:', error);
      }
    },
    async loadAvailableCoupons() {
      try {
        const response = await axios.get('/api/coupons/available', {
          params: {
            merchantId: this.orderData.merchantId,
            amount: this.orderData.originalPrice
          },
          withCredentials: true
        });
        
        if (response.data.code === 200) {
          this.availableCoupons = response.data.data;
          
          // 默认选择优惠最大的券
          if (this.availableCoupons.length > 0) {
            let maxDiscount = 0;
            let maxDiscountCouponId = null;
            
            this.availableCoupons.forEach(coupon => {
              const discount = this.calculateDiscount(coupon);
              if (discount > maxDiscount) {
                maxDiscount = discount;
                maxDiscountCouponId = coupon.id;
              }
            });
            
            this.selectedCouponId = maxDiscountCouponId;
          }
        }
      } catch (error) {
        console.error('加载可用优惠券失败:', error);
      }
    },
    calculateDiscount(coupon) {
      const couponData = coupon.couponData;
      const amount = this.orderData.originalPrice;
      
      if (couponData.type === 'CASH') {
        return Math.min(couponData.amount, amount);
      } else if (couponData.type === 'DISCOUNT') {
        const discount = amount * (1 - couponData.discount);
        return Math.min(discount, couponData.maxDiscount || Infinity);
      } else if (couponData.type === 'FIXED_PRICE') {
        return Math.max(0, amount - couponData.fixedPrice);
      }
      return 0;
    },
    selectCoupon(couponId) {
      this.selectedCouponId = couponId;
    },
    async submitOrder() {
      console.log('开始提交订单');
      console.log('当前邀请码值:', this.invitationCode);
      console.log('邀请码是否为空:', !this.invitationCode || this.invitationCode.trim() === '');
      
      if (!this.orderData || !this.orderData.id) {
        alert('订单信息加载不完整，请稍后再试。');
        return;
      }
  
      this.isSubmitting = true;
  
      try {
        console.log('准备创建订单');
        // 第一步：创建订单
        const orderPayload = {
          dealPackageId: this.orderData.id,
          couponId: this.selectedCouponId
        };
  
        const orderResponse = await axios.post('/api/orders', orderPayload, {
          withCredentials: true
        });
  
        console.log('订单创建响应:', orderResponse.data);
  
        if (orderResponse.data && orderResponse.data.code === 200) {
          const orderId = orderResponse.data.data;
          console.log('订单创建成功，订单ID:', orderId);
          
          // 第二步：如果有邀请码，处理邀请记录
          if (this.invitationCode && this.invitationCode.trim() !== '') {
            console.log('准备创建邀请记录，邀请码:', this.invitationCode.trim());
            console.log('订单ID:', orderId);
            console.log('订单金额:', this.finalPrice);
            
            const invitationPayload = {
              code: this.invitationCode.trim(),
              orderId: orderId,
              orderAmount: this.finalPrice,
              orderTimestamp: Date.now()
            };
            
            console.log('邀请请求payload:', invitationPayload);
            
            try {
              const invitationResponse = await axios.post('/api/invitations', invitationPayload, {
                withCredentials: true
              });
              console.log('邀请记录创建成功，响应:', invitationResponse.data);
            } catch (invitationError) {
              console.error('邀请记录创建失败:', invitationError);
              console.error('错误详情:', invitationError.response?.data);
            }
          } else {
            console.log('没有邀请码，跳过邀请记录创建');
            console.log('invitationCode值:', this.invitationCode);
          }
          
          alert('订单提交成功！订单ID: ' + orderId);
          this.$router.push({ name: 'PaymentSuccess', params: { orderId: orderId } });
        } else {
          console.log('订单创建失败:', orderResponse.data);
          alert('订单提交失败: ' + (orderResponse.data.message || '未知错误'));
        }
      } catch (error) {
        console.error('订单提交失败:', error);
        let errorMessage = '订单提交失败，请稍后再试。';
        if (error.response && error.response.data && error.response.data.message) {
          errorMessage = error.response.data.message;
        }
        alert(errorMessage);
      } finally {
        this.isSubmitting = false;
      }
    },
    goBack() {
      this.$router.go(-1);
    }
  }
}
</script>

<style scoped>
.order-confirm {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.top-bar {
  margin-bottom: 20px;
}

.back-button {
  padding: 8px 16px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.confirm-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.merchant-section,
.package-section,
.coupon-section,
.price-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

h2 {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
}

.merchant-info h3,
.package-info h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.merchant-info p,
.package-description {
  color: #666;
  font-size: 14px;
}

.package-price {
  font-size: 20px;
  color: #ff6b6b;
  font-weight: bold;
  margin-top: 10px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.coupon-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.coupon-item:hover {
  border-color: #4CAF50;
}

.coupon-item.selected {
  border-color: #4CAF50;
  background-color: #f0f9f0;
}

.coupon-info h4 {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
}

.coupon-info p {
  font-size: 12px;
  color: #666;
}

.coupon-discount {
  color: #ff6b6b;
  font-weight: bold;
}

.no-coupons {
  text-align: center;
  padding: 20px;
  color: #999;
  background: #f9f9f9;
  border-radius: 4px;
}

.price-details {
  background: #f9f9f9;
  padding: 15px;
  border-radius: 4px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: #666;
}

.price-item.total {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #ddd;
  color: #333;
  font-size: 18px;
  font-weight: bold;
}

.submit-section {
  text-align: center;
  margin-top: 30px;
}

.submit-button {
  padding: 12px 40px;
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  color: white;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.submit-button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

@media (max-width: 768px) {
  .order-confirm {
    padding: 15px;
  }
  
  .confirm-container {
    padding: 15px;
  }
  
  .submit-button {
    width: 100%;
  }
}

.invitation-code-section {
  background-color: #fff;
  padding: 15px;
  margin-bottom: 10px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.invitation-code-section h2 {
  font-size: 1.1em;
  margin-bottom: 10px;
  color: #333;
}

.invitation-code-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}
</style>