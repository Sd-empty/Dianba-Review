<template>
  <div class="home-container">
    <!-- 导航栏 -->
    <Navbar 
      :isLoggedIn="isLoggedIn" 
      :username="username" 
      @logout="logout"
    />

    <!-- 主体内容 -->
    <div class="main-content">
      <!-- 搜索栏 -->
      <SearchBar 
        :categories="categories"
        @search="searchMerchants"
        @filter="filterByCategory"
        @sort="sortMerchants"
      />

      <!-- 商家列表 -->
      <div class="merchants-grid">
        <MerchantCard 
          v-for="merchant in displayedMerchants" 
          :key="merchant.id" 
          :merchant="merchant"
          @view-details="viewMerchantDetails"
        />
      </div>

      <!-- 装饰元素 -->
      <DecorationBubbles />
    </div>

    <!-- 页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import axios from 'axios';
import Navbar from '../components/Navbar.vue';
import SearchBar from '../components/SearchBar.vue';
import MerchantCard from '../components/MerchantCard.vue';
import DecorationBubbles from '../components/DecorationBubbles.vue';
import AppFooter from '../components/Footer.vue';

export default {
  name: 'Home',
  components: {
    Navbar,
    SearchBar,
    MerchantCard,
    DecorationBubbles,
    AppFooter
  },
  data() {
    return {
      merchants: [],
      displayedMerchants: [],
      searchQuery: '',
      selectedCategory: '',
      sortOption: 'rating',
      categories: [],
      username: '',
      isLoggedIn: false
    }
  },
  mounted() {
    this.checkLoginStatus();
    this.fetchMerchants();
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token');
      if (token) {
        this.isLoggedIn = true;
        // 从localStorage获取用户名，或者从token解析
        this.username = localStorage.getItem('rememberedUser') || '用户';
      } else {
        this.isLoggedIn = false;
      }
    },
    logout() {
      localStorage.removeItem('token');
      this.isLoggedIn = false;
      this.$router.push('/login');
    },
    async fetchMerchants() {
      try {
        const response = await axios.get('/api/merchants');
        this.merchants = response.data;
        this.displayedMerchants = [...this.merchants];
        
        // 提取所有分类
        const allCategories = new Set(this.merchants.map(m => m.category));
        this.categories = [...allCategories];
      } catch (error) {
        console.error('获取商家列表失败:', error);
      }
    },
    searchMerchants(query) {
      this.searchQuery = query;
      if (!this.searchQuery.trim()) {
        this.displayedMerchants = [...this.merchants];
      } else {
        const searchText = this.searchQuery.toLowerCase();
        this.displayedMerchants = this.merchants.filter(merchant => 
          merchant.name.toLowerCase().includes(searchText) || 
          merchant.category.toLowerCase().includes(searchText) ||
          merchant.address.toLowerCase().includes(searchText)
        );
      }
      this.applyFilters();
    },
    filterByCategory(category) {
      this.selectedCategory = category;
      this.applyFilters();
    },
    applyFilters() {
      let filtered = [...this.merchants];
      
      // 应用搜索过滤
      if (this.searchQuery.trim()) {
        const searchText = this.searchQuery.toLowerCase();
        filtered = filtered.filter(merchant => 
          merchant.name.toLowerCase().includes(searchText) || 
          merchant.category.toLowerCase().includes(searchText) ||
          merchant.address.toLowerCase().includes(searchText)
        );
      }
      
      // 应用分类过滤
      if (this.selectedCategory) {
        filtered = filtered.filter(
          merchant => merchant.category === this.selectedCategory
        );
      }
      
      this.displayedMerchants = filtered;
      this.sortMerchants(this.sortOption);
    },
    sortMerchants(option) {
      this.sortOption = option || this.sortOption;
      
      switch(this.sortOption) {
        case 'rating':
          this.displayedMerchants.sort((a, b) => b.rating - a.rating);
          break;
        case 'price-asc':
          this.displayedMerchants.sort((a, b) => a.price - b.price);
          break;
        case 'price-desc':
          this.displayedMerchants.sort((a, b) => b.price - a.price);
          break;
      }
    },
    viewMerchantDetails(id) {
      this.$router.push(`/merchant/${id}`);
    }
  }
}
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  width: 100%;
  background-color: #f8f9fa;
  position: relative;
  overflow-x: hidden;
}

.main-content {
  flex: 1;
  padding: 30px 5%;
  position: relative;
}

.merchants-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .merchants-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
}

@media (max-width: 480px) {
  .merchants-grid {
    grid-template-columns: 1fr;
  }
}
</style>