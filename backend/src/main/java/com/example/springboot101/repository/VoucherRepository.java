package com.example.springboot101.repository;

import com.example.springboot101.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, String> {

    /**
     * 根据订单ID查询关联券码
     * @param orderId 订单ID
     * @return 对应券码列表（正常情况应为单条记录）
     */
    List<Voucher> findByOrderId(Long orderId);

    /**
     * 生成唯一券码（需在Service层调用）（弃用，直接在server层本地生成）
     * @return 16位唯一数字字符串
     */
    @Query(nativeQuery = true, value = "SELECT LPAD(FLOOR(RAND() * 9999999999999999), 16, '0')")
    String generateUniqueCode();
}