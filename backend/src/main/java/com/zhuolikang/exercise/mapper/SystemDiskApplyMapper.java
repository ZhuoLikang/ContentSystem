package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.entity.SystemDiskApply;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SystemDiskApplyMapper extends BaseMapper<SystemDiskApply> {

    @Insert("INSERT INTO system_disk_apply (reason,contact_way) VALUES (#{reason},#{contactWay})")
    void applyForSystemDisk(@Param("reason")String reason, @Param("contactWay")String contactWay);
    @Update("UPDATE system_disk_apply SET status = #{status} WHERE id = #{id}")
    void handleSystemDiskApply(@Param("id")Long id,@Param("status")int status);

    @Select("SELECT * FROM system_disk_apply WHERE status = 0")
    List<SystemDiskApply> getSystemDiskApplys();
}
