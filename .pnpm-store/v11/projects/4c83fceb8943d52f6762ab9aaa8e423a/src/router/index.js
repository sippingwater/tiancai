import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/home/dashboard'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: { title: '注册' }
    },
    {
      path: '/home',
      component: () => import('../layouts/Layout.vue'),
      redirect: '/home/dashboard',
      meta: { requiresAuth: true },
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/Dashboard.vue'),
          meta: { requiresAuth: true, title: '首页总览' }
        },
        {
          path: 'customers',
          name: 'Customers',
          component: () => import('../views/Customers.vue'),
          meta: { requiresAuth: true, title: '客户管理' }
        },
        {
          path: 'chat',
          name: 'Chat',
          component: () => import('../views/Chat.vue'),
          meta: { requiresAuth: true, title: '智能客服' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/home/dashboard'
    }
  ]
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  const title = to.meta.title ? `${to.meta.title} - 企业级CRM系统` : '企业级CRM系统'
  document.title = title

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return {
      path: '/login',
      query: { redirect: to.fullPath }
    }
  }

  if (userStore.isLoggedIn && (to.path === '/login' || to.path === '/register')) {
    return '/home/dashboard'
  }

  return true
})

export default router
