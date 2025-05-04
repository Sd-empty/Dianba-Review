// Mock服务 - 用于前端开发测试
const mockData = {
  // 用户认证相关
  auth: {
    token: 'mock-jwt-token-for-testing',
    user: {
      id: 1,
      username: 'testuser',
      avatar: 'https://via.placeholder.com/150'
    }
  },
  
  // 商户相关
  merchants: [
    {
      id: 1,
      name: '测试商户1',
      description: '这是一个测试商户',
      address: '测试地址1',
      phone: '13800138001',
      rating: 4.5,
      averageCost: 88,
      category: '中餐',
      imageUrl: 'https://via.placeholder.com/300x200'
    },
    {
      id: 2,
      name: '测试商户2',
      description: '这是另一个测试商户',
      address: '测试地址2',
      phone: '13800138002',
      rating: 4.2,
      averageCost: 120,
      category: '西餐',
      imageUrl: 'https://via.placeholder.com/300x200'
    }
  ],
  
  // 团购套餐相关
  dealPackages: [
    {
      id: 1,
      merchantId: 1,
      title: '双人套餐A',
      price: 99.9,
      originalPrice: 198,
      description: '包含两份主食、四个小菜、两份饮料',
      sales: 256,
      imageUrl: 'https://via.placeholder.com/300x200'
    },
    {
      id: 2,
      merchantId: 1,
      title: '四人家庭套餐',
      price: 199.9,
      originalPrice: 298,
      description: '包含四份主食、八个小菜、四份饮料',
      sales: 128,
      imageUrl: 'https://via.placeholder.com/300x200'
    }
  ],
  
  // 订单相关
  orders: [
    {
      id: 1,
      userId: 1,
      packageId: 1,
      merchantId: 1,
      packageTitle: '双人套餐A',
      packagePrice: 99.9,
      merchantName: '测试商户1',
      packageDescription: '包含两份主食、四个小菜、两份饮料',
      couponDiscount: 20,
      actualAmount: 79.9,
      status: 'PAID',
      createTime: '2023-05-15T14:30:00'
    }
  ],
  
  // 券码相关
  vouchers: [
    {
      id: 1,
      orderId: 1,
      code: '1234567890123456',
      qrCodeUrl: 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=1234567890123456',
      expiryDate: '2023-12-31T23:59:59'
    }
  ],
  
  // 优惠券相关
  coupons: {
    newUserCoupons: [
      {
        id: 1,
        type: 'DISCOUNT',
        title: '新人KFC9折券',
        description: '满10元可用、整单9折券',
        discount: 0.9,
        minAmount: 10,
        maxDiscount: null,
        applicableCategory: null,
        applicableMerchant: 'KFC南区店',
        expiryType: 'DAYS',
        expiryValue: 7,
        totalQuantity: 10000,
        remainingQuantity: 9950
      },
      {
        id: 2,
        type: 'FIXED_PRICE',
        title: '新人奶茶免单券',
        description: '无门槛免单券',
        fixedPrice: 0,
        minAmount: 0,
        maxDiscount: 15,
        applicableCategory: '奶茶',
        applicableMerchant: null,
        expiryType: 'DAYS',
        expiryValue: 7,
        totalQuantity: 100,
        remainingQuantity: 85
      },
      {
        id: 3,
        type: 'CASH',
        title: '新人100元优惠券',
        description: '满200减100元券',
        amount: 100,
        minAmount: 200,
        maxDiscount: null,
        applicableCategory: null,
        applicableMerchant: null,
        expiryType: 'DAYS',
        expiryValue: 1,
        totalQuantity: 1,
        remainingQuantity: 1
      }
    ],
    userCoupons: [
      {
        id: 101,
        couponId: 1,
        userId: 1,
        status: 'UNUSED',
        claimTime: '2023-05-10T10:00:00',
        expiryTime: '2023-05-17T10:00:00'
      }
    ]
  }
};

// 模拟API请求延迟
const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms));

// 模拟API响应
const mockResponse = async (path, params = {}, method = 'GET') => {
  // 模拟网络延迟
  await delay(300);
  
  // 根据请求路径返回不同的模拟数据
  if (path === '/api/auth/login') {
    return { 
      status: 200, 
      data: mockData.auth.token 
    };
  }
  
  if (path === '/api/merchants') {
    return { 
      status: 200, 
      data: mockData.merchants 
    };
  }
  
  if (path.match(/\/api\/merchants\/\d+/)) {
    const id = parseInt(path.split('/').pop());
    const merchant = mockData.merchants.find(m => m.id === id);
    return { 
      status: merchant ? 200 : 404, 
      data: merchant || { message: '商户不存在' } 
    };
  }
  
  if (path.match(/\/api\/merchants\/\d+\/packages/)) {
    const merchantId = parseInt(path.split('/')[3]);
    const packages = mockData.dealPackages.filter(p => p.merchantId === merchantId);
    return { 
      status: 200, 
      data: packages 
    };
  }
  
  if (path.match(/\/api\/packages\/\d+/)) {
    const id = parseInt(path.split('/').pop());
    const dealPackage = mockData.dealPackages.find(p => p.id === id);
    return { 
      status: dealPackage ? 200 : 404, 
      data: dealPackage || { message: '套餐不存在' } 
    };
  }
  
  if (path === '/api/orders' && method === 'POST') {
    // 模拟创建订单
    const newOrder = {
      id: mockData.orders.length + 1,
      userId: 1,
      packageId: params.packageId,
      merchantId: params.merchantId,
      packageTitle: mockData.dealPackages.find(p => p.id === params.packageId)?.title || '未知套餐',
      packagePrice: mockData.dealPackages.find(p => p.id === params.packageId)?.price || 0,
      merchantName: mockData.merchants.find(m => m.id === params.merchantId)?.name || '未知商户',
      packageDescription: mockData.dealPackages.find(p => p.id === params.packageId)?.description || '',
      couponDiscount: params.couponId ? 20 : 0,
      actualAmount: (mockData.dealPackages.find(p => p.id === params.packageId)?.price || 0) - (params.couponId ? 20 : 0),
      status: 'PAID',
      createTime: new Date().toISOString()
    };
    
    // 生成券码
    const newVoucher = {
      id: mockData.vouchers.length + 1,
      orderId: newOrder.id,
      code: Math.floor(1000000000000000 + Math.random() * 9000000000000000).toString(),
      qrCodeUrl: `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${Math.floor(1000000000000000 + Math.random() * 9000000000000000)}`,
      expiryDate: new Date(new Date().setFullYear(new Date().getFullYear() + 1)).toISOString()
    };
    
    mockData.orders.push(newOrder);
    mockData.vouchers.push(newVoucher);
    
    return { 
      status: 200, 
      data: { orderId: newOrder.id } 
    };
  }
  
  if (path.match(/\/api\/orders\/\d+/)) {
    const id = parseInt(path.split('/').pop());
    const order = mockData.orders.find(o => o.id === id);
    return { 
      status: order ? 200 : 404, 
      data: order || { message: '订单不存在' } 
    };
  }
  
  if (path === '/api/orders/my') {
    return { 
      status: 200, 
      data: mockData.orders.filter(o => o.userId === 1) 
    };
  }
  
  if (path.match(/\/vouchers\/\d+/)) {
    const orderId = parseInt(path.split('/').pop());
    const voucher = mockData.vouchers.find(v => v.orderId === orderId);
    return { 
      status: voucher ? 200 : 404, 
      data: voucher || { message: '券码不存在' } 
    };
  }
  
  if (path === '/coupons/claim' && method === 'POST') {
    const couponType = params.type;
    const newUserCoupon = {
      id: 100 + mockData.coupons.userCoupons.length + 1,
      couponId: couponType === 'DISCOUNT' ? 1 : (couponType === 'FIXED_PRICE' ? 2 : 3),
      userId: 1,
      status: 'UNUSED',
      claimTime: new Date().toISOString(),
      expiryTime: new Date(new Date().setDate(new Date().getDate() + 7)).toISOString()
    };
    
    mockData.coupons.userCoupons.push(newUserCoupon);
    
    return { 
      status: 200, 
      data: { message: '领取成功' } 
    };
  }
  
  if (path === '/coupons/my') {
    const userCoupons = mockData.coupons.userCoupons.filter(uc => uc.userId === 1);
    const couponsWithDetails = userCoupons.map(uc => {
      const couponTemplate = mockData.coupons.newUserCoupons.find(c => c.id === uc.couponId);
      return {
        ...uc,
        ...couponTemplate
      };
    });
    
    return { 
      status: 200, 
      data: couponsWithDetails 
    };
  }
  
  // 默认返回404
  return { 
    status: 404, 
    data: { message: '接口不存在' } 
  };
};

export default mockResponse;