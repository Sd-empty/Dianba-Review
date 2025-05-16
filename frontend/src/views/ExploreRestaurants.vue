<template>
  <div class="explore-page">
    <div class="top-bar">
      <!-- 根据搜索状态显示不同的返回按钮 -->
      <button v-if="!searchKeyword" class="back-button" @click="goBack">返回主页</button>
      <button v-else class="back-button" @click="resetSearch">
        <span>←</span> 返回首页
      </button>
    </div>
    
    <div class="explore-container">
      <!-- 搜索模块 -->
      <div class="search-section">
        <div class="search-box">
          <input 
            type="text" 
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            placeholder="搜索商家（如：火锅、奶茶）"
          >
          <button class="search-button" @click="handleSearch">
            搜索
          </button>
        </div>
        
        <!-- 移除这里的返回按钮 -->
        
        <!-- 搜索历史 -->
        <div class="search-history" v-if="searchHistory.length > 0">
          <span class="history-title">搜索历史：</span>
          <span 
            v-for="(item, index) in searchHistory" 
            :key="index" 
            class="history-item"
            @click="useHistorySearch(item)"
          >
            {{ item }}
          </span>
        </div>
      </div>

      <!-- 筛选和排序模块 -->
      <div class="filter-sort-section">
        <!-- 筛选面板 -->
        <div class="filter-panel">
          <div class="filter-group">
            <button @click="toggleFilter('rating')" class="filter-toggle">
              评分筛选 {{ filters.rating.isOpen ? '▼' : '▶' }}
            </button>
            <div v-if="filters.rating.isOpen" class="filter-content">
              <input type="number" v-model="filters.rating.min" placeholder="最低评分" step="0.1" min="0" max="5">
              <input type="number" v-model="filters.rating.max" placeholder="最高评分" step="0.1" min="0" max="5">
            </div>
          </div>

          <div class="filter-group">
            <button @click="toggleFilter('price')" class="filter-toggle">
              价格区间 {{ filters.price.isOpen ? '▼' : '▶' }}
            </button>
            <div v-if="filters.price.isOpen" class="filter-content">
              <input type="number" v-model="filters.price.min" placeholder="最低价格" min="0">
              <input type="number" v-model="filters.price.max" placeholder="最高价格" min="0">
            </div>
          </div>

          <div class="filter-group">
            <button @click="toggleFilter('averageCost')" class="filter-toggle">
              人均消费 {{ filters.averageCost.isOpen ? '▼' : '▶' }}
            </button>
            <div v-if="filters.averageCost.isOpen" class="filter-content">
              <input type="number" v-model="filters.averageCost.min" placeholder="最低人均" min="0">
              <input type="number" v-model="filters.averageCost.max" placeholder="最高人均" min="0">
            </div>
          </div>
        </div>

        <!-- 排序选择 -->
        <div class="sort-panel">
          <select v-model="sortBy" @change="handleSort">
            <option value="default">综合排序</option>
            <option value="rating">评分最高</option>
            <option value="averageCost">人均消费最低</option>
          </select>
        </div>
      </div>

      <!-- 商家列表 -->
      <div class="merchants-grid">
        <div v-if="isLoading" class="loading-state">
          加载中...
        </div>
        <div v-else-if="error" class="error-state">
          {{ error }}
        </div>
        <div v-else-if="filteredMerchants.length === 0" class="empty-state">
          暂无商家数据
        </div>
        <div 
          v-else
          v-for="merchant in filteredMerchants" 
          :key="merchant.id"
          class="merchant-card"
          @click="viewMerchantDetails(merchant.id)"
        >
          <div class="merchant-image">
            <img 
              :src="merchant.coverImageUrl || 'https://via.placeholder.com/300x200?text=商家图片'" 
              :alt="merchant.name"
              @error="handleImageError"
              @load="handleImageLoad"
            >
          </div>
          <div class="merchant-info">
            <h3>{{ merchant.name }}</h3>
            <div class="rating">⭐ {{ merchant.rating.toFixed(1) }}</div>
            <div class="average-cost">¥{{ merchant.averageCost }}/人</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      searchKeyword: '',
      searchHistory: [],
      filters: {
        rating: { min: null, max: null, isOpen: false },
        price: { min: null, max: null, isOpen: false },
        averageCost: { min: null, max: null, isOpen: false }
      },
      sortBy: 'default',
      merchants: [],
      filteredMerchants: [],
      isLoading: false,
      error: null
    }
  },
  mounted() {
    this.loadInitialData();
    this.loadSearchHistory();
  },
  methods: {
    async loadInitialData() {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('/api/merchants/filter', {
          withCredentials: true
        });
        
        if (response.data.code === 200) {
          const merchants = response.data.data;
          const validMerchants = merchants.map(merchant => ({
            ...merchant,
            coverImageUrl: merchant.coverImageUrl ? `http://localhost:8080${merchant.coverImageUrl}` : 'https://via.placeholder.com/300x200?text=暂无图片',
            images: merchant.images ? merchant.images.split(',').map(img => `http://localhost:8080${img}`) : [],
            averageCost: merchant.averageCost || 0,
            rating: merchant.rating || 0,
            businessHours: merchant.businessHours || '暂无营业时间信息',
            phone: merchant.phone || '暂无联系电话',
            description: merchant.description || '暂无商家描述',
            minPrice: merchant.minPrice || 0,
            maxPrice: merchant.maxPrice || 0
            // 删除重复的 images 赋值
          }));

          if (validMerchants.length === 0) {
            this.error = '暂无商家数据';
          } else {
            this.merchants = validMerchants;
            this.filteredMerchants = validMerchants;
          }
        } else {
          this.error = response.data.message || '获取商家列表失败';
        }
      } catch (error) {
        console.error('获取商家列表失败:', error.response?.data || error.message);
        this.error = '获取商家列表失败，请稍后重试';
      } finally {
        this.isLoading = false;
      }
    },

    async applyFiltersAndSort() {
      try {
        // 构建查询参数
        const params = {};
        
        if (this.searchKeyword) {
          params.keyword = this.searchKeyword;
          params.userId = this.$store.state.userId; // 需要从store中获取userId
        }
        
        if (this.filters.rating.min || this.filters.rating.max) {
          params.minRating = this.filters.rating.min;
          params.maxRating = this.filters.rating.max;
        }
        
        if (this.filters.price.min || this.filters.price.max) {
          params.minPrice = this.filters.price.min;
          params.maxPrice = this.filters.price.max;
        }
        
        if (this.filters.averageCost.min || this.filters.averageCost.max) {
          params.minAverageCost = this.filters.averageCost.min;
          params.maxAverageCost = this.filters.averageCost.max;
        }
        
        params.sortBy = this.sortBy;
        
        // 发送请求
        const response = await axios.get('/api/merchants/search', { params });
        if (response.data.code === 200) {
          this.filteredMerchants = response.data.data;
        } else {
          console.error('筛选商家失败:', response.data.message);
        }
      } catch (error) {
        console.error('筛选商家失败:', error);
      }
    },
    handleSearch() {
      if (this.searchKeyword.trim()) {
        this.saveSearchHistory(this.searchKeyword);
      }
      this.applyFiltersAndSort();
    },
    saveSearchHistory(keyword) {
      if (!this.searchHistory.includes(keyword)) {
        this.searchHistory.unshift(keyword);
        if (this.searchHistory.length > 10) {  // 将 5 改为 10
          this.searchHistory.pop();
        }
        localStorage.setItem('searchHistory', JSON.stringify(this.searchHistory));
      }
    },
    loadSearchHistory() {
      const history = localStorage.getItem('searchHistory');
      if (history) {
        this.searchHistory = JSON.parse(history);
      }
    },
    useHistorySearch(keyword) {
      this.searchKeyword = keyword;
      this.handleSearch();
    },
    toggleFilter(type) {
      this.filters[type].isOpen = !this.filters[type].isOpen;
    },
    // 添加字符串相似度计算方法
    getSimilarity(str1, str2) {
      const len1 = str1.length;
      const len2 = str2.length;
      const maxLen = Math.max(len1, len2);
      let sameCount = 0;
      
      for (let i = 0; i < maxLen; i++) {
        if (str1[i] === str2[i]) {
          sameCount++;
        }
      }
      
      return sameCount / maxLen;
    },

    // 添加编辑距离计算方法
    getEditDistance(str1, str2) {
      const m = str1.length;
      const n = str2.length;
      const dp = Array.from(Array(m + 1), () => Array(n + 1).fill(0));

      for (let i = 0; i <= m; i++) dp[i][0] = i;
      for (let j = 0; j <= n; j++) dp[0][j] = j;

      for (let i = 1; i <= m; i++) {
        for (let j = 1; j <= n; j++) {
          if (str1[i - 1] === str2[j - 1]) {
            dp[i][j] = dp[i - 1][j - 1];
          } else {
            dp[i][j] = Math.min(
              dp[i - 1][j - 1] + 1,
              dp[i - 1][j] + 1,
              dp[i][j - 1] + 1
            );
          }
        }
      }
      return dp[m][n];
    },

    // 添加分词匹配方法
    getWordMatch(fullText, keyword) {
      const words = fullText.split(/[,\s，、]/);
      return words.some(word => {
        const distance = this.getEditDistance(word.toLowerCase(), keyword);
        return distance <= 1;
      });
    },

    applyFiltersAndSort() {
      let result = this.merchants;

      // 搜索过滤
      if (this.searchKeyword) {
        const keyword = this.searchKeyword.toLowerCase();
        result = result.filter(m => {
          // 精确匹配
          const exactMatch = m.name.toLowerCase().includes(keyword) ||
                           m.category.toLowerCase().includes(keyword);
          
          // 分词模糊匹配
          const nameMatch = this.getWordMatch(m.name, keyword);
          const categoryMatch = this.getWordMatch(m.category, keyword);
          
          return exactMatch || nameMatch || categoryMatch;
        });
      }

      // 应用筛选条件
      result = result.filter(merchant => {
        const ratingMatch = (!this.filters.rating.min || merchant.rating >= this.filters.rating.min) &&
                          (!this.filters.rating.max || merchant.rating <= this.filters.rating.max);
        const priceMatch = (!this.filters.price.min || merchant.price >= this.filters.price.min) &&
                         (!this.filters.price.max || merchant.price <= this.filters.price.max);
        const costMatch = (!this.filters.averageCost.min || merchant.averageCost >= this.filters.averageCost.min) &&
                        (!this.filters.averageCost.max || merchant.averageCost <= this.filters.averageCost.max);
        return ratingMatch && priceMatch && costMatch;
      });

      // 排序
      switch (this.sortBy) {
        case 'rating':
          result.sort((a, b) => {
            if (b.rating !== a.rating) {
              return b.rating - a.rating;
            }
            return a.averageCost - b.averageCost;
          });
          break;
        case 'averageCost':
          result.sort((a, b) => {
            if (a.averageCost !== b.averageCost) {
              return a.averageCost - b.averageCost;
            }
            return b.rating - a.rating;
          });
          break;
        default:
          result.sort((a, b) => {
            const scoreA = (a.rating * 20) * 0.7 + (1000/a.price) * 0.15 + (1000/ a.averageCost) * 0.15;
            const scoreB = (b.rating * 20) * 0.7 + (1000/ b.price) * 0.15 + (1000/ b.averageCost) * 0.15;
            return scoreB - scoreA;
          });
          break;
      }

      this.filteredMerchants = result;
    },
    viewMerchantDetails(merchantId) {
      this.$router.push(`/merchant/${merchantId}`);
    },
    goBack() {
      this.$router.replace('/').then(() => {
        window.location.reload();
      });
    },
    resetSearch() {
      this.searchKeyword = '';
      this.loadInitialData();
    },
    handleImageError(e) {
      // 图片加载失败时使用占位图
      if (!e.target.src.includes('placeholder')) {
        e.target.src = 'https://via.placeholder.com/300x200?text=商家图片';
      }
    },
  },
  watch: {
    filters: {
      deep: true,
      handler() {
        this.applyFiltersAndSort();
      }
    },
    sortBy() {
      this.applyFiltersAndSort();
    }
  }
}
</script>

<style scoped>
.explore-page {
  padding: 20px;
  height: 100vh;
  overflow-y: auto;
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

.search-section {
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  gap: 10px;
}

.search-box input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.search-button {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-button:hover {
  background-color: #45a049;
}

.search-history {
  margin-top: 10px;
}

.history-item {
  display: inline-block;
  margin: 5px;
  padding: 5px 10px;
  background: #f0f0f0;
  border-radius: 15px;
  cursor: pointer;
}

.filter-sort-section {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.filter-panel {
  width: 300px;
  position: relative;
}

.filter-group {
  margin-bottom: 10px;
  position: relative;
}

.filter-toggle {
  width: 100%;
  padding: 10px;
  text-align: left;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.filter-content {
  padding: 15px;
  border: 1px solid #ddd;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  gap: 10px;
  width: 100%;
  min-height: 60px;
  margin-top: 5px;
  margin-bottom: 20px; /* 合并之前的margin-bottom设置 */
}

.filter-group:last-child {
  margin-bottom: 0;
}

.filter-content {
  padding: 15px;
  border: 1px solid #ddd;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  gap: 10px;
  width: 100%;
  min-height: 60px;
  margin-top: 5px;
}

.filter-content input {
  flex: 1;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  min-width: 120px;
  height: 36px;
}

.filter-content input:last-child {
  margin-right: 0;
}

.filter-toggle:hover {
  background-color: #f5f5f5;
}

.merchants-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.merchant-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.merchant-image {
  height: 200px;
  overflow: hidden;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.merchant-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-info {
  padding: 15px;
}

.merchant-info h3 {
  margin: 0 0 10px 0;
}

.rating, .average-cost {
  color: #666;
  margin-top: 5px;
}

.sort-panel select {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  font-size: 14px;
  min-width: 120px;
  height: 38px; /* 与筛选按钮保持一致的高度 */
  color: #333;
  outline: none;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.sort-panel select:hover {
  border-color: #4CAF50;
}

.sort-panel select:focus {
  border-color: #4CAF50;
  box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.1);
}

.search-result-header {
  margin: 15px 0;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.return-button {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 15px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  color: #666;
  transition: all 0.3s;
}

.return-button:hover {
  background-color: #e8e8e8;
  color: #333;
}

.return-button span {
  font-size: 18px;
}
</style>
