package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.entity.SearchHistory;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.repository.SearchHistoryRepository;
import com.example.springboot101.repository.UserRepository;
import com.example.springboot101.service.MerchantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

public class MerchantServiceImplTest {

    @InjectMocks
    private MerchantServiceImpl merchantService;  // The service you want to test

    @Mock
    private MerchantRepository merchantRepository;  // Mock the repository dependencies

    @Mock
    private SearchHistoryRepository searchHistoryRepository;  // Mock search history repository

    @Mock
    private UserRepository userRepository;  // Mock user repository

    private User testUser;
    private Merchant testMerchant;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);  // Initialize the mocks
        testUser = new User("testuser", "password");
        testUser.setId(1L);  // Set a user ID

        testMerchant = new Merchant();
        testMerchant.setId(1L);
        testMerchant.setName("Test Hotpot");
        testMerchant.setCategory("Hotpot");
    }

    @Test
    public void testSearchMerchants() {
        // Mock the behavior of merchantRepository
        List<Merchant> merchantList = new ArrayList<>();
        merchantList.add(testMerchant);

        when(merchantRepository.findByNameContainingOrCategoryContaining("Hotpot"))
                .thenReturn(merchantList);  // Simulate a search result

        // Call the method to test
        List<Merchant> result = merchantService.searchMerchants("Hotpot");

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
}

