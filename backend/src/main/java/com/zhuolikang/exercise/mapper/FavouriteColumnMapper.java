package com.zhuolikang.exercise.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.entity.FavouriteColumn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FavouriteColumnMapper extends BaseMapper<FavouriteColumn> {

    @Select("SELECT * FROM favourites_columns WHERE user_id = #{userId} AND status = 1")
    List<FavouriteColumn> getFavouriteColumns(Long userId);

    @Update("UPDATE favourites_columns SET status = 0 WHERE user_id = #{userId} AND column_id = #{columnId}")
    void cancelColumnFavourite(Long userId, Long columnId);
}
