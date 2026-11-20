<template>
	<el-form ref="formRef" v-loading="loading" :model="form" :rules="rules" label-width="80px">
		<el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
		<el-form-item label="角色编码" prop="roleCode"><el-input v-model="form.roleCode" /></el-form-item>
		<el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
		<el-form-item label="菜单权限">
			<el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :props="{ label: 'menuName' }" />
		</el-form-item>
		<el-form-item label="状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="禁用" /></el-form-item>
		<el-button type="primary" :loading="saving" @click="save">保存</el-button>
	</el-form>
</template>
<script setup>
import { nextTick, reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
const props = defineProps({ roleId: { type: Number, default: null } })
const emit = defineEmits(['saved'])
const formRef = ref(), treeRef = ref(), loading = ref(false), saving = ref(false)
const form = reactive({ id: null, roleName: '', roleCode: '', remark: '', enabled: true })
const menuTree = ref([])
const rules = { roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }], roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }] }
get('/sysMenu/list', null, content => {
	const roots = content.filter(item => !item.parentId)
	menuTree.value = roots.map(item => ({ ...item, children: content.filter(child => child.parentId === item.id) }))
	if (props.roleId) getInfo()
})
function getInfo() { loading.value = true; get('/sysRole/getInfo', { id: props.roleId }, async c => { Object.assign(form, c); await nextTick(); treeRef.value.setCheckedKeys(c.menuIds || []) }).finally(() => loading.value = false) }
async function save() {
	try { await formRef.value.validate() } catch { return }
	const menuIds = [...treeRef.value.getCheckedKeys(), ...treeRef.value.getHalfCheckedKeys()]
	const payload = { ...form, menuIds }
	saving.value = true
	post(form.id ? '/sysRole/update' : '/sysRole/add', payload, () => emit('saved')).finally(() => saving.value = false)
}
</script>
