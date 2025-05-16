<template>
  <PageLayout 
    :isLoggedIn="isLoggedIn" 
    :username="username" 
    @logout="logout"
  >
    <div class="my-coupons-container">
      <div class="page-header">
        <h1>我的卡包</h1>
        <p class="subtitle">领取神券，召唤神龙</p>
      </div>
      
      <!-- 优惠券分类标签 -->
      <div class="coupon-tabs">
        <div 
          v-for="(tab, index) in tabs" 
          :key="index"
          class="tab"
          :class="{ active: activeTab === index }"
          @click="activeTab = index"
        >
          {{ tab.name }}
          <span class="count">{{ tab.count }}</span>
        </div>
      </div>
      
      <!-- 优惠券列表 -->
      <div class="coupons-list" v-if="currentCoupons.length > 0">
        <div 
          v-for="coupon in currentCoupons" 
          :key="coupon.id" 
          class="coupon-card"
          :class="getCouponStatusClass(coupon)"
        >
          <div class="coupon-content">
            <div class="coupon-header">
              <h3>{{ coupon.couponData?.title || '优惠券' }}</h3>
              <span class="coupon-type" :class="getCouponTypeClass(coupon.couponData || {})">
                {{ getCouponTypeText(coupon.couponData || {}) }}
              </span>
            </div>
            
            <div class="coupon-details">
              <p class="coupon-description">{{ coupon.couponData?.description || '' }}</p>
              <p class="coupon-validity">
                <span class="validity-label">有效期至：</span>
                <span :class="{'expiry-soon': isExpiringSoon(coupon)}">
                  {{ formatDate(coupon.expiryTime) }}
                </span>
              </p>
              <p class="coupon-restrictions">
                <span v-if="coupon.couponData.threshold > 0">
                  满{{ coupon.couponData.threshold }}元可用
                </span>
                <span v-else>无门槛使用</span>
                <span v-if="coupon.couponData.applicableCategory">
                  · 限{{ coupon.couponData.applicableCategory }}品类
                </span>
                <span v-if="coupon.couponData.applicableMerchant">
                  · 限{{ coupon.couponData.applicableMerchant }}使用
                </span>
                <span v-if="coupon.couponData.maxDiscount">
                  · 最高抵扣{{ coupon.couponData.maxDiscount }}元
                </span>
              </p>
            </div>
          </div>
          
          <div class="coupon-action">
            <div v-if="coupon.status === 'UNUSED'" class="status-badge unused">可使用</div>
            <div v-else-if="coupon.status === 'USED'" class="status-badge used">已使用</div>
            <div v-else class="status-badge expired">已过期</div>
            
            <button 
              v-if="coupon.status === 'UNUSED'"
              @click="goToExplore" 
              class="use-button"
            >
              去使用
            </button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">🎁</div>
        <p>{{ getEmptyStateText() }}</p>
      </div>
      
      <!-- 底部按钮 -->
      <div class="action-buttons">
        <button @click="goToCoupons" class="action-button">领取更多优惠券</button>
        <button @click="goBack" class="action-button secondary">返回首页</button>
      </div>
    </div>
  </PageLayout>
</template>

<script>
import PageLayout from '../components/PageLayout.vue';
import axios from 'axios';

export default {
  name: 'MyCoupons',
  components: {
    PageLayout
  },
  data() {
    return {
      username: '',
      isLoggedIn: false,
      activeTab: 0,
      coupons: {
        unused: [],
        used: [],
        expired: []
      }
    }
  },
  computed: {
    tabs() {
      return [
        { name: '未使用', count: this.coupons.unused ? this.coupons.unused.length : 0 },
        { name: '已使用', count: this.coupons.used ? this.coupons.used.length : 0 },
        { name: '已过期', count: this.coupons.expired ? this.coupons.expired.length : 0 }
      ];
    },
    currentCoupons() {
      switch (this.activeTab) {
        case 0:
          return this.coupons.unused;
        case 1:
          return this.coupons.used;
        case 2:
          return this.coupons.expired;
        default:
          return [];
      }
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.loadCoupons();
  },
  
  activated() {
    this.loadCoupons();
  },
  
  methods: {
    async checkLoginStatus() {
      try {
        const response = await axios.get('/api/auth/check', {
          withCredentials: true
        });
        
        if (response.data.code === 200 && response.data.data) {
          this.isLoggedIn = true;
          this.username = response.data.data.username || '用户';
        } else {
          this.isLoggedIn = false;
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('检查登录状态失败:', error);
        this.isLoggedIn = false;
        this.$router.push('/login');
      }
    },
    
    async loadCoupons() {
      try {
        const response = await axios.get('/api/coupons/my', {
          withCredentials: true
        });
        if (response.data.code === 200 && response.data.data) {
          // 处理优惠券数据，分类为未使用、已使用和已过期
          const coupons = response.data.data;
          const now = new Date();
          
          // 转换数据结构，确保每个优惠券对象都有couponData属性
          const processedCoupons = coupons.map(coupon => {
            // 如果coupon已经有couponData属性，直接返回
            if (coupon.couponData) return coupon;
            
            // 否则，创建一个新的对象结构
            return {
              id: coupon.id,
              status: coupon.status,
              expiryTime: coupon.expireTime,
              couponData: {
                title: coupon.title || '优惠券',
                description: coupon.description || '',
                type: coupon.type || 'FIXED',
                threshold: coupon.threshold || 0,
                maxDiscount: coupon.maxDiscount || 0,
                discountRate: coupon.discountRate || 1,
                applicableCategory: coupon.applicableCategory || '',
                applicableMerchant: coupon.applicableMerchant || ''
              }
            };
          });
          
          this.coupons = {
            unused: processedCoupons.filter(c => c.status === 'UNUSED' && (!c.expiryTime || new Date(c.expiryTime) > now)),
            used: processedCoupons.filter(c => c.status === 'USED'),
            expired: processedCoupons.filter(c => c.status === 'EXPIRED' || (c.expiryTime && new Date(c.expiryTime) <= now))
          };
        }
      } catch (error) {
        console.error('获取优惠券列表失败:', error);
      }
    },
    
    getCouponStatusClass(coupon) {
      if (coupon.status === 'USED') return 'coupon-used';
      if (coupon.status === 'EXPIRED') return 'coupon-expired';
      if (this.isExpiringSoon(coupon)) return 'coupon-expiring';
      return '';
    },
    
    getCouponTypeClass(coupon) {
      if (!coupon) return '';
      switch (coupon.type) {
        case 'FIXED': return 'type-fixed';
        case 'DISCOUNT': return 'type-discount';
        case 'TARGET': return 'type-target';
        default: return '';
      }
    },
    
    getCouponTypeText(coupon) {
      if (!coupon) return '优惠券';
      switch (coupon.type) {
        case 'FIXED': return '满减券';
        case 'DISCOUNT': return '折扣券';
        case 'TARGET': return '秒杀券';
        default: return '优惠券';
      }
    },
    
    isExpiringSoon(coupon) {
      if (!coupon.expireTime) return false;
      const expireDate = new Date(coupon.expireTime);
      const now = new Date();
      // 24小时内过期视为即将过期
      return expireDate > now && (expireDate - now) < 24 * 60 * 60 * 1000;
    },

    formatDate(dateString) {
      if (!dateString) return '永久有效';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    },
    
    getEmptyStateText() {
      switch (this.activeTab) {
        case 0: return '暂无可用优惠券，快去领取吧！';
        case 1: return '暂无已使用的优惠券';
        case 2: return '暂无已过期的优惠券';
        default: return '暂无优惠券';
      }
    },

    isExpiringSoon(coupon) {
      if (!coupon.expiryTime) return false;
      
      const now = new Date();
      const expiryDate = new Date(coupon.expiryTime);
      const diffDays = Math.ceil((expiryDate - now) / (1000 * 60 * 60 * 24));
      
      return diffDays <= 3 && diffDays > 0;
    },
    
    goToExplore() {
      this.$router.push('/explore');
    },
    
    goToCoupons() {
      this.$router.push('/coupons');
    },
    
    goBack() {
      this.$router.push('/');
    },
    
    async logout() {
      try {
        await axios.post('/api/auth/logout', {}, { withCredentials: true });
        this.$router.push('/login');
      } catch (error) {
        console.error('登出失败:', error);
      }
    }
  }
}
</script>

<style scoped>
.my-coupons-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 24px;
  margin-bottom: 8px;
}

.subtitle {
  color: #666;
  font-size: 14px;
}

.coupon-tabs {
  display: flex;
  border-bottom: 1px solid #2d0101;
  margin-bottom: 20px;
}

.tab {
  padding: 10px 20px;
  cursor: pointer;
  position: relative;
  font-size: 14px;
}

.tab.active {
  color: #ff6b6b;
  font-weight: bold;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #ff6b6b;
}

.count {
  margin-left: 5px;
  background-color: #06b9b6;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 12px;
}

.coupons-list {
  margin-bottom: 30px;
}

.coupon-card {
  display: flex;
  margin-bottom: 15px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background-color: #600cba;
  position: relative;
}

.coupon-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  width: 6px;
}

.unused-coupon::before {
  background-color: #ff6b6b;
}

.used-coupon {
  opacity: 0.7;
}

.used-coupon::before {
  background-color: #999;
}

.expired-coupon {
  opacity: 0.7;
}

.expired-coupon::before {
  background-color: #ccc;
}

.coupon-content {
  flex: 1;
  padding: 15px;
  position: relative;
}

.coupon-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.coupon-header h3 {
  font-size: 16px;
  margin: 0;
}

.coupon-type {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: bold;
}

.cash-type {
  background-color: #ffecec;
  color: #ff6b6b;
}

.discount-type {
  background-color: #fff4e6;
  color: #ff9f43;
}

.fixed-price-type {
  background-color: #e3f9ff;
  color: #0abde3;
}

.coupon-details {
  font-size: 12px;
  color: #666;
}

.coupon-description {
  margin-bottom: 8px;
}

.coupon-validity {
  margin-bottom: 8px;
}

.validity-label {
  color: #999;
}

.expiry-soon {
  color: #ff6b6b;
  font-weight: bold;
}

.coupon-restrictions {
  color: #999;
  font-size: 11px;
}

.coupon-action {
  width: 100px;
  background-color: #f9f9f9;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 15px 10px;
}

.status-badge {
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 10px;
  margin-bottom: 10px;
}

.unused {
  background-color: #e3f9ff;
  color: #0abde3;
}

.used {
  background-color: #f1f1f1;
  color: #999;
}

.expired {
  background-color: #f1f1f1;
  color: #999;
}

.use-button {
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  font-size: 12px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.use-button:hover {
  background-color: #ff5252;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 15px;
}

.get-coupon-button {
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  margin-top: 15px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.get-coupon-button:hover {
  background-color: #ff5252;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.action-button {
  padding: 10px 20px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.action-button:not(.secondary) {
  background-color: #ff6b6b;
  color: white;
}

.action-button:not(.secondary):hover {
  background-color: #ff5252;
}

.secondary {
  background-color: #f1f1f1;
  color: #666;
}

.secondary:hover {
  background-color: #e0e0e0;
}
</style>