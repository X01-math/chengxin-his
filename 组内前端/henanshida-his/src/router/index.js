import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('@/views/login') },
  {
    path: '/home',
    component: () => import('@/views/home'),
    children: [
      { path: '/dashboard', component: () => import('@/views/dashboard') },
      { path: '/dept', component: () => import('@/views/system/dept') },
      { path: '/user', component: () => import('@/views/system/user') },
      { path: '/role', component: () => import('@/views/system/role') },
      { path: '/menu', component: () => import('@/views/system/menu') },
      { path: '/dict', component: () => import('@/views/system/dict') },
      { path: '/registration', component: () => import('@/views/register/registration') },
      { path: '/schedule', component: () => import('@/views/register/schedule') },
      { path: '/queue', component: () => import('@/views/register/queue') },
      { path: '/triage', component: () => import('@/views/register/triage') },
      { path: '/ai-assistant', component: () => import('@/views/assistant') }
    ]
  },
  {
    path: '/patient',
    component: () => import('@/views/patient/layout'),
    children: [
      { path: 'home', component: () => import('@/views/patient/home') },
      { path: 'booking', component: () => import('@/views/patient/booking') },
      { path: 'records', component: () => import('@/views/patient/records') },
      { path: 'assistant', component: () => import('@/views/patient/assistant') }
    ]
  },
  { path: '/', redirect: '/dashboard' }
]

const homeForRole = () => localStorage.getItem('userType') === 'PATIENT' ? '/patient/home' : '/dashboard'
const router = createRouter({ history: createWebHistory(import.meta.env.BASE_URL), routes })
router.beforeEach(to => {
  const token = localStorage.getItem('token')
  const patient = localStorage.getItem('userType') === 'PATIENT'
  if (to.path !== '/login' && !token) return '/login'
  if (token && (to.path === '/login' || to.path === '/home' || to.path === '/' || to.path === '/patient')) return homeForRole()
  if (token && patient && !to.path.startsWith('/patient/')) return '/patient/home'
  if (token && !patient && to.path.startsWith('/patient')) return '/dashboard'
})
export default router
