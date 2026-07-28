package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.entity.Topic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface TopicMapper extends BaseMapper<Topic> {

    @Select("SELECT * FROM topic WHERE parent_topic_id IS NULL ORDER BY create_time DESC")
    List<Topic> selectRootTopics();

    @Select("SELECT * FROM topic WHERE parent_topic_id = #{parentId} ORDER BY create_time DESC")
    List<Topic> selectChildrenTopics(@Param("parentId")Long parentId);

    @Select("SELECT * FROM topic WHERE content like CONCAT('%',#{keyword},'%') ORDER BY create_time DESC")
    IPage<Topic> searchTopics(Page<?> page, @Param("keyword") String keyword);

    @Select("SELECT * FROM topic WHERE id = NULL ORDER BY create_time DESC")
    IPage<Topic> loadRootTopics(Page<?> page);
}

