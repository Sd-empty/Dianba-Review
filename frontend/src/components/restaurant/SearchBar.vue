<template>
  <div class="search-section">
    <div class="search-bar">
      <input 
        type="text" 
        v-model="keyword" 
        placeholder="搜索商家、菜品（如火锅、奶茶）" 
        @keyup.enter="search"
      />
      <button @click="search" class="search-btn">
        <i class="fas fa-search"></i> 搜索
      </button>
    </div>
    
    <!-- 搜索历史 -->
    <div v-if="history.length > 0" class="search-history">
      <span>搜索历史: </span>
      <span 
        v-for="(item, index) in history" 
        :key="index" 
        class="history-item"
        @click="useHistoryItem(item)"
      >
        {{ item }}
      </span>
      <span class="clear-history" @click="clearHistory">清除历史</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SearchBar',
  props: {
    searchKeyword: {
      type: String,
      default: ''
    },
    searchHistory: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      keyword: this.searchKeyword,
      history: this.searchHistory
    }
  },
  watch: {
    searchKeyword(newVal) {
      this.keyword = newVal;
    },
    searchHistory(newVal) {
      this.history = newVal;
    }
  },
  methods: {
    search() {
      this.$emit('search', this.keyword);
    },
    useHistoryItem(item) {
      this.keyword = item;
      this.$emit('use-history', item);
    },
    clearHistory() {
      this.$emit('clear-history');
    }
  }
}
</script>

<style scoped>
.search-section {
  margin-bottom: 20px;
}

.search-bar {
  display: flex;
  margin-bottom: 10px;
}

.search-bar input {
  flex: 1;
  padding: 12px 15px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  font-size: 16px;
}

.search-btn {
  padding: 12px 20px;
  background-color: #ff5a5f;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  font-size: 16px;
}

.search-history {
  font-size: 14px;
  color: #666;
}

.history-item {
  margin-right: 10px;
  cursor: pointer;
  color: #1890ff;
}

.clear-history {
  color: #ff5a5f;
  cursor: pointer;
  margin-left: 10px;
}
</style>