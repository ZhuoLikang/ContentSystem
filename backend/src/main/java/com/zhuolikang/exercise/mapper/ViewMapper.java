package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.ViewDTO;
import com.zhuolikang.exercise.entity.View;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ViewMapper extends BaseMapper<View> {

    @Select("SELECT * FROM view WHERE topic_id = #{topicId} AND parent_view_id IS NULL ORDER BY create_time DESC")
    List<View> selectRootViewsByTopicId(@Param("topicId")Long topicId);

    @Select("SELECT * FROM view WHERE parent_view_id = #{parentViewId} ORDER BY create_time DESC")
    List<View> selectCommentsByParentId(@Param("parentViewId")Long parentViewId);

    @Select("SELECT id,attitude,create_time,update_time,topic_id,parent_view_id,user_id FROM view WHERE topic_id = #{topicId} ORDER BY create_time DESC")
    IPage<ViewDTO> loadTopicChildrenViews(Page<?> page, @Param("topicId") Long topicId);

    @Select("SELECT id,attitude,create_time,update_time,topic_id,parent_view_id,user_id FROM view WHERE user_id = #{userId} ORDER BY create_time DESC")
    IPage<ViewDTO> getMyViews(Page<ViewDTO> page,@Param("userId") Long userId);

    @Select("SELECT id,attitude,create_time,update_time,topic_id,parent_view_id,user_id FROM view WHERE parent_view_id = #{viewId} ORDER BY create_time DESC")
    IPage<ViewDTO> getViewComments(Page<ViewDTO> page,@Param("viewId") Long viewId);


    @Select("SELECT id,attitude,create_time,update_time,topic_id,parent_view_id,user_id,author_name,author_avatar,content FROM view WHERE attitude like CONCAT('%',#{keyword},'%') OR content like CONCAT('%',#{keyword},'%') ORDER BY create_time DESC")
    IPage<ViewDTO> searchViews(Page<ViewDTO> page,@Param("keyword") String keyword);
}
