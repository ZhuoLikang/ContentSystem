package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.dto.ArticleCreateDTO;
import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.ArticleDetailDTO;
import com.zhuolikang.exercise.dto.ArticleSavingDTO;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.projection.ArticleSearch;
import org.springframework.data.domain.Page;

public interface ArticleService extends IService<Article> {
    Page<ArticleSearch> searchArticles(String keyword, int page, int size);
    long searchArticlesCount(String keyword);

    Article getArticleById(Long id);

    boolean saveArticle(ArticleCreateDTO articleCreateDTO);

    Long createArticleAndGetId(ArticleSavingDTO articleSavingDTO);

    void renameArticle(Long articleId, String newName);

    void updateWholeArticle(ArticleDetailDTO articleDetailDTO);

    void deleteArticle(Long articleId);

    void checkedArticle(Long articleId);

    void publishArticle(Long articleId);

    IPage<ArticleDTO> getStories(int page);


    IPage<ArticleDTO> getMyArticles(Long userId, int page);

    void publishArticleByData(ArticleCreateDTO articleCreateDTO);

    void publishArticleByEdit(Article article);

    IPage<ArticleDTO> getRootSystemArticles(Long userId, int page);
}
