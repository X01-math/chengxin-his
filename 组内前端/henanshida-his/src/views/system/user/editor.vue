<template>
	<el-form ref="formRef" v-loading="loading" :model="wyform" :rules="rules" label-width="80px">
		<el-form-item label="姓名" prop="realName">
			<el-input v-model="wyform.realName" placeholder="请输入医护姓名"></el-input>
		</el-form-item>
		<el-form-item label="登录密码" prop="password">
			<el-input
				v-model="wyform.password"
				type="password"
				show-password
				:placeholder="wyform.id ? '留空则不修改密码' : '请输入登录密码'"></el-input>
		</el-form-item>
		<el-form-item label="性别" prop="gender">
			<el-select v-model="wyform.gender" placeholder="请选择性别">
				<el-option label="男" value="1"></el-option>
				<el-option label="女" value="2"></el-option>
			</el-select>
		</el-form-item>
		<el-form-item label="手机号" prop="phone">
			<el-input v-model="wyform.phone" placeholder="请输入手机号"></el-input>
		</el-form-item>
		<el-form-item label="邮箱" prop="email">
			<el-input v-model="wyform.email" placeholder="请输入邮箱"></el-input>
		</el-form-item>
		<el-form-item label="所属科室" prop="deptId">
			<el-select v-model="wyform.deptId" placeholder="请选择科室" style="width: 100%;">
				<el-option v-for="item in deptOptions" :key="item.id" :label="item.deptName" :value="item.id"></el-option>
			</el-select>
		</el-form-item>
		<el-form-item label="职称" prop="titleId">
			<el-select v-model="wyform.titleId" placeholder="请选择职称" style="width: 100%;">
				<el-option v-for="item in titleOptions" :key="item.id" :label="item.titleName" :value="item.id"></el-option>
			</el-select>
		</el-form-item>
		<el-form-item label="角色" prop="roleId">
			<el-select v-model="wyform.roleId" placeholder="请选择角色" style="width: 100%;">
				<el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName" :value="item.id"></el-option>
			</el-select>
		</el-form-item>
		<el-form-item label="工号" prop="employeeNo">
			<el-input v-model="wyform.employeeNo" placeholder="请输入工号"></el-input>
		</el-form-item>
		<el-form-item label="出生日期" prop="birthday">
			<el-date-picker
				v-model="wyform.birthday"
				type="date"
				value-format="YYYY-MM-DD"
				placeholder="请选择出生日期"
				style="width: 100%;"></el-date-picker>
		</el-form-item>
		<el-form-item label="家庭住址" prop="address">
			<el-input v-model="wyform.address" placeholder="请输入家庭住址"></el-input>
		</el-form-item>
		<el-form-item label="个人简介" prop="intro">
			<el-input v-model="wyform.intro" type="textarea" :rows="3" placeholder="请输入个人简介"></el-input>
		</el-form-item>
		<el-form-item label="状态">
			<el-switch v-model="wyform.enabled" active-text="启用" inactive-text="禁用"></el-switch>
		</el-form-item>
		<el-form-item>
			<el-button type="primary" plain :icon="Save" :loading="saving" @click="save">保存</el-button>
		</el-form-item>
	</el-form>
</template>

<script setup>
defineOptions({ name: 'UserEditor' })
import { ref, reactive, onMounted } from 'vue'
import Save from '@@/icons/save'
import { get, post } from '@/util/axios'

const props = defineProps({ userId: { type: Number, default: null } })
const emit = defineEmits(['saved'])
const formRef = ref()
const wyform = reactive({ id: null, realName: '', password: '', gender: '', phone: '', email: '', deptId: null, titleId: null, roleId: null, employeeNo: '', birthday: '', address: '', intro: '', enabled: true })
const deptOptions = ref([]), titleOptions = ref([]), roleOptions = ref([])
const loading = ref(false), saving = ref(false)
const rules = {
	realName: [{ required: true, message: '请输入医护姓名', trigger: 'blur' }],
	password: [{ validator: (rule, value, callback) => !wyform.id && !value ? callback(new Error('请输入登录密码')) : callback(), trigger: 'blur' }],
	employeeNo: [
		{ required: true, message: '请输入工号', trigger: 'blur' },
		{ validator: (rule, value, callback) => {
			if (!value) { callback(); return }
			get('/sysUser/check', { column: 'employee_no', value, id: wyform.id }, content => content === false ? callback(new Error('该工号已存在')) : callback(), { success: () => {}, error: () => callback() })
		}, trigger: 'blur' }
	],
	phone: [
		{ required: true, message: '请输入手机号', trigger: 'blur' },
		{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
	],
	email: [
		{ required: true, message: '请输入邮箱', trigger: 'blur' },
		{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
	]
}
onMounted(() => {
	get('/sysDept/listAll', null, c => deptOptions.value = c)
	get('/sysTitle/listAll', null, c => titleOptions.value = c)
	get('/sysRole/listAll', null, c => roleOptions.value = c)
	if (props.userId !== null) getInfo()
})
function getInfo() {
	loading.value = true
	get('/sysUser/getInfo', { id: props.userId }, c => { Object.assign(wyform, c); wyform.password = '' }).finally(() => loading.value = false)
}
async function save() {
	try { await formRef.value.validate() } catch { return }
	const isEdit = wyform.id !== null
	const payload = { realName: wyform.realName, gender: wyform.gender, phone: wyform.phone, email: wyform.email, deptId: wyform.deptId, titleId: wyform.titleId, roleId: wyform.roleId, employeeNo: wyform.employeeNo, birthday: wyform.birthday, address: wyform.address, intro: wyform.intro, enabled: wyform.enabled }
	if (isEdit) payload.id = wyform.id
	if (wyform.password) payload.password = wyform.password
	saving.value = true
	post(isEdit ? '/sysUser/update' : '/sysUser/add', payload, () => emit('saved')).finally(() => saving.value = false)
}
</script>

<style scoped lang="scss">
</style>
