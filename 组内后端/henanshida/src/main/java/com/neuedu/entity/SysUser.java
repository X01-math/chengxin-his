package com.neuedu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;

import java.io.Serial;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("sys_user")

public class SysUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String realName;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private String password;

    private String phone;

    private String email;


    private String avatar;


    private String gender;


    private Long deptId;


    private Long titleId;

    private Long roleId;

    private Long patientId;

    private String employeeNo;

    private Date birthday;

    private String address;

    private String intro;

    private LocalDateTime loginTime;


    private LocalDateTime pwdUpdateTime;

    private Boolean enabled;

    private Date createDate;

    private Time createTime;

    private Date updateDate;

    private Time updateTime;

}
