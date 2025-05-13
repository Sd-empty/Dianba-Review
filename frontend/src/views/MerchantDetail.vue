<template>
  <div class="merchant-detail">
    <div class="top-bar">
      <button class="back-button" @click="goBack">返回</button>
    </div>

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

export default {
  name: 'MerchantDetail',
  components: {
    DealPackageDetail,
    OrderConfirmation,
    VoucherDisplay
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
      generatedVoucher: null
    }
  },
  mounted() {
    this.loadMerchantDetails();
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
  padding: 20px;
  max-width: 1200px;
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
</style>