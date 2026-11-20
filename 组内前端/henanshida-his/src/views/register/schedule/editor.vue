<template>
	<el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
		<el-form-item label="科室" prop="deptId"><el-select v-model="form.deptId" style="width: 100%" @change="loadDoctors"><el-option v-for="item in depts" :key="item.id" :label="item.deptName" :value="item.id" /></el-select></el-form-item>
		<el-form-item label="医生" prop="doctorId"><el-select v-model="form.doctorId" style="width: 100%"><el-option v-for="item in doctors" :key="item.id" :label="item.realName" :value="item.id" /></el-select></el-form-item>
		<el-form-item label="日期" prop="workDate"><el-date-picker v-model="form.workDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
		<el-form-item label="时段" prop="period"><el-select v-model="form.period" style="width: 100%"><el-option label="上午" value="1" /><el-option label="下午" value="2" /><el-option label="夜间" value="3" /></el-select></el-form-item>
		<el-form-item label="开始时间" prop="startTime"><el-time-picker v-model="form.startTime" value-format="HH:mm:ss" style="width: 100%" /></el-form-item>
		<el-form-item label="结束时间" prop="endTime"><el-time-picker v-model="form.endTime" value-format="HH:mm:ss" style="width: 100%" /></el-form-item>
		<el-form-item label="号源数量" prop="quota"><el-input-number v-model="form.quota" :min="1" /></el-form-item>
		<el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
		<el-form-item label="状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" /></el-form-item>
		<el-button type="primary" :loading="saving" @click="save">保存</el-button>
	</el-form>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessage } from 'element-plus'
const props = defineProps({ scheduleId: { type: Number, default: null } })
const emit = defineEmits(['saved'])
const formRef = ref(), depts = ref([]), doctors = ref([]), saving = ref(false)
const form = reactive({ id: null, deptId: null, doctorId: null, workDate: '', period: '', startTime: '', endTime: '', quota: 20, remark: '', enabled: true })
const required = message => [{ required: true, message, trigger: 'change' }]
const rules = { deptId: required('请选择科室'), doctorId: required('请选择医生'), workDate: required('请选择日期'), period: required('请选择时段'), startTime: required('请选择开始时间'), endTime: required('请选择结束时间'), quota: required('请输入号源数量') }
get('/sysDept/listAll', null, c => depts.value = c)
if (props.scheduleId) get('/sysSchedule/getInfo', { id: props.scheduleId }, c => { Object.assign(form, c); queryDoctors() })
function queryDoctors() { if (form.deptId) get('/sysUser/getByDept', { deptId: form.deptId }, c => doctors.value = c) }
function loadDoctors() { form.doctorId = null; doctors.value = []; queryDoctors() }
async function save() {
	try { await formRef.value.validate() } catch { return }
	const available = await get('/sysSchedule/check', { doctorId: form.doctorId, workDate: form.workDate, period: form.period, id: form.id })
	if (!available) { ElMessage.error('该医生在此日期和时段已有排班'); return }
	saving.value = true
	post(form.id ? '/sysSchedule/update' : '/sysSchedule/add', form, () => emit('saved')).finally(() => saving.value = false)
}
</script>
