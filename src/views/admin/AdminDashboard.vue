<template>
  <div class="dashboard" v-loading="pageLoading" element-loading-text="数据加载中...">
    <section class="dashboard__hero glass-panel">
      <div>
        <h2 class="section-title">数据概览</h2>
        <p class="section-subtitle">先看整体规模，再看交易走势、结构分布和最近订单，后台信息会更容易读。</p>
      </div>
      <div class="dashboard__heroAside">
        <span class="status-chip">待审用户 {{ dashboard.cards.pendingUserAuditCount || 0 }}</span>
        <span class="status-chip dashboard__chip--accent">待审商品 {{ dashboard.cards.pendingCommodityAuditCount || 0 }}</span>
      </div>
    </section>

    <section class="dashboard__overview">
      <article class="dashboard__featured glass-panel">
        <span class="dashboard__featuredLabel">交易总额</span>
        <strong class="dashboard__featuredValue">{{ formatCurrency(dashboard.cards.grossMerchandiseVolume || 0) }}</strong>
        <p class="dashboard__featuredHint">已支付订单累计成交金额，适合放在最显眼的位置。</p>
      </article>

      <div class="dashboard__cardGrid">
        <article v-for="card in cardItems" :key="card.key" class="dashboard__card glass-panel">
          <p class="dashboard__cardLabel">{{ card.label }}</p>
          <strong class="dashboard__cardValue">{{ card.value }}</strong>
          <span class="dashboard__cardHint">{{ card.hint }}</span>
        </article>
      </div>
    </section>

    <section class="dashboard__panel dashboard__panel--trend glass-panel">
      <div class="dashboard__panelHeader">
        <div>
          <h3>近 7 天交易趋势</h3>
          <p>用订单金额观察后台交易变化，更容易判断近期活跃度。</p>
        </div>
        <strong class="dashboard__panelValue">{{ formatCurrency(trendTotal) }}</strong>
      </div>

      <div class="dashboard__trend">
        <svg class="dashboard__trendSvg" viewBox="0 0 720 260" preserveAspectRatio="none">
          <defs>
            <linearGradient id="adminTrendFill" x1="0" x2="0" y1="0" y2="1">
              <stop offset="0%" stop-color="rgba(224,106,60,0.32)"></stop>
              <stop offset="100%" stop-color="rgba(224,106,60,0.02)"></stop>
            </linearGradient>
          </defs>
          <g v-for="grid in 4" :key="grid">
            <line
              x1="40"
              :y1="28 + (grid - 1) * 58"
              x2="680"
              :y2="28 + (grid - 1) * 58"
              class="dashboard__trendGrid"
            />
          </g>
          <polyline class="dashboard__trendArea" :points="trendAreaPoints" fill="url(#adminTrendFill)" />
          <polyline class="dashboard__trendLine" :points="trendLinePoints" />
          <g v-for="point in trendPoints" :key="point.label">
            <circle :cx="point.x" :cy="point.y" r="4.5" class="dashboard__trendDot" />
            <text :x="point.x" y="244" class="dashboard__trendLabel">{{ point.label }}</text>
          </g>
        </svg>
      </div>
    </section>

    <section class="dashboard__donuts">
      <article class="dashboard__panel glass-panel">
        <div class="dashboard__panelHeader">
          <div>
            <h3>订单状态占比</h3>
            <p>替代原来的长条分布，结构会更直观。</p>
          </div>
        </div>
        <div class="dashboard__donutLayout">
          <div class="dashboard__donutWrap">
            <svg viewBox="0 0 120 120" class="dashboard__donutSvg">
              <circle cx="60" cy="60" r="42" class="dashboard__donutTrack" />
              <circle
                v-for="segment in orderStatusSegments"
                :key="segment.key"
                cx="60"
                cy="60"
                r="42"
                class="dashboard__donutArc"
                :stroke="segment.color"
                :stroke-dasharray="segment.dasharray"
                :stroke-dashoffset="segment.offset"
              />
            </svg>
            <div class="dashboard__donutCenter">
              <strong>{{ orderStatusTotal }}</strong>
              <span>总订单</span>
            </div>
          </div>

          <div class="dashboard__legend">
            <div v-for="segment in orderStatusSegments" :key="segment.key" class="dashboard__legendItem">
              <span class="dashboard__legendDot" :style="{ backgroundColor: segment.color }"></span>
              <span>{{ segment.label }}</span>
              <strong>{{ segment.value }}</strong>
            </div>
          </div>
        </div>
      </article>

      <article class="dashboard__panel glass-panel">
        <div class="dashboard__panelHeader">
          <div>
            <h3>商家等级占比</h3>
            <p>按等级查看当前商家结构，方便判断平台分层。</p>
          </div>
        </div>
        <div class="dashboard__donutLayout">
          <div class="dashboard__donutWrap">
            <svg viewBox="0 0 120 120" class="dashboard__donutSvg">
              <circle cx="60" cy="60" r="42" class="dashboard__donutTrack" />
              <circle
                v-for="segment in sellerLevelSegments"
                :key="segment.key"
                cx="60"
                cy="60"
                r="42"
                class="dashboard__donutArc"
                :stroke="segment.color"
                :stroke-dasharray="segment.dasharray"
                :stroke-dashoffset="segment.offset"
              />
            </svg>
            <div class="dashboard__donutCenter">
              <strong>{{ sellerLevelTotal }}</strong>
              <span>商家数</span>
            </div>
          </div>

          <div class="dashboard__legend">
            <div v-for="segment in sellerLevelSegments" :key="segment.key" class="dashboard__legendItem">
              <span class="dashboard__legendDot" :style="{ backgroundColor: segment.color }"></span>
              <span>{{ segment.label }}</span>
              <strong>{{ segment.value }}</strong>
            </div>
            <el-empty v-if="sellerLevelSegments.length === 0" description="暂无商家等级数据"></el-empty>
          </div>
        </div>
      </article>
    </section>

    <section class="dashboard__panel glass-panel">
      <div class="dashboard__panelHeader">
        <div>
          <h3>最近订单</h3>
          <p>保留明细追踪，方便从数据看板直接落到订单层面。</p>
        </div>
      </div>
      <el-empty v-if="dashboard.recentOrders.length === 0" description="暂无订单数据"></el-empty>
      <el-table v-else :data="dashboard.recentOrders" stripe>
        <el-table-column prop="id" label="订单号" width="100" />
        <el-table-column prop="userId" label="用户 ID" width="100" />
        <el-table-column prop="shopId" label="店铺 ID" width="100" />
        <el-table-column prop="commodityId" label="商品 ID" width="100" />
        <el-table-column prop="amount" label="订单金额" width="120">
          <template slot-scope="scope">{{ formatCurrency(scope.row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="140">
          <template slot-scope="scope">
            <el-tag size="mini" effect="plain">{{ formatOrderStatus(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatTime" label="创建时间" min-width="180">
          <template slot-scope="scope">{{ formatDate(scope.row.creatTime) }}</template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
import { fetchAdminDashboard } from '../../api/admin'

const createEmptyDashboard = () => ({
  cards: {},
  orderStatusSummary: [],
  sellerLevelSummary: [],
  recentOrders: []
})

const CHART_COLORS = ['#e06a3c', '#f09b63', '#78a49a', '#577590', '#d89a6a', '#a06b5f']

export default {
  name: 'AdminDashboard',
  data() {
    return {
      pageLoading: false,
      dashboard: createEmptyDashboard()
    }
  },
  computed: {
    cardItems() {
      const cards = this.dashboard.cards || {}
      return [
        { key: 'activeUserCount', label: '活跃用户', value: cards.activeUserCount || 0, hint: '当前审核通过的用户数量' },
        { key: 'pendingUserAuditCount', label: '待审用户', value: cards.pendingUserAuditCount || 0, hint: '等待平台处理的注册用户' },
        { key: 'activeSellerCount', label: '活跃商家', value: cards.activeSellerCount || 0, hint: '当前正常经营的商家数量' },
        { key: 'pendingSellerAuditCount', label: '待审商家', value: cards.pendingSellerAuditCount || 0, hint: '等待入驻审核的商家' },
        { key: 'publishedCommodityCount', label: '在售商品', value: cards.publishedCommodityCount || 0, hint: '已经上架的商品数量' },
        { key: 'pendingCommodityAuditCount', label: '待审商品', value: cards.pendingCommodityAuditCount || 0, hint: '等待平台审核的商品' },
        { key: 'completedOrderCount', label: '已完成订单', value: cards.completedOrderCount || 0, hint: '已经履约完成的订单' },
        { key: 'refundOrderCount', label: '退款订单', value: cards.refundOrderCount || 0, hint: '已进入退款完成状态的订单' }
      ]
    },
    trendDays() {
      const result = []
      const now = new Date()
      for (let i = 6; i >= 0; i -= 1) {
        const day = new Date(now)
        day.setDate(now.getDate() - i)
        const label = `${day.getMonth() + 1}/${day.getDate()}`
        result.push({
          label,
          dateKey: day.toISOString().slice(0, 10),
          value: 0
        })
      }
      (this.dashboard.recentOrders || []).forEach((order) => {
        const raw = order.creatTime || order.endTime
        if (!raw) return
        const key = String(raw).slice(0, 10)
        const target = result.find((item) => item.dateKey === key)
        if (target) {
          target.value += Number(order.amount || 0)
        }
      })
      return result
    },
    trendPoints() {
      const values = this.trendDays.map((item) => item.value)
      const max = Math.max(...values, 1)
      const startX = 52
      const step = 104
      const baseY = 208
      const chartHeight = 150
      return this.trendDays.map((item, index) => ({
        label: item.label,
        value: item.value,
        x: startX + step * index,
        y: baseY - (item.value / max) * chartHeight
      }))
    },
    trendLinePoints() {
      return this.trendPoints.map((point) => `${point.x},${point.y}`).join(' ')
    },
    trendAreaPoints() {
      const line = this.trendLinePoints
      if (!line) {
        return ''
      }
      const first = this.trendPoints[0]
      const last = this.trendPoints[this.trendPoints.length - 1]
      return `${first.x},208 ${line} ${last.x},208`
    },
    trendTotal() {
      return this.trendDays.reduce((sum, item) => sum + Number(item.value || 0), 0)
    },
    orderStatusSegments() {
      return this.buildDonutSegments(this.dashboard.orderStatusSummary)
    },
    sellerLevelSegments() {
      return this.buildDonutSegments(this.dashboard.sellerLevelSummary)
    },
    orderStatusTotal() {
      return this.orderStatusSegments.reduce((sum, item) => sum + item.value, 0)
    },
    sellerLevelTotal() {
      return this.sellerLevelSegments.reduce((sum, item) => sum + item.value, 0)
    }
  },
  async created() {
    this.pageLoading = true
    try {
      const response = await fetchAdminDashboard(this)
      if (response.data.code === 0) {
        this.dashboard = Object.assign(createEmptyDashboard(), response.data.data || {})
      } else {
        this.$message.error(response.data.message || '数据加载失败')
      }
    } catch (error) {
      this.$message.error(error.message || '数据加载失败')
    } finally {
      this.pageLoading = false
    }
  },
  methods: {
    buildDonutSegments(list = []) {
      const radius = 42
      const circumference = 2 * Math.PI * radius
      const normalized = (list || [])
        .map((item, index) => ({
          key: `${item.label}-${index}`,
          label: item.label,
          value: Number(item.value || 0),
          color: CHART_COLORS[index % CHART_COLORS.length]
        }))
        .filter((item) => item.value > 0)

      const total = normalized.reduce((sum, item) => sum + item.value, 0) || 1
      let offset = 0

      return normalized.map((item) => {
        const length = (item.value / total) * circumference
        const segment = {
          ...item,
          dasharray: `${length} ${circumference - length}`,
          offset: `${-offset}`
        }
        offset += length
        return segment
      })
    },
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    formatDate(value) {
      if (!value) {
        return '-'
      }
      return String(value).replace('T', ' ')
    },
    formatOrderStatus(status) {
      const map = {
        0: '待付款',
        1: '已取消',
        2: '待发货',
        3: '运输中',
        4: '已收货',
        5: '退货审核中',
        6: '已退款',
        7: '拒绝退货',
        8: '已完成'
      }
      return map[status] || status
    }
  }
}
</script>

<style scoped>
.dashboard {
  display: grid;
  gap: 20px;
}

.dashboard__hero,
.dashboard__panel,
.dashboard__card,
.dashboard__featured {
  padding: 24px;
}

.dashboard__hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.dashboard__heroAside {
  display: grid;
  gap: 12px;
  justify-items: end;
}

.dashboard__chip--accent {
  background: var(--color-secondary-soft);
  color: var(--color-secondary);
}

.dashboard__overview {
  display: grid;
  grid-template-columns: minmax(260px, 0.9fr) minmax(0, 1.6fr);
  gap: 18px;
}

.dashboard__featured {
  display: grid;
  align-content: space-between;
  min-height: 246px;
}

.dashboard__featuredLabel,
.dashboard__cardLabel,
.dashboard__cardHint,
.dashboard__panelHeader p {
  margin: 0;
  color: var(--color-text-soft);
}

.dashboard__featuredValue {
  display: block;
  margin: 16px 0 10px;
  color: var(--color-primary-strong);
  font-size: 42px;
  line-height: 1.06;
}

.dashboard__featuredHint {
  margin: 0;
  color: var(--color-text-faint);
  line-height: 1.7;
}

.dashboard__cardGrid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.dashboard__cardLabel,
.dashboard__cardHint {
  margin: 0;
}

.dashboard__cardValue {
  display: block;
  margin: 12px 0 6px;
  font-size: 28px;
  line-height: 1.1;
}

.dashboard__cardHint {
  color: var(--color-text-faint);
  line-height: 1.6;
  font-size: 13px;
}

.dashboard__panelHeader {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.dashboard__panelHeader h3 {
  margin: 0 0 6px;
  font-size: 24px;
}

.dashboard__panelValue {
  color: var(--color-primary-strong);
  font-size: 24px;
}

.dashboard__panel--trend {
  overflow: hidden;
}

.dashboard__trend {
  width: 100%;
}

.dashboard__trendSvg {
  width: 100%;
  height: 260px;
}

.dashboard__trendGrid {
  stroke: rgba(160, 145, 136, 0.18);
  stroke-width: 1;
}

.dashboard__trendLine {
  fill: none;
  stroke: var(--color-primary);
  stroke-width: 3.5;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.dashboard__trendArea {
  stroke: none;
}

.dashboard__trendDot {
  fill: #fff;
  stroke: var(--color-primary);
  stroke-width: 3;
}

.dashboard__trendLabel {
  fill: var(--color-text-soft);
  font-size: 12px;
  text-anchor: middle;
}

.dashboard__donuts {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.dashboard__donutLayout {
  display: grid;
  grid-template-columns: 180px minmax(0, 1fr);
  gap: 18px;
  align-items: center;
}

.dashboard__donutWrap {
  position: relative;
  width: 140px;
  height: 140px;
  margin: 0 auto;
}

.dashboard__donutSvg {
  width: 140px;
  height: 140px;
  transform: rotate(-90deg);
}

.dashboard__donutTrack {
  fill: none;
  stroke: rgba(109, 92, 80, 0.1);
  stroke-width: 12;
}

.dashboard__donutArc {
  fill: none;
  stroke-width: 12;
  stroke-linecap: round;
}

.dashboard__donutCenter {
  position: absolute;
  inset: 0;
  display: grid;
  place-content: center;
  text-align: center;
}

.dashboard__donutCenter strong {
  color: #222;
  font-size: 24px;
  line-height: 1.1;
}

.dashboard__donutCenter span {
  color: var(--color-text-soft);
  font-size: 12px;
}

.dashboard__legend {
  display: grid;
  gap: 12px;
}

.dashboard__legendItem {
  display: grid;
  grid-template-columns: 12px auto auto;
  align-items: center;
  justify-content: start;
  gap: 8px;
}

.dashboard__legendDot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

@media (max-width: 1180px) {
  .dashboard__overview {
    grid-template-columns: 1fr;
  }

  .dashboard__cardGrid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 980px) {
  .dashboard__hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .dashboard__heroAside {
    justify-items: flex-start;
  }

  .dashboard__donuts {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .dashboard__cardGrid,
  .dashboard__donutLayout {
    grid-template-columns: 1fr;
  }
}
</style>
