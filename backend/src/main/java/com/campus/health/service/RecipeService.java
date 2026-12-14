package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.health.common.BizException;
import com.campus.health.common.PageResult;
import com.campus.health.dto.RecipeDTO;
import com.campus.health.entity.*;
import com.campus.health.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 食谱服务：维护食谱主表与食材/标签的多对多关系，并按食材用量汇总营养值
 */
@Service
@RequiredArgsConstructor
public class RecipeService extends ServiceImpl<RecipeMapper, Recipe> {

    private final RecipeIngredientMapper riMapper;
    private final IngredientMapper ingredientMapper;
    private final TagMapper tagMapper;
    private final RecipeTagMapper recipeTagMapper;
    private final PlanItemMapper planItemMapper;
    private final DietRecordMapper dietRecordMapper;

    public PageResult<Recipe> page(long current, long size, String keyword, String mealType) {
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Recipe::getName, keyword);
        }
        if (StringUtils.hasText(mealType)) {
            wrapper.eq(Recipe::getMealType, mealType);
        }
        wrapper.orderByDesc(Recipe::getId);
        return PageResult.of(page(new Page<>(current, size), wrapper));
    }

    /**
     * 食谱详情：主表 + 食材清单（含名称、用量、热量）+ 标签
     */
    public Map<String, Object> detail(Long id) {
        Recipe recipe = getById(id);
        if (recipe == null) {
            throw new BizException(404, "食谱不存在");
        }
        List<RecipeIngredient> relations = riMapper.selectList(
                new LambdaQueryWrapper<RecipeIngredient>().eq(RecipeIngredient::getRecipeId, id));
        List<Map<String, Object>> ingredients = new ArrayList<>();
        for (RecipeIngredient rel : relations) {
            Ingredient ing = ingredientMapper.selectById(rel.getIngredientId());
            if (ing == null) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("ingredientId", ing.getId());
            item.put("name", ing.getName());
            item.put("amount", rel.getAmount());
            item.put("calorie", ing.getCalorie());
            ingredients.add(item);
        }
        List<Long> tagIds = recipeTagMapper.selectList(
                        new LambdaQueryWrapper<RecipeTag>().eq(RecipeTag::getRecipeId, id))
                .stream().map(RecipeTag::getTagId).toList();
        List<Tag> tags = tagIds.isEmpty() ? List.of() : tagMapper.selectBatchIds(tagIds);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recipe", recipe);
        result.put("ingredients", ingredients);
        result.put("tags", tags);
        return result;
    }

    /**
     * 新增或修改食谱：先写主表，再重建关联，最后按用量回写营养值
     */
    @Transactional(rollbackFor = Exception.class)
    public Long saveRecipe(RecipeDTO dto) {
        Recipe recipe = dto.getId() == null ? new Recipe() : getById(dto.getId());
        if (recipe == null) {
            throw new BizException(404, "食谱不存在");
        }
        recipe.setName(dto.getName());
        recipe.setMealType(dto.getMealType());
        recipe.setDescription(dto.getDescription());
        recipe.setSteps(dto.getSteps());
        recipe.setSuitable(dto.getSuitable());
        recipe.setCookTime(dto.getCookTime());

        double calorie = 0, protein = 0, fat = 0, carb = 0;
        List<RecipeDTO.Item> items = dto.getIngredients() == null ? List.of() : dto.getIngredients();
        for (RecipeDTO.Item item : items) {
            Ingredient ing = ingredientMapper.selectById(item.getIngredientId());
            if (ing == null || item.getAmount() == null) {
                continue;
            }
            double ratio = item.getAmount() / 100.0;
            calorie += nz(ing.getCalorie()) * ratio;
            protein += nz(ing.getProtein()) * ratio;
            fat += nz(ing.getFat()) * ratio;
            carb += nz(ing.getCarb()) * ratio;
        }
        recipe.setTotalCalorie(round(calorie));
        recipe.setProtein(round(protein));
        recipe.setFat(round(fat));
        recipe.setCarb(round(carb));
        if (recipe.getId() == null) {
            recipe.setCreateTime(LocalDateTime.now());
            save(recipe);
        } else {
            updateById(recipe);
        }

        riMapper.delete(new LambdaQueryWrapper<RecipeIngredient>()
                .eq(RecipeIngredient::getRecipeId, recipe.getId()));
        for (RecipeDTO.Item item : items) {
            if (item.getIngredientId() == null || item.getAmount() == null) {
                continue;
            }
            RecipeIngredient rel = new RecipeIngredient();
            rel.setRecipeId(recipe.getId());
            rel.setIngredientId(item.getIngredientId());
            rel.setAmount(item.getAmount());
            riMapper.insert(rel);
        }

        recipeTagMapper.delete(new LambdaQueryWrapper<RecipeTag>()
                .eq(RecipeTag::getRecipeId, recipe.getId()));
        if (dto.getTagIds() != null) {
            for (Long tagId : dto.getTagIds()) {
                RecipeTag rt = new RecipeTag();
                rt.setRecipeId(recipe.getId());
                rt.setTagId(tagId);
                recipeTagMapper.insert(rt);
            }
        }
        return recipe.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRecipe(Long id) {
        // 被饮食记录或计划引用时不允许删除，否则会违反外键约束
        Long usedByRecord = dietRecordMapper.selectCount(new LambdaQueryWrapper<DietRecord>()
                .eq(DietRecord::getRecipeId, id));
        Long usedByPlan = planItemMapper.selectCount(new LambdaQueryWrapper<PlanItem>()
                .eq(PlanItem::getRecipeId, id));
        if ((usedByRecord != null && usedByRecord > 0) || (usedByPlan != null && usedByPlan > 0)) {
            throw new BizException(400, "该食谱已被饮食记录或计划引用，暂时不能删除");
        }
        riMapper.delete(new LambdaQueryWrapper<RecipeIngredient>().eq(RecipeIngredient::getRecipeId, id));
        recipeTagMapper.delete(new LambdaQueryWrapper<RecipeTag>().eq(RecipeTag::getRecipeId, id));
        removeById(id);
    }

    private double nz(Double v) {
        return v == null ? 0 : v;
    }

    private double round(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
