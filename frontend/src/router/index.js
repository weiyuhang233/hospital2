import Vue from 'vue';
import Router from 'vue-router';
import store from '@/store';
import Login from '@/views/Login.vue';
import Register from '@/views/Register.vue';
import DoctorProfile from '@/views/DoctorProfile.vue';
import Home from '@/views/Home.vue';
import BaseLayout from '@/layouts/BaseLayout.vue';
import AdminDashboard from '@/views/admin/AdminDashboard.vue';
import DoctorDashboard from '@/views/doctor/DoctorDashboard.vue';
import MySchedule from '@/views/doctor/MySchedule.vue';
import StudentRecords from '@/views/student/StudentRecords.vue';

Vue.use(Router);

const routes = [
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { public: true }
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { public: true, adminLogin: true }
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: { public: true }
  },
  {
    path: '/doctor/profile',
    name: 'doctor-profile',
    component: DoctorProfile,
    meta: { requiresAuth: true, roles: ['DOCTOR'] }
  },
  {
    path: '/',
    component: BaseLayout,
    children: [
      { path: '', redirect: '/home' },
      {
        path: 'home',
        name: 'home',
        component: Home,
        meta: { requiresAuth: true, roles: ['STUDENT', 'TEACHER', 'TEACHER'], title: '首页', displayInMenu: true }
      },
      {
        path: '/admin/dashboard',
        name: 'admin-dashboard',
        component: () => import('@/views/admin/AdminHome.vue'),
        meta: { requiresAuth: true, roles: ['ADMIN'], title: '首页', displayInMenu: true }
      },
      {
        path: '/admin/manage',
        name: 'admin-manage',
        component: AdminDashboard,
        meta: { requiresAuth: true, roles: ['ADMIN'], title: '后台管理', displayInMenu: true }
      },
      {
        path: '/admin/drugs',
        name: 'admin-drugs',
        component: () => import('@/views/admin/DrugManage.vue'),
        meta: { requiresAuth: true, roles: ['ADMIN'], title: '药品管理', displayInMenu: true }
      },
      {
        path: '/admin/patients',
        name: 'admin-patients',
        component: () => import('@/views/admin/AdminPatientManage.vue'),
        meta: { requiresAuth: true, roles: ['ADMIN'], title: '患者管理', displayInMenu: true }
      },
      {
        path: '/doctor/dashboard',
        name: 'doctor-dashboard',
        component: () => import('@/views/doctor/DoctorHome.vue'),
        meta: { requiresAuth: true, roles: ['DOCTOR'], title: '首页', displayInMenu: true }
      },
      {
        path: '/doctor/manage',
        name: 'doctor-manage',
        component: DoctorDashboard,
        meta: { requiresAuth: true, roles: ['DOCTOR'], title: '综合管理', displayInMenu: true }
      },
      {
        path: '/doctor/my-schedule',
        name: 'doctor-my-schedule',
        component: MySchedule,
        meta: { requiresAuth: true, roles: ['DOCTOR'], title: '我的排班', displayInMenu: true }
      },
      {
        path: '/doctor/patients',
        name: 'doctor-patients',
        component: () => import('@/views/doctor/PatientManage.vue'),
        meta: { requiresAuth: true, roles: ['DOCTOR'], title: '患者管理', displayInMenu: true }
      },
      {
        path: '/student/dashboard',
        name: 'student-dashboard',
        component: () => import('@/views/student/StudentDashboard.vue'),
        meta: { requiresAuth: true, roles: ['STUDENT', 'TEACHER'], title: '预约中心', displayInMenu: true }
      },
      {
        path: '/student/my-appointments',
        name: 'student-my-appointments',
        component: () => import('@/views/student/MyAppointments.vue'),
        meta: { requiresAuth: true, roles: ['STUDENT', 'TEACHER'], title: '我的预约', displayInMenu: true }
      },
      {
        path: '/student/records',
        name: 'student-records',
        component: StudentRecords,
        meta: { requiresAuth: true, roles: ['STUDENT'], title: '我的病历', displayInMenu: true }
      },
      {
        path: '/profile',
        name: 'profile',
        component: () => import('@/views/Profile.vue'),
        meta: { requiresAuth: true, title: '个人信息', displayInMenu: true }
      },
      {
        path: '/student/doctor-list',
        name: 'doctor-list',
        component: () => import('@/views/student/DoctorList.vue'),
        meta: { requiresAuth: true, roles: ['STUDENT'], title: '医生介绍', displayInMenu: true }
      },
      {
        path: '/student/doctor/:id',
        name: 'doctor-detail',
        component: () => import('@/views/student/DoctorDetail.vue'),
        props: true,
        meta: { requiresAuth: true, roles: ['STUDENT'] }
      }
    ]
  },
  { path: '*', redirect: '/' }
];

const router = new Router({ mode: 'history', routes });

function hasPermission(routeRoles, userRoles) {
  if (!routeRoles || routeRoles.length === 0) return true;
  if (!userRoles || userRoles.length === 0) return false;
  return routeRoles.some((r) => userRoles.includes(r));
}

function firstAccessiblePath(userRoles) {
  if (userRoles && userRoles.includes('ADMIN')) return '/admin/dashboard';
  if (userRoles && userRoles.includes('DOCTOR')) return '/doctor/dashboard';
  if (userRoles && (userRoles.includes('STUDENT') || userRoles.includes('TEACHER'))) return '/student/dashboard';

  const root = routes.find((r) => r.path === '/');
  if (!root || !root.children) return '/';
  const target = root.children.find((c) => hasPermission(c.meta.roles, userRoles) && c.path !== '');
  if (!target) return '/';
  return target.path.startsWith('/') ? target.path : `/${target.path}`;
}

router.beforeEach((to, from, next) => {
  const token = store.getters['auth/token'];
  const profile = store.getters['auth/profile'];
  const userRoles = profile?.roles || [];

  if (to.meta.public) {
    if (token && (to.path === '/login' || to.path === '/admin/login')) {
      next({ path: firstAccessiblePath(userRoles) });
    } else {
      next();
    }
    return;
  }

  if (to.meta.requiresAuth !== false && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } });
    return;
  }

  if (to.meta.roles && !hasPermission(to.meta.roles, userRoles)) {
    next({ path: firstAccessiblePath(userRoles) });
    return;
  }

  next();
});

export default router;
