package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.health.common.BizException;
import com.campus.health.dto.PlanGenerateDTO;
import com.campus.health.entity.*;
import com.campus.health.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 饮食计划服务：按用户目标热量，把每天拆成三餐预算，再从食谱库中挑选匹配的食谱
 */
@Service
@RequiredArgsConstructor
public class PlanService {

    private final DietPlanMapper planMapper;
    private final PlanItemMapper itemMapper;
    private final RecipeMapper recipeMapper;
    private final UserProfileMapper profileMapper;

    /**
     * 生成计划：早 30%、午 40%、晚 30%，每个餐次挑选热量不超过预算 1.2 倍的食谱
     */
    @Transactional(rollbackFor = Exception.class)
    public Long generate(Long userId, PlanGenerateDTO dto) {
        UserProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<UserProfile>()
                .eq(UserProfile::getUserId, userId));
        int target = (profile != null && profile.getTargetCalorie() != null) ? profile.getTargetCalorie() : 2000;
        int days = dto.getDays() == null ? 7 : Math.min(Math.max(dto.getDays(), 1), 30);
        LocalDate start = dto.getStartDate() == null ? LocalDate.now() : dto.getStartDate();

        DietPlan plan = new DietPlan();
        plan.setUserId(userId);
        plan.setPlanName(dto.getPlanName() == null ? "我的健康饮食计划" : dto.getPlanName());
        plan.setStartDate(start);
        plan.setEndDate(start.plusDays(days - 1));
        plan.setTargetCalorie(target);
        plan.setStatus("ACTIVE");
        plan.setCreateTime(LocalDateTime.now());
        planMapper.insert(plan);

        Map<String, Double> ratio = Map.of("BREAKFAST", 0.3, "LUNCH", 0.4, "DINNER", 0.3);
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            for (Map.Entry<String, Double> entry : ratio.entrySet()) {
                double budget = target * entry.getValue();
                Recipe recipe = pickRecipe(entry.getKey(), budget);
                if (recipe == null) {
                    continue;
                }
                PlanItem item = new PlanItem();
                item.setPlanId(plan.getId());
                item.setPlanDate(date);
                item.setMealType(entry.getKey());
                item.setRecipeId(recipe.getId());
                item.setCalorie(recipe.getTotalCalorie());
                item.setDone(0);
                itemMapper.insert(item);
            }
        }
        return plan.getId();
    }

    /**
     * 挑选策略：在同餐次食谱中优先取热量接近预算的，随机打破平局，避免每天完全一样
     */
    private Recipe pickRecipe(String mealType, double budget) {
        List<Recipe> candidates = recipeMapper.selectList(new LambdaQueryWrapper<Recipe>()
                .eq(Recipe::getMealType, mealType)
                .le(Recipe::getTotalCalorie, budget * 1.2)
                .orderByAsc(Recipe::getTotalCalorie));
        if (candidates.isEmpty()) {
            candidates = recipeMapper.selectList(new LambdaQueryWrapper<Recipe>()
                    .eq(Recipe::getMealType, mealType));
        }
        if (candidates.isEmpty()) {
            return null;
        }
        int from = Math.max(0, candidates.size() - 3);
        List<Recipe> pool = candidates.subList(from, candidates.size());
        return pool.get(new Random().nextInt(pool.size()));
    }

    public List<Map<String, Object>> list(Long userId) {
        List<DietPlan> plans = planMapper.selectList(new LambdaQueryWrapper<DietPlan>()
                .eq(DietPlan::getUserId, userId).orderByDesc(DietPlan::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (DietPlan plan : plans) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("plan", plan);
            map.put("itemCount", itemMapper.selectCount(new LambdaQueryWrapper<PlanItem>()
                    .eq(PlanItem::getPlanId, plan.getId())));
            map.put("doneCount", itemMapper.selectCount(new LambdaQueryWrapper<PlanItem>()
                    .eq(PlanItem::getPlanId, plan.getId()).eq(PlanItem::getDone, 1)));
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> detail(Long userId, Long planId) {
        DietPlan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BizException(403, "计划不存在或无权访问");
        }
        List<PlanItem> items = itemMapper.selectList(new LambdaQueryWrapper<PlanItem>()
                .eq(PlanItem::getPlanId, planId)
                .orderByAsc(PlanItem::getPlanDate)
                .orderByAsc(PlanItem::getId));
        // 列表按“早→午→晚”排序，避免按字符串排序出现早/晚/午的错乱
        Map<String, Integer> mealOrder = Map.of("BREAKFAST", 1, "LUNCH", 2, "DINNER", 3);
        items.sort(Comparator.comparing(PlanItem::getPlanDate)
                .thenComparing(i -> mealOrder.getOrDefault(i.getMealType(), 9)));
        Map<Long, Recipe> recipeMap = new HashMap<>();
        for (PlanItem item : items) {
            recipeMap.computeIfAbsent(item.getRecipeId(), id -> recipeMapper.selectById(id));
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (PlanItem item : items) {
            Recipe r = recipeMap.get(item.getRecipeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("planDate", item.getPlanDate().toString());
            row.put("mealType", item.getMealType());
            row.put("calorie", item.getCalorie());
            row.put("done", item.getDone());
            row.put("recipeId", item.getRecipeId());
            row.put("recipeName", r == null ? "" : r.getName());
            row.put("protein", r == null ? 0 : r.getProtein());
            rows.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("plan", plan);
        result.put("items", rows);
        return result;
    }

    public void toggleDone(Long userId, Long itemId) {
        PlanItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BizException(404, "计划明细不存在");
        }
        DietPlan plan = planMapper.selectById(item.getPlanId());
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BizException(403, "无权操作该计划");
        }
        item.setDone(item.getDone() != null && item.getDone() == 1 ? 0 : 1);
        itemMapper.updateById(item);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long planId) {
        DietPlan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BizException(403, "计划不存在或无权访问");
        }
        itemMapper.delete(new LambdaQueryWrapper<PlanItem>().eq(PlanItem::getPlanId, planId));
        planMapper.deleteById(planId);
    }
}
