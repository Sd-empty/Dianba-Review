<template>
  <div class="review-item">
    <div class="review-header">
      <span class="review-user">{{ review.username }}</span>
      <span class="review-time">{{ formatTime(review.createTime) }}</span>
    </div>
    <div class="review-content">{{ review.content }}</div>
    <div class="review-actions">
      <button v-if="currentUser" @click="$emit('reply', review.id)" class="reply-btn">回复</button>
    </div>
    
    <!-- 回复输入框 -->
    <div v-if="replyBoxId === review.id && currentUser" class="reply-box">
      <textarea 
        v-model="replyContent" 
        placeholder="回复内容..." 
        rows="2"
        class="reply-textarea"
      ></textarea>
      <div class="reply-actions">
        <button @click="submitReply" :disabled="replyContent.trim().length < 2" class="submit-reply-btn">发布回复</button>
        <button @click="$emit('cancel-reply')" class="cancel-reply-btn">取消</button>
      </div>
    </div>
    
    <!-- 子评论 -->
    <div class="review-children" v-if="review.children && review.children.length">
      <ReviewItem
        v-for="child in review.children"
        :key="child.id"
        :review="child"
        :currentUser="currentUser"
        :replyBoxId="replyBoxId"
        @reply="$emit('reply', $event)"
        @submit-reply="$emit('submit-reply', $event)"
        @cancel-reply="$emit('cancel-reply')"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'ReviewItem',
  props: {
    review: {
      type: Object,
      required: true
    },
    currentUser: {
      type: Object,
      default: null
    },
    replyBoxId: {
      type: [Number, String],
      default: null
    }
  },
  data() {
    return {
      replyContent: ''
    }
  },
  methods: {
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleString('zh-CN')
    },
    submitReply() {
      this.$emit('submit-reply', {
        parentId: this.review.id,
        replyToUserId: this.review.userId,
        content: this.replyContent
      })
      this.replyContent = ''
    }
  }
}
</script>

<style scoped>
.review-item {
  border-bottom: 1px solid #eee;
  padding: 15px 0;
  margin-bottom: 10px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.review-user {
  font-weight: bold;
  color: #333;
  font-size: 14px;
}

.review-time {
  color: #999;
  font-size: 12px;
}

.review-content {
  margin-bottom: 10px;
  line-height: 1.5;
  color: #333;
}

.review-actions {
  margin-bottom: 10px;
}

.reply-btn {
  background: none;
  border: none;
  color: #2575fc;
  cursor: pointer;
  font-size: 13px;
  padding: 0;
}

.reply-btn:hover {
  text-decoration: underline;
}

.reply-box {
  background: #f8f9fa;
  padding: 10px;
  border-radius: 6px;
  margin-bottom: 10px;
}

.reply-textarea {
  width: 100%;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 8px;
  resize: vertical;
  font-family: inherit;
  margin-bottom: 8px;
}

.reply-actions {
  display: flex;
  gap: 8px;
}

.submit-reply-btn {
  background: #2575fc;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.submit-reply-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.cancel-reply-btn {
  background: #6c757d;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.review-children {
  margin-left: 30px;
  border-left: 2px solid #f0f0f0;
  padding-left: 15px;
  margin-top: 10px;
}
</style>