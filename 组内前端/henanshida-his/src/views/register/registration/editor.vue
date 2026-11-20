<template>
	<el-form ref="formRef" v-loading="loading" :model="wyform" :rules="rules" label-width="90px">
		<el-divider content-position="left">患者信息</el-divider>
		<el-row :gutter="12">
			<el-col :span="12">
				<el-form-item label="身份证号" prop="idCard">
					<el-input v-model="wyform.idCard" :disabled="isEdit" placeholder="输入身份证号自动识别患者" @blur="lookupPatient"></el-input>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="患者姓名" prop="patientName">
					<el-input v-model="wyform.patientName" :disabled="isEdit" placeholder="请输入患者姓名"></el-input>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="性别" prop="gender">
					<el-select v-model="wyform.gender" :disabled="isEdit" placeholder="请选择性别" style="width: 100%;">
						<el-option label="男" value="1"></el-option>
						<el-option label="女" value="2"></el-option>
					</el-select>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="出生日期" prop="birthday">
					<el-date-picker
						v-model="wyform.birthday"
						:disabled="isEdit"
						type="date"
						value-format="YYYY-MM-DD"
						placeholder="请选择出生日期"
						style="width: 100%;"></el-date-picker>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="联系电话" prop="phone">
					<el-input v-model="wyform.phone" :disabled="isEdit" placeholder="请输入联系电话"></el-input>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="家庭住址" prop="address">
					<el-input v-model="wyform.address" :disabled="isEdit" placeholder="请输入家庭住址"></el-input>
				</el-form-item>
			</el-col>
		</el-row>
		<el-divider content-position="left">挂号信息</el-divider>
		<el-row :gutter="12">
			<el-col :span="12">
				<el-form-item label="挂号日期" prop="regDate">
					<el-date-picker
						v-model="wyform.regDate"
						type="date"
						value-format="YYYY-MM-DD"
						placeholder="请选择挂号日期"
						style="width: 100%;"></el-date-picker>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="时段" prop="regPeriod">
					<el-select v-model="wyform.regPeriod" placeholder="请选择时段" style="width: 100%;">
						<el-option label="上午" value="1"></el-option>
						<el-option label="下午" value="2"></el-option>
						<el-option label="夜间" value="3"></el-option>
					</el-select>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="就诊类型" prop="regType">
					<el-select v-model="wyform.regType" placeholder="请选择就诊类型" style="width: 100%;">
						<el-option label="初诊" value="1"></el-option>
						<el-option label="复诊" value="2"></el-option>
					</el-select>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="挂号科室" prop="deptId">
					<el-select v-model="wyform.deptId" placeholder="请选择科室" style="width: 100%;" @change="loadDoctors">
						<el-option v-for="item in deptOptions" :key="item.id" :label="item.deptName" :value="item.id"></el-option>
					</el-select>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="接诊医生" prop="doctorId">
					<el-select v-model="wyform.doctorId" placeholder="请先选择科室" style="width: 100%;">
						<el-option v-for="item in doctorOptions" :key="item.id" :label="item.realName" :value="item.id"></el-option>
					</el-select>
				</el-form-item>
			</el-col>
			<el-col :span="12">
				<el-form-item label="挂号费">
					<el-input :model-value="regFee ? '￥' + regFee : ''" disabled placeholder="选择医生后自动带出"></el-input>
				</el-form-item>
			</el-col>
			<el-col :span="24">
				<el-form-item label="备注" prop="remark">
					<el-input v-model="wyform.remark" type="textarea" :rows="2" placeholder="请输入备注"></el-input>
				</el-form-item>
			</el-col>
		</el-row>
		<el-form-item>
			<el-button type="primary" plain :icon="Save" :loading="saving" @click="save">保存</el-button>
		</el-form-item>
	</el-form>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import Save from '@@/icons/save'
import { get, post } from '@/util/axios'

const props = defineProps({
	registrationId: {
		type: Number,
		default: null
	}
})
const emit = defineEmits(['saved'])
const formRef = ref()
const isEdit = computed(() => props.registrationId !== null)
const wyform = reactive({
	id: null,
	idCard: '',
	patientName: '',
	gender: '',
	birthday: '',
	phone: '',
	address: '',
	regDate: '',
	regPeriod: '',
	regType: '',
	deptId: null,
	doctorId: null,
	remark: ''
})
const deptOptions = ref([])
const doctorOptions = ref([])
const titleOptions = ref([])
const loading = ref(false)
const saving = ref(false)
const rules = {
	patientName: [{ required: true, message: '请输入患者姓名', trigger: 'blur' }],
	regDate: [{ required: true, message: '请选择挂号日期', trigger: 'change' }],
	regPeriod: [{ required: true, message: '请选择时段', trigger: 'change' }],
	regType: [{ required: true, message: '请选择就诊类型', trigger: 'change' }],
	deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
	doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }]
}

const regFee = computed(() => {
	const doctor = doctorOptions.value.find(item => item.id === wyform.doctorId)
	if (!doctor || !doctor.titleId) {
		return ''
	}
	const title = titleOptions.value.find(item => item.id === doctor.titleId)
	return title ? title.regFee : ''
})

onMounted(() => {
	loadDeptOptions()
	loadTitleOptions()
	if (isEdit.value) {
		getInfo()
	} else {
		const today = new Date()
		const month = String(today.getMonth() + 1).padStart(2, '0')
		const day = String(today.getDate()).padStart(2, '0')
		wyform.regDate = `${today.getFullYear()}-${month}-${day}`
	}
})

function loadDeptOptions() {
	get('/sysDept/listAll', null, content => {
		deptOptions.value = content
	})
}

function loadTitleOptions() {
	get('/sysTitle/listAll', null, content => {
		titleOptions.value = content
	})
}

function getInfo() {
	loading.value = true
	get('/sysRegistration/getInfo', { id: props.registrationId }, content => {
		Object.assign(wyform, {
			id: content.id,
			idCard: content.idCard || '',
			patientName: content.patientName || '',
			gender: content.gender || '',
			birthday: content.birthday || '',
			phone: content.phone || '',
			address: content.address || '',
			regDate: content.regDate || '',
			regPeriod: content.regPeriod || '',
			regType: content.regType || '',
			deptId: content.deptId,
			doctorId: content.doctorId,
			remark: content.remark || ''
		})
		queryDoctors()
	}).finally(() => {
		loading.value = false
	})
}

function lookupPatient() {
	if (isEdit.value) {
		return
	}
	const idCard = wyform.idCard.trim()
	if (!idCard) {
		return
	}
	get('/sysRegistration/patient', { idCard }, content => {
		if (content) {
			wyform.patientName = content.patientName || ''
			wyform.gender = content.gender || ''
			wyform.birthday = content.birthday || ''
			wyform.phone = content.phone || ''
			wyform.address = content.address || ''
		}
	})
}

function queryDoctors() {
	doctorOptions.value = []
	if (!wyform.deptId) {
		return
	}
	get('/sysUser/getByDept', { deptId: wyform.deptId }, content => {
		doctorOptions.value = content
	})
}

function loadDoctors() {
	wyform.doctorId = null
	queryDoctors()
}

async function save() {
	try {
		await formRef.value.validate()
	} catch {
		return
	}

	const registration = {
		regDate: wyform.regDate,
		regPeriod: wyform.regPeriod,
		regType: wyform.regType,
		deptId: wyform.deptId,
		doctorId: wyform.doctorId,
		remark: wyform.remark
	}
	const payload = isEdit.value ? { id: wyform.id, ...registration } : {
		idCard: wyform.idCard,
		patientName: wyform.patientName,
		gender: wyform.gender,
		birthday: wyform.birthday,
		phone: wyform.phone,
		address: wyform.address,
		...registration
	}
	saving.value = true
	post(isEdit.value ? '/sysRegistration/update' : '/sysRegistration/add', payload, () => {
		emit('saved')
	}).finally(() => {
		saving.value = false
	})
}
</script>

<style scoped lang="scss">
</style>
