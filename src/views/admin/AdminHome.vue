<template>
  <div class="adminHome">
    <div class="page-shell adminHome__layout">
      <aside class="adminHome__side glass-panel">
        <div class="adminHome__brand">
          <h1>平台运营后台</h1>
          <p>{{ admin && admin.name ? `${admin.name}，欢迎回来` : '在这里统一查看审核进度、交易数据和平台运营状态。' }}</p>
        </div>

        <nav class="adminHome__nav">
          <router-link class="adminHome__navItem" to="/admin/dashboard">数据看板</router-link>
          <router-link class="adminHome__navItem" to="/admin/users">用户管理</router-link>
          <router-link class="adminHome__navItem" to="/admin/sellers">商家管理</router-link>
          <router-link class="adminHome__navItem" to="/admin/commodities">商品管理</router-link>
          <router-link class="adminHome__navItem" to="/admin/orders">订单管理</router-link>
          <router-link class="adminHome__navItem" to="/admin/recharge">充值管理</router-link>
          <router-link class="adminHome__navItem" to="/admin/bargain">抽成记录</router-link>
        </nav>

        <button class="ghost-button adminHome__settings" @click="passwordDialogVisible = true">账户设置</button>
        <button class="ghost-button adminHome__logout" @click="exit">退出登录</button>
      </aside>

      <main class="adminHome__main">
        <section class="adminHome__hero glass-panel">
          <div class="adminHome__heroCopy">
            <h2 class="section-title">快速查看审核进度、交易数据和平台运营状态</h2>
            <p class="section-subtitle">把用户、商家、商品和订单的关键管理入口集中到一处，方便统一治理和追踪。</p>
          </div>
        </section>

        <section class="adminHome__content">
          <router-view />
        </section>
      </main>
    </div>

    <PasswordDialog
      :visible.sync="passwordDialogVisible"
      title="账户设置"
      :loading="passwordLoading"
      @submit="submitPassword"
    />
  </div>
</template>

<script>
import { mapState } from 'vuex'
import PasswordDialog from '@/components/PasswordDialog'
import { changeAdminPassword } from '@/api/admin'
import { logoutAndRedirect } from '../../utils/session'

export default {
  name: 'AdminHome',
  components: {
    PasswordDialog
  },
  data() {
    return {
      passwordDialogVisible: false,
      passwordLoading: false
    }
  },
  computed: {
    ...mapState('user', ['admin'])
  },
  watch: {
    admin(val) {
      if (val == null) {
        this.$router.push('/login')
      }
    }
  },
  methods: {
    async submitPassword(payload) {
      this.passwordLoading = true
      try {
        const response = await changeAdminPassword(this, payload)
        if (response.data.code === 0) {
          this.passwordDialogVisible = false
          this.$message.success('密码修改成功，请重新登录')
          logoutAndRedirect({ redirect: '/login', query: { identity: 'admin' }, force: true })
          return
        }
        this.$message.error(response.data.message || '密码修改失败')
      } catch (error) {
        this.$message.error(error.message || '密码修改失败')
      } finally {
        this.passwordLoading = false
      }
    },
    exit() {
      logoutAndRedirect({ force: true })
    }
  }
}
</script>

<style scoped>
.adminHome {
  min-height: 100vh;
  padding: 24px 0 42px;
}

.adminHome__layout {
  display: grid;
  grid-template-columns: 270px minmax(0, 1fr);
  gap: 22px;
}

.adminHome__side {
  position: sticky;
  top: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: fit-content;
  padding: 26px 20px;
}

.adminHome__brand {
  display: grid;
  gap: 10px;
}

.adminHome__brand h1 {
  margin: 0;
  font-size: 28px;
  line-height: 1.2;
}

.adminHome__brand p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}

.adminHome__nav {
  display: grid;
  gap: 10px;
}

.adminHome__navItem {
  padding: 13px 16px;
  border-radius: 16px;
  color: var(--color-text);
  background: rgba(255, 255, 255, 0.55);
  transition: all var(--transition-fast);
}

.adminHome__navItem:hover,
.adminHome__navItem.router-link-exact-active {
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary), #d4834d);
  box-shadow: 0 10px 22px rgba(181, 91, 53, 0.22);
}

.adminHome__settings,
.adminHome__logout {
  min-height: 46px;
}

.adminHome__main {
  display: grid;
  gap: 18px;
  min-width: 0;
}

.adminHome__hero {
  padding: 28px 30px;
}

.adminHome__heroCopy {
  display: grid;
  gap: 10px;
}

.adminHome__content {
  min-width: 0;
}

@media (max-width: 980px) {
  .adminHome__layout {
    grid-template-columns: 1fr;
  }

  .adminHome__side {
    position: static;
  }

  .adminHome__nav {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  }
}
</style>
