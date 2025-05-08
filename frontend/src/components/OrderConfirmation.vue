<template>
  <div class="order-confirmation-modal">
    <div class="modal-content">
      <div class="modal-header">
        <h2>确认订单</h2>
        <span class="close-btn" @click="$emit('close')">&times;</span>
      </div>
      
      <div class="modal-body">
        <div class="order-section">
          <h3>套餐信息</h3>
          <div class="package-info">
            <div class="package-title">{{ package.title }}</div>
            <div class="package-price">¥{{ package.price }}</div>
          </div>
          <div class="merchant-info">
            <div class="merchant-name">{{ merchant.name }}</div>
            <div class="merchant-address">{{ merchant.address }}</div>
          </div>
        </div>
        
        <div class="order-section">
          <h3>优惠券</h3>
          <div v-if="availableCoupons.length > 0" class="coupon-selection">
            <div class="coupon-option">
              <input 
                type="radio" 
                id="no-coupon" 
                name="coupon" 
                :value="null" 
                v-model="selectedCouponId"
              >
              <label for="no-coupon">不使用优惠券</label>
            </div>
            
            <div 
              v-for="coupon in availableCoupons" 
              :key="coupon.id" 
              class="coupon-option"
            >
              <input 
                type="radio" 
                :id="`coupon-${coupon.id}`" 
                name="coupon" 
                :value="coupon.id" 
                v-model="selectedCouponId"
              >
              <label :for="`coupon-${coupon.id}`" class="coupon-label">
                <div class="coupon-title">{{ coupon.couponData.title }}</div>
                <div class="coupon-description">{{ coupon.couponData.description }}</div>
                <div class="coupon-discount">
                  优惠: ¥{{ calculateDiscount(coupon).toFixed(2) }}
                </div>
              </label>
            </div>
          </div>
          <div v-else class="no-coupons">
            暂无可用优惠券
          </div>
        </div>
        
        <div class="order-section">
          <h3>订单金额</h3>
          <div class="price-item">
            <span>套餐价格</span>
            <span>¥{{ package.price }}</span>
          </div>
          <div class="price-item" v-if="selectedCoupon">
            <span>优惠券</span>
            <span>-¥{{ discount.toFixed(2) }}</span>
          </div>
          <div class="price-item total">
            <span>实付金额</span>
            <span>¥{{ finalPrice.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      
      <div class="modal-footer">
        <button class="cancel-button" @click="$emit('close')">取消</button>
        <button class="confirm-button" @click="confirmOrder">确认下单</button>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'OrderConfirmation',
  props: {
    package: {
      type: Object,
      required: true
    },
    merchant: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      availableCoupons: [],
      selectedCouponId: null,
      user: null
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
      return Math.max(0, this.package.price - this.discount);
    }
  },
  mounted() {
    this.loadUserAndCoupons();
  },
  methods: {
    async loadUserAndCoupons() {
      try {
        // 获取用户信息
        const userResponse = await axios.get('/api/auth/check', {
          withCredentials: true
        });
        if (userResponse.data.code === 200) {
          this.user = userResponse.data.data;
        }

        // 获取可用优惠券
        const couponsResponse = await axios.get('/api/coupons/available', {
          params: {
            merchantId: this.merchant.id,
            amount: this.package.price
          },
          withCredentials: true
        });
        
        if (couponsResponse.data.code === 200) {
          this.availableCoupons = couponsResponse.data.data;
          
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
        console.error('加载用户和优惠券信息失败:', error);
      }
    },
    calculateDiscount(coupon) {
      const couponData = coupon.couponData;
      const amount = this.package.price;
      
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
    async confirmOrder() {
      try {
        // 发出确认事件
        this.$emit('confirm', {
          packageId: this.package.id,
          couponId: this.selectedCouponId,
          totalAmount: this.package.price,
          finalAmount: this.finalPrice
        });
      } catch (error) {
        console.error('订单确认失败:', error);
      }
    }
  }
}
</script>

<style scoped>
.order-confirmation-modal {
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

.order-section {
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.order-section:last-child {
  border-bottom: none;
}

.order-section h3 {
  font-size: 18px;
  margin: 0 0 15px 0;
  color: #333;
}

.package-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.package-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.package-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
}

.merchant-info {
  margin-top: 10px;
}

.merchant-name {
  font-size: 14px;
  color: #666;
}

.merchant-address {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.coupon-selection {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.coupon-option {
  display: flex;
  align-items: flex-start;
}

.coupon-option input {
  margin-top: 4px;
}

.coupon-label {
  margin-left: 10px;
  cursor: pointer;
  flex: 1;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.coupon-title {
  font-size: 14px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.coupon-description {
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.coupon-discount {
  font-size: 14px;
  color: #ff6b6b;
  font-weight: bold;
}

.no-coupons {
  color: #999;
  text-align: center;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 4px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
  color: #666;
}

.price-item.total {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #eee;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

.cancel-button {
  padding: 10px 20px;
  background-color: #f1f1f1;
  color: #666;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.confirm-button {
  padding: 10px 20px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
</style>