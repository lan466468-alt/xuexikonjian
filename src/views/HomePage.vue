<template>
  <div class="homePage page-shell">
    <section class="homePage__hero glass-panel">
      <div class="homePage__copy">
        <p class="section-eyebrow">闲置市场</p>
        <h1 class="section-title">把闲置好物交给真正需要它的人</h1>
        <p class="section-subtitle">{{ heroSubtitle }}</p>

        <div class="homePage__actions">
          <router-link class="primary-button homePage__action" to="/searchOrder?keyword=">
            立即逛逛
          </router-link>
          <router-link class="ghost-button homePage__action" to="/login?identity=sell">
            登录发布商品
          </router-link>
        </div>

        <div class="homePage__stats">
          <article class="homePage__stat surface-card">
            <span>交易流程</span>
            <strong>浏览 · 下单 · 评价</strong>
          </article>
          <article class="homePage__stat surface-card">
            <span>适用角色</span>
            <strong>用户 · 商家 · 管理员</strong>
          </article>
          <article class="homePage__stat surface-card">
            <span>{{ cityStatLabel }}</span>
            <strong>{{ cityStatValue }}</strong>
          </article>
        </div>
      </div>

      <div class="homePage__visual">
        <home-scroll-pic />
      </div>
    </section>

    <section class="homePage__section">
      <div class="homePage__sectionHeader">
        <div>
          <h2 class="section-title">最新上架</h2>
        </div>
        <p class="homePage__sectionNote">{{ sectionNote }}</p>
      </div>
    </section>

    <Commodities />
  </div>
</template>

<script>
import HomeScrollPic from '../components/HomeScrollPic.vue'
import Commodities from './Commodities.vue'

const CITY_STORAGE_KEY = 'secondstore-city'
const DEFAULT_CITY = '北京'
const CITY_COPY_MAP = {
  北京: {
    heroSubtitle: '优先看看北京最近上新的二手好物，无论是校园数码还是日常闲置，都能更快找到合适的去处。',
    sectionNote: '看看北京刚刚发布了哪些好物，也许正好有你想带走的那一件。',
    statLabel: '北京推荐',
    statValue: '校园数码 · 生活好物'
  },
  上海: {
    heroSubtitle: '从精致小物到实用装备，先看看上海最近有哪些值得入手的二手好物，让挑选和转手都更轻松。',
    sectionNote: '看看上海最近发布了哪些热门好物，灵感和惊喜都可能刚刚上架。',
    statLabel: '上海推荐',
    statValue: '品质闲置 · 通勤装备'
  },
  广州: {
    heroSubtitle: '先逛逛广州最近更新的二手好物，从日常用品到数码设备，都能更轻松找到合适选择。',
    sectionNote: '看看广州最近上架了哪些好物，也许下一件就正合你意。',
    statLabel: '广州推荐',
    statValue: '日常实用 · 轻松转手'
  },
  深圳: {
    heroSubtitle: '聚焦深圳近期发布的二手好物，让数码装备、生活用品和闲置转手都更高效、更省心。',
    sectionNote: '看看深圳刚刚上架了哪些好物，或许正有你想找的那一件。',
    statLabel: '深圳推荐',
    statValue: '数码设备 · 效率好物'
  },
  杭州: {
    heroSubtitle: '先看看杭州最近有哪些值得入手的二手好物，让闲置流转更快，也让挑选变得更轻松。',
    sectionNote: '看看杭州最近发布了哪些好物，灵感和实用选择都在这里。',
    statLabel: '杭州推荐',
    statValue: '生活灵感 · 品质闲置'
  },
  武汉: {
    heroSubtitle: '优先浏览武汉的二手好物，无论是校园常用、数码设备还是生活闲置，都能更快找到合适选择。',
    sectionNote: '看看武汉最近上架了哪些好物，或许正有你需要的那一件。',
    statLabel: '武汉推荐',
    statValue: '校园常用 · 数码精选'
  },
  南京: {
    heroSubtitle: '先逛逛南京最近发布的二手好物，让喜欢的闲置更快被发现，也让你更容易找到心仪选择。',
    sectionNote: '看看南京这两天刚上架的好物，也许正适合现在的你。',
    statLabel: '南京推荐',
    statValue: '学习装备 · 日常小物'
  },
  成都: {
    heroSubtitle: '聚焦成都近期上新的二手好物，从日常用品到兴趣装备，都能更轻松找到值得带走的选择。',
    sectionNote: '看看成都最近上架了哪些好物，或许下一件就是你的心头好。',
    statLabel: '成都推荐',
    statValue: '兴趣装备 · 生活精选'
  },
  西安: {
    heroSubtitle: '先看看西安最近有哪些二手好物值得入手，让转手更顺畅，也让挑选更省时省心。',
    sectionNote: '看看西安最近发布了哪些好物，说不定正好有你想找的那一件。',
    statLabel: '西安推荐',
    statValue: '实用装备 · 轻松发现'
  },
  福建: {
    heroSubtitle: '先逛逛福建最近更新的二手好物，让日常闲置更快流转，也让你更容易找到合适的实用选择。',
    sectionNote: '看看福建最近上架了哪些好物，轻松挑到适合自己的好选择。',
    statLabel: '福建推荐',
    statValue: '轻松转手 · 日常好物'
  },
  南宁: {
    heroSubtitle: '优先浏览南宁近期发布的二手好物，让同城挑选更方便，也让闲置转手变得更轻松。',
    sectionNote: '看看南宁刚刚上架了哪些好物，也许正有你需要的那一件。',
    statLabel: '南宁推荐',
    statValue: '同城精选 · 轻松挑选'
  },
  default: {
    heroSubtitle: '发现值得入手的二手好物，也让你的闲置更快找到下一位主人，从挑选到成交都更轻松、更省心。',
    sectionNote: '看看刚刚发布的好物，或许正好有你需要的那一件。',
    statLabel: '使用优势',
    statValue: '入口清晰 · 操作集中'
  }
}

export default {
  name: 'HomePage',
  components: {
    Commodities,
    HomeScrollPic
  },
  data() {
    return {
      currentCity: DEFAULT_CITY
    }
  },
  computed: {
    cityCopy() {
      return CITY_COPY_MAP[this.currentCity] || CITY_COPY_MAP.default
    },
    heroSubtitle() {
      return this.cityCopy.heroSubtitle
    },
    sectionNote() {
      return this.cityCopy.sectionNote
    },
    cityStatLabel() {
      return this.cityCopy.statLabel
    },
    cityStatValue() {
      return this.cityCopy.statValue
    }
  },
  mounted() {
    const savedCity = window.localStorage.getItem(CITY_STORAGE_KEY)
    if (savedCity) {
      this.currentCity = savedCity
    }
    window.addEventListener('secondstore-city-change', this.handleCityChange)
  },
  beforeDestroy() {
    window.removeEventListener('secondstore-city-change', this.handleCityChange)
  },
  methods: {
    handleCityChange(event) {
      this.currentCity = event.detail || DEFAULT_CITY
    }
  }
}
</script>

<style scoped>
.homePage {
  padding: 8px 0 56px;
}

.homePage__hero {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(420px, 0.95fr);
  gap: 34px;
  margin-bottom: 34px;
  padding: 38px;
}

.homePage__copy {
  display: grid;
  align-content: center;
  gap: 0;
}

.homePage__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 28px;
}

.homePage__action {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 156px;
  min-height: 50px;
  padding: 0 24px;
  font-weight: 700;
}

.homePage__stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 30px;
}

.homePage__stat {
  display: grid;
  gap: 10px;
  padding: 20px;
}

.homePage__stat span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.homePage__stat strong {
  font-size: 18px;
  line-height: 1.45;
}

.homePage__visual {
  min-width: 0;
}

.homePage__section {
  margin: 20px 0 18px;
}

.homePage__sectionHeader {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.homePage__sectionHeader .section-title {
  font-size: clamp(28px, 3vw, 40px);
}

.homePage__sectionNote {
  max-width: 500px;
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.7;
  text-align: right;
}

@media (max-width: 1120px) {
  .homePage__hero {
    grid-template-columns: 1fr;
    padding: 28px;
  }

  .homePage__stats {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 900px) {
  .homePage__sectionHeader {
    flex-direction: column;
    align-items: flex-start;
  }

  .homePage__sectionNote {
    text-align: left;
  }
}

@media (max-width: 640px) {
  .homePage__actions {
    flex-direction: column;
  }

  .homePage__action {
    width: 100%;
  }
}
</style>
