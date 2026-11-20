<template>
	<div class="admin-shell">
		<div class="ambient ambient-one"></div><div class="ambient ambient-two"></div>
		<header class="navigation-shell">
			<div class="topbar">
				<router-link to="/dashboard" class="brand" @click="mobileMenuOpen = false">
					<BrandMark compact />
					
				</router-link>
				<wy-menu :class="{ 'mobile-open': mobileMenuOpen }" @navigate="mobileMenuOpen = false" />
				<div class="topbar-right">
					<span class="service-label"><i></i>门诊服务</span>
					<el-tooltip content="暂无新通知"><button class="icon-button notification" @click="showNotice"><el-icon><Bell /></el-icon><i></i></button></el-tooltip>
					<el-dropdown trigger="click" @command="handleCommand">
						<div class="user-entry"><el-avatar :size="38">{{ avatarText }}</el-avatar><div class="user-copy"><strong>{{ user.realName || '管理员' }}</strong><small>{{ roleName }}</small></div><el-icon><ArrowDown /></el-icon></div>
						<template #dropdown><el-dropdown-menu><el-dropdown-item disabled>{{ user.employeeNo || '当前登录账号' }}</el-dropdown-item><el-dropdown-item divided command="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item></el-dropdown-menu></template>
					</el-dropdown>
					<button class="icon-button mobile-menu-button" :aria-label="mobileMenuOpen ? '收起导航' : '展开导航'" @click="mobileMenuOpen = !mobileMenuOpen"><el-icon><Close v-if="mobileMenuOpen" /><Menu v-else /></el-icon></button>
				</div>
			</div>
		</header>
		<main class="main-content">
			<router-view v-slot="{ Component }"><transition name="page" mode="out-in"><component :is="Component" :key="route.path" /></transition></router-view>
		</main>
		<footer class="workspace-footer"><span>© 2026 澄心医疗 · 让医疗管理更简单</span><span><i></i>智慧协同，安心服务</span></footer>
	</div>
</template>

<script setup>
defineOptions({ name: 'ClinicalWorkspace' })
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown, Bell, Close, Menu, SwitchButton } from '@element-plus/icons-vue'
import WyMenu from '@@/menu'
import BrandMark from '@/components/BrandMark.vue'
import { post } from '@/util/axios'

const route = useRoute(), router = useRouter(), mobileMenuOpen = ref(false)
const user = JSON.parse(localStorage.getItem('user') || '{}')
const avatarText = computed(() => (user.realName || '管').slice(0, 1))
const roleName = computed(() => user.employeeNo === 'admin' ? '系统管理员' : '医护人员')
function showNotice() { ElMessage.info('暂无新通知，感谢使用澄心医疗') }
function handleCommand(command) { if (command === 'logout') logout() }
function logout() { post('/auth/logout', {}, () => {}); localStorage.clear(); router.push('/login') }
</script>

<style scoped lang="scss">
.admin-shell { position: relative; min-height: 100vh; display: flex; flex-direction: column; isolation: isolate; }
.ambient { position: fixed; z-index: -1; border-radius: 50%; pointer-events: none; filter: blur(2px); }.ambient-one { width: 560px; height: 560px; right: -210px; top: 70px; background: radial-gradient(circle, rgba(127,140,255,.12), transparent 68%); }.ambient-two { width: 500px; height: 500px; left: -210px; bottom: -150px; background: radial-gradient(circle, rgba(62,207,184,.09), transparent 68%); }
.navigation-shell { position: sticky; top: 14px; z-index: 100; width: calc(100% - 48px); max-width: 1500px; margin: 14px auto 0; }
.topbar { position: relative; min-height: 74px; padding: 0 20px 0 24px; border: 1px solid rgba(255,255,255,.9); border-radius: 21px; background: rgba(255,255,255,.91); box-shadow: 0 10px 35px rgba(36,48,83,.07), 0 2px 8px rgba(36,48,83,.025); backdrop-filter: blur(20px); display: flex; align-items: center; justify-content: space-between; gap: 22px; animation: headerIn .6s ease both; }
.brand { display: flex; align-items: center; gap: 12px; flex-shrink: 0; }.brand-mark { position: relative; flex: 0 0 41px; width: 41px; height: 41px; border-radius: 13px; background: linear-gradient(135deg, #6d7cff, #39cfb9); box-shadow: 0 8px 20px rgba(91,106,240,.23); span { position: absolute; left: 11px; top: 18px; width: 19px; height: 4px; border-radius: 4px; background: white; &:last-child { transform: rotate(90deg); } } }.brand-copy { display: flex; flex-direction: column; strong { color: #202c48; font-size: 20px; letter-spacing: .1px; } small { margin-top: 3px; color: #a1aabc; font-size: 10px; letter-spacing: 2px; } }
.topbar-right, .user-entry { display: flex; align-items: center; }.topbar-right { gap: 13px; flex-shrink: 0; }.service-label { display: inline-flex; align-items: center; gap: 7px; margin-right: 2px; color: #8a96a9; font-size: 12px; white-space: nowrap; i, .workspace-footer i { width: 6px; height: 6px; border-radius: 50%; background: #3ecbb2; box-shadow: 0 0 0 4px rgba(62,203,178,.1); } }
.icon-button { width: 38px; height: 38px; border: 0; border-radius: 11px; display: grid; place-items: center; flex-shrink: 0; background: #f7f8fc; color: #748197; font-size: 18px; cursor: pointer; transition: .2s; &:hover { background: #efefff; color: #635bff; transform: translateY(-1px); } }.notification { position: relative; i { position: absolute; right: 9px; top: 8px; width: 5px; height: 5px; border-radius: 50%; background: #f27796; box-shadow: 0 0 0 2px white; } }.user-entry { gap: 10px; margin-left: 2px; cursor: pointer; outline: none; }.user-copy { display: flex; flex-direction: column; min-width: 67px; strong { color: #33415c; font-size: 12px; } small { color: #a2acbd; font-size: 10px; margin-top: 3px; } }.user-entry > .el-icon { color: #a4adbd; font-size: 12px; }
:deep(.el-avatar) { background: linear-gradient(135deg, #7786ff, #9473e6); font-weight: 600; box-shadow: 0 4px 12px rgba(108,124,255,.2); }.mobile-menu-button { display: none; }
.main-content { width: calc(100% - 64px); max-width: 1468px; min-width: 0; margin: 0 auto; padding: 34px 0 26px; flex: 1; }
.workspace-footer { width: calc(100% - 64px); max-width: 1468px; margin: 0 auto; padding: 0 0 24px; display: flex; align-items: center; justify-content: space-between; color: #a5afc0; font-size: 11px; letter-spacing: .3px; span:last-child { display: flex; align-items: center; gap: 8px; } i { display: inline-block; width: 5px; height: 5px; box-shadow: none; } }
@keyframes headerIn { from { opacity: 0; transform: translateY(-14px); } to { opacity: 1; transform: translateY(0); } }
@media (max-width: 1240px) { .brand-copy small, .service-label { display: none; }.topbar { gap: 10px; }.topbar-right { gap: 8px; } }
@media (max-width: 1080px) { .mobile-menu-button { display: grid; }.brand-copy small { display: block; }.service-label { display: inline-flex; }.topbar { min-height: 72px; } }
@media (max-width: 700px) { .navigation-shell { width: calc(100% - 24px); top: 8px; margin-top: 8px; }.topbar { padding: 0 12px 0 15px; border-radius: 17px; gap: 8px; }.brand { gap: 9px; }.brand-mark { width: 36px; height: 36px; flex-basis: 36px; border-radius: 11px; span { left: 10px; top: 16px; width: 16px; } }.brand-copy strong { font-size: 17px; }.brand-copy small, .service-label, .user-copy, .user-entry > .el-icon, .notification { display: none; }.topbar-right { gap: 6px; }.main-content, .workspace-footer { width: calc(100% - 28px); }.main-content { padding-top: 23px; }.workspace-footer { justify-content: center; span:last-child { display: none; } } }
</style>
