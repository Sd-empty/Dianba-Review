export const merchants = [
  {
    id: 1,
    name: '新发现（五角场万达店）',
    category: '中餐',
    rating: 4.8,
    price: 98,
    minPrice: 68,
    maxPrice: 188,
    averageCost: 120,
    address: '上海市杨浦区五角场万达广场1号',
    phone: '010-12345678',
    businessHours: '10:00-22:00',
    coverImageUrl: new URL('@/assets/huoguo1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/huoguo1.jpg', import.meta.url).href,
      new URL('@/assets/huoguo2.jpg', import.meta.url).href,
      new URL('@/assets/huoguo3.jpg', import.meta.url).href
    ],
    // 添加团购套餐数据
    dealPackages: [
      {
        id: 1,
        title: '家庭小聚三人餐',
        price: 199,
        description: '适合3-4人分享的精选套餐，荤素搭配，营养均衡',
        content: ['招牌红烧肉', '清蒸鲈鱼', '干锅花菜', '上汤娃娃菜', '米饭3份', '饮料3份'],
        sales: 0,
        merchantId: 1
      },
      {
        id: 2,
        title: '招牌甄选三人餐',
        price: 209,
        description: '招牌菜品精选套餐，尝遍本店特色美食',
        content: ['招牌东坡肉', '清蒸大闸蟹', '麻婆豆腐', '时令蔬菜', '米饭3份', '甜点3份'],
        sales: 0,
        merchantId: 1
      }
    ]
  },
  {
    id: 2,
    name: '喜茶（五角场万达店）',
    category: '奶茶',
    rating: 4.5,
    price: 35,
    minPrice: 28,
    maxPrice: 58,
    averageCost: 45,
    address: '上海市杨浦区五角场万达广场2号',
    phone: '010-87654321',
    businessHours: '08:00-21:00',
    coverImageUrl: new URL('@/assets/xingbake1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/xingbake1.jpg', import.meta.url).href,
      new URL('@/assets/xingbake2.jpg', import.meta.url).href,
      new URL('@/assets/xingbake3.jpg', import.meta.url).href
    ],
    // 添加团购套餐数据
    dealPackages: [
      {
        id: 4,
        title: '时令白芭乐2选1',
        price: 19,
        description: '精选时令白芭乐，清爽解腻',
        content: ['白芭乐多多', '白芭乐满满', '2选1'],
        sales: 0,
        merchantId: 2
      }
    ]
  },
  {
    id: 3,
    name: '茶百道（五角场中心店）',
    category: '奶茶',
    rating: 4.4,
    price: 20,
    minPrice: 12,
    maxPrice: 35,
    averageCost: 25,
    address: '上海市杨浦区五角场苏宁易购2号',
    phone: '010-34567890',
    businessHours: '09:00-22:00',
    coverImageUrl: new URL('@/assets/chabaidao1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/chabaidao1.jpg', import.meta.url).href,
      new URL('@/assets/chabaidao2.jpg', import.meta.url).href,
      new URL('@/assets/chabaidao3.jpg', import.meta.url).href
    ],
    // 添加团购套餐数据
    dealPackages: [
      {
        id: 3,
        title: '葡萄系列3选1',
        price: 11,
        description: '精选葡萄系列饮品，清凉解暑',
        content: ['葡萄啵啵', '葡萄冰茶', '葡萄奶盖', '3选1'],
        sales: 0,
        merchantId: 3
      }
    ]
  },
  {
    id: 4,
    name: '寿司之家',
    category: '日料',
    rating: 4.8,
    price: 128,
    minPrice: 88,
    maxPrice: 268,
    averageCost: 150,
    address: '北京市朝阳区三里屯路19号',
    phone: '010-98765432',
    businessHours: '11:00-21:30',
    coverImageUrl: new URL('@/assets/shousi1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/shousi1.jpg', import.meta.url).href,
      new URL('@/assets/shousi2.jpg', import.meta.url).href,
      new URL('@/assets/shousi3.jpg', import.meta.url).href
    ]
  },
  {
    id: 5,
    name: '老北京炸鸡',
    category: '炸鸡',
    rating: 3.9,
    price: 28,
    minPrice: 15,
    maxPrice: 45,
    averageCost: 35,
    address: '北京市西城区西单北大街123号',
    phone: '010-23456789',
    businessHours: '10:30-22:00',
    coverImageUrl: new URL('@/assets/zhaji1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/zhaji1.jpg', import.meta.url).href,
      new URL('@/assets/zhaji2.jpg', import.meta.url).href,
      new URL('@/assets/zhaji3.jpg', import.meta.url).href
    ]
  },
  
  {
    id: 6,
    name: '粤式茶餐厅',
    category: '粤菜',
    rating: 5.0,
    price: 168,
    minPrice: 88,
    maxPrice: 298,
    averageCost: 200,
    address: '北京市朝阳区东三环中路1号',
    phone: '010-55667788',
    businessHours: '10:00-22:00',
    coverImageUrl: new URL('@/assets/chacantin1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/chacantin1.jpg', import.meta.url).href,
      new URL('@/assets/chacantin2.jpg', import.meta.url).href,
      new URL('@/assets/chacantin3.jpg', import.meta.url).href
    ]
  },
  {
    id: 7,
    name: '巴蜀风味馆',
    category: '川菜',
    rating: 4.3,
    price: 78,
    minPrice: 45,
    maxPrice: 158,
    averageCost: 90,
    address: '北京市海淀区中关村南大街5号',
    phone: '010-66778899',
    businessHours: '11:00-22:30',
    coverImageUrl: new URL('@/assets/chuancai1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/chuancai1.jpg', import.meta.url).href,
      new URL('@/assets/chuancai2.jpg', import.meta.url).href,
      new URL('@/assets/chuancai3.jpg', import.meta.url).href
    ]
  },
  {
    id: 8,
    name: '米其林星级料理',
    category: '法餐',
    rating: 5.0,
    price: 888,
    minPrice: 588,
    maxPrice: 1588,
    averageCost: 1000,
    address: '北京市朝阳区新光天地1层',
    phone: '010-99887766',
    businessHours: '11:30-14:30, 17:30-22:00',
    coverImageUrl: new URL('@/assets/miqilin1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/miqilin1.jpg', import.meta.url).href,
      new URL('@/assets/miqilin2.jpg', import.meta.url).href,
      new URL('@/assets/miqilin3.jpg', import.meta.url).href
    ]
  },
  {
    id: 9,
    name: '平民小馆',
    category: '家常菜',
    rating: 3.8,
    price: 25,
    minPrice: 15,
    maxPrice: 45,
    averageCost: 30,
    address: '北京市西城区德外大街15号',
    phone: '010-33445566',
    businessHours: '10:30-21:00',
    coverImageUrl: new URL('@/assets/pingmincantin1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/pingmincantin1.jpg', import.meta.url).href,
      new URL('@/assets/pingmincantin2.jpg', import.meta.url).href,
      new URL('@/assets/pingmincantin3.jpg', import.meta.url).href
    ]
  },
  {
    id: 10,
    name: '深夜食堂',
    category: '日料',
    rating: 4.4,
    price: 155,
    minPrice: 88,
    maxPrice: 266,
    averageCost: 180,
    address: '北京市朝阳区工体北路11号',
    phone: '010-44556677',
    businessHours: '17:00-02:00',
    coverImageUrl: new URL('@/assets/shenyeshitang1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/shenyeshitang1.jpg', import.meta.url).href,
      new URL('@/assets/shenyeshitang2.jpg', import.meta.url).href,
      new URL('@/assets/shenyeshitang3.jpg', import.meta.url).href
    ]
  },
  {
    id: 11,
    name: '北京烤鸭店',
    category: '京菜',
    rating: 4.6,
    price: 298,
    minPrice: 198,
    maxPrice: 398,
    averageCost: 350,
    address: '北京市东城区王府井大街88号',
    phone: '010-11223344',
    businessHours: '11:00-21:30',
    coverImageUrl: new URL('@/assets/kaoya1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/kaoya1.jpg', import.meta.url).href,
      new URL('@/assets/kaoya2.jpg', import.meta.url).href,
      new URL('@/assets/kaoya3.jpg', import.meta.url).href
    ]
  },
  {
    id: 12,
    name: '江南小厨',
    category: '江浙菜',
    rating: 4.0,
    price: 108,
    minPrice: 68,
    maxPrice: 168,
    averageCost: 130,
    address: '北京市朝阳区双井富力城2层',
    phone: '010-22334455',
    businessHours: '10:30-21:00',
    coverImageUrl: new URL('@/assets/jiangnan1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/jiangnan1.jpg', import.meta.url).href,
      new URL('@/assets/jiangnan2.jpg', import.meta.url).href,
      new URL('@/assets/jiangnan3.jpg', import.meta.url).href
    ]
  },
  {
    id: 13,
    name: '韩式烤肉',
    category: '韩餐',
    rating: 4.5,
    price: 138,
    minPrice: 98,
    maxPrice: 198,
    averageCost: 160,
    address: '北京市朝阳区望京悠乐汇B1层',
    phone: '010-33445566',
    businessHours: '11:00-22:00',
    coverImageUrl: new URL('@/assets/hanshi1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/hanshi1.jpg', import.meta.url).href,
      new URL('@/assets/hanshi2.jpg', import.meta.url).href,
      new URL('@/assets/hanshi3.jpg', import.meta.url).href
    ]
  },
  {
    id: 14,
    name: '意大利面屋',
    category: '意餐',
    rating: 3.8,
    price: 88,
    minPrice: 58,
    maxPrice: 128,
    averageCost: 100,
    address: '北京市海淀区中关村创业大街12号',
    phone: '010-44556677',
    businessHours: '11:30-21:30',
    coverImageUrl: new URL('@/assets/yidali1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/yidali1.jpg', import.meta.url).href,
      new URL('@/assets/yidali2.jpg', import.meta.url).href,
      new URL('@/assets/yidali3.jpg', import.meta.url).href
    ]
  },
  {
    id: 15,
    name: '泰式料理',
    category: '泰餐',
    rating: 3.6,
    price: 128,
    minPrice: 88,
    maxPrice: 188,
    averageCost: 150,
    address: '北京市朝阳区三里屯太古里N1楼',
    phone: '010-55667788',
    businessHours: '11:00-22:00',
    coverImageUrl: new URL('@/assets/taishi1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/taishi1.jpg', import.meta.url).href,
      new URL('@/assets/taishi2.jpg', import.meta.url).href,
      new URL('@/assets/taishi3.jpg', import.meta.url).href
    ]
  },
  {
    id: 16,
    name: '老街包子',
    category: '早餐',
    rating: 3.5,
    price: 12,
    minPrice: 6,
    maxPrice: 20,
    averageCost: 15,
    address: '北京市西城区地安门外大街45号',
    phone: '010-66778899',
    businessHours: '06:30-14:00',
    coverImageUrl: new URL('@/assets/baozi1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/baozi1.jpg', import.meta.url).href,
      new URL('@/assets/baozi2.jpg', import.meta.url).href,
      new URL('@/assets/baozi3.jpg', import.meta.url).href
    ]
  },
  {
    id: 17,
    name: '越南河粉',
    category: '越南菜',
    rating: 3.4,
    price: 45,
    minPrice: 35,
    maxPrice: 68,
    averageCost: 55,
    address: '北京市朝阳区国贸商城B1层',
    phone: '010-77889900',
    businessHours: '10:00-21:30',
    coverImageUrl: new URL('@/assets/hefen1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/hefen1.jpg', import.meta.url).href,
      new URL('@/assets/hefen2.jpg', import.meta.url).href,
      new URL('@/assets/hefen3.jpg', import.meta.url).href
    ]
  },
  {
    id: 18,
    name: '蒙古烤肉',
    category: '蒙餐',
    rating: 4.3,
    price: 168,
    minPrice: 128,
    maxPrice: 238,
    averageCost: 190,
    address: '北京市海淀区五道口华清嘉园12号',
    phone: '010-88990011',
    businessHours: '11:00-22:30',
    coverImageUrl: new URL('@/assets/menggu1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/menggu1.jpg', import.meta.url).href,
      new URL('@/assets/menggu2.jpg', import.meta.url).href,
      new URL('@/assets/menggu3.jpg', import.meta.url).href
    ]
  },
  {
    id: 19,
    name: '云南过桥米线',
    category: '云南菜',
    rating: 3.3,
    price: 42,
    minPrice: 32,
    maxPrice: 68,
    averageCost: 50,
    address: '北京市海淀区中关村大街15号',
    phone: '010-99001122',
    businessHours: '10:00-21:00',
    coverImageUrl: new URL('@/assets/mixian1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/mixian1.jpg', import.meta.url).href,
      new URL('@/assets/mixian2.jpg', import.meta.url).href,
      new URL('@/assets/mixian3.jpg', import.meta.url).href
    ]
  },
  {
    id: 20,
    name: '新疆大盘鸡',
    category: '新疆菜',
    rating: 3.2,
    price: 32,
    minPrice: 28,
    maxPrice: 58,
    averageCost: 45,
    address: '北京市朝阳区望京西园四区5号楼',
    phone: '010-00112233',
    businessHours: '11:00-23:00',
    coverImageUrl: new URL('@/assets/dapanji1.jpg', import.meta.url).href,
    images: [
      new URL('@/assets/dapanji1.jpg', import.meta.url).href,
      new URL('@/assets/dapanji2.jpg', import.meta.url).href,
      new URL('@/assets/dapanji3.jpg', import.meta.url).href
    ]
  }
];

// 修改搜索功能
export const searchMerchants = (keyword = '') => {
  if (!keyword) return merchants;
  
  const searchKey = keyword.toLowerCase();
  return merchants.filter(merchant => {
    // 完整名称或分类的匹配
    const fullMatch = merchant.name.toLowerCase().includes(searchKey) ||
                     merchant.category.toLowerCase().includes(searchKey);
    
    // 关键词匹配（去掉商家名称中的修饰词，如"川味"）
    const nameWords = merchant.name.split(/[,\s，、]/);
    const keywordMatch = nameWords.some(word => {
      const distance = getEditDistance(word.toLowerCase(), searchKey);
      return distance <= 1; // 允许1个字符的差异
    });
    
    return fullMatch || keywordMatch;
  });
};

// 添加编辑距离计算辅助函数
function getEditDistance(str1, str2) {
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
}

// 模拟筛选功能
export const filterMerchants = (filters) => {
  return merchants.filter(merchant => {
    const ratingMatch = (!filters.rating.min || merchant.rating >= filters.rating.min) &&
                       (!filters.rating.max || merchant.rating <= filters.rating.max);
    const priceMatch = (!filters.price.min || merchant.maxPrice >= filters.price.min) &&
                      (!filters.price.max || merchant.minPrice <= filters.price.max);
    const costMatch = (!filters.averageCost.min || merchant.averageCost >= filters.averageCost.min) &&
                     (!filters.averageCost.max || merchant.averageCost <= filters.averageCost.max);
    return ratingMatch && priceMatch && costMatch;
  });
};

// 模拟排序功能
export const sortMerchants = (merchants, sortBy) => {
  const sortedMerchants = [...merchants];
  switch (sortBy) {
    case 'rating':
      return sortedMerchants.sort((a, b) => b.rating - a.rating);
    case 'price-asc':
      return sortedMerchants.sort((a, b) => a.price - b.price);
    case 'price-desc':
      return sortedMerchants.sort((a, b) => b.price - a.price);
    default:
      // 默认排序：评分、价格、人均消费三个维度平衡计算
      return sortedMerchants.sort((a, b) => {
        // 评分范围通常在1-5之间，乘以20使其范围在20-100之间
        // 价格和人均消费使用100/x将其映射到合理范围
        const scoreA = (a.rating * 20) * 0.7 + (100 / a.price) * 0.15 + (100 / a.averageCost) * 0.15;
        const scoreB = (b.rating * 20) * 0.7 + (100 / b.price) * 0.15 + (100 / b.averageCost) * 0.15;
        return scoreB - scoreA;
      });
  }
};

// 新增：优惠券类型枚举
export const CouponType = {
  CASH: 'CASH',                 // 减固定金额
  FIXED_PRICE: 'FIXED_PRICE',   // 减到固定金额
  DISCOUNT: 'DISCOUNT'          // 折扣券
};

// 新增：优惠券状态枚举
export const CouponStatus = {
  UNUSED: 'UNUSED',     // 未使用
  USED: 'USED',         // 已使用
  EXPIRED: 'EXPIRED'    // 已过期
};

// 新增：优惠券有效期类型枚举
export const ExpiryType = {
  DATE: 'DATE',     // 截止日期
  DAYS: 'DAYS',     // 领取后天数有效
  HOURS: 'HOURS',   // 领取后小时有效
  NONE: 'NONE'      // 无限期
};

// 新增：新人优惠券数据
export const newUserCoupons = [
  {
    id: 1,
    title: '新人KFC9折券',
    description: '满10元可用、整单9折券、仅限KFC南区店使用',
    type: CouponType.DISCOUNT,
    discount: 0.9,                  // 折扣率
    threshold: 10,                  // 使用门槛
    maxDiscount: null,              // 最大抵扣金额
    applicableCategory: null,       // 适用品类
    applicableMerchant: 'KFC南区店', // 适用店铺
    expiryType: ExpiryType.DAYS,    // 有效期类型
    expiryValue: 7,                 // 有效期值（7天）
    totalQuantity: 10000,           // 发放总量
    remainingQuantity: 10000,       // 剩余数量
    perUserLimit: 1                 // 每人限领
  },
  {
    id: 2,
    title: '新人奶茶免单券',
    description: '无门槛免单券、最高抵扣15元、适用品类：奶茶',
    type: CouponType.FIXED_PRICE,
    fixedPrice: 0,                  // 减到固定金额（0元）
    threshold: 0,                   // 无门槛
    maxDiscount: 15,                // 最大抵扣15元
    applicableCategory: '奶茶',      // 适用品类
    applicableMerchant: null,       // 不限店铺
    expiryType: ExpiryType.DAYS,    // 有效期类型
    expiryValue: 7,                 // 有效期值（7天）
    totalQuantity: 100,             // 发放总量
    remainingQuantity: 100,         // 剩余数量
    perUserLimit: 1                 // 每人限领
  },
  {
    id: 3,
    title: '新人100元优惠券',
    description: '满200减100元券、全品类通用',
    type: CouponType.CASH,
    amount: 100,                    // 减免金额
    threshold: 200,                 // 使用门槛
    maxDiscount: null,              // 最大抵扣金额
    applicableCategory: null,       // 不限品类
    applicableMerchant: null,       // 不限店铺
    expiryType: ExpiryType.DAYS,    // 有效期类型
    expiryValue: 1,                 // 有效期值（1天）
    totalQuantity: 1,               // 发放总量
    remainingQuantity: 1,           // 剩余数量
    perUserLimit: 1                 // 每人限领
  }
];

// 新增：订单状态枚举
export const OrderStatus = {
  PENDING: 'PENDING',   // 待支付
  PAID: 'PAID',         // 已支付
  USED: 'USED',         // 已使用
  REFUNDED: 'REFUNDED', // 已退款
  EXPIRED: 'EXPIRED'    // 已过期
};

// 新增：获取当前用户
export const getCurrentUser = () => {
  const userJson = localStorage.getItem('currentUser');
  if (!userJson) {
    // 如果没有用户，创建一个新用户
    const newUser = {
      id: Date.now(),
      username: '游客' + Math.floor(Math.random() * 10000),
      coupons: [],
      orders: [],
      isNewUser: true
    };
    localStorage.setItem('currentUser', JSON.stringify(newUser));
    return newUser;
  }
  return JSON.parse(userJson);
};

// 新增：保存当前用户
export const saveCurrentUser = (user) => {
  localStorage.setItem('currentUser', JSON.stringify(user));
};

// 新增：判断用户是否为新用户（未购买过团购套餐）
export const isNewUser = () => {
  const user = getCurrentUser();
  return user.orders.length === 0 || user.isNewUser === true;
};

// 新增：领取优惠券
export const claimCoupon = (couponId) => {
  const user = getCurrentUser();
  const coupon = newUserCoupons.find(c => c.id === couponId);
  
  if (!coupon) {
    return { success: false, message: '优惠券不存在' };
  }
  
  // 检查是否还有剩余数量
  if (coupon.remainingQuantity <= 0) {
    return { success: false, message: '优惠券已被领完' };
  }
  
  // 检查用户是否已领取过该券
  const userCouponCount = user.coupons.filter(c => c.couponId === couponId).length;
  if (userCouponCount >= coupon.perUserLimit) {
    return { success: false, message: `每位用户最多可领取${coupon.perUserLimit}张该优惠券` };
  }
  
  // 计算过期时间
  let expiryTime = null;
  const now = new Date();
  
  if (coupon.expiryType === ExpiryType.DATE) {
    expiryTime = new Date(coupon.expiryValue);
  } else if (coupon.expiryType === ExpiryType.DAYS) {
    expiryTime = new Date(now.getTime() + coupon.expiryValue * 24 * 60 * 60 * 1000);
  } else if (coupon.expiryType === ExpiryType.HOURS) {
    expiryTime = new Date(now.getTime() + coupon.expiryValue * 60 * 60 * 1000);
  }
  
  // 创建用户优惠券
  const userCoupon = {
    id: Date.now(),
    couponId: coupon.id,
    couponData: { ...coupon },  // 保存优惠券完整数据
    status: CouponStatus.UNUSED,
    claimTime: now.toISOString(),
    expiryTime: expiryTime ? expiryTime.toISOString() : null
  };
  
  // 添加到用户卡包
  user.coupons.push(userCoupon);
  
  // 更新优惠券剩余数量
  coupon.remainingQuantity--;
  
  // 保存用户数据
  saveCurrentUser(user);
  
  return { success: true, message: '领取成功', coupon: userCoupon };
};

// 新增：获取用户优惠券列表（按状态分类）
export const getUserCoupons = () => {
  const user = getCurrentUser();
  const now = new Date();
  
  // 更新优惠券状态（检查是否过期）
  user.coupons.forEach(coupon => {
    if (coupon.status === CouponStatus.UNUSED && coupon.expiryTime) {
      const expiryTime = new Date(coupon.expiryTime);
      if (expiryTime < now) {
        coupon.status = CouponStatus.EXPIRED;
      }
    }
  });
  
  // 保存更新后的用户数据
  saveCurrentUser(user);
  
  // 按状态分类
  return {
    unused: user.coupons.filter(c => c.status === CouponStatus.UNUSED),
    used: user.coupons.filter(c => c.status === CouponStatus.USED),
    expired: user.coupons.filter(c => c.status === CouponStatus.EXPIRED)
  };
};

// 新增：获取可用于特定订单的优惠券
export const getAvailableCouponsForOrder = (order) => {
  const { unused } = getUserCoupons();
  const merchant = merchants.find(m => m.id === order.merchantId);
  
  return unused.filter(coupon => {
    const couponData = coupon.couponData;
    
    // 检查使用门槛
    if (couponData.threshold > order.totalAmount) {
      return false;
    }
    
    // 检查适用品类
    if (couponData.applicableCategory && merchant.category !== couponData.applicableCategory) {
      return false;
    }
    
    // 检查适用店铺
    if (couponData.applicableMerchant && merchant.name !== couponData.applicableMerchant) {
      return false;
    }
    
    return true;
  });
};

// 新增：计算优惠券折扣金额
export const calculateCouponDiscount = (coupon, orderAmount) => {
  const couponData = coupon.couponData;
  
  if (couponData.type === CouponType.CASH) {
    // 减固定金额
    return couponData.amount;
  } else if (couponData.type === CouponType.FIXED_PRICE) {
    // 减到固定金额
    const discount = orderAmount - couponData.fixedPrice;
    // 如果有最大抵扣限制
    if (couponData.maxDiscount !== null && discount > couponData.maxDiscount) {
      return couponData.maxDiscount;
    }
    return Math.max(0, discount); // 确保不会出现负数
  } else if (couponData.type === CouponType.DISCOUNT) {
    // 折扣券
    const discount = orderAmount * (1 - couponData.discount);
    // 如果有最大抵扣限制
    if (couponData.maxDiscount !== null && discount > couponData.maxDiscount) {
      return couponData.maxDiscount;
    }
    return discount;
  }
  
  return 0;
};

// 新增：使用优惠券
export const useCoupon = (couponId, orderId) => {
  const user = getCurrentUser();
  
  // 查找优惠券
  const couponIndex = user.coupons.findIndex(c => c.id === couponId && c.status === CouponStatus.UNUSED);
  if (couponIndex === -1) {
    return { success: false, message: '优惠券不存在或已使用' };
  }
  
  // 查找订单
  const orderIndex = user.orders.findIndex(o => o.id === orderId);
  if (orderIndex === -1) {
    return { success: false, message: '订单不存在' };
  }
  
  // 更新优惠券状态
  user.coupons[couponIndex].status = CouponStatus.USED;
  user.coupons[couponIndex].usedTime = new Date().toISOString();
  user.coupons[couponIndex].orderId = orderId;
  
  // 更新订单信息
  const couponData = user.coupons[couponIndex].couponData;
  const discount = calculateCouponDiscount(user.coupons[couponIndex], user.orders[orderIndex].totalAmount);
  
  user.orders[orderIndex].couponId = couponId;
  user.orders[orderIndex].couponDiscount = discount;
  user.orders[orderIndex].finalAmount = user.orders[orderIndex].totalAmount - discount;
  
  // 保存用户数据
  saveCurrentUser(user);
  
  return { 
    success: true, 
    message: '优惠券使用成功', 
    discount,
    order: user.orders[orderIndex]
  };
};

// 新增：生成16位随机券码
export function generateVoucherCode() {
  const chars = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ';
  let code = '';
  for (let i = 0; i < 16; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

// 创建订单
export function createOrder(userId, packageId, couponId, finalAmount) {
  // 获取套餐信息
  const allPackages = [];
  merchants.forEach(merchant => {
    if (merchant.dealPackages) {
      allPackages.push(...merchant.dealPackages);
    }
  });
  
  const packageInfo = allPackages.find(p => p.id === packageId);
  if (!packageInfo) {
    throw new Error('套餐不存在');
  }
  
  // 获取商家信息
  const merchant = merchants.find(m => m.id === packageInfo.merchantId);
  if (!merchant) {
    throw new Error('商家不存在');
  }
  
  // 查找套餐
  let targetPackage = null;
  let targetMerchant = null;
  
  // 遍历所有商家查找套餐
  for (const merchant of merchants) {
    if (merchant.dealPackages) {
      const foundPackage = merchant.dealPackages.find(p => p.id === packageId);
      if (foundPackage) {
        targetPackage = foundPackage;
        targetMerchant = merchant;
        break;
      }
    }
  }
  
  if (!targetPackage) {
    throw new Error('套餐不存在');
  }
  
  // 增加销量
  targetPackage.sales += 1;

  // 创建订单对象
  const now = new Date();
  const order = {
    id: Date.now().toString(), // 使用时间戳作为订单ID
    userId,
    packageId,
    packageTitle: packageInfo.title,
    merchantId: merchant.id,
    merchantName: merchant.name,
    merchantAddress: merchant.address,
    originalAmount: packageInfo.price,
    couponId,
    finalAmount,
    status: OrderStatus.PAID,
    createTime: now.toISOString(),
    // 创建券码
    voucher: {
      code: generateVoucherCode(),
      expiryTime: new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000).toISOString() // 30天有效期
    }
  };
  
  // 保存订单到本地存储
  saveOrder(order);
  // 如果使用了优惠券，更新优惠券状态
  useCoupon(couponId, order.id);

  return order;
}

// 获取商家的团购套餐
export const getMerchantDealPackages = (merchantId) => {
  const merchant = merchants.find(m => m.id === merchantId);
  return merchant?.dealPackages || [];
};


// 保存订单到本地存储
function saveOrder(order) {
  // 获取现有订单
  const orders = getOrders();
  // 添加新订单
  orders.push(order);
  // 保存回本地存储
  localStorage.setItem('userOrders', JSON.stringify(orders));
}

// 获取用户所有订单
export function getOrders() {
  const ordersJson = localStorage.getItem('userOrders');
  return ordersJson ? JSON.parse(ordersJson) : [];
}

// 根据订单ID获取订单
export function getOrderById(orderId) {
  const orders = getOrders();
  return orders.find(order => order.id === orderId);
}


// 新增：获取用户订单列表
export const getUserOrders = () => {
  const user = getCurrentUser();
  return user.orders.sort((a, b) => new Date(b.createTime) - new Date(a.createTime));
};

// 新增：获取订单详情
export const getOrderDetail = (orderId) => {
  const user = getCurrentUser();
  return user.orders.find(order => order.id === orderId);
};

// 新增：获取套餐详情
export const getDealPackageDetail = (packageId) => {
  for (const merchant of merchants) {
    if (merchant.dealPackages) {
      const foundPackage = merchant.dealPackages.find(p => p.id === packageId);
      if (foundPackage) {
        return {
          ...foundPackage,
          merchantName: merchant.name,
          merchantId: merchant.id
        };
      }
    }
  }
  return null;
};

// 新增：获取最优优惠券
export const getBestCouponForPackage = (packageId) => {
  const packageDetail = getDealPackageDetail(packageId);
  if (!packageDetail) return null;
  
  const mockOrder = {
    merchantId: packageDetail.merchantId,
    totalAmount: packageDetail.price
  };
  
  const availableCoupons = getAvailableCouponsForOrder(mockOrder);
  if (availableCoupons.length === 0) return null;
  
  // 计算每张优惠券的折扣金额，选择折扣最大的
  return availableCoupons.reduce((best, current) => {
    const bestDiscount = calculateCouponDiscount(best, mockOrder.totalAmount);
    const currentDiscount = calculateCouponDiscount(current, mockOrder.totalAmount);
    return currentDiscount > bestDiscount ? current : best;
  }, availableCoupons[0]);
};
