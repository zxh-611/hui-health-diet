package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.health.common.BizException;
import com.campus.health.common.PageResult;
import com.campus.health.entity.Ingredient;
import com.campus.health.entity.RecipeIngredient;
import com.campus.health.mapper.IngredientMapper;
import com.campus.health.mapper.RecipeIngredientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 食材服务：增删改查与分页检索
 */
@Service
@RequiredArgsConstructor
public class IngredientService extends ServiceImpl<IngredientMapper, Ingredient> {

    private final RecipeIngredientMapper recipeIngredientMapper;

    /**
     * 删除前检查是否被食谱引用，避免直接撞外键报 500
     */
    public void deleteSafe(Long id) {
        Long used = recipeIngredientMapper.selectCount(new LambdaQueryWrapper<RecipeIngredient>()
                .eq(RecipeIngredient::getIngredientId, id));
        if (used != null && used > 0) {
            throw new BizException(400, "该食材已被 " + used + " 个食谱使用，请先从食谱中移除");
        }
        removeById(id);
    }

    public PageResult<Ingredient> page(long current, long size, String keyword, String category) {
        LambdaQueryWrapper<Ingredient> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Ingredient::getName, keyword);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Ingredient::getCategory, category);
        }
        wrapper.orderByDesc(Ingredient::getId);
        return PageResult.of(page(new Page<>(current, size), wrapper));
    }
}
