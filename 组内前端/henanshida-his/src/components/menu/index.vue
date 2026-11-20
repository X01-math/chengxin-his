<template>
	<nav class="main-navigation" aria-label="主导航">
		<router-link to="/dashboard" class="nav-link dashboard-link" :class="{ active: route.path === '/dashboard' }" @click="emit('navigate')">
			<el-icon><Odometer /></el-icon><span>工作台</span>
		</router-link>
		<template v-for="group in menuTree" :key="group.id">
			<el-dropdown trigger="click" popper-class="navigation-dropdown" @command="navigate">
				<button type="button" class="nav-link nav-dropdown-trigger" :class="{ active: group.children.some(item => item.path === route.path) }">
					<el-icon><component :is="group.menuName === '系统管理' ? Setting : Tickets" /></el-icon>
					<span>{{ group.menuName }}</span><el-icon class="arrow"><ArrowDown /></el-icon>
				</button>
				<template #dropdown>
					<el-dropdown-menu>
						<el-dropdown-item v-for="item in group.children" :key="item.id" :command="item.path" :class="{ 'current-menu-item': item.path === route.path }">
							<el-icon><component :is="pathIcons[item.path] || Document" /></el-icon>{{ item.menuName }}
						</el-dropdown-item>
					</el-dropdown-menu>
				</template>
			</el-dropdown>
			<router-link v-if="group.menuName === '挂号就诊'" to="/ai-assistant" class="nav-link ai-link" :class="{ active: route.path === '/ai-assistant' }" @click="emit('navigate')">
				<el-icon><MagicStick /></el-icon><span>AI 助手</span><i></i>
			</router-link>
		</template>
	</nav>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Odometer, MagicStick, Setting, Tickets, OfficeBuilding, User, Avatar, Menu as MenuIcon, Collection, Calendar, Promotion, Bell, FirstAidKit, Document } from '@element-plus/icons-vue'

const emit = defineEmits(['navigate'])
const route = useRoute(), router = useRouter()
const pathIcons = { '/dept': OfficeBuilding, '/user': User, '/role': Avatar, '/menu': MenuIcon, '/dict': Collection, '/registration': Calendar, '/schedule': Promotion, '/queue': Bell, '/triage': FirstAidKit }
const menus = JSON.parse(localStorage.getItem('menus') || '[]')
const menuTree = computed(() => menus
	.filter(item => !item.parentId)
	.map(parent => ({ ...parent, children: menus.filter(item => item.parentId === parent.id && item.path) }))
	.filter(group => group.children.length))
function navigate(path) {
	router.push(path)
	emit('navigate')
}
</script>

<style scoped lang="scss">
.main-navigation { display: flex; align-items: center; justify-content: center; gap: 6px; }
.nav-link { height: 44px; padding: 0 17px; border: 0; border-radius: 12px; display: inline-flex; align-items: center; justify-content: center; gap: 8px; color: #66738b; background: transparent; font-family: inherit; font-size: 14px; font-weight: 550; white-space: nowrap; cursor: pointer; transition: color .2s, background .2s, transform .2s; .el-icon { font-size: 17px; } .arrow { margin-left: 1px; font-size: 12px; transition: transform .2s; } &:hover { color: #574de7; background: #f4f3ff; transform: translateY(-1px); } &.active { color: #574de7; background: #efefff; box-shadow: inset 0 0 0 1px rgba(99,91,255,.05); } }
.nav-dropdown-trigger { outline: none; }
@media (max-width: 1080px) {
	.main-navigation { position: absolute; top: 86px; left: 0; right: 0; display: none; align-items: stretch; flex-direction: column; gap: 5px; padding: 12px; border: 1px solid #e9ecf5; border-radius: 18px; background: rgba(255,255,255,.98); box-shadow: 0 18px 40px rgba(31,41,75,.14); animation: navigationIn .2s ease both; &.mobile-open { display: flex; } }
	.nav-link { width: 100%; justify-content: flex-start; padding: 0 16px; .arrow { margin-left: auto; } }
}
@keyframes navigationIn { from { opacity: 0; transform: translateY(-8px); } to { opacity: 1; transform: translateY(0); } }
</style>
