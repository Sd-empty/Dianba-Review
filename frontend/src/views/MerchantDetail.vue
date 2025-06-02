<template>
  <div class="merchant-detail">
    <div class="top-bar">
      <button class="back-button" @click="goBack">返回</button>
    </div>

    <!-- 调整空的div高度 -->
    <div style="height: 80px;"></div>

    <div class="detail-container" v-if="merchant">
      <h1 class="merchant-name">{{ merchant.name }}</h1>
      
      <!-- 商家图片展示 -->
      <div class="image-gallery">
        <div v-for="(image, index) in merchant.images" 
             :key="index" 
             class="image-container">
          <img 
            :src="image"
            :alt="`${merchant.name}图片${index + 1}`"
            @error="handleImageError"
            class="merchant-image"
          >
        </div>
      </div>

      <!-- 基本信息 -->
      <div class="info-section">
        <div class="info-item">
          <span class="label">评分：</span>
          <span class="value">{{ merchant.rating }}⭐</span>
        </div>
        <div class="info-item">
          <span class="label">营业时间：</span>
          <span class="value">{{ merchant.businessHours }}</span>
        </div>
        <div class="info-item">
          <span class="label">地址：</span>
          <span class="value">{{ merchant.address }}</span>
        </div>
        <div class="info-item">
          <span class="label">电话：</span>
          <span class="value">{{ merchant.phone }}</span>
        </div>
        <div class="info-item">
          <span class="label">人均消费：</span>
          <span class="value">¥{{ merchant.averageCost }}</span>
        </div>
        <div class="info-item">
          <span class="label">类别：</span>
          <span class="value">{{ merchant.category }}</span>
        </div>
        <div class="info-item">
          <span class="label">价格区间：</span>
          <span class="value">¥{{ merchant.minPrice }} - ¥{{ merchant.maxPrice }}</span>
        </div>
      </div>
      
      <!-- 团购套餐列表 -->
      <div class="deal-packages-section" v-if="dealPackages && dealPackages.length > 0">
        <h2 class="section-title">团购套餐</h2>
        <div class="deal-packages-list">
          <div 
            v-for="dealPackage in dealPackages" 
            :key="dealPackage.id" 
            class="deal-package-item"
            @click="viewDealPackage(dealPackage.id)"
          >
            <div class="deal-package-info">
              <h3 class="deal-package-title">{{ dealPackage.title }}</h3>
              <p class="deal-package-description">{{ dealPackage.description }}</p>
              <p class="deal-package-sales">已售 {{ dealPackage.sales }} 份</p>
            </div>
            <div class="deal-package-price">
              <span class="price">¥{{ dealPackage.price }}</span>
              <button class="buy-button" @click.stop="placeOrder(dealPackage.id)">立即抢购</button>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else-if="dealPackages && dealPackages.length === 0" class="no-packages">
        该商家暂无团购套餐
      </div>

      <!-- 点评区 -->
      <div class="review-section">
        <h2 class="section-title">用户点评</h2>
        
        <!-- 优惠券提示 -->
        <div v-if="showCouponTip" class="coupon-tip">
          🎉 恭喜你获得一张8折通用优惠券（最高抵扣20元，7天内有效），请到卡包查看！
        </div>
        
        <!-- 发表点评 -->
        <div v-if="isLoggedIn" class="add-review">
          <textarea 
            v-model="newReview" 
            placeholder="写下你的点评..." 
            rows="3"
            class="review-textarea"
          ></textarea>
          <div class="review-submit">
            <span class="char-count">{{ newReview.length }}/500</span>
            <button 
              @click="submitReview" 
              :disabled="newReview.trim().length < 5"
              class="submit-review-btn"
            >
              发布点评
            </button>
          </div>
        </div>
        <div v-else class="login-tip">
          请先<router-link to="/login">登录</router-link>后再发表评论
        </div>
        
        <!-- 点评列表 -->
        <div v-if="reviewsLoading" class="loading">加载评论中...</div>
        <div v-else-if="reviews.length === 0" class="empty">暂无评论，快来抢沙发吧！</div>
        <div v-else class="reviews-list">
          <ReviewItem
            v-for="review in reviews"
            :key="review.id"
            :review="review"
            :currentUser="currentUser"
            :replyBoxId="replyBoxId"
            @reply="openReplyBox"
            @submit-reply="submitReply"
            @cancel-reply="cancelReply"
          />
        </div>
      </div>
    </div>

    <div v-else class="loading">
      加载中...
    </div>
    
    <!-- 套餐详情弹窗 -->
    <deal-package-detail
      v-if="showPackageDetail"
      :package="selectedPackage"
      :merchant="merchant"
      @close="showPackageDetail = false"
      @buy="placeOrder(selectedPackage.id)"
    />
    
    <!-- 订单确认弹窗 -->
    <order-confirmation
      v-if="showOrderConfirmation"
      :package="selectedPackage"
      :merchant="merchant"
      @close="showOrderConfirmation = false"
      @confirm="confirmOrder"
    />
    
    <!-- 券码展示弹窗 -->
    <voucher-display
      v-if="showVoucherDisplay"
      :voucher="generatedVoucher"
      :order="createdOrder"
      :merchant="merchant"
      @close="showVoucherDisplay = false"
    />
  </div>
</template>

<script>
import axios from 'axios';
import DealPackageDetail from '../components/DealPackageDetail.vue';
import OrderConfirmation from '../components/OrderConfirmation.vue';
import VoucherDisplay from '../components/VoucherDisplay.vue';
import ReviewItem from '../components/ReviewItem.vue';

export default {
  name: 'MerchantDetail',
  components: {
    DealPackageDetail,
    OrderConfirmation,
    VoucherDisplay,
    ReviewItem
  },
  data() {
    return {
      merchant: null,
      dealPackages: [],
      showPackageDetail: false,
      showOrderConfirmation: false,
      showVoucherDisplay: false,
      selectedPackage: null,
      createdOrder: null,
      generatedVoucher: null,
      // 点评相关数据
      reviews: [],
      newReview: '',
      replyBoxId: null,
      isLoggedIn: false,
      currentUser: null,
      showCouponTip: false,
      reviewsLoading: false
    }
  },
  mounted() {
    this.loadMerchantDetails();
    this.fetchReviews();
    this.fetchCurrentUser();
  },
  methods: {
    async loadMerchantDetails() {
      try {
        const merchantId = parseInt(this.$route.params.id);
        const response = await axios.get(`/api/merchants/${merchantId}`);
        if (response.data.code === 200) {
          // 处理商家数据，添加图片URL前缀
          const merchantData = response.data.data;
          this.merchant = {
            ...merchantData,
            images: merchantData.images 
              ? merchantData.images.split(',').map(img => `http://localhost:8080${img}`)
              : [],
            coverImageUrl: merchantData.coverImageUrl 
              ? `http://localhost:8080${merchantData.coverImageUrl}`
              : 'https://via.placeholder.com/300x200?text=暂无图片'
          };
          
          // 加载团购套餐
          try {
            const packagesResponse = await axios.get(`/api/deal-packages/merchant/${merchantId}`);
            if (packagesResponse.data.code === 200) {
              this.dealPackages = packagesResponse.data.data || [];
            } else {
              console.warn('获取团购套餐失败:', packagesResponse.data.message);
              this.dealPackages = [];
            }
          } catch (packageError) {
            console.error('加载团购套餐失败:', packageError);
            this.dealPackages = [];
          }
        }
      } catch (error) {
        console.error('加载商家详情失败:', error);
      }
    },

    // 点评相关方法
    async fetchCurrentUser() {
      try {
        const res = await axios.get('/api/auth/check', { withCredentials: true });
        if (res.data.code === 200 && res.data.data?.isLoggedIn) {
          this.isLoggedIn = true;
          this.currentUser = res.data.data;
        }
      } catch (e) {
        this.isLoggedIn = false;
        this.currentUser = null;
      }
    },

    async fetchReviews() {
      const merchantId = parseInt(this.$route.params.id);
      this.reviewsLoading = true;
      try {
        const res = await axios.get(`/api/reviews/merchant/${merchantId}`);
        if (res.data.code === 200) {
          // 直接使用后端返回的树形数据，将 'replies' 映射到 'children'
          this.reviews = this.mapRepliesToChildren(res.data.data);
        }
      } catch (e) {
        console.error('获取评论失败:', e);
        this.reviews = [];
      } finally {
        this.reviewsLoading = false;
      }
    },

    mapRepliesToChildren(reviews) {
      if (!reviews) return [];
      return reviews.map(review => ({
        ...review,
        children: this.mapRepliesToChildren(review.replies) // 递归处理子评论
      }));
    },

    // buildTree 方法可以移除或注释掉，因为它不再需要
    /* buildTree(list) {
      const map = {};
      list.forEach(item => (map[item.id] = { ...item, children: [] }));
      const tree = [];
      list.forEach(item => {
        if (item.parentId && map[item.parentId]) {
          map[item.parentId].children.push(map[item.id]);
        } else {
          tree.push(map[item.id]);
        }
      });
      return tree;
    }, */

    openReplyBox(id) {
      this.replyBoxId = id;
    },

    cancelReply() {
      this.replyBoxId = null;
    },

    async submitReview() {
      if (!this.isLoggedIn) {
        this.$router.push('/login');
        return;
      }
      if (this.newReview.trim().length < 5) {
        alert('点评内容至少需要5个字符');
        return;
      }
      
      const merchantId = parseInt(this.$route.params.id);
      try {
        const res = await axios.post('/api/reviews', {
          merchantId,
          content: this.newReview
        }, { withCredentials: true });
        
        if (res.data.code === 200) {
          this.newReview = '';
          this.replyBoxId = null;
          await this.fetchReviews();
          await this.checkCouponReward();
        } else {
          alert(res.data.message || '发布失败');
        }
      } catch (error) {
        console.error('发布点评失败:', error);
        alert('发布失败，请重试');
      }
    },

    async submitReply({ parentId, replyToUserId, content }) {
      if (!this.isLoggedIn) {
        this.$router.push('/login');
        return;
      }
      if (content.trim().length < 2) {
        alert('回复内容太短');
        return;
      }
      
      const merchantId = parseInt(this.$route.params.id);
      try {
        const res = await axios.post('/api/reviews', {
          merchantId,
          content,
          parentId,
          replyToUserId
        }, { withCredentials: true });
        
        if (res.data.code === 200) {
          this.replyBoxId = null;
          await this.fetchReviews();
        } else {
          alert(res.data.message || '回复失败');
        }
      } catch (error) {
        console.error('回复失败:', error);
        alert('回复失败，请重试');
      }
    },

    async checkCouponReward() {
      try {
        const res = await axios.get('/api/reviews/my', { withCredentials: true });
        if (res.data.code === 200) {
          // 统计有效点评数（15字以上且非回复）
          const validCount = res.data.data.filter(
            r => r.content && r.content.length >= 15 && !r.parentId
          ).length;
          
          if (validCount === 3) {
            this.showCouponTip = true;
            setTimeout(() => (this.showCouponTip = false), 8000);
          }
        }
      } catch (error) {
        console.error('检查奖励失败:', error);
      }
    },

    goBack() {
      this.$router.push('/explore');
    },
    handleImageError(e) {
      // 图片加载失败时使用占位图
      if (!e.target.src.includes('placeholder')) {
        e.target.src = 'https://via.placeholder.com/300x200?text=暂无图片';
      }
    },
    viewDealPackage(packageId) {
      this.selectedPackage = this.dealPackages.find(p => p.id === packageId);
      if (this.selectedPackage) {
        this.showPackageDetail = true;
      }
    },
    async placeOrder(packageId) {
      try {
        // 检查登录状态
        const authResponse = await axios.get('/api/auth/check', {
          withCredentials: true
        });
        
        if (!authResponse.data.data.isLoggedIn) {
          this.$router.push('/login');
          return;
        }
        
        // 获取套餐信息
        const packageInfo = this.dealPackages.find(p => p.id === packageId);
        if (!packageInfo) return;
        
        // 设置选中的套餐并显示订单确认页面
        this.selectedPackage = packageInfo;
        this.showOrderConfirmation = true;
      } catch (error) {
        console.error('检查登录状态失败:', error);
        this.$router.push('/login');
      }
    },
    
    async confirmOrder(orderData) {
      try {
        console.log('开始创建订单，订单数据:', orderData);
        
        // 发送创建订单请求
        const response = await axios.post('/api/orders', {
          dealPackageId: orderData.packageId,
          couponId: orderData.couponId
        }, {
          withCredentials: true
        });
    
        if (response.data.code === 200) {
          // 订单创建成功
          const orderId = response.data.data;
          this.createdOrder = {
            id: orderId,
            packageTitle: this.selectedPackage.title,
            merchantName: this.merchant.name,
            amount: orderData.finalAmount
          };
    
          // 如果有邀请码，处理邀请记录
          if (orderData.invitationCode && orderData.invitationCode.trim()) {
            console.log('处理邀请码:', orderData.invitationCode);
            try {
              const invitationPayload = {
                code: orderData.invitationCode.trim(),
                orderId: orderId,
                orderAmount: orderData.finalAmount,
                timestamp: new Date().toISOString()
              };
              console.log('邀请记录请求数据:', invitationPayload);
              
              const invitationResponse = await axios.post('/api/invitations', invitationPayload, {
                withCredentials: true
              });
              
              if (invitationResponse.data.code === 200) {
                console.log('邀请记录创建成功:', invitationResponse.data);
              } else {
                console.error('邀请记录创建失败:', invitationResponse.data.message);
              }
            } catch (invitationError) {
              console.error('处理邀请码时出错:', invitationError);
              // 邀请码处理失败不影响订单流程，只记录错误
            }
          } else {
            console.log('没有邀请码，跳过邀请记录创建');
          }
    
          // 从后端获取券码
          const fetchVoucher = async (orderId, retry = 0) => {
            try {
              const voucherResponse = await axios.get(`/api/vouchers/${orderId}`, {
                withCredentials: true
              });
              if (voucherResponse.data.code === 200) {
                this.generatedVoucher = voucherResponse.data.data;
                this.showOrderConfirmation = false;
                this.showVoucherDisplay = true;
              } else {
                throw new Error(voucherResponse.data.msg || '获取券码失败');
              }
            } catch (voucherError) {
              if (voucherError.response && voucherError.response.status === 404 && retry < 3) {
                // 券码未生成，延迟重试
                setTimeout(() => fetchVoucher(orderId, retry + 1), 500);
              } else {
                console.error('获取券码失败:', voucherError);
                alert('订单已创建，但获取券码失败: ' + (voucherError.response?.data?.msg || voucherError.message));
              }
            }
          };
          await fetchVoucher(orderId);
        }
      } catch (error) {
        console.error('下单失败:', error);
        alert('下单失败: ' + (error.response?.data?.msg || error.message));
      }
    },
  }
}
</script>

<style scoped>
.merchant-detail {
  padding-top: 80px; /* 为固定的 top-bar 预留空间，可以根据 top-bar 实际高度调整 */
  padding-bottom: 20px;
  max-width: 800px;
  margin: 0 auto;
  background-color: #f9f9f9;
}
.detail-container {
  max-height: 800px; /* 设置固定高度，根据需要调整 */
  overflow-y: auto; /* 允许垂直滚动 */
}
.top-bar {
  position: fixed; /* 固定在视口顶部 */
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 20px; /* 调整内边距会影响其高度 */
  background-color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1000; /* 确保在最上层 */
  max-width: 800px; /* 与.merchant-detail保持一致宽度 */
  margin: 0 auto; /* 使其在页面水平居中 */
  /* height: 60px; */ /* 可以明确设置一个高度，然后 .merchant-detail 的 padding-top 也相应调整 */
}

.back-button {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}

.back-button:hover {
  background-color: #0056b3;
}

.merchant-name {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 30px;
}

.image-placeholder {
  height: 200px;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #666;
}

.info-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.info-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  width: 100px;
  color: #666;
  font-weight: bold;
}

.value {
  flex: 1;
  color: #333;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

.image-container {
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
}

.merchant-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.merchant-image:hover {
  transform: scale(1.05);
}

/* 团购套餐样式 */
.deal-packages-section {
  margin-top: 30px;
}

.section-title {
  font-size: 20px;
  margin-bottom: 15px;
  color: #333;
  border-left: 4px solid #4CAF50;
  padding-left: 10px;
}

.deal-packages-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.deal-package-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.2s;
}

.deal-package-item:hover {
  transform: translateY(-3px);
}

.deal-package-info {
  flex: 1;
}

.deal-package-title {
  font-size: 18px;
  margin: 0 0 8px 0;
  color: #333;
}

.deal-package-description {
  color: #666;
  margin: 0 0 8px 0;
  font-size: 14px;
}

.deal-package-sales {
  color: #999;
  font-size: 12px;
  margin: 0;
}

.deal-package-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #ff6b6b;
}

.buy-button {
  padding: 8px 16px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.no-packages {
  text-align: center;
  padding: 30px;
  color: #999;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  margin-top: 30px;
}

/* 点评区样式 */
.review-section {
  margin-top: 30px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.coupon-tip {
  background: linear-gradient(135deg, #fff3cd, #ffeaa7);
  border: 1px solid #ffc107;
  color: #856404;
  padding: 12px 16px;
  border-radius: 6px;
  margin-bottom: 20px;
  text-align: center;
  font-weight: 500;
}

.add-review {
  margin-bottom: 30px;
}

.review-textarea {
  width: 100%;
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 12px;
  resize: vertical;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 10px;
}

.review-textarea:focus {
  outline: none;
  border-color: #2575fc;
  box-shadow: 0 0 0 2px rgba(37, 117, 252, 0.1);
}

.review-submit {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.char-count {
  color: #999;
  font-size: 12px;
}

.submit-review-btn {
  background: #2575fc;
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
}

.submit-review-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.login-tip {
  text-align: center;
  padding: 20px;
  color: #666;
  background: #f8f9fa;
  border-radius: 6px;
  margin-bottom: 20px;
}

.login-tip a {
  color: #2575fc;
  text-decoration: none;
}

.login-tip a:hover {
  text-decoration: underline;
}

.reviews-list {
  border-top: 1px solid #eee;
  padding-top: 20px;
}

.empty {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  background: #f8f9fa;
  border-radius: 6px;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #666;
}
</style>