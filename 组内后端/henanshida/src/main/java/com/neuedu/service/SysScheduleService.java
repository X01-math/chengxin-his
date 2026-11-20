package com.neuedu.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysSchedule;
import com.neuedu.vo.ScheduleVO;

import java.time.LocalDate;

public interface SysScheduleService extends IService<SysSchedule> {
    Page<ScheduleVO> list(Integer pageNo, Integer pageSize, Long doctorId, LocalDate workDate, Boolean enabled);
    boolean add(SysSchedule schedule);
    boolean updateSchedule(SysSchedule schedule);
    boolean check(Long doctorId, LocalDate workDate, String period, Long id);
}
