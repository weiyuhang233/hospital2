<template>
  <div class="layout">
    <el-container>
      <el-header class="header">
        <div class="logo" @click="goHome">校园医院预约系统</div>
        <div class="actions">
          <el-menu
            v-if="menuItems.length"
            class="nav-menu"
            mode="horizontal"
            :default-active="$route.path"
            background-color="#0B3A82"
            text-color="#fff"
            active-text-color="#FFD04B"
            router
          >
            <el-menu-item v-for="item in menuItems" :key="item.fullPath" :index="item.fullPath">
              {{ item.meta.title || item.name }}
            </el-menu-item>
          </el-menu>
          <el-dropdown v-if="profile" trigger="click" @command="onCommand">
            <span class="user dropdown-link">
              {{ profile.realName || profile.username }}
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="home">回到首页</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <el-container class="body">
        <el-aside v-if="showAside" class="aside" width="220px">
          <div class="aside-title">导航</div>
          <el-menu
            class="aside-menu"
            :default-active="$route.path"
            router
            background-color="#ffffff"
            text-color="#303133"
            active-text-color="#0B3A82"
          >
            <el-menu-item
              v-for="item in menuItems"
              :key="'aside-' + item.fullPath"
              :index="item.fullPath"
            >
              <span>{{ item.meta.title || item.name }}</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <el-main class="main" :class="{ 'main-full': !showAside }">
          <div class="content">
        <router-view />
          </div>
      </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex';
import router from '@/router';

export default {
  name: 'BaseLayout',
  computed: {
    ...mapGetters('auth', ['profile', 'token']),
    menuItems() {
      const roles = this.profile?.roles || [];
      const root = router.options.routes.find((r) => r.path === '/');
      if (!root || !root.children) return [];
      return root.children
        .filter((c) => {
          if (!c.meta || !c.meta.displayInMenu) return false;
          const routeRoles = c.meta.roles;
          if (!routeRoles || routeRoles.length === 0) return true;
          return roles.some((r) => routeRoles.includes(r));
        })
        .map((c) => {
          const fullPath = c.path.startsWith('/') ? c.path : `/${c.path}`;
          return { ...c, fullPath };
        });
    },
    showAside() {
      const roles = this.profile?.roles || [];
      const isStudent = roles.includes('STUDENT') || roles.includes('TEACHER');
      return !isStudent;
    }
  },
  created() {
    if (!this.profile && this.token) {
      this.fetchProfile();
    }
  },
  methods: {
    ...mapActions('auth', ['logout', 'fetchProfile']),
    goHome() {
      this.$router.push('/home');
    },
    async onLogout() {
      await this.logout();
      this.$router.replace('/login');
      this.$nextTick(() => {
        window.scrollTo(0, 0);
      });
    },
    onCommand(cmd) {
      if (cmd === 'logout') {
        this.onLogout();
      } else if (cmd === 'home') {
        this.goHome();
      } else if (cmd === 'profile') {
        this.$router.push('/profile');
      }
    }
  }
};
</script>

<style scoped>
.layout {
  background: #f5f7fb;
  min-height: 100vh;
}
.header {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 24px;
  background: #0b3a82;
  color: #fff;
  padding: 0 36px;
  box-shadow: 0 2px 8px rgba(11, 58, 130, 0.12);
  height: 68px;
  position: relative;
}
.header::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 1px;
  background: rgba(255, 255, 255, 0.12);
}
.header .el-menu {
  background: transparent;
  border-bottom: none;
  height: 68px;
  line-height: 68px;
}
.header .el-menu-item {
  height: 68px;
  line-height: 68px;
  margin: 0 14px;
  border-radius: 0;
  transition: all 0.3s ease;
  font-weight: 600;
  position: relative;
}
.header .el-menu-item:hover {
  background-color: transparent;
  color: #fff;
}
.header .el-menu-item.is-active {
  background-color: transparent;
  color: #fff;
}
.header .el-menu-item.is-active::after {
  content: '';
  position: absolute;
  left: 12px;
  right: 12px;
  bottom: 10px;
  height: 3px;
  border-radius: 3px;
  background: #ffd04b;
}
.logo {
  font-weight: 700;
  font-size: 20px;
  cursor: pointer;
  letter-spacing: 0.5px;
  white-space: nowrap;
}
.actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
}
.nav-menu {
  justify-content: center;
  flex: 1;
}
.user {
  font-size: 14px;
  padding: 8px 12px;
  border-radius: 18px;
  transition: background-color 0.3s ease;
  cursor: pointer;
}
.user:hover {
  background-color: rgba(255, 255, 255, 0.12);
}
.dropdown-link {
  color: #fff;
  cursor: pointer;
}
.body {
  min-height: calc(100vh - 68px);
}
.aside {
  background: #fff;
  border-right: 1px solid #eef0f3;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}
.aside-title {
  padding: 16px 20px;
  font-weight: 700;
  color: #1f2d3d;
  border-bottom: 1px solid #eef0f3;
  font-size: 16px;
  background: #fafafa;
}
.aside-menu {
  border-right: none;
  padding: 16px 0;
}
.aside-menu .el-menu-item {
  margin: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
}
.aside-menu .el-menu-item:hover {
  background-color: #f5f7fb;
}
.aside-menu .el-menu-item.is-active {
  background-color: rgba(11, 58, 130, 0.1);
  color: #0b3a82;
}
.main {
  background: #f5f7fb;
  padding: 24px;
}
.main-full {
  padding: 0;
  background: #f5f7fb;
}
.content {
  background: transparent;
}
</style>
