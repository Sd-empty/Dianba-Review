<template>
  <div class="merchant-card" @click="viewDetails">
    <div class="merchant-image">
      <div class="image-placeholder">{{ merchant.coverImageUrl }}</div>
      <div class="merchant-rating">{{ merchant.rating.toFixed(1) }} ⭐</div>
    </div>
    <div class="merchant-info">
      <h3>{{ merchant.name }}</h3>
      <p class="merchant-category">{{ merchant.category }}</p>
      <p class="merchant-price">¥{{ merchant.price.toFixed(0) }}/人</p>
      <p class="merchant-address">{{ merchant.address }}</p>
    </div>
  </div>
</template>

<style scoped>
.merchant-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s;
}

.merchant-card:hover {
  transform: translateY(-5px);
}

.image-placeholder {
  background: #f0f0f0;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  font-size: 14px;
}

.merchant-info {
  padding: 15px;
}

.merchant-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
}

.merchant-category {
  color: #666;
  margin: 5px 0;
}

.merchant-price {
  color: #ff6b6b;
  font-weight: bold;
  margin: 5px 0;
}

.merchant-address {
  color: #999;
  font-size: 14px;
  margin: 5px 0;
}

.merchant-rating {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0,0,0,0.7);
  color: white;
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 14px;
}
</style>

<script>
export default {
  name: 'MerchantCard',
  props: {
    merchant: {
      type: Object,
      required: true
    }
  },
  methods: {
    viewDetails() {
      this.$emit('view-details', this.merchant.id);
    }
  }
}
</script>