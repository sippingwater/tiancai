<script setup>
import { computed } from 'vue'
import {
  Check,
  Key,
  Lock,
  Message,
  OfficeBuilding,
  Phone,
  User
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const user = computed(() => userStore.userInfo || {})
const permissionCount = computed(() => userStore.perms.length)
</script>

<template>
  <section class="dashboard-page">
    <div class="welcome-banner">
      <div>
        <span class="eyebrow">WELCOME BACK</span>
        <h1>您好，{{ user.name || 'CRM 用户' }}</h1>
        <p>登录鉴权体系已启用，您的账户正在受到 JWT 安全保护。</p>
      </div>
      <span class="security-mark"><el-icon><Lock /></el-icon></span>
    </div>

    <div class="status-grid">
      <article class="status-card blue">
        <span class="card-icon"><el-icon><Check /></el-icon></span>
        <div><small>登录状态</small><strong>已登录</strong></div>
      </article>
      <article class="status-card green">
        <span class="card-icon"><el-icon><Key /></el-icon></span>
        <div><small>权限数量</small><strong>{{ permissionCount }}</strong></div>
      </article>
      <article class="status-card violet">
        <span class="card-icon"><el-icon><Lock /></el-icon></span>
        <div><small>鉴权方式</small><strong>JWT</strong></div>
      </article>
      <article class="status-card orange">
        <span class="card-icon"><el-icon><OfficeBuilding /></el-icon></span>
        <div><small>当前阶段</small><strong>阶段 2</strong></div>
      </article>
    </div>

    <div class="content-grid">
      <article class="panel profile-panel">
        <header>
          <div><h2>账户信息</h2><p>当前登录用户的基本资料</p></div>
          <span class="profile-avatar"><el-icon><User /></el-icon></span>
        </header>
        <dl>
          <div><dt><el-icon><User /></el-icon>姓名</dt><dd>{{ user.name || '-' }}</dd></div>
          <div><dt><el-icon><Message /></el-icon>邮箱</dt><dd>{{ user.email || '-' }}</dd></div>
          <div><dt><el-icon><OfficeBuilding /></el-icon>公司</dt><dd>{{ user.company || '-' }}</dd></div>
          <div><dt><el-icon><Phone /></el-icon>电话</dt><dd>{{ user.phone || '-' }}</dd></div>
        </dl>
      </article>

      <article class="panel permission-panel">
        <header><div><h2>我的权限</h2><p>由后端角色权限关系实时加载</p></div></header>
        <div v-if="userStore.perms.length" class="permission-list">
          <div v-for="permission in userStore.perms" :key="`${permission.name}-${permission.url}`">
            <span><el-icon><Check /></el-icon></span>
            <div><strong>{{ permission.name || '未命名权限' }}</strong><small>{{ permission.url || '-' }}</small></div>
          </div>
        </div>
        <el-empty v-else :image-size="72" description="当前角色暂无已配置权限" />
      </article>
    </div>
  </section>
</template>

<style scoped>
.dashboard-page {
  width: min(1280px, 100%);
  margin: 0 auto;
}

.welcome-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 170px;
  padding: 34px 40px;
  overflow: hidden;
  border-radius: 16px;
  color: #fff;
  background:
    radial-gradient(circle at 88% 30%, rgb(255 255 255 / 16%), transparent 22%),
    linear-gradient(130deg, #2768ef, #204fd0);
  box-shadow: 0 16px 40px rgb(34 84 204 / 18%);
}

.eyebrow {
  color: #bad2ff;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.8px;
}

.welcome-banner h1 {
  margin: 8px 0 9px;
  font-size: 28px;
}

.welcome-banner p {
  margin: 0;
  color: rgb(255 255 255 / 78%);
  font-size: 13px;
}

.security-mark {
  display: grid;
  width: 82px;
  height: 82px;
  place-items: center;
  border: 1px solid rgb(255 255 255 / 20%);
  border-radius: 22px;
  background: rgb(255 255 255 / 12%);
  font-size: 40px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin: 22px 0;
}

.status-card {
  display: flex;
  align-items: center;
  min-height: 94px;
  padding: 20px;
  gap: 14px;
  border: 1px solid #eaedf3;
  border-radius: 12px;
  background: #fff;
}

.card-icon {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 11px;
  font-size: 21px;
}

.status-card small,
.status-card strong {
  display: block;
}

.status-card small {
  margin-bottom: 6px;
  color: #9298a6;
  font-size: 10px;
}

.status-card strong {
  color: #222839;
  font-size: 18px;
}

.blue .card-icon { color: #2463eb; background: #edf3ff; }
.green .card-icon { color: #15a75a; background: #eafaf1; }
.violet .card-icon { color: #7656e8; background: #f1edff; }
.orange .card-icon { color: #e97b1b; background: #fff2e7; }

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  gap: 20px;
}

.panel {
  padding: 24px;
  border: 1px solid #eaedf3;
  border-radius: 13px;
  background: #fff;
}

.panel header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.panel h2 {
  margin: 0;
  color: #262b3a;
  font-size: 16px;
}

.panel header p {
  margin: 5px 0 0;
  color: #9aa0ad;
  font-size: 10px;
}

.profile-avatar {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  background: #7656e8;
}

.profile-panel dl {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 0;
}

.profile-panel dl > div {
  padding: 15px;
  border-radius: 9px;
  background: #f7f9fc;
}

.profile-panel dt {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  gap: 6px;
  color: #9298a6;
  font-size: 10px;
}

.profile-panel dd {
  overflow: hidden;
  margin: 0;
  color: #343a49;
  font-size: 12px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.permission-list {
  display: grid;
  gap: 10px;
}

.permission-list > div {
  display: flex;
  align-items: center;
  padding: 11px 13px;
  gap: 10px;
  border-radius: 9px;
  background: #f7f9fc;
}

.permission-list > div > span {
  display: grid;
  width: 27px;
  height: 27px;
  place-items: center;
  border-radius: 7px;
  color: #15a75a;
  background: #e8f8ef;
}

.permission-list strong,
.permission-list small {
  display: block;
}

.permission-list strong {
  color: #343a49;
  font-size: 11px;
}

.permission-list small {
  margin-top: 3px;
  color: #9aa0ad;
  font-size: 9px;
}

@media (max-width: 1050px) {
  .status-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .welcome-banner {
    min-height: 145px;
    padding: 26px;
  }

  .security-mark {
    display: none;
  }

  .status-grid {
    grid-template-columns: 1fr;
  }

  .profile-panel dl {
    grid-template-columns: 1fr;
  }
}
</style>
