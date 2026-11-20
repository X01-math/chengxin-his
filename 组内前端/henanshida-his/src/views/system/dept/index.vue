<template>
	<el-space v-loading.fullscreen.lock="loading" direction="vertical" alignment="normal" size="large">
		<el-space>
			<el-input style="width: 200px" v-model="name" clearable placeholder="请输入科室名称" @keydown.enter.exact="search" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px"><el-option label="启用" :value="true" /><el-option label="禁用" :value="false" /></el-select>
			<el-button type="primary" plain :icon="Search" @click="search">查询</el-button>
			<el-button plain :icon="RefreshLeft" @click="reset">重置</el-button>
			<el-button type="success" :icon="Plus" plain @click="add">添加</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="编号" prop="id" />
			<el-table-column label="科室名称" prop="deptName" />
			<el-table-column label="科室编号" prop="deptCode" show-overflow-tooltip />
			<el-table-column label="科室类别"><template #default="{ row }">{{ dept_type_dict[row.deptType] }}</template></el-table-column>
			<el-table-column label="状态"><template #default="{ row }"><el-tag v-if="row.enabled" type="success">启用</el-tag><el-tag v-else type="danger">禁用</el-tag></template></el-table-column>
			<el-table-column label="创建日期" prop="createDate" />
			<el-table-column label="创建时间" prop="createTime" />
			<el-table-column label="修改日期" prop="updateDate" />
			<el-table-column label="修改时间" prop="updateTime" />
			<el-table-column label="操作" width="130" fixed="right"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-count="data.totalPage" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" :title="currentId ? '编辑科室' : '添加科室'" :close-on-click-modal="false" width="500px"><dept-editor v-if="visible" :dept-id="currentId" @saved="handleSaved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import { Search, Plus, RefreshLeft } from '@element-plus/icons-vue'
import DeptEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), name = ref(''), enabled = ref(null)
const data = reactive({ records: [], totalPage: 0, totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, name: '', enabled: null })
const dept_type_dict = { '1': '临床科室', '2': '行政科室', '3': '医技科室' }
getTableData()
function getTableData() { loading.value = true; get('/sysDept/list', params, content => { data.records = content.records; data.totalPage = content.totalPage; data.totalRow = content.totalRow }).finally(() => loading.value = false) }
function search() { params.name = name.value; params.enabled = enabled.value; params.pageNo = 1; getTableData() }
function reset() { name.value = ''; enabled.value = null; search() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function handleSaved() { visible.value = false; getTableData() }
async function remove(row) {
	try { await ElMessageBox.confirm(`确定删除科室“${row.deptName}”吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }) } catch { return }
	post('/sysDept/del', { id: row.id, enabled: false }, () => getTableData())
}
</script>
