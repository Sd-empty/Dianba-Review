package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.entity.SearchHistory;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.repository.SearchHistoryRepository;
import com.example.springboot101.repository.specification.MerchantSpecification;
import com.example.springboot101.repository.UserRepository;
import com.example.springboot101.service.MerchantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.*;
import org.springframework.data.jpa.domain.Specification;




public class MerchantServiceImplTest {

    @InjectMocks
    private MerchantServiceImpl merchantService;  // The service you want to test

    @Mock
    private MerchantRepository merchantRepository;  // Mock the repository dependencies

    @Mock
    private SearchHistoryRepository searchHistoryRepository;  // Mock search history repository

    @Mock
    private UserRepository userRepository;  // Mock user repository

    @Mock
    private Specification<Merchant> specification; // Mock the Specification

    private User testUser;
    private Merchant testMerchant_1;
    private Merchant testMerchant_2;
    private Merchant testMerchant_3;

    private Merchant merchant1;
    private Merchant merchant2;


    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);  // Initialize the mocks
        testUser = new User("testuser", "password");
        testUser.setId(1L);  // Set a user ID

        testMerchant_1 = new Merchant();
        testMerchant_1.setId(1L);
        testMerchant_1.setName("Test Hotpot");
        testMerchant_1.setCategory("Hotpot food");
        testMerchant_1.setRating(4.5);
        testMerchant_1.setAverageCost(100.0);

        testMerchant_2 = new Merchant();
        testMerchant_2.setId(1L);
        testMerchant_2.setName("Sushi Bar");
        testMerchant_2.setCategory("Japanese food");
        testMerchant_2.setRating(4.8);
        testMerchant_2.setAverageCost(150.0);

        testMerchant_3 = new Merchant();
        testMerchant_3.setId(1L);
        testMerchant_3.setName("Coffee Shop");
        testMerchant_3.setCategory("Coffee food");
        testMerchant_3.setRating(4.2);
        testMerchant_3.setAverageCost(50.0);

        // Prepare sample merchants for testing
        merchant1 = new Merchant();
        merchant1.setId(1L);
        merchant1.setName("Hotpot Restaurant");
        merchant1.setRating(4.5);
        merchant1.setPrice(30.0);
        merchant1.setAverageCost(25.0);

        merchant2 = new Merchant();
        merchant2.setId(2L);
        merchant2.setName("Milk Tea Shop");
        merchant2.setRating(4.0);
        merchant2.setPrice(15.0);
        merchant2.setAverageCost(10.0);
    }

    @Test
    public void testSearchMerchants() {
        // Mock the behavior of merchantRepository
        List<Merchant> merchantList = new ArrayList<>();
        merchantList.add(testMerchant_1);

        when(merchantRepository.findByNameContainingOrCategoryContaining("Hotpot"))
                .thenReturn(merchantList);  // Simulate a search result

        // Call the method to test
        List<Merchant> result = merchantService.searchMerchants("Hotpot","default");

        // Validate that the result contains the expected merchant
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Hotpot", result.get(0).getName());
    }

    @Test
    public void testSaveSearchHistory() {
        // Prepare the mock for userRepository to return a test user
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Prepare the mock behavior for search history
        List<SearchHistory> existingHistory = new ArrayList<>();
        when(searchHistoryRepository.findByUserIdOrderByTimestampDesc(1L)).thenReturn(existingHistory);

        // Call the method to save search history
        merchantService.saveSearchHistory("Hotpot", 1L);

        // Capture the SearchHistory object passed to the save method
        ArgumentCaptor<SearchHistory> captor = ArgumentCaptor.forClass(SearchHistory.class);
        verify(searchHistoryRepository, times(1)).save(captor.capture());

        // Verify that the correct SearchHistory object was saved
        SearchHistory savedHistory = captor.getValue();
        assertNotNull(savedHistory);
        assertEquals("Hotpot", savedHistory.getKeyword());
        assertEquals(testUser, savedHistory.getUser());
    }
    @Test
    //测试按照评分排序
    public void testSearchByRatingSort() {
        // 模拟数据库返回未排序的商家列表
        List<Merchant> merchantList = new ArrayList<>();
        merchantList.add(testMerchant_1);  // 评分 4.5
        merchantList.add(testMerchant_2);     // 评分 4.8
        merchantList.add(testMerchant_3);     // 评分 4.2

        when(merchantRepository.findByNameContainingOrCategoryContaining("food"))
                .thenReturn(merchantList);

        // 调用方法并指定按评分排序
        List<Merchant> result = merchantService.searchMerchants("food", "rating");

        // 验证排序顺序：评分从高到低
        assertEquals(4.8, result.get(0).getRating()); // 第一个商家应为 testMerchant_2（评分 4.8）
        assertEquals(4.5, result.get(1).getRating()); // 第二个商家应为 testMerchant_1
        assertEquals(4.2, result.get(2).getRating()); // 第三个商家应为 testMerchant_3
    }

    @Test
    //按照人均消费排序
    public void testSearchByAverageCostSort() {
        // 模拟数据库返回未排序的商家列表
        List<Merchant> merchantList = new ArrayList<>();
        merchantList.add(testMerchant_1);  // 人均 100
        merchantList.add(testMerchant_2);     // 人均 150
        merchantList.add(testMerchant_3);     // 人均 50

        when(merchantRepository.findByNameContainingOrCategoryContaining("food"))
                .thenReturn(merchantList);

        // 调用方法并指定按人均消费排序
        List<Merchant> result = merchantService.searchMerchants("food", "averagecost");

        // 验证排序顺序：人均从低到高
        assertEquals(50.0, result.get(0).getAverageCost()); // 第一个商家应为 testMerchant_3
        assertEquals(100.0, result.get(1).getAverageCost()); // 第二个商家应为 testMerchant_1
        assertEquals(150.0, result.get(2).getAverageCost()); // 第三个商家应为 testMerchant_2
    }
    @Test
    public void testSearchByDefaultSort() {
        // 模拟数据库返回未排序的商家列表
        List<Merchant> merchantList = new ArrayList<>();
        merchantList.add(testMerchant_1);  // 评分 4.5，人均 100 → 综合得分：4.5*0.7 + (1/100)*0.3 ≈ 3.15 + 0.003 = 3.153
        merchantList.add(testMerchant_2);     // 评分 4.8，人均 150 → 综合得分：4.8*0.7 + (1/150)*0.3 ≈ 3.36 + 0.002 = 3.362
        merchantList.add(testMerchant_3);     // 评分 4.2，人均 50  → 综合得分：4.2*0.7 + (1/50)*0.3 ≈ 2.94 + 0.006 = 2.946

        when(merchantRepository.findByNameContainingOrCategoryContaining("food"))
                .thenReturn(merchantList);

        // 调用方法并指定默认排序
        List<Merchant> result = merchantService.searchMerchants("food", "default");

        // 验证排序顺序：综合得分从高到低
        assertEquals("Sushi Bar", result.get(0).getName());    // merchant2 得分最高（3.362）
        assertEquals("Test Hotpot", result.get(1).getName());  // testMerchant 次之（3.153）
        assertEquals("Coffee Shop", result.get(2).getName());  // merchant3 得分最低（2.946）
    }

    @Test
    public void testFilterMerchantsByRating() {
        // Mock the repository to return a filtered list based on the rating
        when(merchantRepository.findAll(Mockito.any(Specification.class)))
                .thenReturn(Arrays.asList(merchant1));  // Simulate that only merchant1 matches the filter

        // Call the service method
        List<Merchant> filteredMerchants = merchantService.filterMerchants(4.0, null, null, null, null, null);

        // Assert the result
        assertNotNull(filteredMerchants);
        assertEquals(1, filteredMerchants.size());
        assertEquals("Hotpot Restaurant", filteredMerchants.get(0).getName());
    }

    @Test
    public void testFilterMerchantsByPriceRange() {
        // Mock the repository to return a filtered list based on price range
        when(merchantRepository.findAll(Mockito.any(Specification.class)))
                .thenReturn(Arrays.asList(merchant1, merchant2));  // Simulate that both merchants match the filter

        // Call the service method with a price range filter
        List<Merchant> filteredMerchants = merchantService.filterMerchants(null, null, 10.0, 30.0, null, null);

        // Assert the result
        assertNotNull(filteredMerchants);
        assertEquals(2, filteredMerchants.size());  // Both merchants fall within the price range
    }

    @Test
    public void testFilterMerchantsByAverageCost() {
        // Mock the repository to return a filtered list based on average cost
        when(merchantRepository.findAll(Mockito.any(Specification.class)))
                .thenReturn(Arrays.asList(merchant1));  // Simulate that only merchant1 matches the filter

        // Call the service method with an average cost filter
        List<Merchant> filteredMerchants = merchantService.filterMerchants(null, null, null, null, 20.0, 30.0);

        // Assert the result
        assertNotNull(filteredMerchants);
        assertEquals(1, filteredMerchants.size());
        assertEquals("Hotpot Restaurant", filteredMerchants.get(0).getName());
    }

    @Test
    public void testFilterMerchantsMultipleFilters() {
        // Mock the repository to return a filtered list based on multiple filters
        when(merchantRepository.findAll(Mockito.any(Specification.class)))
                .thenReturn(Arrays.asList(merchant2));  // Simulate that only merchant2 matches the combined filter

        // Call the service method with multiple filters (e.g., rating and price range)
        List<Merchant> filteredMerchants = merchantService.filterMerchants(4.0, null, 10.0, 20.0, null, null);

        // Assert the result
        assertNotNull(filteredMerchants);
        assertEquals(1, filteredMerchants.size());
        assertEquals("Milk Tea Shop", filteredMerchants.get(0).getName());
    }
}

