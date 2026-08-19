<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  ChatDotRound,
  DataAnalysis,
  Fold,
  HomeFilled,
  OfficeBuilding,
  Opportunity,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

const userName = computed(() => userStore.userInfo.name || 'CRM 用户')

const handleCommand = async (command) => {
  if (command !== 'logout') return

  userStore.clearAuth()
  ElMessage.success('已安全退出')
  await router.replace('/login')
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar" :class="{ collapsed }">
      <div class="brand">
        <span class="brand-mark"><el-icon><OfficeBuilding /></el-icon></span>
        <span v-if="!collapsed" class="brand-text">
          <strong>企业CRM系统</strong>
          <small>客户关系管理系统</small>
        </span>
      </div>

      <el-menu
        :default-active="route.path"
        :collapse="collapsed"
        :collapse-transition="false"
        router
        class="side-menu"
      >
        <el-menu-item index="/home/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页总览</template>
        </el-menu-item>
        <el-menu-item index="/home/customers">
          <el-icon><User /></el-icon>
          <template #title>客户管理</template>
        </el-menu-item>
        <el-menu-item index="opportunities" disabled>
          <el-icon><Opportunity /></el-icon>
          <template #title>商机管理 · 即将开放</template>
        </el-menu-item>
        <el-menu-item index="analytics" disabled>
          <el-icon><DataAnalysis /></el-icon>
          <template #title>销售分析 · 即将开放</template>
        </el-menu-item>
        <el-menu-item index="/home/chat">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>智能客服</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <section class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <el-button class="collapse-button" text @click="collapsed = !collapsed">
            <el-icon><Fold /></el-icon>
          </el-button>
          <div>
            <strong>{{ route.meta.title || '企业CRM系统' }}</strong>
            <small>安全、高效地管理您的客户关系</small>
          </div>
        </div>

        <el-dropdown trigger="click" @command="handleCommand">
          <button class="user-entry" type="button">
            <span class="avatar"><el-icon><UserFilled /></el-icon></span>
            <span class="user-copy">
              <strong>{{ userName }}</strong>
              <small>{{ userStore.userInfo.email }}</small>
            </span>
            <el-icon><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="page-content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background: #f5f7fb;
}

.sidebar {
  position: sticky;
  top: 0;
  z-index: 10;
  flex: 0 0 232px;
  width: 232px;
  height: 100vh;
  border-right: 1px solid #e7eaf0;
  background: #fff;
  transition: flex-basis 0.2s ease, width 0.2s ease;
}

.sidebar.collapsed {
  flex-basis: 72px;
  width: 72px;
}

.brand {
  display: flex;
  align-items: center;
  height: 70px;
  padding: 0 20px;
  gap: 11px;
  border-bottom: 1px solid #eef0f4;
  overflow: hidden;
}

.brand-mark {
  display: grid;
  flex: 0 0 35px;
  width: 35px;
  height: 35px;
  place-items: center;
  border-radius: 9px;
  color: #fff;
  background: #2868ef;
  font-size: 20px;
}

.brand-text {
  min-width: 145px;
}

.brand-text strong,
.brand-text small {
  display: block;
}

.brand-text strong {
  color: #1e2433;
  font-size: 14px;
}

.brand-text small {
  margin-top: 3px;
  color: #9aa0ad;
  font-size: 9px;
}

.side-menu {
  padding: 16px 10px;
  border-right: 0;
}

.side-menu:not(.el-menu--collapse) {
  width: 100%;
}

.side-menu :deep(.el-menu-item) {
  height: 45px;
  margin-bottom: 5px;
  border-radius: 7px;
  color: #5f6675;
  font-size: 13px;
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #2463eb;
  background: #edf3ff;
  font-weight: 600;
}

.main-area {
  min-width: 0;
  flex: 1;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 9;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
  padding: 0 28px 0 20px;
  border-bottom: 1px solid #e7eaf0;
  background: rgb(255 255 255 / 96%);
  backdrop-filter: blur(10px);
}

.topbar-left,
.user-entry {
  display: flex;
  align-items: center;
}

.topbar-left {
  gap: 12px;
}

.topbar-left strong,
.topbar-left small,
.user-copy strong,
.user-copy small {
  display: block;
}

.topbar-left strong {
  color: #202536;
  font-size: 15px;
}

.topbar-left small {
  margin-top: 3px;
  color: #9aa0ad;
  font-size: 10px;
}

.collapse-button {
  font-size: 19px;
}

.user-entry {
  gap: 9px;
  padding: 5px 7px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: #767d8c;
  cursor: pointer;
}

.user-entry:hover {
  background: #f5f7fb;
}

.avatar {
  display: grid;
  width: 35px;
  height: 35px;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(145deg, #7b5bf0, #6339d9);
}

.user-copy {
  max-width: 200px;
  text-align: left;
}

.user-copy strong {
  overflow: hidden;
  color: #343948;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-copy small {
  overflow: hidden;
  margin-top: 2px;
  color: #9aa0ad;
  font-size: 9px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.page-content {
  padding: 26px;
}

@media (max-width: 760px) {
  .sidebar,
  .sidebar.collapsed {
    flex-basis: 72px;
    width: 72px;
  }

  .brand {
    padding: 0 18px;
  }

  .brand-text {
    display: none;
  }

  .side-menu {
    width: 72px;
  }

  .user-copy,
  .user-entry > .el-icon {
    display: none;
  }

  .topbar {
    padding-right: 15px;
  }

  .page-content {
    padding: 18px;
  }
}
</style>
