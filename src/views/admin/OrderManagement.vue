<template>
  <div class="orderManagement" v-loading="pageLoading" element-loading-text="订单列表加载中...">
    <section class="orderManagement__stats">
      <article class="glass-panel orderManagement__statCard orderManagement__statCard--highlight">
        <span class="orderManagement__statLabel">订单总数</span>
        <strong class="orderManagement__statValue">{{ stats.total }}</strong>
        <p class="orderManagement__statNote">当前展示区间内的有效订单</p>
      </article>

      <article class="glass-panel orderManagement__statCard">
        <span class="orderManagement__statLabel">待支付</span>
        <strong class="orderManagement__statValue">{{ stats.pendingPayment }}</strong>
        <p class="orderManagement__statNote">等待买家付款完成</p>
      </article>

      <article class="glass-panel orderManagement__statCard">
        <span class="orderManagement__statLabel">待发货</span>
        <strong class="orderManagement__statValue">{{ stats.pendingShipment }}</strong>
        <p class="orderManagement__statNote">商家待处理发货</p>
      </article>

      <article class="glass-panel orderManagement__statCard">
        <span class="orderManagement__statLabel">已完成</span>
        <strong class="orderManagement__statValue">{{ stats.completed }}</strong>
        <p class="orderManagement__statNote">交易流程已完成</p>
      </article>

      <article class="glass-panel orderManagement__statCard">
        <span class="orderManagement__statLabel">退款审核中</span>
        <strong class="orderManagement__statValue">{{ stats.returnReviewing }}</strong>
        <p class="orderManagement__statNote">等待平台处理退款</p>
      </article>

      <article class="glass-panel orderManagement__statCard">
        <span class="orderManagement__statLabel">已取消</span>
        <strong class="orderManagement__statValue">{{ stats.canceled }}</strong>
        <p class="orderManagement__statNote">已被取消或关闭订单</p>
      </article>
    </section>

    <section class="glass-panel orderManagement__panel">
      <div class="orderManagement__header">
        <div>
          <h3>订单管理</h3>
          <p>集中查看全平台订单状态，支持强制取消待支付订单和直接处理退款中的订单。</p>
        </div>
      </div>

      <div class="orderManagement__toolbar">
        <el-input
          v-model.trim="filters.keyword"
          class="orderManagement__search"
          clearable
          placeholder="搜索订单号、买家、商品或店铺"
          @keyup.enter.native="handleSearch"
        ></el-input>

        <el-select v-model="filters.status" clearable placeholder="全部状态" @change="handleSearch">
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          ></el-option>
        </el-select>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-empty v-if="tableData.length === 0" description="当前没有符合条件的订单记录"></el-empty>

      <template v-else>
        <el-table :data="tableData" stripe>
          <el-table-column label="订单商品" min-width="300">
            <template slot-scope="{ row }">
              <div class="orderManagement__commodityCell">
                <div class="orderManagement__cover">
                  <img v-if="row.commodityPhoto" :src="HOST + row.commodityPhoto" :alt="row.commodityName">
                  <div v-else class="orderManagement__coverFallback">暂无图片</div>
                </div>
                <div class="orderManagement__commodityInfo">
                  <strong>{{ row.commodityName || `商品 ${row.commodityId}` }}</strong>
                  <span>订单号：{{ row.id }}</span>
                  <span>{{ row.shopName || '未关联店铺' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="买家" min-width="120">
            <template slot-scope="{ row }">
              {{ row.userName || `用户 ${row.userId}` }}
            </template>
          </el-table-column>

          <el-table-column label="金额" width="120">
            <template slot-scope="{ row }">
              {{ formatCurrency(row.amount) }}
            </template>
          </el-table-column>

          <el-table-column label="状态" width="120">
            <template slot-scope="{ row }">
              <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" min-width="170">
            <template slot-scope="{ row }">
              {{ row.creatTime || '--' }}
            </template>
          </el-table-column>

          <el-table-column label="操作" min-width="280" fixed="right">
            <template slot-scope="{ row }">
              <div class="orderManagement__actions">
                <el-button type="text" @click="openDetail(row.id)">查看详情</el-button>
                <el-button v-if="row.status === 0" type="text" @click="handleCancel(row.id)">强制取消</el-button>
                <el-button v-if="row.status === 5" type="text" @click="handleRefund(row.id)">完成退款</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="orderManagement__pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page.sync="pagination.page"
            :page-size="pagination.pageSize"
            :total="pagination.total"
            @current-change="fetchList"
          ></el-pagination>
        </div>
      </template>
    </section>

    <el-drawer
      :visible.sync="drawerVisible"
      direction="rtl"
      size="460px"
      :with-header="false"
    >
      <div class="orderManagement__drawer">
        <div class="orderManagement__drawerHeader">
          <div>
            <p class="orderManagement__drawerEyebrow">订单详情</p>
            <h4>订单 {{ detail.id || '' }}</h4>
          </div>
          <el-tag size="small" :type="statusTagType(detail.status)">{{ statusText(detail.status) }}</el-tag>
        </div>

        <div class="orderManagement__drawerCover">
          <img v-if="detail.commodityPhoto" :src="HOST + detail.commodityPhoto" :alt="detail.commodityName">
          <div v-else class="orderManagement__coverFallback">暂无图片</div>
        </div>

        <div class="orderManagement__detailList">
          <div class="orderManagement__detailRow">
            <span>商品名称</span>
            <strong>{{ detail.commodityName || `商品 ${detail.commodityId || ''}` }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>所属店铺</span>
            <strong>{{ detail.shopName || '未关联店铺' }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>买家名称</span>
            <strong>{{ detail.userName || `用户 ${detail.userId || ''}` }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>购买数量</span>
            <strong>{{ detail.quantity || 0 }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>订单金额</span>
            <strong>{{ formatCurrency(detail.amount) }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>创建时间</span>
            <strong>{{ detail.creatTime || '--' }}</strong>
          </div>
          <div class="orderManagement__detailRow">
            <span>完成时间</span>
            <strong>{{ detail.endTime || '尚未完成' }}</strong>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import {
  cancelOrderByAdmin,
  fetchOrderDetail,
  fetchOrderManagement,
  fetchOrderStats,
  refundOrderByAdmin
} from '@/api/admin'

export default {
  name: 'OrderManagement',
  data() {
    return {
      pageLoading: false,
      drawerVisible: false,
      tableData: [],
      detail: {},
      stats: {
        total: 0,
        pendingPayment: 0,
        pendingShipment: 0,
        completed: 0,
        returnReviewing: 0,
        canceled: 0
      },
      filters: {
        keyword: '',
        status: ''
      },
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      },
      statusOptions: [
        { label: '待支付', value: 0 },
        { label: '已取消', value: 1 },
        { label: '待发货', value: 2 },
        { label: '运输中', value: 3 },
        { label: '已收货', value: 4 },
        { label: '退款审核中', value: 5 },
        { label: '已退款', value: 6 },
        { label: '拒绝退款', value: 7 },
        { label: '已完成', value: 8 }
      ]
    }
  },
  async created() {
    await Promise.all([this.fetchStats(), this.fetchList(1)])
  },
  methods: {
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    statusText(status) {
      const map = {
        0: '待支付',
        1: '已取消',
        2: '待发货',
        3: '运输中',
        4: '已收货',
        5: '退款审核中',
        6: '已退款',
        7: '拒绝退款',
        8: '已完成'
      }
      return map[status] || '未知状态'
    },
    statusTagType(status) {
      const map = {
        0: 'warning',
        1: 'info',
        2: 'warning',
        3: '',
        4: 'success',
        5: 'danger',
        6: 'success',
        7: 'danger',
        8: 'success'
      }
      return map[status] || ''
    },
    async fetchStats() {
      const response = await fetchOrderStats(this)
      if (response.data.code === 0) {
        this.stats = { ...this.stats, ...response.data.data }
      }
    },
    async fetchList(page = this.pagination.page) {
      this.pageLoading = true
      try {
        this.pagination.page = page
        const params = {
          page,
          keyword: this.filters.keyword || undefined,
          status: this.filters.status === '' ? undefined : this.filters.status
        }
        const response = await fetchOrderManagement(this, params)
        if (response.data.code === 0) {
          const pageData = response.data.data
          this.tableData = pageData.records || []
          this.pagination.total = pageData.total || 0
          this.pagination.pageSize = pageData.size || 10
        }
      } catch (error) {
        this.$message.error(error.message || '订单列表加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    handleSearch() {
      this.fetchList(1)
    },
    handleReset() {
      this.filters.keyword = ''
      this.filters.status = ''
      this.fetchList(1)
    },
    async openDetail(id) {
      try {
        const response = await fetchOrderDetail(this, id)
        if (response.data.code === 0) {
          this.detail = response.data.data || {}
          this.drawerVisible = true
          return
        }
        this.$message.error(response.data.message || '订单详情加载失败')
      } catch (error) {
        this.$message.error(error.message || '订单详情加载失败')
      }
    },
    async handleCancel(id) {
      await this.runAction('确认强制取消该待支付订单吗？', () => cancelOrderByAdmin(this, id), '订单已强制取消')
    },
    async handleRefund(id) {
      await this.runAction('确认直接完成该订单退款吗？', () => refundOrderByAdmin(this, id), '订单已完成退款')
    },
    async runAction(message, request, successText) {
      try {
        await this.$confirm(message, '提示', { type: 'warning' })
        const response = await request()
        if (response.data.code === 0) {
          this.$message.success(successText)
          await Promise.all([this.fetchStats(), this.fetchList(this.pagination.page)])
          if (this.drawerVisible && this.detail.id) {
            this.drawerVisible = false
          }
          return
        }
        this.$message.error(response.data.message || '操作失败')
      } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
          this.$message.error(error.message || '操作失败')
        }
      }
    }
  }
}
</script>

<style scoped>
.orderManagement {
  display: grid;
  gap: 20px;
}

.orderManagement__stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.orderManagement__statCard {
  padding: 22px 24px;
  display: grid;
  gap: 8px;
}

.orderManagement__statCard--highlight {
  background: linear-gradient(135deg, rgba(224, 106, 60, 0.96), rgba(213, 131, 77, 0.92));
  color: #fff;
}

.orderManagement__statCard--highlight .orderManagement__statLabel,
.orderManagement__statCard--highlight .orderManagement__statNote {
  color: rgba(255, 255, 255, 0.82);
}

.orderManagement__statLabel {
  color: var(--color-text-soft);
  font-size: 13px;
}

.orderManagement__statValue {
  font-size: 32px;
  line-height: 1.1;
}

.orderManagement__statNote {
  color: var(--color-text-soft);
  font-size: 13px;
}

.orderManagement__panel {
  padding: 24px;
}

.orderManagement__header h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.orderManagement__header p {
  margin: 0;
  color: var(--color-text-soft);
}

.orderManagement__toolbar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) 160px auto auto;
  gap: 12px;
  align-items: center;
  margin: 22px 0 18px;
}

.orderManagement__search {
  width: 100%;
}

.orderManagement__commodityCell {
  display: flex;
  align-items: center;
  gap: 14px;
}

.orderManagement__cover {
  width: 72px;
  height: 72px;
  overflow: hidden;
  border-radius: 18px;
  background: #f5f1ea;
  flex-shrink: 0;
}

.orderManagement__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.orderManagement__coverFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: var(--color-text-soft);
  font-size: 12px;
}

.orderManagement__commodityInfo {
  display: grid;
  gap: 4px;
}

.orderManagement__commodityInfo strong {
  color: var(--color-text);
}

.orderManagement__commodityInfo span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.orderManagement__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.orderManagement__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.orderManagement__drawer {
  padding: 28px 24px;
}

.orderManagement__drawerHeader {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(34, 34, 34, 0.08);
}

.orderManagement__drawerEyebrow {
  margin: 0 0 10px;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 700;
}

.orderManagement__drawerHeader h4 {
  margin: 0;
  font-size: 28px;
}

.orderManagement__drawerCover {
  margin-top: 22px;
  width: 100%;
  height: 220px;
  overflow: hidden;
  border-radius: 22px;
  background: #f5f1ea;
}

.orderManagement__drawerCover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.orderManagement__detailList {
  display: grid;
  gap: 12px;
  margin-top: 22px;
}

.orderManagement__detailRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 14px 0;
  border-bottom: 1px solid rgba(34, 34, 34, 0.06);
}

.orderManagement__detailRow span {
  color: var(--color-text-soft);
}

.orderManagement__detailRow strong {
  color: var(--color-text);
  text-align: right;
  line-height: 1.7;
}

@media (max-width: 1100px) {
  .orderManagement__stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .orderManagement__toolbar {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 760px) {
  .orderManagement__stats,
  .orderManagement__toolbar {
    grid-template-columns: 1fr;
  }

  .orderManagement__pagination {
    justify-content: center;
  }
}
</style>
