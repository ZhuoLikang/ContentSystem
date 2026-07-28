package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.entity.ArticlePublishApply;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticlePublishApplyMapper extends BaseMapper<ArticlePublishApply> {

    //用户文章点击发布就会触发该操作
    @Insert("INSERT article_publish_apply (article_id,title) VALUES(#{article_id},#{title})")
    void applyForArticlePublished(@Param("articleId")Long article_id, @Param("title")String title);

    //管理员处理文章发布申请，处理该申请的目的在于处理后不需要继续加载这一个到申请列表里面

    @Update("UPDATE article_publish_apply SET status=#{status} WHERE id=#{id}")
    void handleArticlePublishedApply(Long id,int status);

    //管理员获取所有文章发布申请列表
    @Select("SELECT * FROM article_publish_apply WHERE status=0")
    List<ArticlePublishApply>  getArticlePublishedApplyList();
}
