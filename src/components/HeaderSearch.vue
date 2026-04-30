<template>
  <div class="headerSearch">
    <input
      v-model.trim="keyword"
      type="search"
      :placeholder="placeholderText"
      @keyup.enter="search"
    >
    <button class="headerSearch__button" @click="search">搜索</button>
  </div>
</template>

<script>
const CITY_STORAGE_KEY = 'secondstore-city'
const DEFAULT_CITY = '北京'
const PLACEHOLDER_MAP = {
  北京: '搜一搜北京最近上新的二手好物',
  上海: '看看上海有哪些值得带走的二手好物',
  广州: '搜一搜广州最近热门的二手好物',
  深圳: '看看深圳最近有哪些数码和生活好物',
  杭州: '搜一搜杭州最近值得入手的好物',
  武汉: '看看武汉最近有哪些校园和生活好物',
  南京: '搜一搜南京刚刚上架的二手好物',
  成都: '看看成都最近有哪些值得发现的好物',
  西安: '搜一搜西安最近更新的二手好物',
  福建: '看看福建最近有哪些轻松转手的好物',
  南宁: '搜一搜南宁最近上新的二手好物',
  default: '搜一搜你想带走的二手好物'
}

export default {
  name: 'HeaderSearch',
  data() {
    return {
      keyword: '',
      currentCity: DEFAULT_CITY
    }
  },
  computed: {
    placeholderText() {
      return PLACEHOLDER_MAP[this.currentCity] || PLACEHOLDER_MAP.default
    }
  },
  created() {
    this.keyword = this.$route.query.keyword || ''
    const savedCity = window.localStorage.getItem(CITY_STORAGE_KEY)
    if (savedCity) {
      this.currentCity = savedCity
    }
  },
  mounted() {
    window.addEventListener('secondstore-city-change', this.handleCityChange)
  },
  beforeDestroy() {
    window.removeEventListener('secondstore-city-change', this.handleCityChange)
  },
  watch: {
    '$route.query.keyword': {
      immediate: true,
      handler(value) {
        this.keyword = value || ''
      }
    }
  },
  methods: {
    handleCityChange(event) {
      this.currentCity = event.detail || DEFAULT_CITY
    },
    search() {
      if (!this.keyword) {
        this.$message.warning('先输入关键词再搜索')
        return
      }
      if (this.keyword !== this.$route.query.keyword) {
        this.$router.push({
          path: '/searchOrder',
          query: {
            keyword: this.keyword
          }
        })
      }
    }
  }
}
</script>

<style scoped>
.headerSearch {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 14px;
  width: 100%;
}

.headerSearch input {
  width: 100%;
  min-width: 0;
  height: 56px;
  padding: 0 22px;
  border: 1px solid rgba(224, 106, 60, 0.18);
  border-radius: 999px;
  background: #fff;
  color: var(--color-text);
  outline: none;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.headerSearch input::placeholder {
  color: var(--color-text-faint);
}

.headerSearch input:focus {
  border-color: rgba(224, 106, 60, 0.36);
  box-shadow: 0 0 0 4px rgba(224, 106, 60, 0.08);
}

.headerSearch__button {
  min-width: 108px;
  height: 56px;
  border: none;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--color-primary), #ee8a59);
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 12px 24px rgba(224, 106, 60, 0.18);
}

.headerSearch__button:hover {
  transform: translateY(-1px);
}
</style>
