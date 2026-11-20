<template>
	<el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
		<el-form-item label="字典类型" prop="dictType"><el-input v-model="form.dictType" placeholder="如 gender" /></el-form-item>
		<el-form-item label="字典标签" prop="dictLabel"><el-input v-model="form.dictLabel" placeholder="如 男" /></el-form-item>
		<el-form-item label="字典值" prop="dictValue"><el-input v-model="form.dictValue" placeholder="如 1" /></el-form-item>
		<el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
		<el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
		<el-form-item label="状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="禁用" /></el-form-item>
		<el-button type="primary" @click="save">保存</el-button>
	</el-form>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { get, post } from '@/util/axios'
const props = defineProps({ dictId: { type: Number, default: null } })
const emit = defineEmits(['saved'])
const formRef = ref()
const form = reactive({ id: null, dictType: '', dictLabel: '', dictValue: '', sort: 0, remark: '', enabled: true })
const rules = {
	dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
	dictLabel: [{ required: true, message: '请输入字典标签', trigger: 'blur' }],
	dictValue: [{ required: true, message: '请输入字典值', trigger: 'blur' }]
}
if (props.dictId) get('/sysDict/getInfo', { id: props.dictId }, c => Object.assign(form, c))
async function save() { try { await formRef.value.validate() } catch { return }; post(form.id ? '/sysDict/update' : '/sysDict/add', form, () => emit('saved')) }
</script>
