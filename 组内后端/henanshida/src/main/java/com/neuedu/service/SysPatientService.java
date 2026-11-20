package com.neuedu.service;

import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysPatient;

/**
 * 患者信息表 服务层。
 *
 * <p>除通用 CRUD 外，仅提供"按身份证号查档"这一业务方法：挂号时若身份证已存在则复用现有档案，
 * 不重复建患者，保证一人一档（患者端的 {@code sys_user.patient_id} 也因此稳定）。</p>
 *
 * @author wangyu
 * @since 2026-11-09
 */
public interface SysPatientService extends IService<SysPatient> {

    /**
     * 根据身份证号查询患者，不存在返回 null。
     *
     * @param idCard 身份证号（调用方需保证已 trim 或允许方法内部 trim）
     * @return 匹配的患者档案；参数为空或无匹配记录时返回 {@code null}
     */
    SysPatient getByIdCard(String idCard);
}
