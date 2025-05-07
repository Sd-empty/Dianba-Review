// ApplicabilityValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.DealPackage;
import org.springframework.stereotype.Component;
//import com.example.springboot101.entity.Order;
//import com.example.springboot101.repository.DealPackageRepository;

import java.math.BigDecimal;
@Component  // 关键：必须添加 @Component
public class ApplicabilityValidator implements CouponValidator {
    @Override
    public void validate(Coupon coupon, DealPackage dealPackage, BigDecimal originalAmount) {
        // 直接使用 dealPackage 参数
        if (coupon.getApplicableMerchant() != null
                && !coupon.getApplicableMerchant().equals(dealPackage.getMerchantId())) {
            throw new IllegalArgumentException("不适用该商户");
        }

        if (coupon.getApplicableCategory() != null
                && !coupon.getApplicableCategory().equals(dealPackage.getCategory())) {
            throw new IllegalArgumentException("不适用该品类");
        }
    }
}