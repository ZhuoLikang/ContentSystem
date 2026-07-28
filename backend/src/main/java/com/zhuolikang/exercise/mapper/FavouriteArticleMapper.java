package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.entity.FavouriteArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FavouriteArticleMapper extends BaseMapper<FavouriteArticle> {

    @Select("SELECT * FROM favourites_articles WHERE user_id = #{userId} AND status = 1")
    List<FavouriteArticle> getArticlesByUserId(Long userId);

    @Update("UPDATE favourites_articles SET status = 0 WHERE user_id = #{userId} AND article_id = #{articleId}")
    void cancelArticleFavourite(Long userId, Long articleId);
}
