<template>
	<el-space direction="vertical" alignment="normal" size="large" v-loading.fullscreen.lock="loading">
		<el-space>
			<el-input v-model="menuName" placeholder="菜单名称" clearable style="width: 190px" @keydown.enter.exact="applyFilters" />
			<el-select v-model="enabled" placeholder="全部状态" clearable style="width: 140px"><el-option label="启用" :value="true" /><el-option label="禁用" :value="false" /></el-select>
			<el-button type="primary" plain @click="applyFilters">查询</el-button>
			<el-button plain @click="reset">重置</el-button>
			<el-button type="success" plain @click="add">添加菜单</el-button>
		</el-space>
		<el-table :data="tree" border row-key="id" default-expand-all>
			<el-table-column label="菜单名称" prop="menuName" />
			<el-table-column label="路由地址" prop="path" />
			<el-table-column label="排序" prop="sort" width="80" />
			<el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '禁用' }}</el-tag></template></el-table-column>
			<el-table-column label="操作" width="130"><template #default="{ row }"><el-button type="primary" link @click="edit(row.id)">编辑</el-button><el-button type="danger" link @click="remove(row)">删除</el-button></template></el-table-column>
		</el-table>
		<el-dialog v-model="visible" :title="currentId ? '编辑菜单' : '添加菜单'" width="500px" :close-on-click-modal="false"><menu-editor v-if="visible" :menu-id="currentId" :menus="menus" @saved="saved" /></el-dialog>
	</el-space>
</template>
<script setup>
import { ref } from 'vue'
import { get, post } from '@/util/axios'
import { ElMessageBox } from 'element-plus'
import MenuEditor from './editor'
const loading = ref(false), visible = ref(false), currentId = ref(null), menus = ref([]), tree = ref([]), menuName = ref(''), enabled = ref(null)
function getTableData() { loading.value = true; get('/sysMenu/list', null, c => { menus.value = c; applyFilters() }).finally(() => loading.value = false) }
function applyFilters() {
	const keyword = menuName.value.trim()
	const matched = menus.value.filter(item => (!keyword || item.menuName.includes(keyword)) && (enabled.value === null || item.enabled === enabled.value))
	const included = new Set()
	matched.forEach(item => {
		included.add(item.id)
		let parentId = item.parentId
		while (parentId) {
			included.add(parentId)
			parentId = menus.value.find(parent => parent.id === parentId)?.parentId
		}
	})
	const filtered = menus.value.filter(item => included.has(item.id))
	tree.value = filtered.filter(item => !item.parentId).map(item => ({ ...item, children: filtered.filter(child => child.parentId === item.id) }))
}
function reset() { menuName.value = ''; enabled.value = null; applyFilters() }
function add() { currentId.value = null; visible.value = true }
function edit(id) { currentId.value = id; visible.value = true }
function saved() { visible.value = false; getTableData() }
async function remove(row) { try { await ElMessageBox.confirm(`确定删除菜单“${row.menuName}”吗？`, '提示', { type: 'warning' }) } catch { return }; post('/sysMenu/del', { id: row.id, enabled: false }, getTableData) }
getTableData()
</script>
