<template>
	<el-space
		v-loading.fullscreen.lock="loading"
		direction="vertical"
		alignment="normal"
		size="large">
		<el-space>
			<el-input style="width: 180px;" v-model="patientName" placeholder="患者姓名" @keydown.enter.exact="search" />
			<el-date-picker
				v-model="regDate"
				type="date"
				value-format="YYYY-MM-DD"
				placeholder="挂号日期"
				style="width: 150px;"></el-date-picker>
			<el-select v-model="status" placeholder="状态" clearable style="width: 120px;">
				<el-option label="待就诊" value="1"></el-option>
				<el-option label="已完成" value="2"></el-option>
				<el-option label="已取消" value="3"></el-option>
			</el-select>
			<el-button type="primary" plain :icon="Search" @click="search">查询</el-button>
			<el-button plain :icon="RefreshLeft" @click="reset">重置</el-button>
			<el-button type="success" :icon="Plus" plain @click="add">挂号</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="挂号单号" prop="regNo" width="170" show-overflow-tooltip></el-table-column>
			<el-table-column label="患者姓名" prop="patientName"></el-table-column>
			<el-table-column label="性别">
				<template #default="{ row }">{{ gender_dict[row.gender] || '未知' }}</template>
			</el-table-column>
			<el-table-column label="联系电话" prop="phone" show-overflow-tooltip></el-table-column>
			<el-table-column label="科室" prop="deptName"></el-table-column>
			<el-table-column label="医生" prop="doctorName"></el-table-column>
			<el-table-column label="职称" prop="titleName"></el-table-column>
			<el-table-column label="挂号费">
				<template #default="{ row }">￥{{ row.regFee }}</template>
			</el-table-column>
			<el-table-column label="挂号日期" prop="regDate"></el-table-column>
			<el-table-column label="时段">
				<template #default="{ row }">{{ period_dict[row.regPeriod] || row.regPeriod }}</template>
			</el-table-column>
			<el-table-column label="类型">
				<template #default="{ row }">{{ type_dict[row.regType] || row.regType }}</template>
			</el-table-column>
			<el-table-column label="状态">
				<template #default="{ row }">
					<el-tag v-if="row.status === '1'" type="warning">待就诊</el-tag>
					<el-tag v-else-if="row.status === '2'" type="success">已完成</el-tag>
					<el-tag v-else-if="row.status === '3'" type="info">已取消</el-tag>
					<el-tag v-else type="danger">{{ row.status }}</el-tag>
				</template>
			</el-table-column>
			<el-table-column label="操作" width="220" fixed="right">
				<template #default="{ row }">
					<template v-if="row.status === '1'">
						<el-button type="primary" link @click="edit(row)">编辑</el-button>
						<el-button type="success" link @click="finish(row)">完成就诊</el-button>
						<el-button type="danger" link @click="cancel(row)">取消挂号</el-button>
					</template>
					<span v-else>-</span>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			background
			:total="data.totalRow"
			:page-count="data.totalPage"
			:page-size="params.pageSize"
			v-model:current-page="params.pageNo"
			@current-change="getTableData"></el-pagination>
		<el-dialog
			v-model="visible"
			:title="currentId ? '修改挂号' : '门诊挂号'"
			:close-on-click-modal="false"
			width="640px">
			<registration-editor v-if="visible" :registration-id="currentId" @saved="handleSaved" />
		</el-dialog>
	</el-space>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import { Search, Plus, RefreshLeft } from '@element-plus/icons-vue'
import RegistrationEditor from './editor'

const loading = ref(false)
const visible = ref(false)
const currentId = ref(null)
const patientName = ref('')
const regDate = ref('')
const status = ref('')
const data = reactive({
	records: [],
	totalPage: 0,
	totalRow: 0
})
const params = reactive({
	pageNo: 1,
	pageSize: 10,
	patientName: '',
	regDate: '',
	status: ''
})
const gender_dict = {
	'0': '未知',
	'1': '男',
	'2': '女'
}
const period_dict = {
	'1': '上午',
	'2': '下午',
	'3': '夜间'
}
const type_dict = {
	'1': '初诊',
	'2': '复诊'
}

getTableData()

function getTableData() {
	loading.value = true
	get('/sysRegistration/list', params, content => {
		data.records = content.records
		data.totalPage = content.totalPage
		data.totalRow = content.totalRow
	}).finally(() => {
		loading.value = false
	})
}

function search() {
	params.patientName = patientName.value
	params.regDate = regDate.value || ''
	params.status = status.value || ''
	params.pageNo = 1
	getTableData()
}

function reset() {
	patientName.value = ''
	regDate.value = ''
	status.value = ''
	search()
}

function add() {
	currentId.value = null
	visible.value = true
}

function edit(row) {
	currentId.value = row.id
	visible.value = true
}

function handleSaved() {
	visible.value = false
	getTableData()
}

async function finish(row) {
	try {
		await ElMessageBox.confirm(`确定完成患者“${row.patientName}”的就诊吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'success'
		})
	} catch {
		return
	}
	post('/sysRegistration/finish', { id: row.id }, () => {
		getTableData()
	})
}

async function cancel(row) {
	try {
		await ElMessageBox.confirm(`确定取消患者“${row.patientName}”的挂号吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		})
	} catch {
		return
	}
	post('/sysRegistration/cancel', { id: row.id }, () => {
		getTableData()
	})
}
</script>

<style scoped lang="scss">
</style>
