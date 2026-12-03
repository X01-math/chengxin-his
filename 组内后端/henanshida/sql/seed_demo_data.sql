SET client_encoding TO 'UTF8';

-- 1. 医生角色
INSERT INTO sys_role (role_name, role_code, remark, enabled)
SELECT '医生', 'DOCTOR', '医生角色', true
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'DOCTOR');

-- 2. 科室
INSERT INTO sys_dept (dept_name, dept_code, dept_type, enabled)
SELECT v.dept_name, v.dept_code, '1', true
FROM (VALUES ('内科','DEPT_NK'),('外科','DEPT_WK'),('儿科','DEPT_EK'),('骨科','DEPT_GK'),('皮肤科','DEPT_PFK')) AS v(dept_name, dept_code)
WHERE NOT EXISTS (SELECT 1 FROM sys_dept d WHERE d.dept_code = v.dept_code);

-- 3. 职称
INSERT INTO sys_title (title_name, reg_level, reg_fee, description, enabled)
SELECT v.title_name, v.reg_level, v.reg_fee, v.description, true
FROM (VALUES ('主任医师','正高',50.00,'主任医师门诊'),('副主任医师','副高',30.00,'副主任医师门诊'),('主治医师','中级',20.00,'主治医师门诊')) AS v(title_name, reg_level, reg_fee, description)
WHERE NOT EXISTS (SELECT 1 FROM sys_title t WHERE t.title_name = v.title_name);

-- 4. 医生账号（密码与 admin 相同，即 123456）
INSERT INTO sys_user (real_name, password, phone, email, gender, dept_id, title_id, role_id, employee_no, intro, enabled)
SELECT v.real_name, (SELECT password FROM sys_user WHERE employee_no='admin'), v.phone, v.email, v.gender,
       (SELECT id FROM sys_dept WHERE dept_code = v.dept_code),
       (SELECT id FROM sys_title WHERE title_name = v.title_name),
       (SELECT id FROM sys_role WHERE role_code = 'DOCTOR'),
       v.employee_no, v.intro, true
FROM (VALUES
 ('张伟','13800000011','doctor01@medicloud.com','1','DEPT_NK','主任医师','doctor01','擅长高血压、糖尿病等内科常见病诊治'),
 ('李静','13800000012','doctor02@medicloud.com','2','DEPT_NK','副主任医师','doctor02','擅长呼吸系统疾病诊治'),
 ('王强','13800000013','doctor03@medicloud.com','1','DEPT_WK','主任医师','doctor03','擅长普外科、微创手术'),
 ('赵敏','13800000014','doctor04@medicloud.com','2','DEPT_EK','副主任医师','doctor04','擅长儿童常见病与生长发育'),
 ('刘洋','13800000015','doctor05@medicloud.com','1','DEPT_GK','主治医师','doctor05','擅长骨折、关节疾病诊治'),
 ('陈晨','13800000016','doctor06@medicloud.com','2','DEPT_PFK','主治医师','doctor06','擅长皮炎、湿疹等皮肤疾病')
) AS v(real_name,phone,email,gender,dept_code,title_name,employee_no,intro)
WHERE NOT EXISTS (SELECT 1 FROM sys_user u WHERE u.employee_no = v.employee_no);

-- 5. 未来 7 天排班：每位医生上午、下午各一个时段
INSERT INTO sys_schedule (doctor_id, dept_id, work_date, period, start_time, end_time, quota, booked_count, enabled)
SELECT u.id, u.dept_id, d::date,
       CASE WHEN p = 1 THEN '1' ELSE '2' END,
       CASE WHEN p = 1 THEN '08:00'::time ELSE '14:00'::time END,
       CASE WHEN p = 1 THEN '12:00'::time ELSE '17:30'::time END,
       20, 0, true
FROM sys_user u
CROSS JOIN generate_series(CURRENT_DATE + 1, CURRENT_DATE + 7, interval '1 day') AS d
CROSS JOIN generate_series(1, 2) AS p
WHERE u.employee_no LIKE 'doctor%'
ON CONFLICT (doctor_id, work_date, period) DO NOTHING;
