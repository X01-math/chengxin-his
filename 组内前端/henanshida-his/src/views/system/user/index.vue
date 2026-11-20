<template>
	<el-space v-loading.fullscreen.lock="loading" direction="vertical" alignment="normal" size="large">
		<el-space>
			<el-input style="width: 200px" v-model="realName" clearable placeholder="请输入医护姓名" @keydown.enter.exact="search" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px"><el-option label="启用" :value="true" /><el-option label="禁用" :value="false" /></el-select>
			<el-button type="primary" plain :icon="Search" @click="search">查询</el-button>
			<el-button plain :icon="RefreshLeft" @click="reset">重置</el-button>
			<el-button type="success" :icon="Plus" plain @click="add">添加</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="编号" prop="id" />
			<el-table-column label="姓名" prop="realName" />
			<el-table-column label="性别"><template #default="{ row }">{{ gender_dict[row.gender] || '未知' }}</template></el-table-column>
			<el-table-column label="手机号" prop="phone" show-overflow-tooltip />
			<el-table-column label="所属科室"><template #default="{ row }">{{ dept_dict[row.deptId] || '-' }}</template></el-table-column>
			<el-table-column label="职称"><template #default="{ row }">{{ title_dict[row.titleId] || '-' }}</template></el-table-column>
			<el-table-column label="工号" prop="employeeNo" />
			<el-table-column label="状态"><template #default="{ row }"><el-tag v-if="row.enabled" type="success">启用</el-tag><el-tag v-else type="danger">禁用</el-tag></template></el-table-column>
			<el-table-column label="创建日期" prop="createDate" />
			<el-table-column label="创建时间" prop="createTime" />
			<el-table-column label="操作" width="130" fixed="right"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-count="data.totalPage" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" :title="currentId ? '编辑医护' : '添加医护'" :close-on-click-modal="false" width="560px"><user-editor v-if="visible" :user-id="currentId" @saved="handleSaved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import { Search, Plus, RefreshLeft } from '@element-plus/icons-vue'
import UserEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), realName = ref(''), enabled = ref(null)
const data = reactive({ records: [], totalPage: 0, totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, realName: '', enabled: null })
const gender_dict = { '0': '未知', '1': '男', '2': '女' }
const dept_dict = reactive({}), title_dict = reactive({})
getTableData()
loadDeptOptions()
loadTitleOptions()
function getTableData() { loading.value = true; get('/sysUser/list', params, content => { data.records = content.records; data.totalPage = content.totalPage; data.totalRow = content.totalRow }).finally(() => loading.value = false) }
function loadDeptOptions() { get('/sysDept/listAll', null, content => { content.forEach(item => { dept_dict[item.id] = item.deptName }) }) }
function loadTitleOptions() { get('/sysTitle/listAll', null, content => { content.forEach(item => { title_dict[item.id] = item.titleName }) }) }
function search() { params.realName = realName.value; params.enabled = enabled.value; params.pageNo = 1; getTableData() }
function reset() { realName.value = ''; enabled.value = null; search() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function handleSaved() { visible.value = false; getTableData() }
async function remove(row) {
	try { await ElMessageBox.confirm(`确定删除医护“${row.realName}”吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }) } catch { return }
	post('/sysUser/del', { id: row.id, enabled: false }, () => getTableData())
}
</script>
