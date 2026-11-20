package com.neuedu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("sys_registration")
public class SysRegistration implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String regNo;

    private Long patientId;

    private Long deptId;

    private Long doctorId;

    private Long titleId;

    private BigDecimal regFee;

    private LocalDate regDate;

    private String regPeriod;

    private String regType;

    private String status;

    private String remark;

    private Date createDate;

    private Time createTime;

    private Date updateDate;

    private Time updateTime;

}
