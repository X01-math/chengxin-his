<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-select v-model="doctorId" clearable filterable placeholder="按医生查询" style="width: 180px"><el-option v-for="item in doctors" :key="item.id" :label="item.realName" :value="item.id" /></el-select>
			<el-date-picker v-model="workDate" type="date" value-format="YYYY-MM-DD" placeholder="排班日期" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px"><el-option label="启用" :value="true" /><el-option label="禁用" :value="false" /></el-select>
			<el-button type="primary" plain @click="search">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
			<el-button type="success" plain @click="add">添加排班</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="医生" prop="doctorName" />
			<el-table-column label="科室" prop="deptName" />
			<el-table-column label="日期" prop="workDate" />
			<el-table-column label="时段"><template #default="{ row }">{{ periods[row.period] }}</template></el-table-column>
			<el-table-column label="开始时间" prop="startTime" />
			<el-table-column label="结束时间" prop="endTime" />
			<el-table-column label="已约/限额" width="100"><template #default="{ row }">{{ row.bookedCount || 0 }}/{{ row.quota }}</template></el-table-column>
			<el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
			<el-table-column label="操作" width="130"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" :title="currentId ? '编辑排班' : '添加排班'" width="540px" :close-on-click-modal="false"><schedule-editor v-if="visible" :schedule-id="currentId" @saved="saved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import ScheduleEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), doctorId = ref(null), workDate = ref(''), enabled = ref(null), doctors = ref([])
const periods = { '1': '上午', '2': '下午', '3': '夜间' }
const data = reactive({ records: [], totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, doctorId: null, workDate: '', enabled: null })
function getTableData() { loading.value = true; get('/sysSchedule/list', params, c => { data.records = c.records; data.totalRow = c.totalRow }).finally(() => loading.value = false) }
function search() { params.doctorId = doctorId.value; params.workDate = workDate.value || ''; params.enabled = enabled.value; params.pageNo = 1; getTableData() }
function reset() { doctorId.value = null; workDate.value = ''; enabled.value = null; search() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function saved() { visible.value = false; getTableData() }
async function remove(row) { try { await ElMessageBox.confirm('确定删除该排班吗？', '提示', { type: 'warning' }) } catch { return }; post('/sysSchedule/del', { id: row.id, enabled: false }, getTableData) }
get('/sysUser/list', { pageNo: 1, pageSize: 1000 }, c => doctors.value = c.records)
getTableData()
</script>
