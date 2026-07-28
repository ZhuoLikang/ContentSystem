package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.ArticlePublishApplyDTO;
import com.zhuolikang.exercise.dto.ArticlePublishApplyResultDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.ArticlePublishApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.service.ArticlePublishApplyService;
import com.zhuolikang.exercise.service.ArticleService;
import com.zhuolikang.exercise.service.SystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articlepublishapply")
public class ArticlePublishApplyController {
    @Autowired
    ArticlePublishApplyService articlePublishApplyService;
    @Autowired
    ArticleService articleService;
    @Autowired
    SystemMessageService systemMessageService;
    @GetMapping("/list")
    public Result<?> getApplyList(){
        try{
            return Result.success(articlePublishApplyService.getArticlePublishedApplyList());
        }catch(Exception e){
           return Result.error("获取申请列表失败");
        }
    }

    //这一个是审核审批这里进行处理的
    @PostMapping("/handlearticlepublishedapply")
    public Result<?> handleArticlePublishedApply(@RequestBody ArticlePublishApplyResultDTO articlePublishApplyResultDTO){
        try{
            Long id = articlePublishApplyResultDTO.getId();
            int status = articlePublishApplyResultDTO.getStatus();
            int success = articlePublishApplyResultDTO.getSuccess();
            articlePublishApplyService.handleArticlePublishedApply(id,status,success);
            return Result.success("处理申请成功");
        }catch(Exception e){
           return Result.error("处理申请失败");
        }
    }

    @PutMapping("/approve/{id}")
    public Result<?> approveArticlePublishApply(@PathVariable Long id){
        ArticlePublishApply articlePublishApply = articlePublishApplyService.getById(id);
        Long articleId = articlePublishApply.getArticleId();
        articleService.publishArticle(articleId);
        SystemMessage systemMessage = new SystemMessage();
        systemMessage.setUserId(articlePublishApply.getUserId());
        systemMessage.setContent("your article has been published");
        systemMessageService.save(systemMessage);
        articlePublishApply.setStatus(2);
        articlePublishApplyService.updateById(articlePublishApply);
        return Result.success("批准成功");
    }

    @PutMapping("/reject/{id}")
    public Result<?> rejectArticlePublishApply(@PathVariable Long id){
        ArticlePublishApply articlePublishApply = articlePublishApplyService.getById(id);
        articlePublishApply.setStatus(2);
        return Result.success("拒绝成功");
    }

    @GetMapping("/page/{page}")
    public Result<?> getArticlePublishApplyPage(@PathVariable int page){
        return Result.success(articlePublishApplyService.getArticlePublishApplyPage(page));
    }
}
