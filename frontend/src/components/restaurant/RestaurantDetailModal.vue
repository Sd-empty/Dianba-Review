<template>
  <div v-if="visible" class="restaurant-detail-modal">
    <div class="modal-content">
      <div class="modal-header">
        <h2>{{ restaurant.name }}</h2>
        <span class="close-btn" @click="close">&times;</span>
      </div>
      <div class="modal-body">
        <!-- 商家图片轮播 -->
        <div class="restaurant-gallery">
          <img :src="restaurant.imageUrl" alt="餐厅图片" />
          <div class="gallery-thumbnails" v-if="restaurant.galleryImages && restaurant.galleryImages.length > 0">
            <img 
              v-for="(image, index) in restaurant.galleryImages" 
              :key="index" 
              :src="image" 
              alt="餐厅图片" 
              class="thumbnail"
            />
          </div>
        </div>
        
        <!-- 商家基本信息 -->
        <div class="restaurant-detail-info">
          <div class="detail-rating">
            <span class="detail-score">{{ restaurant.rating }}</span>
            <div class="detail-stars">
              <i v-for="n in 5" :key="n" :class="['fas', n <= Math.floor(restaurant.rating) ? 'fa-star' : 'fa-star-half-alt']"></i>
            </div>
            <span class="detail-review-count">({{ restaurant.reviewCount }}条点评)</span>
          </div>
          
          <div class="detail-item">
            <i class="fas fa-tag"></i>
            <span>人均: ¥{{ restaurant.avgPrice }}</span>
          </div>
          
          <div class="detail-item">
            <i class="fas fa-clock"></i>
            <span>营业时间: {{ restaurant.businessHours }}</span>
          </div>
          
          <div class="detail-item">
            <i class="fas fa-phone"></i>
            <span>电话: {{ restaurant.phone }}</span>
          </div>
          
          <div class="detail-item">
            <i class="fas fa-map-marker-alt"></i>
            <span>地址: {{ restaurant.address }}</span>
          </div>
          
          <div class="detail-tags">
            <span v-for="(tag, index) in restaurant.tags" :key="index" class="detail-tag">{{ tag }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RestaurantDetailModal',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    restaurant: {
      type: Object,
      default: () => ({})
    }
  },
  methods: {
    close() {
      this.$emit('close');
    }
  }
}
</script>

<style scoped>
.restaurant-detail-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  width: 80%;
  max-width: 900px;
  max-height: 90vh;
  overflow-y: auto;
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
}

.restaurant-gallery {
  margin-bottom: 20px;
}

.restaurant-gallery img {
  width: 100%;
  height: 300px;
  object-fit: cover;
  border-radius: 4px;
}

.gallery-thumbnails {
  display: flex;
  margin-top: 10px;
  overflow-x: auto;
}

.thumbnail {
  width: 80px;
  height: 60px;
  object-fit: cover;
  margin-right: 10px;
  border-radius: 4px;
  cursor: pointer;
}

.restaurant-detail-info {
  padding: 20px 0;
}

.detail-rating {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.detail-score {
  font-size: 24px;
  font-weight: bold;
  color: #ff5a5f;
  margin-right: 10px;
}

.detail-stars {
  color: #ffb800;
  font-size: 18px;
  margin-right: 10px;
}

.detail-item {
  margin-bottom: 10px;
  font-size: 16px;
}

.detail-item i {
  margin-right: 10px;
  color: #666;
}

.detail-tags {
  margin-top: 15px;
}

.detail-tag {
  display: inline-block;
  padding: 3px 10px;
  background-color: #f0f0f0;
  border-radius: 4px;
  margin-right: 8px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
}

@media (max-width: 768px) {
  .modal-content {
    width: 95%;
  }
}
</style>