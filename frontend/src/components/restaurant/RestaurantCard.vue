<template>
  <div class="restaurant-card" @click="viewDetails">
    <div class="restaurant-image">
      <img :src="restaurant.imageUrl" alt="餐厅图片" />
    </div>
    <div class="restaurant-info">
      <h3 class="restaurant-name">{{ restaurant.name }}</h3>
      <div class="restaurant-rating">
        <span class="rating-score">{{ restaurant.rating }}</span>
        <div class="rating-stars">
          <i v-for="n in 5" :key="n" :class="['fas', n <= Math.floor(restaurant.rating) ? 'fa-star' : 'fa-star-half-alt']"></i>
        </div>
        <span class="review-count">({{ restaurant.reviewCount }}条点评)</span>
      </div>
      <div class="restaurant-tags">
        <span v-for="(tag, index) in restaurant.tags" :key="index" class="tag">{{ tag }}</span>
      </div>
      <div class="restaurant-price">
        <span class="avg-price">¥{{ restaurant.avgPrice }}/人</span>
      </div>
      <div class="restaurant-address">
        <i class="fas fa-map-marker-alt"></i> {{ restaurant.address }}
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RestaurantCard',
  props: {
    restaurant: {
      type: Object,
      required: true
    }
  },
  methods: {
    viewDetails() {
      this.$emit('view-details', this.restaurant.id);
    }
  }
}
</script>

<style scoped>
.restaurant-card {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  background-color: white;
}

.restaurant-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.1);
}

.restaurant-image img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.restaurant-info {
  padding: 15px;
}

.restaurant-name {
  margin: 0 0 10px;
  font-size: 18px;
}

.restaurant-rating {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.rating-score {
  font-weight: bold;
  color: #ff5a5f;
  margin-right: 5px;
}

.rating-stars {
  color: #ffb800;
  margin-right: 5px;
}

.review-count {
  color: #999;
  font-size: 14px;
}

.restaurant-tags {
  margin-bottom: 10px;
}

.tag {
  display: inline-block;
  padding: 2px 8px;
  background-color: #f0f0f0;
  border-radius: 4px;
  margin-right: 5px;
  margin-bottom: 5px;
  font-size: 12px;
  color: #666;
}

.restaurant-price {
  margin-bottom: 10px;
  color: #ff5a5f;
  font-weight: bold;
}

.restaurant-address {
  font-size: 14px;
  color: #666;
}
</style>