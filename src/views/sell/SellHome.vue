<template>
  <div class="sellHome">
    <div class="page-shell sellHome__layout">
      <aside class="sellHome__side glass-panel">
        <div class="sellHome__brand">
          <h1>商家工作台</h1>
          <p>{{ sell && sell.name ? `${sell.name}，欢迎回来` : '在这里统一管理商品、订单和店铺资料。' }}</p>
        </div>

        <nav class="sellHome__nav">
          <router-link class="sellHome__navItem" to="/shop/dashboard">数据看板</router-link>
          <router-link class="sellHome__navItem" :to="'/shop/shopId/' + (sell ? sell.id : '')">店铺首页</router-link>
          <router-link class="sellHome__navItem" to="/shop/order">订单管理</router-link>
          <router-link class="sellHome__navItem" to="/shop/info">商家信息</router-link>
        </nav>

        <button class="ghost-button sellHome__settings" @click="openSettings">账户设置</button>
        <button class="ghost-button sellHome__logout" @click="exit">退出登录</button>
      </aside>

      <main class="sellHome__main">
        <section class="sellHome__hero glass-panel">
          <div class="sellHome__heroCopy">
            <h2 class="section-title">随时掌握商品动态、订单进度和店铺表现</h2>
            <p class="section-subtitle">把日常经营里最常用的入口、数据概览和处理动作集中到一处，方便你快速查看和操作。</p>
          </div>
        </section>

        <section class="sellHome__content">
          <router-view />
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { logoutAndRedirect } from '../../utils/session'

export default {
  name: 'SellHome',
  computed: {
    ...mapState('user', {
      sell: 'sell'
    })
  },
  watch: {
    sell(val) {
      if (val == null) {
        this.$router.push('/login')
      }
    }
  },
  methods: {
    openSettings() {
      this.$router.push({ path: '/shop/info', query: { setting: 'password' } })
    },
    exit() {
      logoutAndRedirect({ force: true })
    }
  }
}
</script>

<style scoped>
.sellHome {
  min-height: 100vh;
  padding: 24px 0 42px;
}

.sellHome__layout {
  display: grid;
  grid-template-columns: 270px minmax(0, 1fr);
  gap: 22px;
}

.sellHome__side {
  position: sticky;
  top: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: fit-content;
  padding: 26px 20px;
}

.sellHome__brand {
  display: grid;
  gap: 10px;
}

.sellHome__brand h1 {
  margin: 0;
  font-size: 28px;
  line-height: 1.2;
}

.sellHome__brand p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}

.sellHome__nav {
  display: grid;
  gap: 10px;
}

.sellHome__navItem {
  padding: 13px 16px;
  border-radius: 16px;
  color: var(--color-text);
  background: rgba(255, 255, 255, 0.55);
  transition: all var(--transition-fast);
}

.sellHome__navItem:hover,
.sellHome__navItem.router-link-exact-active {
  color: #fff;
  background: linear-gradient(135deg, var(--color-secondary), #3b857b);
  box-shadow: 0 10px 22px rgba(40, 91, 87, 0.22);
}

.sellHome__settings,
.sellHome__logout {
  min-height: 46px;
}

.sellHome__main {
  display: grid;
  gap: 18px;
  min-width: 0;
}

.sellHome__hero {
  padding: 28px 30px;
}

.sellHome__heroCopy {
  display: grid;
  gap: 10px;
}

.sellHome__content {
  min-width: 0;
}

@media (max-width: 980px) {
  .sellHome__layout {
    grid-template-columns: 1fr;
  }

  .sellHome__side {
    position: static;
  }

  .sellHome__nav {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  }
}
</style>
