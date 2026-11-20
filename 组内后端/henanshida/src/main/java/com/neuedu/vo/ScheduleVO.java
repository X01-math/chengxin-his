package com.neuedu.vo;

import com.neuedu.entity.SysSchedule;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ScheduleVO extends SysSchedule {
    private String doctorName;
    private String deptName;
}
