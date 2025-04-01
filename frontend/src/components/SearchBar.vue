<template>
  <div class="search-container">
    <div class="search-box">
      <input 
        type="text" 
        v-model="searchText" 
        placeholder="搜索商家、美食..." 
        @keyup.enter="search"
      />
      <button @click="search" class="search-button">
        🔍
      </button>
    </div>
    <div class="filter-options">
      <select v-model="selectedCategory" @change="filter">
        <option value="">全部分类</option>
        <option v-for="category in categories" :key="category" :value="category">
          {{ category }}
        </option>
      </select>
      <select v-model="sortOption" @change="sort">
        <option value="rating">评分最高</option>
        <option value="price-asc">价格从低到高</option>
        <option value="price-desc">价格从高到低</option>
      </select>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SearchBar',
  props: {
    categories: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      searchText: '',
      selectedCategory: '',
      sortOption: 'rating'
    }
  },
  methods: {
    search() {
      this.$emit('search', this.searchText);
    },
    filter() {
      this.$emit('filter', this.selectedCategory);
    },
    sort() {
      this.$emit('sort', this.sortOption);
    }
  }
}
</script>

<style scoped>
.search-container {
  margin-bottom: 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.search-box {
  display: flex;
  width: 100%;
  max-width: 600px;
  margin-bottom: 15px;
}

.search-box input {
  flex: 1;
  padding: 12px 20px;
  border: 2px solid #ddd;
  border-radius: 30px 0 0 30px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
}

.search-box input:focus {
  border-color: #6a11cb;
}

.search-button {
  padding: 12px 20px;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  border: none;
  border-radius: 0 30px 30px 0;
  cursor: pointer;
  font-size: 16px;
}

.filter-options {
  display: flex;
  gap: 15px;
  margin-top: 10px;
}

.filter-options select {
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 20px;
  background-color: white;
  outline: none;
  cursor: pointer;
}

@media (max-width: 480px) {
  .filter-options {
    flex-direction: column;
    width: 100%;
  }
}
</style>