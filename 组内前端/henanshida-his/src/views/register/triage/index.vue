<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-input v-model="patientName" placeholder="患者姓名" clearable style="width: 180px" @keydown.enter.exact="search" />
			<el-select v-model="status" clearable placeholder="全部就诊状态" style="width: 150px"><el-option label="待就诊" value="1" /><el-option label="已完成" value="2" /><el-option label="已取消" value="3" /></el-select>
			<el-button type="primary" plain @click="search">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="患者" prop="patientName" />
			<el-table-column label="科室" prop="deptName" />
			<el-table-column label="医生" prop="doctorName" />
			<el-table-column label="挂号日期" prop="regDate" />
			<el-table-column label="优先级" width="90"><template #default="{ row }"><el-tag v-if="row.triaged" :type="row.priority === '2' ? 'danger' : 'primary'">{{ row.priority === '2' ? '紧急' : '普通' }}</el-tag><span v-else>-</span></template></el-table-column>
			<el-table-column label="体温" width="90"><template #default="{ row }">{{ row.temperature ? row.temperature + '℃' : '-' }}</template></el-table-column>
			<el-table-column label="脉搏" prop="pulse" width="80" />
			<el-table-column label="血压" prop="bloodPressure" />
			<el-table-column label="分诊说明" prop="note" show-overflow-tooltip />
			<el-table-column label="分诊时间" prop="triageTime" width="180" />
			<el-table-column label="操作" width="110" fixed="right"><template #default="{ row }"><el-button v-if="row.registrationStatus === '1'" type="primary" link @click="edit(row)">{{ row.triaged ? '重新分诊' : '分诊' }}</el-button><span v-else>-</span></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" title="患者分诊" width="520px" :close-on-click-modal="false"><triage-editor v-if="visible" :record="current" @saved="saved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get } from '@/util/axios'
import TriageEditor from './editor'
const loading = ref(false), visible = ref(false), patientName = ref(''), status = ref('1'), current = ref({})
const data = reactive({ records: [], totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, patientName: '', status: '1' })
function getTableData() { loading.value = true; get('/sysTriage/list', params, c => { data.records = c.records; data.totalRow = c.totalRow }).finally(() => loading.value = false) }
function search() { params.patientName = patientName.value; params.status = status.value || ''; params.pageNo = 1; getTableData() }
function reset() { patientName.value = ''; status.value = '1'; search() }
function edit(row) { current.value = row; visible.value = true }
function saved() { visible.value = false; getTableData() }
getTableData()
</script>
