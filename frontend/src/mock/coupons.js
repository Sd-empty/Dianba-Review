export const myCoupons = [
  {
    id: 1,
    title: "新人KFC9折券",
    description: "满10元可用、整单9折券",
    type: "DISCOUNT",
    discountValue: 0.9,
    minAmount: 10,
    maxDiscount: null,
    applicableCategory: null,
    applicableMerchant: "KFC南区店",
    expiryDate: "2023-12-31T23:59:59",
    status: "UNUSED"
  },
  {
    id: 2,
    title: "新人奶茶免单券",
    description: "无门槛免单券、最高抵扣15元",
    type: "FIXED_PRICE",
    fixedPrice: 0,
    minAmount: 0,
    maxDiscount: 15,
    applicableCategory: "奶茶",
    applicableMerchant: null,
    expiryDate: "2023-12-31T23:59:59",
    status: "UNUSED"
  }
]

export const newUserCoupons = [
  {
    id: 1,
    title: "新人KFC9折券",
    description: "满10元可用、整单9折券、仅限KFC南区店使用、领取后7天内有效",
    type: "DISCOUNT",
    discountValue: 0.9,
    minAmount: 10,
    maxDiscount: null,
    applicableCategory: null,
    applicableMerchant: "KFC南区店"
  },
  {
    id: 2,
    title: "新人奶茶免单券",
    description: "无门槛免单券、最高抵扣15元、适用品类：奶茶、领取后7天内有效",
    type: "FIXED_PRICE",
    fixedPrice: 0,
    minAmount: 0,
    maxDiscount: 15,
    applicableCategory: "奶茶",
    applicableMerchant: null
  },
  {
    id: 3,
    title: "新人100元优惠券",
    description: "满200减100元券、全品类通用、领取后1天内有效",
    type: "FIXED_AMOUNT",
    discountAmount: 100,
    minAmount: 200,
    maxDiscount: null,
    applicableCategory: null,
    applicableMerchant: null
  }
]