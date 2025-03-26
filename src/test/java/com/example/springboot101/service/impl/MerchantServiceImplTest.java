package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.service.MerchantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MerchantServiceImplTest {

    @Mock
    private MerchantRepository merchantRepository; // 模拟商家仓库

    @InjectMocks
    private MerchantServiceImpl merchantService; // 测试目标商家服务实现

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this); // 初始化模拟对象
    }

    @Test
    public void testSearchMerchants() {
        // 准备测试数据
        Merchant merchant1 = new Merchant();
        merchant1.setName("火锅店");
        merchant1.setCategory("火锅");

        Merchant merchant2 = new Merchant();
        merchant2.setName("奶茶店");
        merchant2.setCategory("奶茶");

        List<Merchant> mockMerchants = Arrays.asList(merchant1, merchant2);

        // 模拟商家仓库返回数据
        when(merchantRepository.findByNameContainingOrCategoryContaining("火锅", "火锅")).thenReturn(mockMerchants);

        // 执行商家搜索
        List<Merchant> result = merchantService.searchMerchants("火锅");

        // 验证结果
        assertEquals(2, result.size(), "搜索结果应为2个商家");
        assertEquals("火锅店", result.get(0).getName(), "第一个商家名称应为火锅店");
        assertEquals("奶茶店", result.get(1).getName(), "第二个商家名称应为奶茶店");
    }

    @Test
    public void testSearchMerchantsNoResult() {
        // 模拟商家仓库返回空结果
        when(merchantRepository.findByNameContainingOrCategoryContaining("不存在的商家", "不存在的商家")).thenReturn(Arrays.asList());

        // 执行商家搜索
        List<Merchant> result = merchantService.searchMerchants("不存在的商家");

        // 验证结果
        assertEquals(0, result.size(), "搜索结果应为空");
    }
}
