package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.ArticleCreateDTO;
import com.zhuolikang.exercise.dto.ArticleDetailDTO;
import com.zhuolikang.exercise.dto.ArticleSavingDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.service.ArticleService;
import com.zhuolikang.exercise.service.impl.SubmitCheckResult;
import com.zhuolikang.exercise.service.impl.SubmitLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    ArticleService articleService;
    @Autowired
    private SubmitLimitService submitLimitService;
    @GetMapping("/get/{articleId}")
    public Result<?> getArticleById(@PathVariable Long articleId) {
        try{
            return Result.success(articleService.getArticleById(articleId));
        }catch (Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/savearticle")
    public Result<?> saveArticle(@RequestBody ArticleCreateDTO articleCreateDTO) {
        try{
            System.out.println("public Result<?> saveArticle(@RequestBody ArticleCreateDTO articleCreateDTO)");
            System.out.println(articleCreateDTO);
            return Result.success(articleService.saveArticle(articleCreateDTO));
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/delete/{articleId}")
    public Result<?> deleteArticle(@PathVariable Long articleId) {
        try{
            articleService.deleteArticle(articleId);
            return Result.success();
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/rename/{articleId}/{newname}")
    public Result<?> renameArticle(@PathVariable Long articleId,@PathVariable String newname) {
        try{
            articleService.renameArticle(articleId,newname);
            return Result.success();
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result<?> editArticle(@RequestBody ArticleDetailDTO articleDetailDTO) {
        try{
            articleService.updateWholeArticle(articleDetailDTO);
            return Result.success();
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/checked/{articleId}")
    public Result<?> checkedArticle(@PathVariable Long articleId) {
        try{
            articleService.checkedArticle(articleId);
            return Result.success();
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/publisharticle/{articleId}")
    public Result<?> publishArticle(@PathVariable Long articleId) {
        try{
            articleService.publishArticle(articleId);
            return Result.success();
        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }
    @PostMapping("/publisharticle")
    public Result<?> publishArticleByData(@RequestBody ArticleCreateDTO articleCreateDTO) {
        System.out.println("Result<?> publishArticleByData(@RequestBody ArticleCreateDTO articleCreateDTO)");
        System.out.println(articleCreateDTO);
        String userId = articleCreateDTO.getAuthorName();

        // 综合校验：频次限制 + 防重复
        SubmitCheckResult check = submitLimitService.checkAndSubmit(
                userId,
                "FORM_SUBMIT",
                3  // 一天最多3次
        );

        if (!check.isSuccess()) {
            return Result.error(check.getMessage());
        }
        articleService.publishArticleByData(articleCreateDTO);
        return Result.success();
    }
    @PostMapping("/publisharticlebyedit")
    public Result<?> publishArticleByEdit(@RequestBody Article article) {
        articleService.publishArticleByEdit(article);
        return Result.success();
    }

    @GetMapping("/searcharticles")
    public Result<?> searchArticles(
            @RequestParam String keyword,
            @RequestParam int page
    ){
        System.out.println("System.out.println(keyword);");
        System.out.println(keyword);
        System.out.println(articleService.searchArticles(keyword,page,12));
        return Result.success(articleService.searchArticles(keyword,page,12));
    }

    @GetMapping("/getstories/{page}")
    public Result<?> getStories(
            @PathVariable int page
    ){
        return Result.success(articleService.getStories(page));
    }

    @GetMapping("/getmyarticles")
    public Result<?> getMyArticles(
            @RequestParam Long userId,
            @RequestParam int page
    ){
        return Result.success(articleService.getMyArticles(userId,page));
    }

    @GetMapping("/getrootsystemarticles")
    public Result<?> getRootSystemArticles(
            @RequestParam Long userId,
            @RequestParam int page
    ){
        return Result.success(articleService.getRootSystemArticles(userId,page));
    }






}
