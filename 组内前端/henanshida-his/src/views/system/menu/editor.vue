<template>
	<el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
		<el-form-item label="上级菜单"><el-select v-model="form.parentId" clearable placeholder="顶级菜单" style="width: 100%"><el-option v-for="item in parents" :key="item.id" :label="item.menuName" :value="item.id" /></el-select></el-form-item>
		<el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" /></el-form-item>
		<el-form-item label="路由地址"><el-input v-model="form.path" placeholder="如 /dept，目录可留空" /></el-form-item>
		<el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
		<el-form-item label="状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="禁用" /></el-form-item>
		<el-button type="primary" @click="save">保存</el-button>
	</el-form>
</template>
<script setup>
import { computed, reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
const props = defineProps({ menuId: { type: Number, default: null }, menus: { type: Array, default: () => [] } })
const emit = defineEmits(['saved'])
const formRef = ref()
const form = reactive({ id: null, parentId: null, menuName: '', path: '', sort: 0, enabled: true })
const parents = computed(() => props.menus.filter(item => !item.parentId && item.id !== form.id))
const rules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }
if (props.menuId) get('/sysMenu/getInfo', { id: props.menuId }, c => Object.assign(form, c))
async function save() { try { await formRef.value.validate() } catch { return }; post(form.id ? '/sysMenu/update' : '/sysMenu/add', form, () => emit('saved')) }
</script>
