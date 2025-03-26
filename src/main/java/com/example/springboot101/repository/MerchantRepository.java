package com.example.springboot101.repository;

import com.example.springboot101.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    // 根据商家名称或类别模糊查询商家
    List<Merchant> findByNameContainingOrCategoryContaining(String keyword, String categoryKeyword);
}
