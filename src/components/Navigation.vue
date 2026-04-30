<template>
  <div class="navigation">
    <div class="page-shell navigation__inner">
      <div class="navigation__left">
        <div class="navigation__city">
          <button class="navigation__location" type="button" @click="toggleCityPanel">
            <i class="el-icon-location-outline"></i>
            <span>{{ currentCity }}</span>
            <i
              class="el-icon-arrow-down navigation__locationArrow"
              :class="{ 'navigation__locationArrow--open': cityPanelVisible }"
            ></i>
          </button>

          <transition name="navigation-fade">
            <div v-if="cityPanelVisible" class="navigation__cityPanel">
              <p class="navigation__cityTitle">选择浏览城市</p>
              <p class="navigation__cityHint">优先查看你所在城市的二手好物</p>
              <div class="navigation__cityList">
                <button
                  v-for="city in cityOptions"
                  :key="city"
                  class="navigation__cityOption"
                  :class="{ 'navigation__cityOption--active': city === currentCity }"
                  type="button"
                  @click="selectCity(city)"
                >
                  {{ city }}
                </button>
              </div>
            </div>
          </transition>
        </div>
      </div>

      <div class="navigation__right">
        <template v-if="user">
          <router-link class="navigation__profile" to="/account">
            <span v-if="avatarUrl" class="navigation__avatar navigation__avatar--image">
              <img :src="avatarUrl" alt="用户头像">
            </span>
            <span v-else class="navigation__avatar">{{ avatarInitial }}</span>
            <span class="navigation__profileMeta">
              <strong class="navigation__profileName">{{ user.name }}</strong>
              <span class="navigation__profileLink">个人中心</span>
            </span>
          </router-link>
        </template>

        <template v-else>
          <router-link class="navigation__link" to="/login">你好，请先登录</router-link>
          <router-link class="navigation__link navigation__link--accent" to="/register">免费注册</router-link>
        </template>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getUserAvatar, getUserInitial, resolveImageUrl } from '../utils/profile'

const CITY_STORAGE_KEY = 'secondstore-city'
const DEFAULT_CITY = '北京'
const CITY_OPTIONS = ['北京', '上海', '广州', '深圳', '杭州', '武汉', '南京', '成都', '西安', '福建', '南宁']

export default {
  name: 'Navigation',
  data() {
    return {
      currentCity: DEFAULT_CITY,
      cityPanelVisible: false,
      cityOptions: CITY_OPTIONS
    }
  },
  computed: {
    ...mapState('user', {
      user: 'user'
    }),
    avatarUrl() {
      const avatar = this.user ? getUserAvatar(this.user.id) : ''
      return resolveImageUrl(avatar, this.HOST)
    },
    avatarInitial() {
      return getUserInitial(this.user && this.user.name)
    }
  },
  mounted() {
    const savedCity = window.localStorage.getItem(CITY_STORAGE_KEY)
    if (savedCity && this.cityOptions.includes(savedCity)) {
      this.currentCity = savedCity
    }
    document.addEventListener('click', this.handleDocumentClick)
  },
  beforeDestroy() {
    document.removeEventListener('click', this.handleDocumentClick)
  },
  methods: {
    toggleCityPanel() {
      this.cityPanelVisible = !this.cityPanelVisible
    },
    selectCity(city) {
      this.currentCity = city
      this.cityPanelVisible = false
      window.localStorage.setItem(CITY_STORAGE_KEY, city)
      window.dispatchEvent(new CustomEvent('secondstore-city-change', { detail: city }))
      this.$message.success(`已切换到 ${city}`)
    },
    handleDocumentClick(event) {
      if (!this.$el.contains(event.target)) {
        this.cityPanelVisible = false
      }
    }
  }
}
</script>

<style scoped>
.navigation {
  position: sticky;
  top: 0;
  z-index: 60;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid rgba(34, 34, 34, 0.06);
  backdrop-filter: blur(12px);
}

.navigation__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  min-height: 64px;
}

.navigation__left,
.navigation__right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.navigation__city {
  position: relative;
}

.navigation__location,
.navigation__link {
  color: var(--color-text-soft);
  font-size: 14px;
  line-height: 1;
}

.navigation__location {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 38px;
  padding: 0 14px;
  border: 1px solid rgba(45, 123, 116, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  color: var(--color-secondary);
  font-weight: 700;
  cursor: pointer;
  transition: transform var(--transition-fast), border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.navigation__location:hover {
  border-color: rgba(45, 123, 116, 0.24);
  box-shadow: 0 10px 20px rgba(45, 123, 116, 0.08);
  transform: translateY(-1px);
}

.navigation__locationArrow {
  font-size: 12px;
  transition: transform var(--transition-fast);
}

.navigation__locationArrow--open {
  transform: rotate(180deg);
}

.navigation__cityPanel {
  position: absolute;
  top: calc(100% + 12px);
  left: 0;
  z-index: 90;
  width: 300px;
  padding: 18px;
  border: 1px solid var(--color-border);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 18px 38px rgba(30, 30, 30, 0.1);
}

.navigation__cityTitle {
  margin: 0;
  color: var(--color-text);
  font-size: 15px;
  font-weight: 700;
}

.navigation__cityHint {
  margin: 8px 0 0;
  color: var(--color-text-soft);
  font-size: 13px;
  line-height: 1.6;
}

.navigation__cityList {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}

.navigation__cityOption {
  min-width: 74px;
  height: 34px;
  padding: 0 14px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--color-text);
  cursor: pointer;
  transition: transform var(--transition-fast), border-color var(--transition-fast), background var(--transition-fast), color var(--transition-fast);
}

.navigation__cityOption:hover {
  transform: translateY(-1px);
  border-color: rgba(224, 106, 60, 0.2);
}

.navigation__cityOption--active {
  border-color: transparent;
  background: linear-gradient(135deg, var(--color-primary), #ee8a59);
  color: #fff;
}

.navigation__link {
  transition: color var(--transition-fast);
}

.navigation__link--accent {
  color: var(--color-primary);
  font-weight: 700;
}

.navigation__link:hover {
  color: var(--color-primary-strong);
}

.navigation__profile {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-height: 42px;
  padding: 6px 10px 6px 6px;
  border-radius: 999px;
  transition: background var(--transition-fast), transform var(--transition-fast);
}

.navigation__profile:hover {
  background: rgba(255, 247, 242, 0.92);
  transform: translateY(-1px);
}

.navigation__avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-secondary), #4f9a91);
  color: #fff;
  font-weight: 700;
}

.navigation__avatar--image {
  overflow: hidden;
  background: rgba(255, 255, 255, 0.9);
}

.navigation__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.navigation__profileMeta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.navigation__profileName {
  color: var(--color-text);
  font-size: 14px;
}

.navigation__profileLink {
  color: var(--color-text-soft);
  font-size: 12px;
}

.navigation-fade-enter-active,
.navigation-fade-leave-active {
  transition: opacity var(--transition-fast), transform var(--transition-fast);
}

.navigation-fade-enter,
.navigation-fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (max-width: 768px) {
  .navigation__inner {
    flex-wrap: wrap;
    padding: 10px 0;
  }

  .navigation__right {
    width: 100%;
    justify-content: flex-end;
  }

  .navigation__cityPanel {
    width: min(300px, calc(100vw - 32px));
  }
}
</style>
