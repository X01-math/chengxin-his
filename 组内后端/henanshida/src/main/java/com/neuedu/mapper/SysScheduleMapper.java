package com.neuedu.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.entity.SysSchedule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface SysScheduleMapper extends BaseMapper<SysSchedule> {
    @Update("UPDATE sys_schedule SET booked_count = booked_count + 1 WHERE id = #{id} AND enabled = TRUE AND booked_count < quota")
    int incrementBooked(@Param("id") Long id);

    @Update("UPDATE sys_schedule SET booked_count = GREATEST(booked_count - 1, 0) WHERE id = #{id}")
    int decrementBooked(@Param("id") Long id);
}
