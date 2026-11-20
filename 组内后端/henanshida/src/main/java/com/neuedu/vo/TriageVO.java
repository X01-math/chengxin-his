package com.neuedu.vo;

import com.neuedu.entity.SysTriage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class TriageVO extends SysTriage {
    private String patientName;
    private String doctorName;
    private String deptName;
    private LocalDate regDate;
    private String regPeriod;
    private String registrationStatus;
    private Boolean triaged;
}
