package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.ColumnPublishApply;
import com.zhuolikang.exercise.service.ColumnPublishApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/columnPublishApply")
public class ColumnPublishApplyController {

    @Autowired
    private ColumnPublishApplyService columnPublishApplyService;

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody ColumnPublishApply entity) {
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        return Result.success(columnPublishApplyService.save(entity));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.success(columnPublishApplyService.removeById(id));
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody ColumnPublishApply entity) {
        return Result.success(columnPublishApplyService.updateById(entity));
    }

    @GetMapping("/get/{id}")
    public Result<ColumnPublishApply> getById(@PathVariable Long id) {
        return Result.success(columnPublishApplyService.getById(id));
    }

    @GetMapping("/getAll")
    public Result<List<ColumnPublishApply>> getAll() {
        return Result.success(columnPublishApplyService.list());
    }

    @GetMapping("/page/{current}")
    public Result<Page<ColumnPublishApply>> page(
            @PathVariable Integer current) {
        return Result.success(columnPublishApplyService.page(new Page<>(current, 10)));
    }

    @GetMapping("/getByStatus/{status}")
    public Result<List<ColumnPublishApply>> getByStatus(@PathVariable Integer status) {
        QueryWrapper<ColumnPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("status", status);
        return Result.success(columnPublishApplyService.list(wrapper));
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        ColumnPublishApply entity = columnPublishApplyService.getById(id);
        if (entity != null) {
            entity.setStatus(2);
            return Result.success(columnPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        ColumnPublishApply entity = columnPublishApplyService.getById(id);
        if (entity != null) {
            entity.setStatus(0);
            return Result.success(columnPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @GetMapping("/getByAuthorId/{authorId}")
    public Result<List<ColumnPublishApply>> getByAuthorId(@PathVariable Long authorId) {
        QueryWrapper<ColumnPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("author_id", authorId);
        return Result.success(columnPublishApplyService.list(wrapper));
    }
}