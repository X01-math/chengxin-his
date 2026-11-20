<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-input v-model="patientName" clearable placeholder="患者姓名" style="width: 170px" @keydown.enter.exact="search" />
			<el-select v-model="status" clearable placeholder="全部队列状态" style="width: 150px"><el-option label="待叫号" value="0" /><el-option label="已叫号" value="1" /><el-option label="已完成" value="2" /><el-option label="已过号" value="3" /></el-select>
			<el-button type="primary" plain @click="search">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
			<el-button type="success" @click="callNext">呼叫下一位</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="队列号" prop="queueNo" />
			<el-table-column label="患者" prop="patientName" />
			<el-table-column label="科室" prop="deptName" />
			<el-table-column label="医生" prop="doctorName" />
			<el-table-column label="日期" prop="regDate" />
			<el-table-column label="呼叫次数" prop="callCount" width="90" />
			<el-table-column label="最近呼叫" prop="lastCallTime" width="180" />
			<el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="tagType(row.status)">{{ statuses[row.status] }}</el-tag></template></el-table-column>
			<el-table-column label="操作" width="200" fixed="right"><template #default="{ row }"><template v-if="row.registrationStatus === '1' && row.status !== '2'"><el-button type="primary" link @click="action('/sysQueue/call', row.id)">叫号</el-button><el-button type="warning" link @click="action('/sysQueue/pass', row.id)">过号</el-button><el-button type="success" link @click="action('/sysQueue/complete', row.id)">完成</el-button></template><span v-else>-</span></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
	</el-space>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
const loading = ref(false), status = ref(''), patientName = ref('')
const statuses = { '0': '待叫号', '1': '已叫号', '2': '已完成', '3': '已过号' }
const data = reactive({ records: [], totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, patientName: '', status: '' })
function tagType(value) { return value === '1' ? 'success' : value === '0' ? 'warning' : 'info' }
function getTableData() { loading.value = true; get('/sysQueue/list', params, c => { data.records = c.records; data.totalRow = c.totalRow }).finally(() => loading.value = false) }
function search() { params.patientName = patientName.value; params.status = status.value || ''; params.pageNo = 1; getTableData() }
function reset() { patientName.value = ''; status.value = ''; search() }
function callNext() { post('/sysQueue/callNext', {}, getTableData) }
function action(url, id) { post(url, { id }, getTableData) }
getTableData()
</script>
