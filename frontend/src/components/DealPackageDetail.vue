<template>
  <div class="package-detail-modal">
    <div class="modal-content">
      <div class="modal-header">
        <h2>套餐详情</h2>
        <span class="close-btn" @click="$emit('close')">&times;</span>
      </div>
      
      <div class="modal-body">
        <h3 class="package-title">{{ package.title }}</h3>
        <div class="package-price">¥{{ package.price }}</div>
        
        <div class="package-section">
          <h4>套餐描述</h4>
          <p>{{ package.description }}</p>
        </div>
        
        <div class="package-section">
          <h4>套餐内容</h4>
          <ul class="package-content-list">
            <li v-for="(item, index) in package.content" :key="index">
              {{ item }}
            </li>
          </ul>
        </div>
        
        <div class="package-section">
          <h4>销量</h4>
          <p>已售 {{ package.sales }} 份</p>
        </div>
        
        <div class="package-section">
          <h4>适用商家</h4>
          <p>{{ merchant.name }}</p>
          <p class="merchant-address">{{ merchant.address }}</p>
        </div>
      </div>
      
      <div class="modal-footer">
        <button class="buy-button" @click="$emit('buy')">立即抢购</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DealPackageDetail',
  props: {
    package: {
      type: Object,
      required: true
    },
    merchant: {
      type: Object,
      required: true
    }
  }
}
</script>

<style scoped>
.package-detail-modal {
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

.package-title {
  font-size: 22px;
  margin: 0 0 10px 0;
  color: #333;
}

.package-price {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 20px;
}

.package-section {
  margin-bottom: 20px;
}

.package-section h4 {
  font-size: 16px;
  margin: 0 0 10px 0;
  color: #666;
  border-left: 3px solid #4CAF50;
  padding-left: 10px;
}

.package-content-list {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.package-content-list li {
  padding: 8px 0;
  border-bottom: 1px dashed #eee;
}

.merchant-address {
  color: #999;
  font-size: 14px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
}

.buy-button {
  padding: 10px 20px;
  background-color: #ff6b6b;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}
</style>