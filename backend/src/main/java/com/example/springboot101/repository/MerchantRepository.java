package com.example.springboot101.repository;

import com.example.springboot101.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long>, JpaSpecificationExecutor<Merchant> {

    // 自定义模糊查询，支持中文和其他字符的搜索，且不区分大小写
    @Query("SELECT m FROM Merchant m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Merchant> findByNameContainingOrCategoryContaining(String keyword);

    Merchant findByName(String name);
}
