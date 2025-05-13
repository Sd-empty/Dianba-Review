package com.example.springboot101.repository;

import com.example.springboot101.entity.DealPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DealPackageRepository extends JpaRepository<DealPackage, Long> {

    /**
     * 增加套餐销量
     * @param packageId 套餐ID
     * @param increment 增量值（通常为1）
     */
    @Modifying
    @Query("UPDATE DealPackage d SET d.sales = d.sales + ?2 WHERE d.id = ?1")
    void increaseSales(Long packageId, Integer increment);

    boolean existsByTitleAndMerchantId(String title, Long merchantId);
    
    /**
     * 根据商家ID查询所有套餐
     * @param merchantId 商家ID
     * @return 该商家的所有套餐列表
     */
    List<DealPackage> findByMerchantId(Long merchantId);
}