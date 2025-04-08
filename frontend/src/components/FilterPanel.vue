<template>
  <div class="filter-panel">
    <div class="filter-group">
      <h3>评分</h3>
      <div class="range-slider">
        <input type="range" v-model="localFilters.rating.min" min="0" max="5" step="0.5">
        <input type="range" v-model="localFilters.rating.max" min="0" max="5" step="0.5">
        <div class="range-values">
          <span>{{ localFilters.rating.min }}分</span>
          <span>{{ localFilters.rating.max }}分</span>
        </div>
      </div>
    </div>

    <div class="filter-group">
      <h3>价格区间</h3>
      <div class="range-slider">
        <input type="range" v-model="localFilters.price.min" min="0" max="1000">
        <input type="range" v-model="localFilters.price.max" min="0" max="1000">
        <div class="range-values">
          <span>￥{{ localFilters.price.min }}</span>
          <span>￥{{ localFilters.price.max }}</span>
        </div>
      </div>
    </div>

    <div class="filter-group">
      <h3>人均消费</h3>
      <div class="range-slider">
        <input type="range" v-model="localFilters.averageCost.min" min="0" max="1000">
        <input type="range" v-model="localFilters.averageCost.max" min="0" max="1000">
        <div class="range-values">
          <span>￥{{ localFilters.averageCost.min }}</span>
          <span>￥{{ localFilters.averageCost.max }}</span>
        </div>
      </div>
    </div>

    <button class="apply-filters" @click="applyFilters">应用筛选</button>
  </div>
</template>

<script>
export default {
  name: 'FilterPanel',
  props: {
    filters: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      localFilters: JSON.parse(JSON.stringify(this.filters))
    }
  },
  methods: {
    applyFilters() {
      this.$emit('filter', this.localFilters);
    }
  }
}
</script>

<style scoped>
.filter-panel {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  margin-bottom: 20px;
}

.filter-group {
  margin-bottom: 20px;
}

.filter-group h3 {
  margin-bottom: 10px;
  color: #333;
  font-size: 16px;
}

.range-slider {
  position: relative;
  padding: 10px 0;
}

.range-values {
  display: flex;
  justify-content: space-between;
  margin-top: 5px;
  color: #666;
  font-size: 14px;
}

input[type="range"] {
  width: 100%;
  margin: 5px 0;
}

.apply-filters {
  width: 100%;
  padding: 10px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.apply-filters:hover {
  background-color: #45a049;
}
</style>