package com.neuedu.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysTriage;
import com.neuedu.vo.TriageVO;

public interface SysTriageService extends IService<SysTriage> {
    Page<TriageVO> list(Integer pageNo, Integer pageSize, String patientName, String status);
    boolean saveTriage(SysTriage triage);
}
