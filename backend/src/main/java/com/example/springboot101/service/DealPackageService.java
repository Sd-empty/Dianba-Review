package com.example.springboot101.service;

import com.example.springboot101.entity.DealPackage;
import com.example.springboot101.repository.DealPackageRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 套餐管理服务实现
 * <p>
 * 处理套餐销量更新等核心业务
 * </p>
 *
 * @author YourName
 */
@Service
public class DealPackageService {

    @Autowired
    private DealPackageRepository dealPackageRepository;
    // 根据id查询套餐
    public DealPackage findById(Long id) {
        return dealPackageRepository.findById(id).orElse(null);
    }

    /**
     * 更新套餐销量
     * @param packageId 套餐ID
     * @param increment 增量值（通常为1）
     */
    @Transactional
    public void increaseSales(Long packageId, Integer increment) {
        dealPackageRepository.increaseSales(packageId, increment);
    }

    /**
     * 获取实时销量
     * @param packageId 套餐ID
     * @return 当前销量数值
     */
    public Integer getSales(Long packageId) {
        return dealPackageRepository.findById(packageId)
                .map(DealPackage::getSales)
                .orElse(0);
    }
    
    /**
     * 获取商家的所有团购套餐
     * @param merchantId 商家ID
     * @return 该商家的所有套餐列表
     */
    public List<DealPackage> getDealPackagesByMerchantId(Long merchantId) {
        return dealPackageRepository.findByMerchantId(merchantId);
    }
}