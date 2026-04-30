<template>
  <div class="home">
    <Navigation />
    <Header v-if="showHeader" />
    <router-view />
  </div>
</template>

<script>
import Header from '../components/Header'
import Navigation from '../components/Navigation'

const HIDE_HEADER_ROUTES = ['account', 'order', 'cart', 'check', 'commodity', 'shopCommodity']

export default {
  name: 'home',
  components: {
    Header,
    Navigation
  },
  computed: {
    showHeader() {
      return !HIDE_HEADER_ROUTES.includes(this.$route.name)
    }
  }
}
</script>

<style scoped>
.home {
  margin: 0 auto;
  min-height: 100vh;
  background: transparent;
  color: var(--color-text);
}
</style>
