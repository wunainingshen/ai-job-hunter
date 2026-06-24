import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'jd-analyze',
        name: 'JDAnalyze',
        component: () => import('@/views/JDAnalyze.vue'),
        meta: { title: 'JD智能分析', icon: 'Document' }
      },
      {
        path: 'jd-history',
        name: 'JDHistory',
        component: () => import('@/views/JDHistory.vue'),
        meta: { title: '分析历史', icon: 'Clock' }
      },
      {
        path: 'questions',
        name: 'Questions',
        component: () => import('@/views/Questions.vue'),
        meta: { title: '八股文题库', icon: 'Reading' }
      },
      {
        path: 'questions/:id',
        name: 'QuestionDetail',
        component: () => import('@/views/QuestionDetail.vue'),
        meta: { title: '题目详情', hidden: true }
      },
      {
        path: 'collected',
        name: 'Collected',
        component: () => import('@/views/Collected.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      {
        path: 'wrong',
        name: 'Wrong',
        component: () => import('@/views/Wrong.vue'),
        meta: { title: '错题本', icon: 'Warning' }
      },
      {
        path: 'study-plan',
        name: 'StudyPlan',
        component: () => import('@/views/StudyPlan.vue'),
        meta: { title: '学习计划', icon: 'Calendar' }
      },
      {
        path: 'interview',
        name: 'Interview',
        component: () => import('@/views/Interview.vue'),
        meta: { title: '模拟面试', icon: 'ChatDotRound' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - AI求职助手` : 'AI求职助手'

  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth !== false

  if (requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
