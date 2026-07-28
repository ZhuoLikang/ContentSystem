package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.ArticlePublishApply;

import java.util.List;

public interface ArticlePublishApplyService extends IService<ArticlePublishApply> {
    List<ArticlePublishApply> getArticlePublishedApplyList();
    void handleArticlePublishedApply(Long id,int status,int success);
    void applyForArticlePublished(Long article_id,String title);
    IPage<ArticlePublishApply> getArticlePublishApplyPage(int page);
}
