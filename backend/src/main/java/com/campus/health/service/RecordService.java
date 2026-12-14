package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.health.common.BizException;
import com.campus.health.common.PageResult;
import com.campus.health.dto.RecordDTO;
import com.campus.health.entity.DietRecord;
import com.campus.health.entity.Recipe;
import com.campus.health.mapper.DietRecordMapper;
import com.campus.health.mapper.RecipeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 饮食记录服务：支持“选食谱”与“手填食物”两种录入方式，并按餐次汇总
 */
@Service
@RequiredArgsConstructor
public class RecordService extends ServiceImpl<DietRecordMapper, DietRecord> {

    private final RecipeMapper recipeMapper;

    public PageResult<DietRecord> page(Long userId, long current, long size, String date) {
        LambdaQueryWrapper<DietRecord> wrapper = new LambdaQueryWrapper<DietRecord>()
                .eq(DietRecord::getUserId, userId)
                .orderByDesc(DietRecord::getRecordDate)
                .orderByDesc(DietRecord::getId);
        if (date != null && !date.isBlank()) {
            wrapper.eq(DietRecord::getRecordDate, LocalDate.parse(date));
        }
        return PageResult.of(page(new Page<>(current, size), wrapper));
    }

    public DietRecord saveRecord(Long userId, RecordDTO dto) {
        DietRecord record = dto.getId() == null ? new DietRecord() : getById(dto.getId());
        if (record == null) {
            throw new BizException(404, "记录不存在");
        }
        if (!userId.equals(record.getUserId()) && dto.getId() != null) {
            throw new BizException(403, "不能修改他人的记录");
        }
        record.setUserId(userId);
        record.setRecordDate(dto.getRecordDate());
        record.setMealType(dto.getMealType());
        record.setAmount(dto.getAmount() == null ? 1.0 : dto.getAmount());
        record.setRemark(dto.getRemark());

        if (dto.getRecipeId() != null) {
            // 选食谱：营养值 = 一份的营养 × 份数
            Recipe recipe = recipeMapper.selectById(dto.getRecipeId());
            if (recipe == null) {
                throw new BizException(404, "食谱不存在");
            }
            double ratio = record.getAmount();
            record.setRecipeId(recipe.getId());
            record.setFoodName(recipe.getName());
            record.setCalorie(round(recipe.getTotalCalorie() * ratio));
            record.setProtein(round(recipe.getProtein() * ratio));
            record.setFat(round(recipe.getFat() * ratio));
            record.setCarb(round(recipe.getCarb() * ratio));
        } else {
            // 手填：只记热量，营养素留空
            record.setRecipeId(null);
            record.setFoodName(dto.getFoodName());
            record.setCalorie(dto.getCalorie() == null ? 0 : dto.getCalorie());
            record.setProtein(0.0);
            record.setFat(0.0);
            record.setCarb(0.0);
        }
        if (record.getId() == null) {
            record.setCreateTime(LocalDateTime.now());
            save(record);
        } else {
            updateById(record);
        }
        return record;
    }

    /**
     * 某天的摄入汇总：按餐次分组并给出全天合计
     */
    public Map<String, Object> summary(Long userId, String date) {
        LocalDate d = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        List<DietRecord> list = list(new LambdaQueryWrapper<DietRecord>()
                .eq(DietRecord::getUserId, userId)
                .eq(DietRecord::getRecordDate, d));
        Map<String, Double> byMeal = new LinkedHashMap<>();
        byMeal.put("BREAKFAST", 0.0);
        byMeal.put("LUNCH", 0.0);
        byMeal.put("DINNER", 0.0);
        byMeal.put("SNACK", 0.0);
        double total = 0, protein = 0, fat = 0, carb = 0;
        for (DietRecord r : list) {
            byMeal.merge(r.getMealType(), nz(r.getCalorie()), Double::sum);
            total += nz(r.getCalorie());
            protein += nz(r.getProtein());
            fat += nz(r.getFat());
            carb += nz(r.getCarb());
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("date", d.toString());
        result.put("total", round(total));
        result.put("protein", round(protein));
        result.put("fat", round(fat));
        result.put("carb", round(carb));
        result.put("byMeal", byMeal);
        result.put("records", list);
        return result;
    }

    private double nz(Double v) {
        return v == null ? 0 : v;
    }

    private double round(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
