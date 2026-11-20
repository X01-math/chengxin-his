<template>
	<div class="login-screen">
		<header class="topbar">
			<BrandMark />
			<button class="support-button" type="button" @click="modal = 'support'">
				<el-icon><InfoFilled /></el-icon>
				<span>登录帮助</span>
			</button>
		</header>

		<main class="login-layout">
			<section class="brand-story" aria-labelledby="brand-headline">
				<div class="brand-story__copy">
					<p class="eyebrow">HENANSHIDA CLINICAL OS</p>
					<h1 id="brand-headline">让每一次诊疗，<br>都被妥善连接。</h1>
					<p class="brand-story__description">连接医护、患者与诊疗数据，<br class="desktop-break">让专业照护更专注，也更从容。</p>
				</div>
				<CareVisual />
				<p class="brand-story__footnote"><span>01</span> 以临床为中心的一体化医疗管理平台</p>
			</section>

			<section class="login-panel" aria-labelledby="login-title">
				<div class="login-form-wrap">
					<div class="secure-label"><el-icon><Lock /></el-icon> 安全登录</div>
					<h2 id="login-title">欢迎回来</h2>
					<p class="login-intro">使用账号绑定的手机号和邮箱，继续今日的工作。</p>

					<el-form ref="formRef" :model="form" :rules="rules" hide-required-asterisk class="login-form" @submit.prevent="submit">
						<el-form-item prop="phone" label="手机号" class="field medical-form-item">
							<el-input id="phone" v-model="form.phone" class="medical-input" name="phone" type="tel" inputmode="numeric" autocomplete="tel" placeholder="请输入手机号" maxlength="11" :disabled="loading" @input="sanitizePhone">
								<template #prefix><span class="input-prefix"><el-icon><Iphone /></el-icon><span class="country-code">+86</span></span></template>
							</el-input>
						</el-form-item>

						<el-form-item prop="email" label="邮箱" class="field medical-form-item">
							<el-input id="email" v-model="form.email" class="medical-input" name="email" type="email" autocomplete="email" placeholder="请输入邮箱" :disabled="loading">
								<template #prefix><el-icon><Message /></el-icon></template>
							</el-input>
						</el-form-item>

						<div class="form-options">
							<el-checkbox v-model="remember" class="remember-checkbox">记住手机号</el-checkbox>
							<span class="connection-status"><span class="status-dot" /> 连接已加密</span>
						</div>

						<el-button class="primary-button login-button" type="primary" native-type="submit" :loading="loading" :disabled="loading">
							<span>{{ loading ? '正在安全验证' : '登录工作台' }}</span>
							<el-icon v-if="!loading"><ArrowRight /></el-icon>
							<span v-if="loading" class="loading-shimmer" aria-hidden="true" />
						</el-button>
					</el-form>

					<p class="legal-copy">登录即代表你同意 <button type="button">服务条款</button> 与 <button type="button">隐私政策</button></p>
					<div class="demo-note"><span>演示账号</span> 13800000000 / admin@medicloud.com</div>
				</div>
			</section>
		</main>

		<footer class="page-footer">
			<span>© 2026 澄心医疗</span>
			<span>可信医疗 · 从容协作</span>
		</footer>

		<el-dialog :model-value="modal === 'support'" title="登录帮助" width="calc(100% - 32px)" class="medical-dialog" align-center @close="modal = null">
			<div class="support-content">
				<p>如遇账号停用、手机号变更或无法登录，请联系本机构的系统管理员。</p>
				<dl>
					<div><dt>机构支持</dt><dd>系统管理员 · 内线 8001</dd></div>
					<div><dt>服务时间</dt><dd>7 × 24 小时</dd></div>
					<div><dt>安全提示</dt><dd>工作人员不会索要你的登录邮箱</dd></div>
				</dl>
				<el-button class="primary-button" type="primary" @click="modal = null">我知道了 <el-icon><Check /></el-icon></el-button>
			</div>
		</el-dialog>

		<div v-if="transition !== 'idle'" class="page-transition" :class="`page-transition--${transition}`" aria-live="polite" aria-label="正在进入工作台">
			<div class="transition-brand">
				<BrandMark />
				<span>正在为你准备工作台</span>
				<div class="transition-progress"><span /></div>
			</div>
		</div>
	</div>
</template>

<script setup>
defineOptions({ name: 'LoginScreen' })
import { onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Check, InfoFilled, Iphone, Lock, Message } from '@element-plus/icons-vue'
import BrandMark from '@/components/BrandMark.vue'
import CareVisual from '@/components/CareVisual.vue'
import { post } from '@/util/axios'

const router = useRouter()
const rememberedPhone = localStorage.getItem('chengxin-remembered-phone') || ''
const formRef = ref()
const form = reactive({ phone: rememberedPhone || '13800000000', email: 'admin@medicloud.com' })
const remember = ref(Boolean(rememberedPhone))
const loading = ref(false)
const modal = ref(null)
const transition = ref('idle')
let leaveTimer
const rules = {
	phone: [
		{ required: true, message: '请输入手机号', trigger: ['blur', 'change'] },
		{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的 11 位中国大陆手机号', trigger: ['blur', 'change'] }
	],
	email: [
		{ required: true, message: '请输入邮箱', trigger: ['blur', 'change'] },
		{ type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
	]
}
function sanitizePhone(value) { form.phone = value.replace(/\D/g, '').slice(0, 11) }
function enterWorkspace(content) {
	localStorage.setItem('token', content.token)
	localStorage.setItem('user', JSON.stringify(content.user))
	localStorage.setItem('menus', JSON.stringify(content.menus))
	localStorage.setItem('userType', content.userType)
	localStorage.setItem('roleCode', content.roleCode || '')
	transition.value = 'cover'
	leaveTimer = setTimeout(() => router.push(content.userType === 'PATIENT' ? '/patient/home' : '/dashboard'), 900)
}
async function submit() {
	if (loading.value || !formRef.value) return
	try { await formRef.value.validate() } catch { return }
	if (remember.value) localStorage.setItem('chengxin-remembered-phone', form.phone)
	else localStorage.removeItem('chengxin-remembered-phone')
	loading.value = true
	post('/auth/login', form, enterWorkspace).finally(() => { if (transition.value === 'idle') loading.value = false })
}
onBeforeUnmount(() => clearTimeout(leaveTimer))
</script>
