<template>
  <div class="checkout page-shell" v-loading="submitLoading" element-loading-text="正在生成订单...">
    <section class="checkout__hero glass-panel">
      <PageBackButton label="返回购物车" fallback="/cart" />
      <div class="checkout__heroBody">
        <div>
          <h1 class="section-title">确认订单</h1>
          <p class="section-subtitle">确认商品信息和金额后即可提交订单，系统会生成待付款订单并进入下一步支付。</p>
        </div>
        <div class="checkout__summaryChip">
          已选 {{ payItems.length }} 件商品
        </div>
      </div>
    </section>

    <section class="checkout__content glass-panel">
      <el-empty
        v-if="payItems.length === 0"
        description="还没有待结算商品，先回到购物车勾选需要下单的商品吧。"
      ></el-empty>

      <template v-else>
        <div class="checkout__list">
          <article v-for="item in payItems" :key="item.id" class="checkout__item surface-card">
            <img
              v-if="itemImage(item)"
              class="checkout__itemImage"
              :src="itemImage(item)"
              :alt="item.name || '商品图片'"
            >
            <div v-else class="checkout__itemFallback">暂无图片</div>

            <div class="checkout__itemBody">
              <h3>{{ item.name || '待结算商品' }}</h3>
              <p>{{ item.shopName || '店铺信息待补充' }}</p>
              <div class="checkout__itemMeta">
                <span>单价：{{ item.price * item.discount | currency }}</span>
                <span>数量：{{ item.quantity }}</span>
                <strong>小计：{{ item.price * item.discount * item.quantity | currency }}</strong>
              </div>
            </div>
          </article>
        </div>

        <div class="checkout__footer surface-card">
          <div class="checkout__footerCopy">
            <strong>合计 {{ totalPrice | currency }}</strong>
            <p>提交后会生成待付款订单，可在订单页继续完成支付。</p>
            <div class="checkout__footerMeta">
              <span>商品件数：{{ payItems.length }}</span>
              <span>付款阶段：下单后再完成支付</span>
            </div>
          </div>

          <div class="checkout__footerActions">
            <button class="ghost-button checkout__back" type="button" @click="$router.push('/cart')">
              返回购物车
            </button>
            <button class="brand-button checkout__submit" type="button" @click="handleSubmit">
              提交订单
            </button>
          </div>
        </div>
      </template>
    </section>
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import PageBackButton from '@/components/PageBackButton'
import { submitCheckout } from '@/api/user-center'
import { resolveImageUrl } from '@/utils/profile'

export default {
  name: 'Checkout',
  components: {
    PageBackButton
  },
  data() {
    return {
      submitLoading: false
    }
  },
  computed: {
    ...mapState('cart', ['payItems']),
    totalPrice() {
      return this.payItems.reduce((total, item) => {
        return total + Number(item.price || 0) * Number(item.discount || 1) * Number(item.quantity || 0)
      }, 0)
    }
  },
  methods: {
    ...mapMutations('cart', ['getPayItems']),
    itemImage(item) {
      return resolveImageUrl(item.photoOne || item.commodityPhoto, this.HOST)
    },
    async handleSubmit() {
      if (!this.payItems.length) {
        this.$message.warning('请先选择需要结算的商品')
        return
      }
      this.submitLoading = true
      try {
        const response = await submitCheckout(this, this.payItems)
        if (response.data.code === 0) {
          this.getPayItems(response.data.data || [])
          this.$message.success('订单已生成，请前往订单页完成支付')
          this.$router.push('/order')
        } else {
          this.$message.error(response.data.message || '提交订单失败')
        }
      } catch (error) {
        this.$message.error(error.message || '提交订单失败')
      } finally {
        this.submitLoading = false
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
.checkout {
  display: grid;
  gap: 22px;
  padding-top: 28px;
  padding-bottom: 40px;
}

.checkout__hero {
  display: grid;
  gap: 18px;
  padding: 24px 28px 28px;
}

.checkout__heroBody {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.checkout__summaryChip {
  display: inline-flex;
  align-items: center;
  min-height: 44px;
  padding: 0 18px;
  border-radius: 999px;
  background: rgba(255, 243, 236, 1);
  color: var(--color-primary-strong);
  font-weight: 700;
}

.checkout__content {
  padding: 22px;
}

.checkout__list {
  display: grid;
  gap: 14px;
}

.checkout__item {
  display: grid;
  grid-template-columns: 108px minmax(0, 1fr);
  gap: 16px;
  align-items: center;
  padding: 16px;
}

.checkout__itemImage,
.checkout__itemFallback {
  width: 108px;
  height: 108px;
  border-radius: 18px;
}

.checkout__itemImage {
  object-fit: cover;
}

.checkout__itemFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eef1f3;
  color: var(--color-text-faint);
}

.checkout__itemBody {
  display: grid;
  gap: 8px;
}

.checkout__itemBody h3 {
  margin: 0;
  font-size: 18px;
}

.checkout__itemBody p {
  margin: 0;
  color: var(--color-text-soft);
}

.checkout__itemMeta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 18px;
  color: var(--color-text-soft);
  font-size: 14px;
}

.checkout__itemMeta strong {
  color: var(--color-primary-strong);
}

.checkout__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-top: 22px;
  padding: 22px 24px;
}

.checkout__footerCopy {
  display: grid;
  gap: 6px;
}

.checkout__footerCopy strong {
  font-size: 28px;
}

.checkout__footerCopy p {
  margin: 0;
  color: var(--color-text-soft);
}

.checkout__footerMeta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
  color: var(--color-text-faint);
  font-size: 13px;
}

.checkout__footerActions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.checkout__back,
.checkout__submit {
  min-width: 154px;
  min-height: 50px;
  padding: 0 24px;
}

.checkout__submit {
  font-weight: 700;
}

@media (max-width: 900px) {
  .checkout__heroBody,
  .checkout__footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .checkout__item {
    grid-template-columns: 1fr;
  }

  .checkout__summaryChip,
  .checkout__footerActions,
  .checkout__back,
  .checkout__submit {
    width: 100%;
    justify-content: center;
  }

  .checkout__footerActions {
    flex-direction: column;
    align-items: stretch;
  }
}

@media (max-width: 760px) {
  .checkout__hero,
  .checkout__content {
    padding: 20px 18px;
  }
}
</style>
