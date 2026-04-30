<template>
  <div class="commodity page-shell" v-loading="pageLoading" element-loading-text="商品详情加载中...">
    <section class="commodity__hero glass-panel">
      <PageBackButton
        class="commodity__back"
        :label="backLabel"
        :fallback="backFallback"
      />

      <div class="commodity__heroBody">
        <div class="commodity__media surface-card">
          <img
            v-if="coverImage"
            class="commodity__image"
            :src="coverImage"
            :alt="commodity.name || '商品图片'"
          >
          <div v-else class="commodity__fallback">暂无商品图片</div>
        </div>

        <div class="commodity__content">
          <div class="commodity__summary">
            <div class="commodity__titleBlock">
              <p class="section-eyebrow">在售好物</p>
              <h1 class="section-title commodity__title">{{ commodity.name || '商品详情' }}</h1>
              <p class="commodity__shopMeta">
                <span>店铺：{{ commodity.shopName || '店铺暂未命名' }}</span>
                <span>评分：{{ formatNumber(commodity.score) }}</span>
                <span>库存：{{ commodity.inventory || 0 }}</span>
              </p>
            </div>

            <div class="commodity__chips">
              <span class="status-chip">{{ oldLevelLabel }}</span>
              <span class="commodity__chip commodity__chip--plain">{{ bargainLabel }}</span>
            </div>
          </div>

          <div class="commodity__priceWrap">
            <strong>{{ finalPrice | currency }}</strong>
            <span v-if="showOriginalPrice">{{ commodity.price | currency }}</span>
          </div>

          <p class="commodity__description">
            {{ descriptionText }}
          </p>

          <div class="commodity__highlights">
            <article class="commodity__highlightCard">
              <span>当前库存</span>
              <strong>{{ commodity.inventory || 0 }}</strong>
            </article>
            <article class="commodity__highlightCard">
              <span>折扣力度</span>
              <strong>{{ discountLabel }}</strong>
            </article>
            <article class="commodity__highlightCard">
              <span>交易建议</span>
              <strong>{{ Number(commodity.bargain) === 1 ? '先沟通后下单' : '直接下单更省心' }}</strong>
            </article>
          </div>

          <div class="commodity__tips">
            <div class="commodity__tip">
              <strong>成色说明</strong>
              <p>下单前可以先看看商品评价和商品介绍，确认成色、规格和交易方式。</p>
            </div>
            <div class="commodity__tip">
              <strong>交易提醒</strong>
              <p>建议优先选择同城面交或与卖家沟通清楚发货时间，让交易更放心。</p>
            </div>
          </div>

          <div class="commodity__actions">
            <AddSubtractButton @updateQuantity="handleQuantityChange" />
            <button class="brand-button commodity__cartButton" type="button" @click="handleAddToCart">
              加入购物车
            </button>
          </div>
        </div>
      </div>
    </section>

    <section class="commodity__detail glass-panel">
      <commodity-tab-component :content="descriptionText" />
    </section>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import AddSubtractButton from '@/components/AddSubtractButton'
import CommodityTabComponent from '@/components/CommodityTabComponent'
import PageBackButton from '@/components/PageBackButton'
import { fetchCommodityDetail } from '@/api/commerce'
import { addCartItem } from '@/api/user-center'
import { resolveImageUrl } from '@/utils/profile'

const createEmptyCommodity = () => ({
  id: null,
  name: '',
  photoOne: '',
  price: 0,
  discount: 1,
  description: '',
  inventory: 0,
  score: 0,
  oldLevel: 0,
  bargain: 0,
  shopName: '',
  shopId: null
})

export default {
  name: 'Commodity',
  components: {
    AddSubtractButton,
    CommodityTabComponent,
    PageBackButton
  },
  data() {
    return {
      pageLoading: false,
      quantity: 0,
      commodity: createEmptyCommodity()
    }
  },
  computed: {
    ...mapState('user', ['user', 'sell']),
    coverImage() {
      return resolveImageUrl(this.commodity.photoOne, this.HOST)
    },
    finalPrice() {
      return Number(this.commodity.price || 0) * Number(this.commodity.discount || 1)
    },
    showOriginalPrice() {
      return Number(this.commodity.discount || 1) !== 1
    },
    descriptionText() {
      return this.commodity.description || '商品成色、规格和交易说明会展示在这里，方便你更快了解这件好物。'
    },
    oldLevelLabel() {
      const labels = ['全新', '九成新', '八成新', '七成新']
      const value = Number(this.commodity.oldLevel || 0)
      return `新旧程度：${labels[value] || '成色良好'}`
    },
    bargainLabel() {
      return Number(this.commodity.bargain) === 1 ? '支持议价，可先沟通再下单' : '该商品暂不支持议价'
    },
    backLabel() {
      return this.$route.name === 'shopCommodity' ? '返回店铺' : '返回首页'
    },
    backFallback() {
      if (this.$route.name === 'shopCommodity' && this.sell && this.sell.id) {
        return `/shop/shopId/${this.sell.id}`
      }
      return '/home'
    }
  },
  watch: {
    '$route.params.id': {
      immediate: true,
      handler() {
        this.loadCommodity()
      }
    }
  },
  methods: {
    async loadCommodity() {
      this.pageLoading = true
      try {
        const response = await fetchCommodityDetail(this, this.$route.params.id)
        if (response.data.code === 0) {
          this.commodity = Object.assign(createEmptyCommodity(), response.data.data || {})
          return
        }
        this.$message.error(response.data.message || '商品详情加载失败')
      } catch (error) {
        this.$message.error(error.message || '商品详情加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    formatNumber(value) {
      return Number(value || 0).toFixed(1)
    },
    handleQuantityChange(value) {
      this.quantity = value
    },
    async handleAddToCart() {
      if (!this.user || !this.user.id) {
        this.$message.warning('请先登录后再加入购物车')
        this.$router.push({
          path: '/login',
          query: {
            redirect: this.$route.fullPath
          }
        })
        return
      }

      if (!this.quantity) {
        this.$message.warning('请选择购买数量')
        return
      }

      if (this.quantity > Number(this.commodity.inventory || 0)) {
        this.$message.warning('当前库存不足，请调整购买数量')
        return
      }

      try {
        const response = await addCartItem(this, {
          commodityId: this.commodity.id,
          quantity: this.quantity,
          userId: this.user.id
        })
        if (response.data.code === 0) {
          this.$message.success('已加入购物车')
        } else {
          this.$message.error(response.data.message || '加入购物车失败')
        }
      } catch (error) {
        this.$message.error(error.message || '加入购物车失败')
      }
    }
  },
  filters: {
    currency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    }
  }
}
</script>

<style scoped>
.commodity {
  display: grid;
  gap: 22px;
  padding-top: 28px;
  padding-bottom: 40px;
}

.commodity__hero {
  display: grid;
  gap: 22px;
  padding: 26px 28px 30px;
}

.commodity__back {
  justify-self: start;
}

.commodity__heroBody {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.1fr);
  gap: 26px;
  align-items: stretch;
}

.commodity__media {
  min-height: 500px;
  overflow: hidden;
}

.commodity__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.commodity__fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 500px;
  color: var(--color-text-faint);
  background: linear-gradient(180deg, #f4f5f6, #eceff1);
}

.commodity__content {
  display: grid;
  align-content: center;
  gap: 22px;
}

.commodity__summary {
  display: grid;
  gap: 16px;
}

.commodity__titleBlock {
  display: grid;
  gap: 10px;
}

.commodity__title {
  max-width: 700px;
  font-size: clamp(30px, 3vw, 48px);
}

.commodity__shopMeta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin: 0;
  color: var(--color-text-soft);
  font-size: 14px;
}

.commodity__chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.commodity__chip {
  display: inline-flex;
  align-items: center;
  min-height: 40px;
  padding: 0 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
}

.commodity__chip--plain {
  border: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.88);
  color: var(--color-text-soft);
}

.commodity__priceWrap {
  display: flex;
  align-items: baseline;
  gap: 14px;
}

.commodity__priceWrap strong {
  color: var(--color-primary-strong);
  font-size: clamp(34px, 4vw, 48px);
  line-height: 1;
  letter-spacing: -0.03em;
}

.commodity__priceWrap span {
  color: var(--color-text-faint);
  font-size: 16px;
  text-decoration: line-through;
}

.commodity__description {
  max-width: 640px;
  margin: 0;
  color: var(--color-text-soft);
  font-size: 15px;
  line-height: 1.85;
}

.commodity__highlights {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.commodity__highlightCard {
  display: grid;
  gap: 8px;
  padding: 18px 18px 16px;
  border-radius: var(--radius-lg);
  background: rgba(255, 248, 240, 0.72);
  border: 1px solid rgba(224, 106, 60, 0.1);
}

.commodity__highlightCard span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.commodity__highlightCard strong {
  color: var(--color-text);
  font-size: 18px;
  line-height: 1.45;
}

.commodity__tips {
  display: grid;
  gap: 12px;
}

.commodity__tip {
  display: grid;
  gap: 6px;
  padding: 16px 18px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid var(--color-border);
}

.commodity__tip strong {
  font-size: 15px;
}

.commodity__tip p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.75;
}

.commodity__actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.commodity__cartButton {
  min-width: 184px;
  min-height: 52px;
  padding: 0 26px;
  font-size: 15px;
  font-weight: 700;
}

.commodity__detail {
  padding: 22px 24px 26px;
}

.commodity__detail :deep(.tabComponent) {
  width: 100%;
  margin: 0;
}

@media (max-width: 980px) {
  .commodity__heroBody {
    grid-template-columns: 1fr;
  }

  .commodity__highlights {
    grid-template-columns: 1fr;
  }

  .commodity__media,
  .commodity__fallback {
    min-height: 360px;
  }
}

@media (max-width: 720px) {
  .commodity__hero {
    padding: 22px 18px 24px;
  }

  .commodity__detail {
    padding: 18px;
  }

  .commodity__shopMeta {
    gap: 10px 14px;
  }
}
</style>
