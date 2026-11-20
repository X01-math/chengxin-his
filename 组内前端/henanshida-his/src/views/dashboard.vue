<template>
	<div class="dashboard" v-loading="loading">
		<section class="welcome-panel">
			<div class="hero-decoration"></div>
			<div class="hero-copy">
				<span class="eyebrow"><i></i>OUTPATIENT WORKSPACE</span>
				<h1>{{ greeting }}，{{ user.realName || '管理员' }}</h1>
				<p>今日门诊工作已就绪，在这里掌握挂号、排班与就诊动态。</p>
				<div class="hero-actions"><router-link to="/registration" class="hero-button primary"><el-icon><Plus /></el-icon>新增挂号</router-link><router-link to="/schedule" class="hero-button secondary">查看今日排班<el-icon><ArrowRight /></el-icon></router-link></div>
			</div>
			<div class="date-card"><span>{{ monthText }}</span><strong>{{ dayText }}</strong><i></i><p>{{ weekdayText }}</p><small>专注当下 · 高效协同</small></div>
		</section>

		<section class="stats-grid" aria-label="门诊数据概览">
			<article v-for="(item, index) in stats" :key="item.label" class="stat-card" :style="{ '--delay': `${index * 70}ms` }">
				<div class="stat-top"><span class="stat-icon" :class="item.color"><el-icon><component :is="item.icon" /></el-icon></span><span class="stat-caption">实时概览<i></i></span></div>
				<strong class="stat-value">{{ item.value }}</strong><p>{{ item.label }}</p><small>{{ item.description }}</small>
			</article>
		</section>

		<section class="content-card quick-panel">
			<div class="section-heading"><div><span class="section-kicker">QUICK ACCESS</span><h2>快捷入口</h2></div><p>常用门诊业务，一步直达</p></div>
			<div class="quick-grid"><router-link v-for="item in quickLinks" :key="item.path" :to="item.path" class="quick-link"><span class="quick-icon" :class="item.color"><el-icon><component :is="item.icon" /></el-icon></span><span class="quick-copy"><strong>{{ item.title }}</strong><small>{{ item.description }}</small></span><el-icon class="quick-arrow"><ArrowRight /></el-icon></router-link></div>
		</section>

		<div class="operations-grid">
			<section class="content-card queue-panel">
				<div class="section-heading"><div><span class="section-kicker">WAITING QUEUE</span><h2>待叫号患者</h2></div><router-link to="/queue" class="more-link">进入队列<el-icon><ArrowRight /></el-icon></router-link></div>
				<div v-if="queueItems.length" class="queue-list"><div v-for="item in queueItems" :key="item.id" class="queue-item"><span class="queue-number">{{ item.queueNo }}</span><div class="patient-copy"><strong>{{ item.patientName }}</strong><small>{{ item.deptName }}<i></i>{{ item.doctorName }}</small></div><div class="queue-meta"><span>等待就诊</span><small>{{ item.regDate }}</small></div></div></div>
				<el-empty v-else :image-size="74" description="暂无待叫号患者" />
			</section>
			<section class="content-card schedule-panel">
				<div class="section-heading"><div><span class="section-kicker">TODAY'S SCHEDULE</span><h2>今日排班</h2></div><router-link to="/schedule" class="more-link">全部排班<el-icon><ArrowRight /></el-icon></router-link></div>
				<div v-if="scheduleItems.length" class="schedule-list"><div v-for="item in scheduleItems" :key="item.id" class="schedule-item"><span class="doctor-avatar">{{ (item.doctorName || '医').slice(0, 1) }}</span><div class="doctor-copy"><strong>{{ item.doctorName }}</strong><small>{{ item.deptName }}</small></div><div class="schedule-time"><strong>{{ item.startTime }} - {{ item.endTime }}</strong><small>{{ periods[item.period] || '门诊' }} · 限额 {{ item.quota }}</small></div></div></div>
				<el-empty v-else :image-size="74" description="今日暂无排班" />
			</section>
		</div>
	</div>
</template>

<script setup>
import { ref } from 'vue'
import { ArrowRight, Bell, Calendar, Clock, FirstAidKit, OfficeBuilding, Plus, Promotion, UserFilled } from '@element-plus/icons-vue'
import { get } from '@/util/axios'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const now = new Date(), pad = value => String(value).padStart(2, '0')
const today = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
const greeting = now.getHours() < 12 ? '早上好' : now.getHours() < 18 ? '下午好' : '晚上好'
const dayText = pad(now.getDate()), monthText = `${now.getMonth() + 1}月`
const weekdayText = new Intl.DateTimeFormat('zh-CN', { weekday: 'long' }).format(now)
const periods = { '1': '上午', '2': '下午', '3': '夜间' }
const loading = ref(true), queueItems = ref([]), scheduleItems = ref([])
const stats = ref([
	{ label: '今日挂号', value: '—', description: '今日累计登记', icon: Calendar, color: 'violet' },
	{ label: '待就诊', value: '—', description: '当前等待就诊', icon: Clock, color: 'amber' },
	{ label: '医护人员', value: '—', description: '平台医护人员', icon: UserFilled, color: 'blue' },
	{ label: '科室数量', value: '—', description: '全院科室总数', icon: OfficeBuilding, color: 'green' }
])
const quickLinks = [
	{ path: '/registration', title: '新增挂号', description: '登记患者就诊信息', icon: Plus, color: 'violet' },
	{ path: '/schedule', title: '排班管理', description: '合理安排医护班次', icon: Promotion, color: 'blue' },
	{ path: '/queue', title: '叫号队列', description: '有序管理就诊顺序', icon: Bell, color: 'amber' },
	{ path: '/triage', title: '分诊管理', description: '高效分配就诊科室', icon: FirstAidKit, color: 'green' }
]
const totalOf = result => result.status === 'fulfilled' && result.value ? result.value.totalRow ?? 0 : '—'
const recordsOf = result => result.status === 'fulfilled' && result.value?.records ? result.value.records : []
async function loadDashboard() {
	loading.value = true
	const results = await Promise.allSettled([
		get('/sysRegistration/list', { pageNo: 1, pageSize: 1, regDate: today }),
		get('/sysRegistration/list', { pageNo: 1, pageSize: 1, regDate: today, status: '1' }),
		get('/sysUser/list', { pageNo: 1, pageSize: 1 }),
		get('/sysDept/list', { pageNo: 1, pageSize: 1 }),
		get('/sysQueue/list', { pageNo: 1, pageSize: 5, status: '0' }),
		get('/sysSchedule/list', { pageNo: 1, pageSize: 5, workDate: today })
	])
	stats.value.forEach((item, index) => { item.value = totalOf(results[index]) })
	queueItems.value = recordsOf(results[4])
	scheduleItems.value = recordsOf(results[5])
	loading.value = false
}
loadDashboard()
</script>

<style scoped lang="scss">
.dashboard { display: flex; flex-direction: column; gap: 22px; }
.welcome-panel { position: relative; min-height: 246px; padding: 39px 45px; border-radius: 25px; overflow: hidden; display: flex; align-items: center; justify-content: space-between; gap: 30px; color: white; background: radial-gradient(circle at 75% 20%, rgba(73,213,194,.18), transparent 35%), linear-gradient(115deg, #19264b 0%, #283567 56%, #375687 100%); box-shadow: 0 18px 40px rgba(30,43,80,.13); animation: fadeUp .55s ease both; &::after { content: ''; position: absolute; right: 21%; top: -65px; width: 210px; height: 340px; border: 1px solid rgba(255,255,255,.06); transform: rotate(38deg); } }
.hero-decoration { position: absolute; width: 240px; height: 240px; right: 38px; top: -60px; border: 42px solid rgba(255,255,255,.025); border-radius: 50%; }.hero-copy { position: relative; z-index: 1; }.eyebrow { display: inline-flex; align-items: center; gap: 8px; color: #a7b9dc; font-size: 10px; font-weight: 600; letter-spacing: 2.4px; i { width: 6px; height: 6px; border-radius: 50%; background: #52dec3; box-shadow: 0 0 0 5px rgba(82,222,195,.1); } }h1 { margin: 14px 0 9px; font-size: clamp(26px, 2.4vw, 35px); font-weight: 650; letter-spacing: .5px; }.hero-copy > p { color: #b4c0d9; font-size: 14px; line-height: 1.8; }.hero-actions { display: flex; gap: 12px; margin-top: 25px; }.hero-button { height: 40px; padding: 0 18px; border-radius: 11px; display: inline-flex; align-items: center; justify-content: center; gap: 7px; font-size: 13px; transition: .25s; &.primary { color: #26375f; background: white; box-shadow: 0 7px 18px rgba(10,19,48,.15); } &.secondary { border: 1px solid rgba(255,255,255,.13); color: #d2dcf0; background: rgba(255,255,255,.06); } &:hover { transform: translateY(-2px); box-shadow: 0 10px 22px rgba(10,19,48,.2); } }
.date-card { position: relative; z-index: 1; width: 175px; padding: 22px 10px; flex-shrink: 0; text-align: center; border: 1px solid rgba(255,255,255,.13); border-radius: 20px; background: rgba(255,255,255,.065); backdrop-filter: blur(10px); box-shadow: inset 0 1px 0 rgba(255,255,255,.08); > span { color: #a7b9dc; font-size: 12px; letter-spacing: 2px; } > strong { display: block; margin: -2px 0 -5px; font-size: 64px; font-weight: 350; line-height: 1.35; } > i { display: block; width: 25px; height: 2px; margin: 9px auto 12px; border-radius: 2px; background: #4fd9bf; } p { font-size: 13px; } small { display: block; margin-top: 6px; color: #91a4c8; font-size: 9px; letter-spacing: 1px; } }
.stats-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 18px; }.stat-card { padding: 20px 22px; border: 1px solid #e9edf5; border-radius: 19px; background: rgba(255,255,255,.96); box-shadow: 0 5px 18px rgba(38,51,84,.035); animation: fadeUp .5s var(--delay) ease both; transition: transform .25s, box-shadow .25s, border-color .25s; &:hover { transform: translateY(-5px); border-color: #dfe4f3; box-shadow: 0 14px 30px rgba(42,55,91,.08); } }.stat-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 15px; }.stat-icon, .quick-icon { width: 43px; height: 43px; display: grid; place-items: center; flex-shrink: 0; border-radius: 13px; font-size: 20px; }.violet { color: #6c62e9; background: #eeedff; }.amber { color: #db993c; background: #fff4e3; }.blue { color: #4989d4; background: #eaf4ff; }.green { color: #32ab95; background: #e7f8f3; }.stat-caption { display: inline-flex; align-items: center; gap: 6px; color: #b1bac9; font-size: 9px; i { width: 4px; height: 4px; border-radius: 50%; background: #48cbb4; } }.stat-value { display: block; color: #25334e; font-size: 29px; font-weight: 700; line-height: 1.2; }.stat-card > p { margin-top: 5px; color: #58667e; font-size: 13px; font-weight: 550; }.stat-card > small { display: block; margin-top: 8px; color: #a7b0c0; font-size: 10px; }
.content-card { padding: 24px 26px; border: 1px solid #e9edf5; border-radius: 21px; background: rgba(255,255,255,.97); box-shadow: 0 5px 18px rgba(38,51,84,.03); animation: fadeUp .55s .2s ease both; }.section-heading { display: flex; align-items: center; justify-content: space-between; gap: 18px; margin-bottom: 20px; }.section-kicker { color: #a5afc1; font-size: 8px; font-weight: 600; letter-spacing: 1.8px; }.section-heading h2 { margin-top: 5px; color: #2b3954; font-size: 17px; font-weight: 650; }.section-heading > p { color: #a2adbd; font-size: 11px; }.quick-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 13px; }.quick-link { min-width: 0; padding: 17px 15px; border: 1px solid #edf0f6; border-radius: 15px; display: flex; align-items: center; gap: 12px; background: #fafbfe; transition: transform .25s, background .25s, box-shadow .25s; &:hover { transform: translateY(-3px); background: white; box-shadow: 0 10px 25px rgba(48,62,101,.08); .quick-arrow { color: #6c62e9; transform: translateX(3px); } } }.quick-icon { width: 39px; height: 39px; border-radius: 11px; font-size: 18px; }.quick-copy { min-width: 0; display: flex; flex-direction: column; strong { color: #42516c; font-size: 13px; font-weight: 600; } small { overflow: hidden; margin-top: 5px; color: #9ba7ba; font-size: 9px; text-overflow: ellipsis; white-space: nowrap; } }.quick-arrow { margin-left: auto; flex-shrink: 0; color: #bcc4d2; font-size: 13px; transition: .2s; }
.operations-grid { display: grid; grid-template-columns: minmax(0, 1.15fr) minmax(0, .85fr); gap: 22px; }.operations-grid .content-card { min-width: 0; animation-delay: .28s; }.more-link { display: inline-flex; align-items: center; gap: 5px; color: #8996ad; font-size: 11px; transition: color .2s; &:hover { color: #635bff; } }.queue-list, .schedule-list { display: flex; flex-direction: column; }.queue-item, .schedule-item { display: flex; align-items: center; gap: 13px; padding: 13px 0; border-top: 1px solid #f0f2f7; }.queue-number { width: 43px; height: 43px; display: grid; place-items: center; flex-shrink: 0; border-radius: 12px; color: #655be1; background: #f0efff; font-size: 13px; font-weight: 650; }.patient-copy, .doctor-copy { min-width: 0; display: flex; flex-direction: column; strong { color: #42506a; font-size: 13px; } small { display: flex; align-items: center; gap: 8px; margin-top: 5px; color: #9ba7b9; font-size: 10px; i { width: 3px; height: 3px; border-radius: 50%; background: #c5ccd8; } } }.queue-meta { margin-left: auto; display: flex; flex-direction: column; align-items: flex-end; span { padding: 4px 8px; border-radius: 6px; color: #ce913d; background: #fff5e7; font-size: 9px; } small { margin-top: 5px; color: #a4adbd; font-size: 9px; } }.doctor-avatar { width: 39px; height: 39px; display: grid; place-items: center; flex-shrink: 0; border-radius: 50%; color: #4e8bb9; background: #eaf5f9; font-size: 13px; font-weight: 600; }.schedule-time { margin-left: auto; display: flex; flex-direction: column; align-items: flex-end; strong { color: #5c6b83; font-size: 11px; font-weight: 550; } small { margin-top: 5px; color: #a0aabc; font-size: 9px; } }:deep(.el-empty) { padding: 12px 0 5px; }:deep(.el-empty__description) { margin-top: 8px; p { color: #a6b0c0; font-size: 11px; } }
@keyframes fadeUp { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: translateY(0); } }
@media (max-width: 1200px) { .quick-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }.quick-copy small { font-size: 10px; }.quick-link { padding: 15px 18px; }.date-card { width: 155px; } }
@media (max-width: 900px) { .stats-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }.operations-grid { grid-template-columns: 1fr; }.welcome-panel { padding: 32px; }.section-heading > p { display: none; } }
@media (max-width: 560px) { .dashboard { gap: 15px; }.welcome-panel { min-height: 0; padding: 28px 24px; border-radius: 20px; }.hero-copy > p { max-width: 250px; font-size: 12px; }.date-card { display: none; }.hero-actions { gap: 9px; }.hero-button { padding: 0 13px; font-size: 12px; }.stats-grid { gap: 12px; }.stat-card { padding: 17px; }.stat-caption { display: none; }.stat-value { font-size: 26px; }.stat-icon { width: 38px; height: 38px; }.content-card { padding: 20px 17px; border-radius: 18px; }.quick-grid { grid-template-columns: 1fr; gap: 9px; }.quick-link { padding: 12px 14px; }.queue-meta small, .schedule-time small { display: none; }.queue-item, .schedule-item { gap: 10px; }.schedule-time strong { font-size: 10px; } }
</style>
