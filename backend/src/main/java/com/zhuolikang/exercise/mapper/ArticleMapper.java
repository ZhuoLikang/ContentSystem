package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.entity.Article;
import com.zhuolikang.exercise.entity.ArticleIdNameMapping;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE title LIKE CONCAT('%', #{keyword}, '%') AND status = 1 order by create_time DESC")
    IPage<ArticleDTO> searchArticles(Page<?> page, @Param("keyword")String keyword);

    @Select("SELECT count(*) FROM article WHERE title LIKE CONCAT('%', #{keyword}, '%')")
    int searchArticlesCount(@Param("keyword")String keyword);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE status = 1 AND id = #{articleId} order by create_time DESC")
    ArticleDTO getArticleById(@Param("articleId")Long articleId);

    @Update("UPDATE article SET title = #{name} WHERE id = #{articleId}")
    void updateArticleNameById(@Param("articleId")Long articleId,@Param("name")String name);

    @Update("UPDATE article SET status = 0 WHERE id = #{articleId}")
    void deleteArticleById(@Param("articleId")Long articleId);

    @Update("UPDATE article SET is_draft = 3 WHERE id = #{articleId}")
    void checkedArticleById(@Param("articleId")Long articleId);

    @Update("UPDATE article SET is_draft = 2 WHERE id = #{articleId}")
    void publishArticleById(@Param("articleId")Long articleId);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE parent_id = #{columnId} AND status = 1 order by create_time DESC")
    List<ArticleDTO> getArticlesByColumnId(Long columnId);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE author_id = #{userId} AND status = 1 order by create_time DESC")
    List<ArticleDTO> getArticlesByUserId(Long userId);

    @Update("UPDATE article SET video_url = #{videoUrl} WHERE id = #{articleId}")
    void updateVideoUrlToNull(@Param("articleId")Long articleId,@Param("videoUrl")String videoUrl);

    @Select("select id,title,parent_id from article where author_id = #{authorId}")
    List<ArticleIdNameMapping> getAllArticleIdNameMapping(@Param("authorId")Long authorId);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE status = 1 order by create_time DESC")
    IPage<ArticleDTO> getStories(Page<?> page);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE column_id = #{columnId} AND status = 1 order by create_time DESC")
    IPage<ArticleDTO> getChildrenArticles(Page<?> page, @Param("columnId")Long columnId);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE author_id = #{userId} AND status = 1 order by create_time DESC")
    IPage<ArticleDTO> getMyArticles(Page<ArticleDTO> articleDTOPage,@Param("userId") Long userId);

    @Select("SELECT id,title,description,author_id,author_name,parent_id,is_draft FROM article WHERE status = 1 AND category_name = #{categoryName} order by create_time DESC")
    IPage<ArticleDTO> getRootSystemArticles(Page<ArticleDTO> articleDTOPage,@Param("categoryName")String type);

}
