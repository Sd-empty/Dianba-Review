package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.service.MerchantService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
public class MerchantServiceImpl implements MerchantService {
    @Autowired
    private MerchantRepository merchantRepository;

    @Override
    public List<Merchant> getAllMerchants() {
        return merchantRepository.findAll();
    }

    @Override
    public Merchant getMerchantById(Long id) {
        return merchantRepository.findById(id)
                .orElse(null);
    }

    @Override
    public List<Merchant> searchMerchants(String keyword, String sortBy) {
        List<Merchant> merchants = keyword == null || keyword.trim().isEmpty() 
            ? merchantRepository.findAll()
            : merchantRepository.findByNameContainingOrCategoryContaining(keyword);

        switch (sortBy) {
            case "rating":
                merchants.sort((a, b) -> b.getRating().compareTo(a.getRating()));
                break;
            case "averageCost":
                merchants.sort(Comparator.comparing(Merchant::getAverageCost));
                break;
            default:
                merchants.sort((a, b) -> {
                    double scoreA = (a.getRating() * 20) * 0.7 + (1000/a.getPrice()) * 0.15 + (1000/a.getAverageCost()) * 0.15;
                    double scoreB = (b.getRating() * 20) * 0.7 + (1000/b.getPrice()) * 0.15 + (1000/b.getAverageCost()) * 0.15;
                    return Double.compare(scoreB, scoreA);
                });
        }
        return merchants;
    }

    @Override
    public void saveSearchHistory(String keyword, Long userId) {
        // TODO: 实现搜索历史保存逻辑
    }

    @Override
    public List<Merchant> filterMerchants(Double minRating, Double maxRating,
                                        Double minPrice, Double maxPrice,
                                        Double minAverageCost, Double maxAverageCost) {
        List<Merchant> merchants = merchantRepository.findAll();
        
        return merchants.stream()
            .filter(m -> (minRating == null || m.getRating() >= minRating) &&
                        (maxRating == null || m.getRating() <= maxRating) &&
                        (minPrice == null || m.getPrice() >= minPrice) &&
                        (maxPrice == null || m.getPrice() <= maxPrice) &&
                        (minAverageCost == null || m.getAverageCost() >= minAverageCost) &&
                        (maxAverageCost == null || m.getAverageCost() <= maxAverageCost))
            .collect(Collectors.toList());
    }
}

