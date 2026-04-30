<template>
  <div id="app">
    <router-view />
    <transition name="app-loading-fade">
      <div v-if="isGlobalLoading" class="app-loading">
        <div class="app-loading__panel glass-panel">
          <span class="app-loading__spinner"></span>
          <p>{{ globalLoadingText }}</p>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import { getStoredAuth } from './utils/auth'

export default {
  name: 'App',
  computed: {
    ...mapState(['globalLoadingCount', 'globalLoadingText']),
    isGlobalLoading() {
      return this.globalLoadingCount > 0
    }
  },
  created() {
    const { role, payload } = getStoredAuth()
    if (role === 'user') {
      this.saveUser(Object.assign({}, payload))
    } else if (role === 'sell') {
      this.saveSell(Object.assign({}, payload))
    } else if (role === 'admin') {
      this.saveAdmin(Object.assign({}, payload))
    }
  },
  methods: {
    ...mapMutations('user', ['saveUser', 'saveSell', 'saveAdmin'])
  }
}
</script>

<style>
#app {
  width: 100%;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.app-loading {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(248, 239, 229, 0.52);
  backdrop-filter: blur(8px);
}

.app-loading__panel {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 220px;
  padding: 18px 22px;
}

.app-loading__panel p {
  margin: 0;
  color: var(--color-text);
}

.app-loading__spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(198, 79, 43, 0.2);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: app-loading-spin 0.8s linear infinite;
}

.app-loading-fade-enter-active,
.app-loading-fade-leave-active {
  transition: opacity 0.18s ease;
}

.app-loading-fade-enter,
.app-loading-fade-leave-to {
  opacity: 0;
}

@keyframes app-loading-spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
