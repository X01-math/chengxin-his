package com.neuedu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import java.io.Serial;
import java.io.Serializable;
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
@Table("sys_patient")
public class SysPatient implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;


    @Id(keyType = KeyType.Auto)
    private Long id;

    private String patientName;

    private String gender;

    private LocalDate birthday;

    private String phone;

    private String idCard;

    private String address;

    private Boolean enabled;

    private Date createDate;

    private Time createTime;

    private Date updateDate;

    private Time updateTime;

}
