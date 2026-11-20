package com.neuedu.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysPatient;
import com.neuedu.mapper.SysPatientMapper;
import com.neuedu.service.SysPatientService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 患者信息表 服务层实现。
 *
 * <p>按身份证号查档时先判空再查库，避免把 {@code null}/{@code ""} 直接拼进 SQL 条件
 * 导致"查出一条无关记录"或全表扫描。</p>
 *
 * @author wangyu
 * @since 2026-11-09
 */
@Service
public class SysPatientServiceImpl extends ServiceImpl<SysPatientMapper, SysPatient> implements SysPatientService {

    /**
     * 根据身份证号查询患者，不存在返回 null。
     *
     * <p>身份证号前后空格会被忽略（内部 trim），但不会做大小写或校验位处理，
     * 因此同一人输入不同格式仍可能被判定为两条档案，属已知限制。</p>
     *
     * @param idCard 身份证号
     * @return 匹配的患者档案；入参为空或无匹配记录时返回 {@code null}
     */
    @Override
    public SysPatient getByIdCard(String idCard) {
        if (StringUtils.isBlank(idCard)) {
            return null;
        }
        QueryWrapper wrapper = QueryWrapper.create();
        wrapper.eq("id_card", idCard.trim());
        return this.getOne(wrapper);
    }
}
