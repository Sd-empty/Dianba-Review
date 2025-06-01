<template>
  <div class="my-invitations-container">
    <h1 class="page-title">我的邀请</h1>

    <div class="invitation-section">
      <h2>我的邀请码</h2>
      <div v-if="invitationCode" class="invitation-code-display">
        <p>您的专属邀请码：<strong>{{ invitationCode }}</strong></p>
        <button @click="copyCode">复制邀请码</button>
      </div>
      <p v-else-if="loadingCode">正在加载邀请码...</p>
      <p v-else>无法加载邀请码。</p>
    </div>

    <div class="invitation-section">
      <h2>邀请记录</h2>
      <div v-if="loadingRecords">
        <p>正在加载邀请记录...</p>
      </div>
      <div v-else-if="invitationRecords.length > 0">
        <table>
          <thead>
            <tr>
              <th>被邀请用户</th>
              <th>订单时间</th>
              <th>订单金额</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="record in invitationRecords" :key="record.inviteeId + '-' + record.orderTimestamp"> <!-- 更可靠的key -->
              <td>{{ record.inviteeUsername }}</td>
              <td>{{ formatDate(record.orderTimestamp) }}</td>
              <td>¥{{ record.orderAmount ? record.orderAmount.toFixed(2) : '0.00' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else>您还没有成功的邀请记录。</p>
    </div>

    <div class="invitation-section">
      <h2>奖励券明细</h2>
       <div v-if="loadingRewards">
        <p>正在加载奖励券...</p>
      </div>
      <div v-else-if="rewardCoupons.length > 0">
        <ul>
          <li v-for="coupon in rewardCoupons" :key="coupon.id">
            <p><strong>{{ coupon.name }}</strong></p>
            <p v-if="coupon.description">{{ coupon.description }}</p>
            <p>金额：¥{{ coupon.discountAmount ? coupon.discountAmount.toFixed(2) : (coupon.value ? coupon.value.toFixed(2) : 'N/A') }}</p> <!-- 尝试兼容不同金额字段 -->
            <p>类型：{{ coupon.type }}</p>
            <p>发放时间：{{ formatDate(coupon.issuedAt || coupon.issueDate) }}</p> <!-- 兼容不同日期字段 -->
            <p>有效期至：{{ formatDate(coupon.expiresAt || coupon.expiryDate) }}</p> <!-- 兼容不同日期字段 -->
          </li>
        </ul>
      </div>
      <p v-else>您还没有获得奖励券。</p>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'MyInvitations',
  data() {
    return {
      invitationCode: '',
      invitationRecords: [],
      rewardCoupons: [],
      userId: null,
      loadingCode: false,
      loadingRecords: false,
      loadingRewards: false,
    };
  },
  async created() {
    // 不再需要从localStorage获取userId来调用fetchInvitationCode
    // const userInfo = JSON.parse(localStorage.getItem('userInfo'));
    // if (userInfo && userInfo.id) {
    //   this.userId = userInfo.id;
    // } else {
    //   console.error('无法获取用户ID，请确保用户已登录且用户信息已存储。');
    //   // this.$message.error('无法获取用户信息，请重新登录。');
    //   // this.$router.push('/login');
    //   return;
    // }

    // 直接调用，依赖HTTP头中的认证信息
    this.fetchInvitationCode();
    this.fetchInvitationRecords();
    this.fetchRewardCoupons();
  },
  methods: {
    async fetchInvitationCode() {
      this.loadingCode = true;
      try {
        // 调用新的后端接口，不再需要userId
        const response = await axios.get('/api/invitations/my-code', {
          // headers: { Authorization: `Bearer ${localStorage.getItem('token')}` } // 确保token在main.js中已全局配置
          withCredentials: true // 如果是cookie认证
        });
        this.invitationCode = response.data.code;
      } catch (error) {
        console.error('获取邀请码失败:', error.response ? error.response.data : error.message);
        // this.$message.error('获取邀请码失败，请稍后再试');
      } finally {
        this.loadingCode = false;
      }
    },
    // fetchInvitationRecords 和 fetchRewardCoupons 方法保持不变，它们本来就应该依赖认证头
    async fetchInvitationRecords() {
      this.loadingRecords = true;
      try {
        const response = await axios.get('/api/invitations/my-records', {
          withCredentials: true
        });
        this.invitationRecords = response.data;
      } catch (error) {
        console.error('获取邀请记录失败:', error.response ? error.response.data : error.message);
        // this.$message.error('获取邀请记录失败，请稍后再试');
      } finally {
        this.loadingRecords = false;
      }
    },
    async fetchRewardCoupons() {
      this.loadingRewards = true;
      try {
        const response = await axios.get('/api/invitations/my-rewards', {
          withCredentials: true
        });
        this.rewardCoupons = response.data;
      } catch (error) {
        console.error('获取奖励券失败:', error.response ? error.response.data : error.message);
        // this.$message.error('获取奖励券失败，请稍后再试');
      } finally {
        this.loadingRewards = false;
      }
    },
    copyCode() {
      if (!this.invitationCode) return;
      navigator.clipboard.writeText(this.invitationCode).then(() => {
        alert('邀请码已复制到剪贴板！');
        // this.$message.success('邀请码已复制!');
      }).catch(err => {
        console.error('复制邀请码失败:', err);
        alert('复制失败，请手动复制。');
        // this.$message.error('复制失败，请手动复制。');
      });
    },
    formatDate(timestamp) {
      if (!timestamp) return 'N/A';
      try {
        return new Date(timestamp).toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit'
        });
      } catch (e) {
        return '日期无效';
      }
    }
  }
};
</script>

<style scoped>
.my-invitations-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
  font-family: Arial, sans-serif;
}

.page-title {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.invitation-section {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.invitation-section h2 {
  color: #555;
  margin-top: 0;
  margin-bottom: 15px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.invitation-code-display {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.invitation-code-display p {
  margin: 0;
  font-size: 1.1em;
}

.invitation-code-display strong {
  color: #007bff;
  font-size: 1.2em;
}

.invitation-code-display button {
  padding: 8px 15px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.invitation-code-display button:hover {
  background-color: #0056b3;
}

table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 10px;
}

thead {
  background-color: #e9ecef;
}

th, td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

tr:hover {
  background-color: #f1f1f1;
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  background-color: #fff;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 5px;
  margin-bottom: 10px;
}

li p {
  margin: 5px 0;
}
</style>