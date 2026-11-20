package com.neuedu.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysDept;
import com.neuedu.entity.SysPatient;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysSchedule;
import com.neuedu.entity.SysTitle;
import com.neuedu.entity.SysUser;
import com.neuedu.mapper.SysScheduleMapper;
import com.neuedu.vo.RegistrationVO;
import com.neuedu.vo.ScheduleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 患者门户业务服务：患者首页资料、科室/医生/排班查询、预约挂号与取消挂号。
 *
 * <p>设计要点：</p>
 * <ul>
 *   <li>本类只做"按患者视角"的数据组装与业务规则，底层表操作全部复用管理端的
 *       {@code SysDeptService}/{@code SysUserService}/{@code SysScheduleService}/{@code SysRegistrationService}，
 *       不另建一套患者侧 DAO，避免两套逻辑漂移。</li>
 *   <li>所有查询都以患者主键为输入，不接受前端传入的 patientId，防止越权查询他人数据。</li>
 *   <li>写操作（挂号、取消）都是 {@code @Transactional}，且号源扣减走
 *       {@link SysScheduleMapper#incrementBooked} 的条件更新，依赖数据库行级原子性防超卖。</li>
 * </ul>
 */
@Service
public class PatientPortalService {
    private final SysDeptService deptService;
    private final SysUserService userService;
    private final SysPatientService patientService;
    private final SysTitleService titleService;
    private final SysScheduleService scheduleService;
    private final SysRegistrationService registrationService;
    private final SysScheduleMapper scheduleMapper;
    private final PatientPaymentService paymentService;

    /**
     * 构造器注入。其中 {@link SysScheduleMapper} 是唯一直接注入的 Mapper，
     * 因为号源增减需要用条件 UPDATE 保证原子性，不能走"先查后改"的 Service 方式。
     *
     * @param deptService         科室服务
     * @param userService         用户（医生）服务
     * @param patientService      患者档案服务
     * @param titleService        职称服务，用于取挂号费
     * @param scheduleService     排班服务
     * @param registrationService 挂号记录服务
     * @param scheduleMapper      排班 Mapper，提供原子增减号源的方法
     * @param paymentService      支付服务，为挂号记录创建并处理支付单
     */
    public PatientPortalService(SysDeptService deptService, SysUserService userService,
                                SysPatientService patientService, SysTitleService titleService,
                                SysScheduleService scheduleService, SysRegistrationService registrationService,
                                SysScheduleMapper scheduleMapper, PatientPaymentService paymentService) {
        this.deptService = deptService;
        this.userService = userService;
        this.patientService = patientService;
        this.titleService = titleService;
        this.scheduleService = scheduleService;
        this.registrationService = registrationService;
        this.scheduleMapper = scheduleMapper;
        this.paymentService = paymentService;
    }

    /**
     * 查询患者本人档案。
     *
     * @param patientId 患者主键，来自登录态而非前端入参
     * @return 患者档案实体；不存在时返回 {@code null}
     */
    public SysPatient profile(Long patientId) {
        return patientService.getById(patientId);
    }

    /**
     * 查询可挂号的科室（仅启用状态），按 id 升序。
     *
     * @return 科室列表，用于患者首页/科室选择器
     */
    public List<SysDept> departments() {
        return deptService.list(QueryWrapper.create().eq("enabled", true).orderBy("id", true));
    }

    /**
     * 查询医生列表，按科室、id 升序。
     *
     * <p>过滤条件 {@code patientId == null} 是关键：患者账号本身也是 sys_user 里的一行，
     * 若不排除会把"演示患者"这类账号当成医生展示出来。</p>
     *
     * <p>实现上先批量查用户，再逐个查科室与职称（N+1 查询）。数据量小可接受，
     * 医生数量上来后建议改成一次性批量取科室/职称做本地映射。</p>
     *
     * @param deptId 科室主键，可为空表示不限科室
     * @return 医生简要信息列表，每项含 id、姓名、科室 id/名称、职称名称、挂号费、简介
     */
    public List<Map<String, Object>> doctors(Long deptId) {
        QueryWrapper query = QueryWrapper.create().eq("enabled", true).isNotNull("dept_id");
        if (deptId != null) {
            query.eq("dept_id", deptId);
        }
        query.orderBy("dept_id", true).orderBy("id", true);
        //Java流
        return userService.list(query).stream().filter(doctor -> doctor.getPatientId() == null).map(doctor -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", doctor.getId());
            item.put("realName", doctor.getRealName());
            item.put("deptId", doctor.getDeptId());
            item.put("intro", doctor.getIntro());
            SysDept dept = deptService.getById(doctor.getDeptId());
            SysTitle title = doctor.getTitleId() == null ? null : titleService.getById(doctor.getTitleId());
            item.put("deptName", dept == null ? "" : dept.getDeptName());
            item.put("titleName", title == null ? "" : title.getTitleName());
            item.put("regFee", title == null ? 0 : title.getRegFee());
            return item;
        }).toList();
    }

    /**
     * 查询排班，供预约流程选择时段。
     *
     * <p>时间过滤规则：不传日期时只看"今天及以后"（{@code work_date >= 今天}），
     * 避免患者看到历史排班；传日期时按精确日期匹配。</p>
     *
     * <p>返回前会剔除医生档案不存在的"孤儿排班"，并用一次批量查询补齐医生姓名与科室名，
     * 避免逐条查库。</p>
     *
     * @param deptId   科室主键，可为空
     * @param doctorId 医生主键，可为空
     * @param workDate 出诊日期，可为空
     * @return 排班视图列表，按日期、开始时间、id 升序
     */
    public List<ScheduleVO> schedules(Long deptId, Long doctorId, LocalDate workDate) {
        QueryWrapper query = QueryWrapper.create().eq("enabled", true)
                .orderBy("work_date", true).orderBy("start_time", true).orderBy("id", true);
        if (workDate == null) {
            query.ge("work_date", LocalDate.now());
        } else {
            query.eq("work_date", workDate);
        }
        if (deptId != null) {
            query.eq("dept_id", deptId);
        }
        if (doctorId != null) {
            query.eq("doctor_id", doctorId);
        }
        List<SysSchedule> schedules = scheduleService.list(query);
        Map<Long, SysUser> doctors = userService.listByIds(schedules.stream().map(SysSchedule::getDoctorId)
                        .filter(java.util.Objects::nonNull).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(SysUser::getId, item -> item));
        return schedules.stream().filter(schedule -> doctors.containsKey(schedule.getDoctorId())).map(schedule -> {
            ScheduleVO item = new ScheduleVO();
            BeanUtils.copyProperties(schedule, item);
            SysUser doctor = doctors.get(schedule.getDoctorId());
            item.setDoctorName(doctor.getRealName());
            SysDept dept = deptService.getById(schedule.getDeptId());
            item.setDeptName(dept == null ? "" : dept.getDeptName());
            return item;
        }).toList();
    }

    /**
     * 查询患者本人的挂号记录。
     *
     * <p>强制以 {@code patient_id} 作为过滤条件，患者只能看到自己的记录；
     * 记录详情统一走 {@link SysRegistrationService#getDetailById} 组装 VO，保证与管理端展示一致。</p>
     *
     * <p>注意：当前未做分页，记录累积后会一次全量返回，后续建议补充 pageNo/pageSize。</p>
     *
     * @param patientId 患者主键，来自登录态
     * @param status    挂号状态过滤，可为空
     * @return 挂号记录视图列表，按 id 倒序
     */
    public List<RegistrationVO> registrations(Long patientId, String status) {
        QueryWrapper query = QueryWrapper.create().eq("patient_id", patientId).orderBy("id", false);
        if (status != null && !status.isBlank()) {
            query.eq("status", status.trim());
        }
        List<RegistrationVO> records = registrationService.list(query).stream()
                .map(item -> registrationService.getDetailById(item.getId())).toList();
        return paymentService.attachPayments(records);
    }

    /**
     * 预约挂号：校验排班与医生 → 防重复挂号 → 原子扣号 → 落挂号记录。
     *
     * <p>顺序设计的理由：先做廉价校验，再扣号源，最后落库；扣号源（条件 UPDATE）放在落库之前，
     * 一旦号满会立即失败并抛出异常，整个事务回滚，不会出现"扣了号却没记录"的情况。</p>
     *
     * <p>防重复规则：同一患者 + 同一医生 + 同一就诊日期 + 同一时段 + 状态为"1（已挂号）"即视为重复，
     * 不支持重复挂同一时段。</p>
     *
     * @param patientId  患者主键，来自登录态
     * @param scheduleId 排班主键
     * @return 新建挂号记录的完整视图（含患者信息、科室、医生、职称、挂号费快照）
     * @throws IllegalArgumentException 排班不可预约、医生不可预约、重复挂号、号源已满时抛出（提示语可直接展示）
     * @throws IllegalStateException    落库失败时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public RegistrationVO book(Long patientId, Long scheduleId) {
        SysSchedule schedule = scheduleService.getById(scheduleId);
        //排班是否存在||排班是否可用||排班是否过期
        if (schedule == null || !Boolean.TRUE.equals(schedule.getEnabled())
                || schedule.getWorkDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("该排班不可预约，请选择其他时间");
        }
        //医生呢是否存在||医生是否可用
        SysUser doctor = userService.getById(schedule.getDoctorId());
        if (doctor == null || !Boolean.TRUE.equals(doctor.getEnabled())) {
            throw new IllegalArgumentException("该医生暂不可预约");
        }
        long duplicate = registrationService.count(QueryWrapper.create().eq("patient_id", patientId)
                .eq("doctor_id", schedule.getDoctorId()).eq("reg_date", schedule.getWorkDate())
                .eq("reg_period", schedule.getPeriod()).eq("status", "1"));
        if (duplicate > 0) {
            throw new IllegalArgumentException("您已预约该时段，请勿重复挂号");
        }
        if (scheduleMapper.incrementBooked(scheduleId) != 1) {
            throw new IllegalArgumentException("该时段号源已满，请选择其他时间");
        }
        SysRegistration registration = SysRegistration.builder().patientId(patientId)
                .doctorId(schedule.getDoctorId()).regDate(schedule.getWorkDate())
                .regPeriod(schedule.getPeriod()).regType("1")
                .regNo("REG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")))
                .status("1").build();
        if (!registrationService.add(registration, patientService.getById(patientId))) {
            throw new IllegalStateException("预约失败，请稍后重试");
        }
        paymentService.create(registration);
        RegistrationVO detail = registrationService.getDetailById(registration.getId());
        return paymentService.attachPayment(detail);
    }

    /**
     * 模拟支付挂号费。
     *
     * @param patientId 患者主键，来自登录态
     * @param paymentNo 支付单号
     * @return 支付成功后的支付单
     */
    public com.neuedu.entity.SysPayment mockPay(Long patientId, String paymentNo) {
        return paymentService.mockPay(patientId, paymentNo);
    }

    /**
     * 创建支付宝当面付二维码。
     *
     * @param patientId 患者主键，来自登录态
     * @param paymentNo 支付单号
     * @return 支付宝二维码内容、支付单号、金额和状态
     */
    public Map<String, Object> createAlipayQrCode(Long patientId, String paymentNo) {
        return paymentService.createAlipayQrCode(patientId, paymentNo);
    }

    /**
     * 创建支付宝网页收银台支付表单。
     *
     * @param patientId 患者主键，来自登录态
     * @param paymentNo 支付单号
     * @return 含支付宝自动提交表单 HTML 的 Map
     */
    public Map<String, Object> createAlipayPage(Long patientId, String paymentNo) {
        return paymentService.createAlipayPage(patientId, paymentNo);
    }

    /**
     * 查询支付宝订单支付结果，并在支付成功后落库。
     *
     * @param patientId 患者主键，来自登录态
     * @param paymentNo 支付单号
     * @return 最新支付单
     */
    public com.neuedu.entity.SysPayment queryAlipayPayment(Long patientId, String paymentNo) {
        return paymentService.queryAlipayPayment(patientId, paymentNo);
    }

    /**
     * 取消本人挂号，并把号源回补到对应排班。
     *
     * <p>三重校验：记录存在且属于当前患者（防越权）、状态为"1（已挂号）"（防重复取消）、
     * 就诊日期不早于今天（已就诊/已过期不可取消）。取消采用状态置为"3"的软删除，不物理删除记录。</p>
     *
     * <p>回补号源时是用"医生 + 就诊日期 + 时段"反查排班，而不是挂号记录上的排班 id——
     * 因为 {@code sys_registration} 目前没有 schedule_id 字段；若同一医生同一天同一时段存在多条排班，
     * 这里只能回补到其中一条。后续建议给挂号表补 schedule_id 以精确定位。</p>
     *
     * @param patientId      患者主键，来自登录态
     * @param registrationId 挂号记录主键
     * @throws IllegalArgumentException 记录不存在、不属于本人、状态不可取消、已过就诊日期时抛出
     * @throws IllegalStateException    状态更新失败时抛出
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long patientId, Long registrationId) {
        SysRegistration registration = registrationService.getById(registrationId);
        //挂号记录存在||是患者本人||挂号记录是1
        if (registration == null || !patientId.equals(registration.getPatientId()) || !"1".equals(registration.getStatus())) {
            throw new IllegalArgumentException("该挂号记录不存在或当前状态不可取消");
        }
        //挂号日期不能过期
        if (registration.getRegDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("已过就诊日期的挂号不能取消");
        }
        //执行取消操作（将状态设置为3），不成功抛错
        if (!registrationService.updateStatus(registrationId, "3")) {
            throw new IllegalStateException("取消挂号失败，请稍后重试");
        }
        paymentService.closeOrRefund(patientId, registrationId, "患者取消挂号");
        //结束后给对应医生的排班记录-1
        SysSchedule schedule = scheduleService.getOne(QueryWrapper.create()
                .eq("doctor_id", registration.getDoctorId()).eq("work_date", registration.getRegDate())
                .eq("period", registration.getRegPeriod()));
        if (schedule != null) {
            scheduleMapper.decrementBooked(schedule.getId());
        }
    }
}
