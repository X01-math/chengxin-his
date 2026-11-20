<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-input v-model="roleName" placeholder="角色名称" clearable style="width: 200px" @keydown.enter="search" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px">
				<el-option label="启用" :value="true" />
				<el-option label="禁用" :value="false" />
			</el-select>
			<el-button type="primary" plain @click="search">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
			<el-button type="success" plain @click="add">添加角色</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="编号" prop="id" width="70" />
			<el-table-column label="角色名称" prop="roleName" />
			<el-table-column label="角色编码" prop="roleCode" />
			<el-table-column label="备注" prop="remark" />
			<el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '禁用' }}</el-tag></template></el-table-column>
			<el-table-column label="操作" width="130"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-pagination background :total="data.totalRow" :page-size="params.pageSize" v-model:current-page="params.pageNo" @current-change="getTableData" />
		<el-dialog v-model="visible" :title="currentId ? '编辑角色' : '添加角色'" width="560px" :close-on-click-modal="false">
			<role-editor v-if="visible" :role-id="currentId" @saved="saved" />
		</el-dialog>
	</el-space>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import RoleEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), roleName = ref(''), enabled = ref(null)
const data = reactive({ records: [], totalRow: 0 })
const params = reactive({ pageNo: 1, pageSize: 10, roleName: '', enabled: null })
function getTableData() { loading.value = true; get('/sysRole/list', params, c => { data.records = c.records; data.totalRow = c.totalRow }).finally(() => loading.value = false) }
function search() { params.roleName = roleName.value; params.enabled = enabled.value; params.pageNo = 1; getTableData() }
function reset() { roleName.value = ''; enabled.value = null; search() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function saved() { visible.value = false; getTableData() }
async function remove(row) { try { await ElMessageBox.confirm(`确定删除角色“${row.roleName}”吗？`, '提示', { type: 'warning' }) } catch { return }; post('/sysRole/del', { id: row.id, enabled: false }, getTableData) }
getTableData()
</script>
