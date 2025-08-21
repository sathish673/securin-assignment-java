package com.securin.recipes.controller;

import com.securin.recipes.entity.Recipe;
import com.securin.recipes.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    // API 1: Get all recipes (paginated + sorted by rating desc)
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Page<Recipe> result = recipeService.getAllRecipes(page, limit);
        Map<String, Object> body = new HashMap<>();
        body.put("page", page);
        body.put("limit", limit);
        body.put("total", result.getTotalElements());
        body.put("data", result.getContent());
        return ResponseEntity.ok(body);
    }

    // API 2: Search with filters
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String cuisine,
            @RequestParam(name = "total_time", required = false) String totalTime,
            @RequestParam(required = false) String rating,
            @RequestParam(required = false) String calories
    ) {
        List<Recipe> data = recipeService.search(title, cuisine, totalTime, rating, calories);
        Map<String, Object> body = new HashMap<>();
        body.put("data", data);
        return ResponseEntity.ok(body);
    }
}
