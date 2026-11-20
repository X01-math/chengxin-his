package com.neuedu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("sys_schedule")
public class SysSchedule implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id(keyType = KeyType.Auto)
    private Long id;
    private Long doctorId;
    private Long deptId;
    private LocalDate workDate;
    private String period;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer quota;
    private Integer bookedCount;
    private String remark;
    private Boolean enabled;
    private Date createDate;
    private Time createTime;
    private Date updateDate;
    private Time updateTime;
}
