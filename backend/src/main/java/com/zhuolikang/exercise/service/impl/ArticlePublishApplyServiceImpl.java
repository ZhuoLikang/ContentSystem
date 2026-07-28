package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.entity.ArticlePublishApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.mapper.ArticleMapper;
import com.zhuolikang.exercise.mapper.ArticlePublishApplyMapper;
import com.zhuolikang.exercise.mapper.SystemMessageMapper;
import com.zhuolikang.exercise.service.ArticlePublishApplyService;
import com.zhuolikang.exercise.service.SystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticlePublishApplyServiceImpl extends ServiceImpl<ArticlePublishApplyMapper, ArticlePublishApply> implements ArticlePublishApplyService {

    @Autowired
    ArticlePublishApplyMapper articlePublishApplyMapper;
    @Autowired
    SystemMessageMapper systemMessageMapper;
    @Autowired
    ArticleMapper articleMapper;
    @Autowired
    SystemMessageService systemMessageService;
    @Override
    public List<ArticlePublishApply> getArticlePublishedApplyList(){
        return articlePublishApplyMapper.getArticlePublishedApplyList();
    }

    //id表示一个文章发布申请的id，并不是文章的id
    @Override
    public void handleArticlePublishedApply(Long id,int status,int success){
        articlePublishApplyMapper.handleArticlePublishedApply(id,1);
        ArticlePublishApply articlePublishApply=articlePublishApplyMapper.selectById(id);
        Article article = articleMapper.selectById(articlePublishApply.getArticleId());
        SystemMessage systemMessage = new SystemMessage();
        if(success==1){
            systemMessage.setContent("您提交的《"+article.getTitle()+"》文章已通过审核，可以发布啦！");
            systemMessage.setUserId(articlePublishApply.getUserId());
            systemMessageService.save(systemMessage);
        }else{
            systemMessage.setContent("您提交的《"+article.getTitle()+"》文章未通过审核，请重新编辑！");
            systemMessage.setUserId(articlePublishApply.getUserId());
            systemMessageService.save(systemMessage);
        }
    }

    @Override
    public void applyForArticlePublished(Long article_id,String title){
        articlePublishApplyMapper.applyForArticlePublished(article_id,title);
    }
    @Override
    public IPage<ArticlePublishApply> getArticlePublishApplyPage(int page){
        Page<ArticlePublishApply> page1 = new Page<>(page,10);
        return this.page(page1);
    }

}
