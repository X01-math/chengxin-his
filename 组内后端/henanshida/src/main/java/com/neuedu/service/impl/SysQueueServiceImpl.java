package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysDept;
import com.neuedu.entity.SysPatient;
import com.neuedu.entity.SysQueue;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysUser;
import com.neuedu.mapper.SysQueueMapper;
import com.neuedu.service.SysDeptService;
import com.neuedu.service.SysPatientService;
import com.neuedu.service.SysQueueService;
import com.neuedu.service.SysRegistrationService;
import com.neuedu.service.SysUserService;
import com.neuedu.vo.QueueVO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SysQueueServiceImpl extends ServiceImpl<SysQueueMapper, SysQueue> implements SysQueueService {
    @Resource
    private SysRegistrationService sysRegistrationService;
    @Resource
    private SysPatientService sysPatientService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysDeptService sysDeptService;

    @Override
    public Page<QueueVO> list(Integer pageNo, Integer pageSize, String patientName, String status) {
        ensureQueues();
        QueryWrapper wrapper = QueryWrapper.create();
        if (StringUtils.isNotBlank(patientName)) {
            List<SysPatient> patients = sysPatientService.list(QueryWrapper.create()
                    .like("patient_name", patientName.trim()));
            List<SysRegistration> registrations = patients.isEmpty() ? List.of() : sysRegistrationService.list(
                    QueryWrapper.create().in("patient_id", patients.stream().map(SysPatient::getId).toList()));
            if (registrations.isEmpty()) {
                Page<QueueVO> empty = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize, 0);
                empty.setRecords(new ArrayList<>());
                return empty;
            }
            wrapper.in("registration_id", registrations.stream().map(SysRegistration::getId).toList());
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq("status", status.trim());
        }
        wrapper.orderBy("id", true);
        Page<SysQueue> page = this.page(Page.of(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize), wrapper);
        Page<QueueVO> result = new Page<>(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        List<QueueVO> records = new ArrayList<>();
        for (SysQueue queue : page.getRecords()) {
            records.add(toVO(queue));
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public QueueVO callNext() {
        ensureQueues();
        SysQueue next = this.getOne(QueryWrapper.create().eq("status", "0").orderBy("id", true).limit(1));
        return next == null ? null : call(next.getId());
    }

    @Override
    public QueueVO call(Long id) {
        SysQueue queue = this.getById(id);
        if (queue == null) {
            return null;
        }
        SysRegistration registration = sysRegistrationService.getById(queue.getRegistrationId());
        if (registration == null || !"1".equals(registration.getStatus())) {
            return null;
        }
        queue.setStatus("1");
        queue.setCallCount(queue.getCallCount() == null ? 1 : queue.getCallCount() + 1);
        queue.setLastCallTime(LocalDateTime.now());
        this.updateById(queue);
        return toVO(queue);
    }

    @Override
    public boolean pass(Long id) {
        return this.updateById(SysQueue.builder().id(id).status("3").build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean complete(Long id) {
        SysQueue queue = this.getById(id);
        if (queue == null) {
            return false;
        }
        boolean updated = sysRegistrationService.updateStatus(queue.getRegistrationId(), "2");
        if (updated) {
            this.updateById(SysQueue.builder().id(id).status("2").build());
        }
        return updated;
    }

    private void ensureQueues() {
        List<SysRegistration> registrations = sysRegistrationService.list(
                QueryWrapper.create().eq("status", "1").orderBy("id", true));
        if (registrations.isEmpty()) {
            return;
        }
        List<Long> registrationIds = registrations.stream().map(SysRegistration::getId).toList();
        Map<Long, SysQueue> existing = this.list(QueryWrapper.create().in("registration_id", registrationIds))
                .stream().collect(Collectors.toMap(SysQueue::getRegistrationId, Function.identity(), (a, b) -> a));
        for (SysRegistration registration : registrations) {
            if (!existing.containsKey(registration.getId())) {
                this.save(SysQueue.builder()
                        .registrationId(registration.getId())
                        .queueNo(String.format("Q%06d", registration.getId()))
                        .status("0")
                        .callCount(0)
                        .build());
            }
        }
    }

    private QueueVO toVO(SysQueue queue) {
        QueueVO vo = new QueueVO();
        vo.setId(queue.getId());
        vo.setRegistrationId(queue.getRegistrationId());
        vo.setQueueNo(queue.getQueueNo());
        vo.setStatus(queue.getStatus());
        vo.setCallCount(queue.getCallCount());
        vo.setLastCallTime(queue.getLastCallTime());
        SysRegistration registration = sysRegistrationService.getById(queue.getRegistrationId());
        if (registration == null) {
            return vo;
        }
        vo.setRegDate(registration.getRegDate());
        vo.setRegPeriod(registration.getRegPeriod());
        vo.setRegistrationStatus(registration.getStatus());
        SysPatient patient = sysPatientService.getById(registration.getPatientId());
        if (patient != null) {
            vo.setPatientName(patient.getPatientName());
        }
        SysUser doctor = sysUserService.getById(registration.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getRealName());
        }
        SysDept dept = sysDeptService.getById(registration.getDeptId());
        if (dept != null) {
            vo.setDeptName(dept.getDeptName());
        }
        return vo;
    }
}
