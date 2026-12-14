package com.campus.health.controller;

import com.campus.health.common.PageResult;
import com.campus.health.common.Result;
import com.campus.health.dto.RecipeDTO;
import com.campus.health.entity.Recipe;
import com.campus.health.entity.Tag;
import com.campus.health.mapper.TagMapper;
import com.campus.health.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 食谱接口：分页、详情、增删改、标签
 */
@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;
    private final TagMapper tagMapper;

    @GetMapping
    public Result<PageResult<Recipe>> page(@RequestParam(defaultValue = "1") long current,
                                           @RequestParam(defaultValue = "8") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String mealType) {
        return Result.ok(recipeService.page(current, size, keyword, mealType));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(recipeService.detail(id));
    }

    @PostMapping
    public Result<Long> save(@Valid @RequestBody RecipeDTO dto) {
        return Result.ok(recipeService.saveRecipe(dto));
    }

    @PutMapping
    public Result<Long> update(@Valid @RequestBody RecipeDTO dto) {
        return Result.ok(recipeService.saveRecipe(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recipeService.deleteRecipe(id);
        return Result.ok();
    }

    @GetMapping("/tags/all")
    public Result<List<Tag>> tags() {
        return Result.ok(tagMapper.selectList(null));
    }
}
