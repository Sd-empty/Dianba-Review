// ApplicabilityValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.DealPackage;
import com.example.springboot101.entity.Order;
import com.example.springboot101.repository.DealPackageRepository;

public class ApplicabilityValidator implements CouponValidator {
    private final DealPackageRepository dealPackageRepo;

    public ApplicabilityValidator(DealPackageRepository dealPackageRepo) {
        this.dealPackageRepo = dealPackageRepo;
    }

    @Override
    public void validate(Coupon coupon, Order order) {
        DealPackage dealPackage = dealPackageRepo.findById(order.getDealPackageId()).orElseThrow();

        // 校验适用门店
        if (coupon.getApplicableMerchant() != null &&
                !coupon.getApplicableMerchant().equals(dealPackage.getMerchantId())) {
            throw new IllegalArgumentException("不适用该商户");
        }

        // 校验适用品类
        if (coupon.getApplicableCategory() != null &&
                !coupon.getApplicableCategory().equals(dealPackage.getCategory())) {
            throw new IllegalArgumentException("不适用该品类");
        }
    }
}