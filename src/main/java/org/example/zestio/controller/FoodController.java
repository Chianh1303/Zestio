package org.example.zestio.controller;


import org.example.zestio.model.FoodLibrary;
import org.example.zestio.repository.DailyLogRepository;
import org.example.zestio.repository.FoodLibraryRepository;
import org.example.zestio.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "http://localhost:5174")
@RequestMapping("/api/food")
public class FoodController {

    private final FoodService foodService;

    @Autowired
    private DailyLogRepository dailyLogRepo;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    // API tìm kiếm món ăn: /api/food/search?name=pho
    @GetMapping("/search")
    public List<FoodLibrary> search(@RequestParam String name) {
        return foodService.searchFood(name);
    }

    // API lấy chi tiết 1 món theo ID: /api/food/1
    @GetMapping("/{id}")
    public FoodLibrary getById(@PathVariable Long id) {
        return foodService.getFoodById(id);
    }
    @GetMapping("/suggestions/{remaining}")
    public List<FoodLibrary> suggestFoods(@PathVariable Double remaining) {
        return foodService.getSuggestions(remaining);
    }
    @GetMapping("/weekly/{userId}")
    public List<Map<String, Object>> getWeeklyStats(@PathVariable Long userId) {
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        List<Object[]> results = dailyLogRepo.getWeeklyCalories(userId, sevenDaysAgo);

        return results.stream().map(result -> {
            Map<String, Object> map = new HashMap<>();
            map.put("date", result[0].toString());
            map.put("calories", result[1]);
            return map;
        }).collect(Collectors.toList());
    }
}
