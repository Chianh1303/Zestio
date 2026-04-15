package org.example.zestio.controller;


import org.example.zestio.model.FoodLibrary;
import org.example.zestio.service.FoodService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food")
public class FoodController {

    private final FoodService foodService;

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
}
