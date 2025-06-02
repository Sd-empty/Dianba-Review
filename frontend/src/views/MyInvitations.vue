<template>
  <div class="my-invitations-container">
    <!-- 添加返回按钮 -->
    <div class="action-buttons">
      <button @click="goBack" class="action-button secondary">返回首页</button>
    </div>
    
    <h2>我的邀请</h2>

    <div class="invitation-code-section">
      <h3>我的邀请码</h3>
      <p v-if="myInvitationCode" class="invitation-code">{{ myInvitationCode }}</p>
      <p v-else>加载中...</p>
      <button @click="copyInvitationCode" :disabled="!myInvitationCode">复制邀请码</button>
    </div>

    <div class="invitation-records-section">
      <h3>邀请记录</h3>
      <div v-if="invitationRecords.length > 0" class="records-list">
        <div v-for="record in invitationRecords" :key="record.id" class="record-card">
          <div class="record-header">
            <h4>邀请记录 #{{ record.id }}</h4>
            <!-- 移除状态显示，因为后端只返回有效记录 -->
            <span class="status valid">有效</span>
          </div>
          <div class="record-details">
            <div class="detail-item">
              <span class="label">被邀请用户：</span>
              <span class="value">{{ record.inviteeUsername || '未知用户' }} (ID: {{ record.inviteeId }})</span>
            </div>
            <div class="detail-item">
              <span class="label">订单ID：</span>
              <span class="value">{{ record.orderId }}</span>
            </div>
            <div class="detail-item">
              <span class="label">订单金额：</span>
              <span class="value">¥{{ record.orderAmount ? record.orderAmount.toFixed(2) : '0.00' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">下单时间：</span>
              <span class="value">{{ formatDate(record.orderTimestamp) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">邀请时间：</span>
              <span class="value">{{ formatDate(record.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="no-records">
        <p>暂无有效邀请记录</p>
      </div>
    </div>

    <div class="reward-coupons-section">
      <h3>我的奖励</h3>
      <ul v-if="rewardCoupons.length > 0">
        <li v-for="coupon in rewardCoupons" :key="coupon.id" class="coupon-card">
          <h4>{{ coupon.title }}</h4>
          <p>{{ coupon.description }}</p>
          
          <!-- 显示折扣信息 -->
          <p v-if="coupon.discountRate">折扣: {{ (coupon.discountRate * 100).toFixed(1) }}%</p>
          
          <!-- 修正字段名：fixedPrice 而不是 fixedAmount -->
          <p v-if="coupon.fixedPrice">固定价格: ¥{{ coupon.fixedPrice }}</p>
          
          <!-- 显示门槛 -->
          <p v-if="coupon.threshold">使用门槛: 满¥{{ coupon.threshold }}</p>
          
          <!-- 显示最大折扣 -->
          <p v-if="coupon.maxDiscount">最大折扣: ¥{{ coupon.maxDiscount }}</p>
          
          <!-- 修正字段名：expireTime 而不是 expiryTime -->
          <p>有效期至: {{ formatDate(coupon.expireTime) }}</p>
          
          <!-- 新增：显示领取时间 -->
          <p v-if="coupon.claimTime">领取时间: {{ formatDate(coupon.claimTime) }}</p>
          
          <!-- 新增：显示使用状态 -->
          <p class="coupon-status" :class="getStatusClass(coupon.status)">
            状态: {{ getStatusText(coupon.status) }}
          </p>
          
          <!-- 显示适用范围 -->
          <p v-if="coupon.applicableCategory">适用分类: {{ coupon.applicableCategory }}</p>
          <p v-if="coupon.applicableMerchant">适用商家: {{ coupon.applicableMerchant }}</p>
        </li>
      </ul>
      <p v-else>您还没有获得任何邀请奖励。</p>
    </div>
  </div>
</template>

<script>

import axios from 'axios';
export default {
  name: 'MyInvitations',
  data() {
    return {
      myInvitationCode: '',
      invitationRecords: [],
      rewardCoupons: [],
    };
  },
  methods: {
    async fetchMyInvitationCode() {
      try {
        const response = await axios.get('/api/invitations/my-code'); 
        this.myInvitationCode = response.data.code; // 改为 code
      } catch (error) {
        console.error('获取邀请码失败:', error.response?.data || error.message);
        this.$message.error('获取邀请码失败，请稍后再试');
      }
    },
    async fetchInvitationRecords() {
      try {
        const response = await axios.get('/api/invitations/my-records', {
          withCredentials: true
        });
        
        if (response.data.code === 200) {
          this.invitationRecords = response.data.data || [];
        } else {
          console.error('获取邀请记录失败:', response.data.message);
          this.$message.error(response.data.message || '获取邀请记录失败');
        }
      } catch (error) {
        console.error('获取邀请记录失败:', error);
        this.$message.error('获取邀请记录失败，请稍后再试');
      }
    },
    async fetchRewardCoupons() {
      try {
        const response = await axios.get('/api/invitations/my-rewards', {
          withCredentials: true
        });
        
        // 修改这里：正确获取数据
        if (response.data.code === 200) {
          this.rewardCoupons = response.data.data || [];
          console.log('获取到的邀请券:', this.rewardCoupons);
        } else {
          console.error('获取奖励券失败:', response.data.msg);
          if (this.$message) {
            this.$message.error(response.data.msg || '获取奖励券失败');
          }
        }
      } catch (error) {
        console.error('获取奖励券失败:', error);
        // 检查是否是认证问题
        if (error.response && error.response.status === 403) {
          if (this.$message) {
            this.$message.error('请先登录');
          }
          this.$router.push('/login');
        } else {
          if (this.$message) {
            this.$message.error('获取奖励券失败，请稍后再试');
          } else {
            alert('获取奖励券失败，请稍后再试');
          }
        }
      }
    },
    formatDate(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
    },
    copyInvitationCode() {
      if (this.myInvitationCode) {
        navigator.clipboard.writeText(this.myInvitationCode).then(() => {
          this.$message.success('邀请码已复制到剪贴板');
        }).catch(err => {
          console.error('复制邀请码失败:', err);
          this.$message.error('复制失败，请手动复制');
        });
      }
    },
    goBack() {
      this.$router.push('/');
    },
    
    // Move these methods inside the methods object
    getStatusText(status) {
      const statusMap = {
        'UNUSED': '未使用',
        'USED': '已使用',
        'EXPIRED': '已过期'
      };
      return statusMap[status] || status;
    },
    
    getStatusClass(status) {
      return {
        'status-unused': status === 'UNUSED',
        'status-used': status === 'USED',
        'status-expired': status === 'EXPIRED'
      };
    }
  },
  created() {
    this.fetchMyInvitationCode();
    this.fetchInvitationRecords();
    this.fetchRewardCoupons();
  }
}
</script>

<style scoped>
.my-invitations-container {
  padding: 20px;
  font-family: Arial, sans-serif;
}

.invitation-code-section,
.invitation-records-section,
.reward-coupons-section {
  margin-bottom: 30px;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
  background-color: #f9f9f9;
}

h2 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

h3 {
  color: #555;
  margin-bottom: 10px;
  border-bottom: 1px solid #ddd;
  padding-bottom: 5px;
}

.invitation-code {
  font-size: 1.5em;
  font-weight: bold;
  color: #007bff;
  padding: 10px;
  background-color: #e9ecef;
  border-radius: 4px;
  display: inline-block;
  margin-right: 10px;
}

button {
  padding: 8px 15px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

button:hover {
  background-color: #0056b3;
}

button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  padding: 8px 0;
  border-bottom: 1px dashed #eee;
}

li:last-child {
  border-bottom: none;
}

.coupon-card {
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 15px;
  margin-bottom: 10px;
}

.coupon-card h4 {
  margin-top: 0;
  color: #28a745;
}

p {
  margin: 5px 0;
  color: #666;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-card {
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.record-header h4 {
  margin: 0;
  color: #333;
  font-size: 16px;
}

.status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.status.valid {
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.status.invalid {
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

.record-details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-item .label {
  font-size: 12px;
  color: #666;
  margin-bottom: 2px;
}

.detail-item .value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.empty-message {
  text-align: center;
  color: #999;
  font-style: italic;
  padding: 20px;
}

@media (max-width: 768px) {
  .record-details {
    grid-template-columns: 1fr;
  }
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
  padding: 10px 0;
}

.action-button {
  padding: 10px 20px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.action-button.secondary {
  background: #fff;
  color: #666;
  border: 1px solid #ddd;
}

.action-button.secondary:hover {
  background: #f5f5f5;
  color: #333;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transform: translateY(-2px);
}
.coupon-status {
  font-weight: bold;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
}

.status-unused {
  background-color: #d4edda;
  color: #155724;
}

.status-used {
  background-color: #f8d7da;
  color: #721c24;
}

.status-expired {
  background-color: #e2e3e5;
  color: #6c757d;
}
</style>