package com.neuedu.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysQueue;
import com.neuedu.vo.QueueVO;

public interface SysQueueService extends IService<SysQueue> {
    Page<QueueVO> list(Integer pageNo, Integer pageSize, String patientName, String status);
    QueueVO callNext();
    QueueVO call(Long id);
    boolean pass(Long id);
    boolean complete(Long id);
}
