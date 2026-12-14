package com.campus.health.controller;

import com.campus.health.common.PageResult;
import com.campus.health.common.Result;
import com.campus.health.entity.Ingredient;
import com.campus.health.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 食材接口：列表、详情、增删改
 */
@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public Result<PageResult<Ingredient>> page(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String category) {
        return Result.ok(ingredientService.page(current, size, keyword, category));
    }

    @GetMapping("/all")
    public Result<List<Ingredient>> all() {
        return Result.ok(ingredientService.list());
    }

    @GetMapping("/{id}")
    public Result<Ingredient> detail(@PathVariable Long id) {
        return Result.ok(ingredientService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Ingredient ingredient) {
        ingredientService.save(ingredient);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Ingredient ingredient) {
        ingredientService.updateById(ingredient);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ingredientService.deleteSafe(id);
        return Result.ok();
    }
}
