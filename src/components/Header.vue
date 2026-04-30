<template>
  <header class="header">
    <div class="page-shell">
      <div class="header__inner">
        <router-link class="header__brand" to="/home">
          <span class="header__logo"></span>
          <span class="header__copy">
            <strong>物知音</strong>
            <small>让闲置好物继续发光</small>
          </span>
        </router-link>

        <div class="header__search">
          <HeaderSearch />
        </div>

        <HeaderCart />
      </div>
    </div>
  </header>
</template>

<script>
import HeaderCart from './HeaderCart.vue'
import HeaderSearch from './HeaderSearch.vue'

export default {
  name: 'Header',
  components: {
    HeaderCart,
    HeaderSearch
  }
}
</script>

<style scoped>
.header {
  margin: 0 0 28px;
}

.header__inner {
  display: grid;
  grid-template-columns: 240px minmax(0, 1fr) auto;
  align-items: center;
  gap: 28px;
  padding: 24px 0 0;
}

.header__brand {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header__logo {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  border: 1px solid rgba(225, 216, 206, 0.95);
  background: #fcfaf7 url(../assets/logo.png) center/102% no-repeat;
  box-shadow: 0 16px 28px rgba(57, 42, 30, 0.12);
}

.header__copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.header__copy strong {
  color: var(--color-text);
  font-size: 22px;
  font-weight: 800;
  line-height: 1.1;
}

.header__copy small {
  color: var(--color-text-soft);
  font-size: 13px;
  line-height: 1.4;
}

.header__search {
  min-width: 0;
}

@media (max-width: 980px) {
  .header__inner {
    grid-template-columns: 1fr;
    gap: 18px;
  }
}
</style>
