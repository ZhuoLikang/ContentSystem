package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.ColumnDTO;
import com.zhuolikang.exercise.dto.UserDTO;
import com.zhuolikang.exercise.entity.ColumnEntity;
import com.zhuolikang.exercise.entity.ColumnIdNameMapping;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ColumnMapper extends BaseMapper<ColumnEntity> {
    @Select("SELECT id,title,description,author_id,author_name,create_time,follower_count FROM columntable WHERE title LIKE CONCAT('%', #{keyword}, '%') AND status = 1 order by create_time DESC")
    IPage<ColumnDTO> searchColumns(Page<?> page, @Param("keyword")String keyword);

    @Select("SELECT id,title,description,author_id,author_name,create_time,follower_count FROM columntable WHERE author_id = #{id} AND status = 1")
    List<ColumnDTO> getColumnsByUserId(@Param("id")Long id);

    @Update("UPDATE columntable SET title = #{name} WHERE id = #{id}")
    void updateColumnName(@Param("id")Long id, @Param("column")String name);

    @Update("UPDATE columntable SET status = 0 WHERE id = #{id}")
    void deleteColumn(@Param("id")Long id);

    @Select("SELECT id,parent_id,title FROM columntable where author_id = #{authorId}")
    List<ColumnIdNameMapping> getAllColumnIdNameMappings(@Param("authorId")Long authorId);

    @Select("SELECT id,title,description,author_id,author_name,create_time,follower_count FROM columntable WHERE parent_id = #{columnId}")
    List<ColumnDTO> getColumnsByParentId(Long parentId);

    @Select(("SELECT id,title,description,author_id,author_name,create_time,follower_count FROM columntable WHERE parent_id = #{columnId} AND status = 1"))
    ColumnDTO getColumnById(Long id);

    @Select("SELECT id,title,description,author_id,author_name,create_time,follower_count FROM columntable WHERE cat = #{columnId} AND status = 1 order by create_time DESC")
    IPage<ColumnEntity> getChildrenColumns(IPage<ColumnEntity> columnEntityPage, @Param("columnId")Long columnId);

    @Select("SELECT * FROM columntable WHERE category_name = #{type} AND status = 1 order by create_time DESC")
    IPage<ColumnEntity> getRootSystemColumns(IPage<ColumnEntity> columnEntityPage, @Param("type") String type);
}
