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
    </div>

    <div v-else class="loading">
      加载中...
    </div>
  </div>
</template>

<script>
import { merchants } from '../mock/merchants';

export default {
  name: 'MerchantDetail',
  data() {
    return {
      merchant: null
    }
  },
  mounted() {
    this.loadMerchantDetails();
  },
  methods: {
    loadMerchantDetails() {
      const merchantId = parseInt(this.$route.params.id);
      this.merchant = merchants.find(m => m.id === merchantId);
    },
    goBack() {
      this.$router.push('/explore');
    },  // 添加逗号
    handleImageError(e) {
      e.target.src = new URL('@/assets/default-cover.jpg', import.meta.url).href;
    }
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
</style>