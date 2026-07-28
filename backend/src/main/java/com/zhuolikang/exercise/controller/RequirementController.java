package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.Requirement;
import com.zhuolikang.exercise.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    @Autowired
    private RequirementService requirementService;


    @GetMapping("/list/{page}")
    public Result<?> getAllRequirements(
            @PathVariable int page
    ) {
        return Result.success(requirementService.getAllRequirements(page));
    }

    @GetMapping("/getmyrequirements")
    public Result<IPage<Requirement>> getRequirementsByUserId(
            @RequestParam Long userId,
            @RequestParam int page
    ) {
        return Result.success(requirementService.getRequirementsByUserId(userId,page));
    }

    @PostMapping("/create")
    public Result<Boolean> createRequirement(@RequestBody Requirement requirement) {
        return Result.success(requirementService.createRequirement(requirement));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteRequirement(@PathVariable Long id) {
        return Result.success(requirementService.deleteRequirement(id));
    }

    @PutMapping("/publishrequirement/{requirementId}")
    public Result<?> publishRequirement(@PathVariable Long requirementId) {
        return Result.success(requirementService.publishRequirement(requirementId));
    }
}
