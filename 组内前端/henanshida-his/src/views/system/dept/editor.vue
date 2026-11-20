<template>
	<el-form ref="formRef" v-loading="loading" :model="wyform" :rules="rules" label-width="80px">
		<el-form-item label="科室名称" prop="deptName">
			<el-input v-model="wyform.deptName" placeholder="请输入科室名称"></el-input>
		</el-form-item>
		<el-form-item label="科室编码" prop="deptCode">
			<el-input v-model="wyform.deptCode" placeholder="请输入科室编码"></el-input>
		</el-form-item>
		<el-form-item label="类别" prop="deptType">
			<el-select v-model="wyform.deptType" placeholder="请选择科室类别">
				<el-option label="临床科室" value="1"></el-option>
				<el-option label="行政科室" value="2"></el-option>
				<el-option label="医技科室" value="3"></el-option>
			</el-select>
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
import { ref, reactive, onMounted } from 'vue'
import Save from '@@/icons/save'
import { get, post } from '@/util/axios'

const props = defineProps({
	deptId: {
		type: Number,
		default: null
	}
})
const emit = defineEmits(['saved'])
const formRef = ref()
const wyform = reactive({
	id: null,
	deptName: '',
	deptCode: '',
	deptType: '',
	enabled: true
})
function uniqueRule(column, message) {
	return {
		validator: (rule, value, callback) => {
			if (!value) {
				callback()
				return
			}
			get('/sysDept/check', { column, value, id: wyform.id }, content => {
				if (content === false) {
					callback(new Error(message))
				} else {
					callback()
				}
			}, {
				success: () => {},
				error: () => callback()
			})
		},
		trigger: 'blur'
	}
}
const rules = {
	deptName: [
		{ required: true, message: '请输入科室名称', trigger: 'blur' },
		uniqueRule('dept_name', '该科室名称已存在')
	],
	deptCode: [
		{ required: true, message: '请输入科室编码', trigger: 'blur' },
		uniqueRule('dept_code', '该科室编码已存在')
	],
	deptType: [{ required: true, message: '请选择科室类别', trigger: 'change' }]
}
const loading = ref(false)
const saving = ref(false)

onMounted(() => {
	if (props.deptId !== null) {
		getInfo()
	}
})

function getInfo() {
	loading.value = true
	get('/sysDept/getInfo', { id: props.deptId }, content => {
		Object.assign(wyform, content)
	}).finally(() => {
		loading.value = false
	})
}

async function save() {
	try {
		await formRef.value.validate()
	} catch {
		return
	}

	const isEdit = wyform.id !== null
	const payload = {
		deptName: wyform.deptName,
		deptCode: wyform.deptCode,
		deptType: wyform.deptType,
		enabled: wyform.enabled
	}
	if (isEdit) {
		payload.id = wyform.id
	}
	saving.value = true
	post(isEdit ? '/sysDept/update' : '/sysDept/add', payload, () => {
		emit('saved')
	}).finally(() => {
		saving.value = false
	})
}
</script>

<style scoped lang="scss">
</style>
