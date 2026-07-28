package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.ColumnCreateDTO;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.service.ColumnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/column")
public class ColumnController {
    @Autowired
    ColumnService columnService;
    @PostMapping("/publishcolumn")
    public Result<?> publishColumn(@RequestBody ColumnCreateDTO columnCreateDTO){
        try{
            columnService.publishColumn(columnCreateDTO);
            return Result.success("创建专栏成功");
        }catch(DuplicateKeyException e){
            return Result.error("同一目录下不能创建同名专栏");
        }
    }

    @PostMapping("/publishcolumnbyedit")
    public Result<?> renameColumn(@RequestBody ColumnCreateDTO columnCreateDTO){
        try{
            columnService.publishColumnByEdit(columnCreateDTO);
            return Result.success("修改专栏成功");
        }catch(Exception e){
            return Result.error("修改专栏失败");
        }
    }

    @GetMapping("/deletecolumn/{id}")
    public Result<?> deleteColumn(@PathVariable("id") Long id){
        try{
            columnService.deleteColumn(id);
            return Result.success("删除专栏成功");

        }catch(Exception e){
            return Result.error("删除专栏失败");
        }
    }

    @GetMapping("/getcolumn/{id}")
    public Result<?> getColumn(@PathVariable("id") Long id){
        try{
            List<CommonDTO> commonDTOList= columnService.loadChildrens(id);
            return Result.success(commonDTOList);
        }catch(Exception e){
            return Result.error("获取专栏内容失败");
        }
    }
    @GetMapping("/searchcolumns")
    public Result<?> searchColumns(
            @RequestParam String keyword,
            @RequestParam int page){
        return Result.success(columnService.searchColumns(keyword,page,12));
    }

    @GetMapping("/getchildrencolumns")
    public Result<?> getChildrenColumns(
            @RequestParam Long columnId,
            @RequestParam int page
    ){
        return Result.success(columnService.getChildrenColumns(columnId,page));
    }

    @GetMapping("/getchildrenarticles")
    public Result<?> getChildrenArticles(
            @RequestParam Long columnId,
            @RequestParam int page
    ){
        return Result.success(columnService.getChildrenArticles(columnId,page));
    }

    @GetMapping("/getmycolumns")
    public Result<?> getMyColumns(
            @RequestParam Long userId,
            @RequestParam int page
    ){
        return Result.success(columnService.getMyColumns(userId,page));
    }

    @GetMapping("/getrootsystemcolumns")
    public Result<?> getRootSystemColumns(
            @RequestParam Long userId,
            @RequestParam int page
    ){
        return Result.success(columnService.getRootSystemColumns(userId,page));
    }


}
