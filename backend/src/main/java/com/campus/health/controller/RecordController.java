package com.campus.health.controller;

import com.campus.health.common.PageResult;
import com.campus.health.common.Result;
import com.campus.health.dto.RecordDTO;
import com.campus.health.entity.DietRecord;
import com.campus.health.security.UserContext;
import com.campus.health.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 饮食记录接口
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    @GetMapping
    public Result<PageResult<DietRecord>> page(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String date) {
        return Result.ok(recordService.page(UserContext.userId(), current, size, date));
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(@RequestParam(required = false) String date) {
        return Result.ok(recordService.summary(UserContext.userId(), date));
    }

    @PostMapping
    public Result<DietRecord> save(@Valid @RequestBody RecordDTO dto) {
        return Result.ok(recordService.saveRecord(UserContext.userId(), dto));
    }

    @PutMapping
    public Result<DietRecord> update(@Valid @RequestBody RecordDTO dto) {
        return Result.ok(recordService.saveRecord(UserContext.userId(), dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordService.removeById(id);
        return Result.ok();
    }
}
