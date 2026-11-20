<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-input v-model="dictType" placeholder="字典类型" clearable style="width: 170px" @keydown.enter.exact="search" />
			<el-input v-model="dictLabel" placeholder="字典标签" clearable style="width: 170px" @keydown.enter.exact="search" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px"><el-option label="启用" :value="true" /><el-option label="禁用" :value="false" /></el-select>
			<el-button type="primary" plain @click="search">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
			<el-button type="success" plain @click="add">添加字典</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="编号" prop="id" width="70" />
			<el-table-column label="字典类型" prop="dictType" />
			<el-table-column label="字典标签" prop="dictLabel" />
			<el-table-column label="字典值" prop="dictValue" />
			<el-table-column label="排序" prop="sort" width="80" />
			<el-table-column label="备注" prop="remark" />
			<el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '禁用' }}</el-tag></template></el-table-column>
			<el-table-column label="操作" width="130"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" :title="currentId ? '编辑字典' : '添加字典'" width="500px" :close-on-click-modal="false"><dict-editor v-if="visible" :dict-id="currentId" @saved="saved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import DictEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), dictType = ref(''), dictLabel = ref(''), enabled = ref(null)
const data = reactive({ records: [], totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, dictType: '', dictLabel: '', enabled: null })
function getTableData() { loading.value = true; get('/sysDict/list', params, c => { data.records = c.records; data.totalRow = c.totalRow }).finally(() => loading.value = false) }
function search() { params.dictType = dictType.value; params.dictLabel = dictLabel.value; params.enabled = enabled.value; params.pageNo = 1; getTableData() }
function reset() { dictType.value = ''; dictLabel.value = ''; enabled.value = null; search() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function saved() { visible.value = false; getTableData() }
async function remove(row) { try { await ElMessageBox.confirm(`确定删除字典“${row.dictLabel}”吗？`, '提示', { type: 'warning' }) } catch { return }; post('/sysDict/del', { id: row.id, enabled: false }, getTableData) }
getTableData()
</script>
