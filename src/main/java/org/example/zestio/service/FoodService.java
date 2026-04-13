package org.example.zestio.service;

import org.example.zestio.model.FoodLibrary;
import org.example.zestio.repository.FoodLibraryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FoodService {

    private final FoodLibraryRepository foodRepository;

    public FoodService(FoodLibraryRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<FoodLibrary> searchFood(String query) {
        return foodRepository.findByNameContainingIgnoreCase(query);
    }

    public FoodLibrary getFoodById(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn này!"));
    }
}