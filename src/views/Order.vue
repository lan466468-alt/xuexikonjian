<template>
  <div class="order page-shell" v-loading="pageLoading" element-loading-text="订单加载中...">
    <section class="order__hero">
      <div class="order__heroTop">
        <PageBackButton label="返回个人中心" fallback="/account" />
      </div>

      <div class="order__heroBody">
        <div class="order__heroCopy">
          <h1 class="section-title">我的订单</h1>
          <p class="section-subtitle">查看最近订单、付款状态和交易进度。</p>
        </div>

        <div class="order__countCard">
          <strong>{{ total }}</strong>
          <span>当前订单</span>
        </div>
      </div>
    </section>

    <section class="order__panel">
      <el-empty
        v-if="orders.length === 0"
        description="还没有订单记录，先去看看最近上新的好物吧。"
      ></el-empty>

      <div v-else class="order__list">
        <article v-for="item in orders" :key="item.id" class="order__item">
          <div class="order__media">
            <img
              v-if="orderImage(item)"
              :src="orderImage(item)"
              :alt="item.commodityName || '订单商品'"
            >
            <div v-else class="order__mediaFallback">暂无图片</div>
          </div>

          <div class="order__body">
            <div class="order__primary">
              <h3>{{ item.commodityName || '订单商品' }}</h3>
              <p>{{ item.shopName || '店铺信息待补充' }}</p>
            </div>

            <div class="order__meta">
              <span>订单号 #{{ item.id }}</span>
              <span>数量 {{ item.quantity || 0 }}</span>
              <span>创建于 {{ formatTime(item.creatTime) }}</span>
              <span>{{ progressText(item.status) }}</span>
            </div>

            <div class="order__secondary">
              <span v-if="item.endTime">完成时间 {{ formatTime(item.endTime) }}</span>
              <span v-else>完成时间将在订单结束后更新</span>
            </div>
          </div>

          <div class="order__side">
            <span :class="['status-chip', `order__status--${statusClass(item.status)}`]">
              {{ formatStatus(item.status) }}
            </span>
            <strong>{{ item.amount | currency }}</strong>

            <div class="order__actions">
              <button
                v-if="item.status === 0"
                class="brand-button order__action order__action--primary"
                type="button"
                @click="handlePay(item)"
              >
                立即付款
              </button>

              <button
                v-if="item.status === 0"
                class="ghost-button order__action"
                type="button"
                @click="handleUpdateStatus(item, 1, '确认取消这笔订单吗？', '订单已取消')"
              >
                取消订单
              </button>

              <button
                v-if="item.status === 3"
                class="ghost-button order__action"
                type="button"
                @click="handleUpdateStatus(item, 8, '确认已收到商品并完成这笔订单吗？', '已确认收货')"
              >
                确认收货
              </button>

              <button
                v-if="canRequestReturn(item)"
                class="ghost-button order__action"
                type="button"
                @click="handleUpdateStatus(item, 5, '确认申请退货吗？', '退货申请已提交')"
              >
                申请退货
              </button>

              <button
                v-if="item.status === 7"
                class="ghost-button order__action"
                type="button"
                @click="handleUpdateStatus(item, 8, '确认将这笔订单标记为已完成吗？', '订单已完成')"
              >
                结束订单
              </button>
            </div>
          </div>
        </article>
      </div>

      <div v-if="total > pageSize" class="order__pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="page"
          :page-size="pageSize"
          :total="total"
          @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </section>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import PageBackButton from '@/components/PageBackButton'
import { updateOrder } from '@/api/commerce'
import { fetchUserOrders, payOrders } from '@/api/user-center'
import { resolveImageUrl } from '@/utils/profile'

export default {
  name: 'Order',
  components: {
    PageBackButton
  },
  data() {
    return {
      pageLoading: false,
      page: 1,
      pageSize: 20,
      total: 0,
      orders: []
    }
  },
  computed: {
    ...mapState('user', ['user'])
  },
  async created() {
    await this.loadOrders()
  },
  methods: {
    async loadOrders() {
      this.pageLoading = true
      try {
        const response = await fetchUserOrders(this, this.user.id, this.page)
        if (response.data.code === 0) {
          const page = response.data.data || {}
          this.orders = page.records || []
          this.total = Number(page.total || 0)
          this.pageSize = Number(page.size || 20)
          return
        }
        this.$message.error(response.data.message || '订单加载失败')
      } catch (error) {
        this.$message.error(error.message || '订单加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    handlePageChange(page) {
      this.page = page
      this.loadOrders()
    },
    orderImage(item) {
      return resolveImageUrl(item.commodityPhoto, this.HOST)
    },
    formatStatus(status) {
      const map = {
        0: '待付款',
        1: '已取消',
        2: '待发货',
        3: '运输中',
        4: '已收货',
        5: '退款审核中',
        6: '已退款',
        7: '拒绝退款',
        8: '已完成'
      }
      return map[status] || '状态更新中'
    },
    statusClass(status) {
      const map = {
        0: 'pending',
        1: 'cancelled',
        2: 'waiting',
        3: 'shipping',
        4: 'received',
        5: 'reviewing',
        6: 'refunded',
        7: 'rejected',
        8: 'completed'
      }
      return map[status] || 'default'
    },
    formatTime(value) {
      if (!value) return '时间待更新'
      return String(value)
    },
    progressText(status) {
      const map = {
        0: '等待支付后进入发货流程',
        1: '订单已关闭，本次交易已结束',
        2: '卖家正在准备发货',
        3: '商品正在配送途中',
        4: '商品已签收，可确认完成',
        5: '退货申请提交中',
        6: '退款已完成，金额已退回',
        7: '退货申请未通过，可继续确认完成',
        8: '订单已完成，欢迎继续挑选好物'
      }
      return map[status] || '订单状态更新中'
    },
    canRequestReturn(item) {
      return (item.status === 3 || item.status === 4) && Number(item.canReturn) === 0
    },
    async handlePay(item) {
      try {
        const response = await payOrders(this, [{ id: item.id, userId: this.user.id }])
        if (response.data.code === 0) {
          this.$message.success('支付成功')
          this.loadOrders()
        } else {
          this.$message.error(response.data.message || '支付失败')
        }
      } catch (error) {
        this.$message.error(error.message || '支付失败')
      }
    },
    async handleUpdateStatus(item, status, confirmText, successText) {
      try {
        await this.$confirm(confirmText)
        const response = await updateOrder(this, {
          id: item.id,
          status
        })
        if (response.data.code === 0) {
          this.$message.success(successText)
          this.loadOrders()
        } else {
          this.$message.error(response.data.message || '订单更新失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '订单更新失败')
        }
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
.order {
  display: grid;
  gap: 22px;
  padding-top: 28px;
  padding-bottom: 40px;
}

.order__hero {
  display: grid;
  gap: 12px;
  padding: 8px 2px 2px;
}

.order__heroTop {
  display: flex;
  justify-content: flex-start;
}

.order__heroBody {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
}

.order__countCard {
  display: grid;
  align-content: center;
  justify-items: center;
  min-width: 158px;
  min-height: 120px;
  padding: 16px 18px;
  border-radius: 20px;
  background: #fff;
  border: 1px solid rgba(225, 218, 211, 0.82);
  box-shadow: 0 18px 40px rgba(34, 25, 20, 0.06);
}

.order__countCard strong {
  color: var(--color-primary-strong);
  font-size: 36px;
  line-height: 1;
}

.order__countCard span {
  margin-top: 8px;
  color: var(--color-text-soft);
}

.order__panel {
  display: grid;
  gap: 18px;
  padding: 22px 26px 26px;
  border-radius: 28px;
  background: #fff;
  border: 1px solid rgba(225, 218, 211, 0.82);
  box-shadow: 0 18px 40px rgba(34, 25, 20, 0.06);
}

.order__list {
  display: grid;
}

.order__item {
  display: grid;
  grid-template-columns: 108px minmax(0, 1fr) auto;
  gap: 18px;
  align-items: center;
  padding: 18px 0;
  border-top: 1px solid rgba(231, 226, 221, 0.9);
}

.order__item:first-child {
  border-top: none;
}

.order__media img,
.order__mediaFallback {
  width: 108px;
  height: 108px;
  border-radius: 20px;
}

.order__media img {
  object-fit: cover;
}

.order__mediaFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f3f4f6;
  color: var(--color-text-faint);
  font-size: 12px;
}

.order__body {
  display: grid;
  gap: 12px;
  min-width: 0;
}

.order__primary {
  display: grid;
  gap: 6px;
}

.order__primary h3,
.order__primary p {
  margin: 0;
}

.order__primary h3 {
  color: #222;
  font-size: 18px;
}

.order__primary p,
.order__meta,
.order__secondary {
  color: var(--color-text-soft);
}

.order__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 14px;
  font-size: 13px;
}

.order__secondary {
  font-size: 13px;
}

.order__side {
  display: grid;
  justify-items: end;
  align-items: end;
  gap: 12px;
  min-width: 164px;
}

.order__side strong {
  color: var(--color-primary-strong);
  font-size: 22px;
}

.order__actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.order__action {
  min-width: 108px;
  min-height: 40px;
  padding: 0 16px;
}

.order__action--primary {
  border: none;
}

.order__pagination {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}

.order__status--pending {
  background: rgba(224, 106, 60, 0.12);
}

.order__status--shipping,
.order__status--waiting,
.order__status--reviewing {
  background: rgba(45, 123, 116, 0.12);
  color: var(--color-secondary);
}

.order__status--completed,
.order__status--received {
  background: rgba(35, 123, 82, 0.12);
  color: var(--color-success);
}

.order__status--cancelled,
.order__status--rejected,
.order__status--refunded {
  background: rgba(197, 73, 57, 0.12);
  color: var(--color-danger);
}

@media (max-width: 980px) {
  .order__heroBody {
    flex-direction: column;
    align-items: flex-start;
  }

  .order__item {
    grid-template-columns: 1fr;
  }

  .order__side,
  .order__actions {
    justify-items: start;
    justify-content: flex-start;
  }

  .order__countCard {
    width: 100%;
    min-height: 110px;
  }
}

@media (max-width: 760px) {
  .order__panel {
    padding: 22px 18px;
  }

  .order__actions {
    flex-direction: column;
    width: 100%;
  }

  .order__action {
    width: 100%;
  }
}
</style>
