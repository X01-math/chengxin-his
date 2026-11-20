<template>
	<el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
		<el-alert :title="`患者：${record.patientName}　科室：${record.deptName}　医生：${record.doctorName}`" :closable="false" style="margin-bottom: 18px" />
		<el-form-item label="优先级" prop="priority"><el-radio-group v-model="form.priority"><el-radio value="1">普通</el-radio><el-radio value="2">紧急</el-radio></el-radio-group></el-form-item>
		<el-form-item label="体温（℃）"><el-input-number v-model="form.temperature" :min="30" :max="45" :precision="1" :step="0.1" /></el-form-item>
		<el-form-item label="脉搏（次/分）"><el-input-number v-model="form.pulse" :min="0" :max="300" /></el-form-item>
		<el-form-item label="血压"><el-input v-model="form.bloodPressure" placeholder="如 120/80 mmHg" /></el-form-item>
		<el-form-item label="分诊说明"><el-input v-model="form.note" type="textarea" :rows="4" /></el-form-item>
		<el-button type="primary" :loading="saving" @click="save">保存分诊</el-button>
	</el-form>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { post } from '@/util/axios'
const props = defineProps({ record: { type: Object, required: true } })
const emit = defineEmits(['saved'])
const user = JSON.parse(localStorage.getItem('user') || '{}')
const formRef = ref(), saving = ref(false)
const form = reactive({ id: props.record.id, registrationId: props.record.registrationId, nurseId: props.record.nurseId || user.id, priority: props.record.priority || '1', temperature: props.record.temperature, pulse: props.record.pulse, bloodPressure: props.record.bloodPressure || '', note: props.record.note || '' })
const rules = { priority: [{ required: true, message: '请选择优先级', trigger: 'change' }] }
async function save() { try { await formRef.value.validate() } catch { return }; saving.value = true; post('/sysTriage/save', form, () => emit('saved')).finally(() => saving.value = false) }
</script>
