<template>
  <div class="filter-sort-section">
    <div class="filter-section">
      <div class="filter-title">筛选：</div>
      
      <!-- 评分筛选 -->
      <div class="filter-group">
        <span class="filter-label">评分：</span>
        <div class="filter-options">
          <span 
            v-for="score in scoreOptions" 
            :key="score.value"
            :class="['filter-option', { active: filters.score === score.value }]"
            @click="setFilter('score', score.value)"
          >
            {{ score.label }}
          </span>
        </div>
      </div>
      
      <!-- 价格区间筛选 -->
      <div class="filter-group">
        <span class="filter-label">价格：</span>
        <div class="filter-options">
          <span 
            v-for="price in priceOptions" 
            :key="price.value"
            :class="['filter-option', { active: filters.price === price.value }]"
            @click="setFilter('price', price.value)"
          >
            {{ price.label }}
          </span>
        </div>
      </div>
      
      <!-- 人均消费筛选 -->
      <div class="filter-group">
        <span class="filter-label">人均：</span>
        <div class="filter-options">
          <span 
            v-for="avgCost in avgCostOptions" 
            :key="avgCost.value"
            :class="['filter-option', { active: filters.avgCost === avgCost.value }]"
            @click="setFilter('avgCost', avgCost.value)"
          >
            {{ avgCost.label }}
          </span>
        </div>
      </div>
    </div>
    
    <!-- 排序选项 -->
    <div class="sort-section">
      <div class="sort-title">排序：</div>
      <div class="sort-options">
        <span 
          v-for="sortOption in sortOptions" 
          :key="sortOption.value"
          :class="['sort-option', { active: currentSort === sortOption.value }]"
          @click="setSort(sortOption.value)"
        >
          {{ sortOption.label }}
        </span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FilterSortPanel',
  props: {
    currentFilters: {
      type: Object,
      default: () => ({
        score: null,
        price: null,
        avgCost: null
      })
    },
    currentSortOption: {
      type: String,
      default: 'comprehensive'
    }
  },
  data() {
    return {
      filters: { ...this.currentFilters },
      currentSort: this.currentSortOption,
      
      // 筛选选项
      scoreOptions: [
        { label: '全部', value: null },
        { label: '4.0以上', value: 4.0 },
        { label: '4.5以上', value: 4.5 },
        { label: '4.8以上', value: 4.8 }
      ],
      priceOptions: [
        { label: '全部', value: null },
        { label: '¥0-50', value: '0-50' },
        { label: '¥50-100', value: '50-100' },
        { label: '¥100-200', value: '100-200' },
        { label: '¥200以上', value: '200+' }
      ],
      avgCostOptions: [
        { label: '全部', value: null },
        { label: '¥50以下', value: '0-50' },
        { label: '¥50-100', value: '50-100' },
        { label: '¥100-150', value: '100-150' },
        { label: '¥150以上', value: '150+' }
      ],
      
      // 排序选项
      sortOptions: [
        { label: '综合排序', value: 'comprehensive' },
        { label: '评分最高', value: 'rating' },
        { label: '人均最低', value: 'price_asc' }
      ]
    }
  },
  watch: {
    currentFilters(newVal) {
      this.filters = { ...newVal };
    },
    currentSortOption(newVal) {
      this.currentSort = newVal;
    }
  },
  methods: {
    setFilter(type, value) {
      this.filters[type] = this.filters[type] === value ? null : value;
      this.$emit('filter-change', { ...this.filters });
    },
    setSort(sortType) {
      this.currentSort = sortType;
      this.$emit('sort-change', sortType);
    }
  }
}
</script>

<style scoped>
.filter-sort-section {
  background-color: #f8f8f8;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.filter-section, .sort-section {
  margin-bottom: 10px;
}

.filter-title, .sort-title {
  font-weight: bold;
  margin-right: 10px;
  display: inline-block;
}

.filter-group {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.filter-label {
  width: 60px;
  color: #666;
}

.filter-options, .sort-options {
  display: flex;
  flex-wrap: wrap;
}

.filter-option, .sort-option {
  padding: 5px 10px;
  margin-right: 10px;
  margin-bottom: 5px;
  border-radius: 4px;
  cursor: pointer;
  background-color: #fff;
  border: 1px solid #ddd;
}

.filter-option.active, .sort-option.active {
  background-color: #ff5a5f;
  color: white;
  border-color: #ff5a5f;
}

@media (max-width: 768px) {
  .filter-group {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .filter-label {
    margin-bottom: 5px;
  }
}
</style>