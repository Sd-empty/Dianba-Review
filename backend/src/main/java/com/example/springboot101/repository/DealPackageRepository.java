package com.example.springboot101.repository;

import com.example.springboot101.entity.DealPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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
}