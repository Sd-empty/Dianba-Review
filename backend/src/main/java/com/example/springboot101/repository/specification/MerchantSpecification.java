package com.example.springboot101.repository.specification;

import com.example.springboot101.entity.Merchant;
import org.springframework.data.jpa.domain.Specification;

public class MerchantSpecification {

    // 根据评分生成查询条件
    public static Specification<Merchant> ratingGreaterThanEqual(Double minRating) {
        return (root, query, builder) -> {
            if (minRating != null) {
                return builder.greaterThanOrEqualTo(root.get("rating"), minRating);
            }
            return null;
        };
    }

    public static Specification<Merchant> ratingLessThanEqual(Double maxRating) {
        return (root, query, builder) -> {
            if (maxRating != null) {
                return builder.lessThanOrEqualTo(root.get("rating"), maxRating);
            }
            return null;
        };
    }

    // 根据价格生成查询条件
    public static Specification<Merchant> priceGreaterThanEqual(Double minPrice) {
        return (root, query, builder) -> {
            if (minPrice != null) {
                return builder.greaterThanOrEqualTo(root.get("price"), minPrice);
            }
            return null;
        };
    }

    public static Specification<Merchant> priceLessThanEqual(Double maxPrice) {
        return (root, query, builder) -> {
            if (maxPrice != null) {
                return builder.lessThanOrEqualTo(root.get("price"), maxPrice);
            }
            return null;
        };
    }

    // 根据人均消费生成查询条件
    public static Specification<Merchant> averageCostGreaterThanEqual(Double minAverageCost) {
        return (root, query, builder) -> {
            if (minAverageCost != null) {
                return builder.greaterThanOrEqualTo(root.get("averageCost"), minAverageCost);
            }
            return null;
        };
    }

    public static Specification<Merchant> averageCostLessThanEqual(Double maxAverageCost) {
        return (root, query, builder) -> {
            if (maxAverageCost != null) {
                return builder.lessThanOrEqualTo(root.get("averageCost"), maxAverageCost);
            }
            return null;
        };
    }
}

