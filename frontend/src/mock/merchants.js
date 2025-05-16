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