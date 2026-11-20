package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysDept;
import com.neuedu.entity.SysSchedule;
import com.neuedu.entity.SysUser;
import com.neuedu.mapper.SysScheduleMapper;
import com.neuedu.service.SysDeptService;
import com.neuedu.service.SysScheduleService;
import com.neuedu.service.SysUserService;
import com.neuedu.vo.ScheduleVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SysScheduleServiceImpl extends ServiceImpl<SysScheduleMapper, SysSchedule> implements SysScheduleService {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysDeptService sysDeptService;

    @Override
    public Page<ScheduleVO> list(Integer pageNo, Integer pageSize, Long doctorId, LocalDate workDate, Boolean enabled) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (doctorId != null) {
            wrapper.eq("doctor_id", doctorId);
        }
        if (workDate != null) {
            wrapper.eq("work_date", workDate);
        }
        if (enabled != null) {
            wrapper.eq("enabled", enabled);
        }
        wrapper.orderBy("work_date", false).orderBy("period", true).orderBy("id", false);
        Page<SysSchedule> page = this.page(Page.of(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize), wrapper);
        Page<ScheduleVO> result = new Page<>(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        List<ScheduleVO> records = new ArrayList<>();
        for (SysSchedule schedule : page.getRecords()) {
            ScheduleVO vo = new ScheduleVO();
            BeanUtils.copyProperties(schedule, vo);
            SysUser doctor = sysUserService.getById(schedule.getDoctorId());
            if (doctor != null) {
                vo.setDoctorName(doctor.getRealName());
            }
            SysDept dept = sysDeptService.getById(schedule.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
            records.add(vo);
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public boolean add(SysSchedule schedule) {
        SysUser doctor = sysUserService.getById(schedule.getDoctorId());
        if (doctor == null) {
            return false;
        }
        schedule.setDeptId(doctor.getDeptId());
        schedule.setBookedCount(0);
        return this.save(schedule);
    }

    @Override
    public boolean updateSchedule(SysSchedule schedule) {
        SysUser doctor = sysUserService.getById(schedule.getDoctorId());
        if (doctor == null) {
            return false;
        }
        schedule.setDeptId(doctor.getDeptId());
        schedule.setBookedCount(null);
        return this.updateById(schedule);
    }

    @Override
    public boolean check(Long doctorId, LocalDate workDate, String period, Long id) {
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("doctor_id", doctorId)
                .eq("work_date", workDate)
                .eq("period", period);
        if (id != null) {
            wrapper.ne("id", id);
        }
        return this.count(wrapper) == 0;
    }
}
