<template>
	<div class="patient-shell">
		<header class="portal-header">
			<router-link to="/patient/home" class="brand"><BrandMark compact /></router-link>
			<nav><router-link v-for="item in navigation" :key="item.path" :to="item.path"><el-icon><component :is="item.icon" /></el-icon>{{ item.label }}</router-link></nav>
			<div class="user-area"><span class="user-avatar">{{ name.slice(0, 1) }}</span><div><b>{{ name }}</b><small>祝您健康</small></div><el-button circle :icon="SwitchButton" title="退出登录" @click="logout" /></div>
		</header>
		<main><router-view v-slot="{ Component }"><transition name="portal" mode="out-in"><component :is="Component" /></transition></router-view></main>
		<footer><span>澄心医疗 · 患者健康门户</span><span>就医导航仅供参考，紧急情况请拨打 120</span></footer>
	</div>
</template>
<script setup>
defineOptions({ name: 'PatientPortalLayout' })
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { House, Calendar, Document, MagicStick, SwitchButton } from '@element-plus/icons-vue'
import BrandMark from '@/components/BrandMark.vue'
import { post } from '@/util/axios'
const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const name = computed(() => user.realName || '患者')
const navigation = [{ path: '/patient/home', label: '健康首页', icon: House }, { path: '/patient/booking', label: '预约挂号', icon: Calendar }, { path: '/patient/records', label: '我的挂号', icon: Document }, { path: '/patient/assistant', label: 'AI 就医助手', icon: MagicStick }]
function logout() { post('/auth/logout', {}, () => {}, { success: () => {}, error: () => {} }).finally(() => { localStorage.clear(); router.replace('/login') }) }
</script>
<style scoped lang="scss">
.patient-shell { min-height: 100vh; color: #24364b; background: #f5f8fb; }.portal-header { height: 82px; padding: 0 clamp(24px,5vw,80px); display: flex; align-items: center; gap: 50px; position: sticky; top: 0; z-index: 10; border-bottom: 1px solid rgba(220,230,239,.8); background: rgba(255,255,255,.88); backdrop-filter: blur(18px); }.brand { display: flex; align-items: center; gap: 11px; color: #20394d; text-decoration: none; font-size: 21px; font-weight: 700; white-space: nowrap; }.brand-symbol { width: 40px; height: 40px; display: grid; place-items: center; border-radius: 13px; color: white; background: linear-gradient(135deg,#397ee8,#44c6ae); font-size: 28px; box-shadow: 0 8px 20px #397ee82b; }.brand small { display: block; margin-top: 3px; color: #94a3b5; font-size: 9px; font-weight: 400; letter-spacing: 2px; }nav { display: flex; align-self: stretch; gap: 12px; }nav a { padding: 0 16px; display: flex; align-items: center; gap: 7px; position: relative; color: #718096; text-decoration: none; font-size: 14px; transition: .2s; }nav a::after { content: ''; height: 3px; position: absolute; left: 20%; right: 20%; bottom: 0; border-radius: 4px; background: #4189e7; transform: scaleX(0); transition: .25s; }nav a:hover,nav a.router-link-active { color: #347ed9; }nav a.router-link-active::after { transform: scaleX(1); }.user-area { margin-left: auto; display: flex; align-items: center; gap: 10px; }.user-avatar { width: 37px; height: 37px; display: grid; place-items: center; border-radius: 50%; color: #367bc4; background: #e5f0fb; }.user-area div { display: flex; flex-direction: column; font-size: 12px; }.user-area small { margin-top: 3px; color: #9ba9b8; font-size: 9px; }.user-area :deep(.el-button) { margin-left: 8px; border: 0; color: #99a6b5; background: transparent; }main { width: min(1240px,92%); min-height: calc(100vh - 150px); margin: auto; padding: 34px 0 50px; }footer { width: min(1240px,92%); margin: auto; padding: 20px 0; display: flex; justify-content: space-between; border-top: 1px solid #e5ecf2; color: #9ba9b8; font-size: 11px; }.portal-enter-active,.portal-leave-active { transition: .22s; }.portal-enter-from { opacity: 0; transform: translateY(9px); }.portal-leave-to { opacity: 0; transform: translateY(-5px); }
@media(max-width:900px){.portal-header{padding:0 20px;gap:20px}.brand>span:last-child{display:none}nav{gap:0}nav a{padding:0 10px;font-size:12px}.user-area div{display:none}}@media(max-width:600px){.portal-header{height:70px;padding:0 12px;gap:8px}.brand-symbol{width:32px;height:32px}.user-area{gap:3px}.user-avatar,.user-area :deep(.el-button){display:none}nav a{padding:0 7px;flex-direction:column;justify-content:center;gap:4px;font-size:10px}main{padding-top:22px}footer{gap:20px}}
</style>
