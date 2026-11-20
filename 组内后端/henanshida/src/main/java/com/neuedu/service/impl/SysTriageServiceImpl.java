package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysTriage;
import com.neuedu.mapper.SysTriageMapper;
import com.neuedu.service.SysRegistrationService;
import com.neuedu.service.SysTriageService;
import com.neuedu.vo.RegistrationVO;
import com.neuedu.vo.TriageVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SysTriageServiceImpl extends ServiceImpl<SysTriageMapper, SysTriage> implements SysTriageService {
    @Resource
    private SysRegistrationService sysRegistrationService;

    @Override
    public Page<TriageVO> list(Integer pageNo, Integer pageSize, String patientName, String status) {
        Page<RegistrationVO> registrations = sysRegistrationService.list(pageNo, pageSize, patientName, null, status);
        Page<TriageVO> result = new Page<>(registrations.getPageNumber(), registrations.getPageSize(), registrations.getTotalRow());
        if (registrations.getRecords().isEmpty()) {
            result.setRecords(new ArrayList<>());
            return result;
        }
        List<Long> registrationIds = registrations.getRecords().stream().map(RegistrationVO::getId).toList();
        Map<Long, SysTriage> triageMap = this.list(QueryWrapper.create().in("registration_id", registrationIds))
                .stream().collect(Collectors.toMap(SysTriage::getRegistrationId, Function.identity(), (a, b) -> a));
        List<TriageVO> records = new ArrayList<>();
        for (RegistrationVO registration : registrations.getRecords()) {
            TriageVO vo = new TriageVO();
            SysTriage triage = triageMap.get(registration.getId());
            if (triage != null) {
                BeanUtils.copyProperties(triage, vo);
            }
            vo.setRegistrationId(registration.getId());
            vo.setPatientName(registration.getPatientName());
            vo.setDoctorName(registration.getDoctorName());
            vo.setDeptName(registration.getDeptName());
            vo.setRegDate(registration.getRegDate());
            vo.setRegPeriod(registration.getRegPeriod());
            vo.setRegistrationStatus(registration.getStatus());
            vo.setTriaged(triage != null);
            records.add(vo);
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public boolean saveTriage(SysTriage triage) {
        if (triage.getRegistrationId() == null) {
            return false;
        }
        SysRegistration registration = sysRegistrationService.getById(triage.getRegistrationId());
        if (registration == null || !"1".equals(registration.getStatus())) {
            return false;
        }
        SysTriage existing = this.getOne(QueryWrapper.create().eq("registration_id", triage.getRegistrationId()));
        if (existing != null) {
            triage.setId(existing.getId());
        }
        triage.setTriageTime(LocalDateTime.now());
        return this.saveOrUpdate(triage);
    }
}
