<template>
  <div class="merchant-card" @click="viewDetails">
    <div class="merchant-image">
      <img :src="merchant.coverImageUrl || 'https://via.placeholder.com/300x200'" :alt="merchant.name">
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

<style scoped>
.merchant-card {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.merchant-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.merchant-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.merchant-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.merchant-card:hover .merchant-image img {
  transform: scale(1.05);
}

.merchant-rating {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 0.9rem;
}

.merchant-info {
  padding: 15px;
}

.merchant-info h3 {
  margin: 0 0 8px 0;
  font-size: 1.2rem;
  color: #333;
}

.merchant-category {
  color: #6a11cb;
  font-size: 0.9rem;
  margin: 5px 0;
}

.merchant-price {
  font-weight: bold;
  color: #e74c3c;
  margin: 5px 0;
}

.merchant-address {
  color: #777;
  font-size: 0.85rem;
  margin: 5px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>