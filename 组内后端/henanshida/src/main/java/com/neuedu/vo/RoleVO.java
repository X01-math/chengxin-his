package com.neuedu.vo;

import com.neuedu.entity.SysRole;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class RoleVO extends SysRole {
    private List<Long> menuIds;
}
