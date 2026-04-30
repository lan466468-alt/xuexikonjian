<template>
  <div class="commodityManagement" v-loading="pageLoading" element-loading-text="商品列表加载中...">
    <section class="commodityManagement__stats">
      <article class="glass-panel commodityManagement__statCard commodityManagement__statCard--highlight">
        <span class="commodityManagement__statLabel">商品总数</span>
        <strong class="commodityManagement__statValue">{{ stats.total }}</strong>
        <p class="commodityManagement__statNote">平台当前全部商品数量</p>
      </article>
      <article class="glass-panel commodityManagement__statCard">
        <span class="commodityManagement__statLabel">待审核商品</span>
        <strong class="commodityManagement__statValue">{{ stats.pending }}</strong>
        <p class="commodityManagement__statNote">等待平台审核上架</p>
      </article>
      <article class="glass-panel commodityManagement__statCard">
        <span class="commodityManagement__statLabel">在售商品</span>
        <strong class="commodityManagement__statValue">{{ stats.onSale }}</strong>
        <p class="commodityManagement__statNote">当前正在出售中</p>
      </article>
      <article class="glass-panel commodityManagement__statCard">
        <span class="commodityManagement__statLabel">已下架商品</span>
        <strong class="commodityManagement__statValue">{{ stats.offShelf }}</strong>
        <p class="commodityManagement__statNote">平台或商家已下架</p>
      </article>
    </section>

    <section class="glass-panel commodityManagement__panel">
      <div class="commodityManagement__header">
        <div>
          <h3>商品管理</h3>
          <p>集中查看平台商品状态，支持审核上架、强制下架、恢复上架和删除商品。</p>
        </div>
      </div>

      <div class="commodityManagement__toolbar">
        <el-input
          v-model.trim="filters.keyword"
          class="commodityManagement__search"
          clearable
          placeholder="搜索商品名称或所属商家"
          @keyup.enter.native="handleSearch"
        />

        <el-select v-model="filters.status" clearable placeholder="全部状态" @change="handleSearch">
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-empty v-if="tableData.length === 0" description="当前没有符合条件的商品记录" />

      <template v-else>
        <el-table :data="tableData" stripe>
          <el-table-column label="商品" min-width="280">
            <template slot-scope="{ row }">
              <div class="commodityManagement__commodityCell">
                <div class="commodityManagement__cover">
                  <img v-if="row.photoOne" :src="HOST + row.photoOne" :alt="row.name">
                  <div v-else class="commodityManagement__coverFallback">暂无图片</div>
                </div>
                <div class="commodityManagement__commodityInfo">
                  <strong>{{ row.name || `商品 ${row.id}` }}</strong>
                  <span>{{ row.shopName || '未关联店铺' }}</span>
                  <span>ID：{{ row.id }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="价格" width="120">
            <template slot-scope="{ row }">
              {{ formatCurrency(row.price) }}
            </template>
          </el-table-column>

          <el-table-column label="库存" width="100">
            <template slot-scope="{ row }">
              {{ row.inventory || 0 }}
            </template>
          </el-table-column>

          <el-table-column label="折扣" width="110">
            <template slot-scope="{ row }">
              {{ formatDiscount(row.discount) }}
            </template>
          </el-table-column>

          <el-table-column label="状态" width="120">
            <template slot-scope="{ row }">
              <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" min-width="320" fixed="right">
            <template slot-scope="{ row }">
              <div class="commodityManagement__actions">
                <el-button type="text" @click="openDetail(row.id)">查看详情</el-button>
                <el-button type="text" @click="handlePrimaryAction(row)">{{ primaryActionText(row.status) }}</el-button>

                <el-dropdown @command="handleMoreCommand(row, $event)">
                  <span class="commodityManagement__more">
                    更多<i class="el-icon-arrow-down el-icon--right"></i>
                  </span>
                  <el-dropdown-menu slot="dropdown">
                    <el-dropdown-item v-if="row.status === 0" command="reject">驳回上架</el-dropdown-item>
                    <el-dropdown-item v-if="row.status === 1" command="offShelf">强制下架</el-dropdown-item>
                    <el-dropdown-item v-if="row.status !== 0 && row.status !== 1" command="enable">恢复上架</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除商品</el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="commodityManagement__pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page.sync="pagination.page"
            :page-size="pagination.pageSize"
            :total="pagination.total"
            @current-change="fetchList"
          />
        </div>
      </template>
    </section>

    <el-drawer
      :visible.sync="drawerVisible"
      direction="rtl"
      size="440px"
      :with-header="false"
    >
      <div class="commodityManagement__drawer">
        <div class="commodityManagement__drawerHeader">
          <div>
            <p class="commodityManagement__drawerEyebrow">商品详情</p>
            <h4>{{ detail.name || `商品 ${detail.id || ''}` }}</h4>
          </div>
          <el-tag size="small" :type="statusTagType(detail.status)">{{ statusText(detail.status) }}</el-tag>
        </div>

        <div class="commodityManagement__drawerCover">
          <img v-if="detail.photoOne" :src="HOST + detail.photoOne" :alt="detail.name">
          <div v-else class="commodityManagement__coverFallback">暂无图片</div>
        </div>

        <div class="commodityManagement__detailList">
          <div class="commodityManagement__detailRow">
            <span>商品编号</span>
            <strong>{{ detail.id || '--' }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>所属商家</span>
            <strong>{{ detail.shopName || '未关联店铺' }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>商品价格</span>
            <strong>{{ formatCurrency(detail.price) }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>库存数量</span>
            <strong>{{ detail.inventory || 0 }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>折扣力度</span>
            <strong>{{ formatDiscount(detail.discount) }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>成色说明</span>
            <strong>{{ degreeText(detail.degree) }}</strong>
          </div>
          <div class="commodityManagement__detailRow">
            <span>议价支持</span>
            <strong>{{ detail.bargain === 1 ? '支持议价' : '不支持议价' }}</strong>
          </div>
          <div class="commodityManagement__detailRow commodityManagement__detailRow--top">
            <span>商品描述</span>
            <strong>{{ detail.instruction || '暂无商品描述' }}</strong>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import {
  approveCommodity,
  deleteCommodityItem,
  enableCommodity,
  fetchCommodityDetail,
  fetchCommodityManagement,
  fetchCommodityStats,
  offShelfCommodity,
  rejectCommodityItem
} from '@/api/admin'

export default {
  name: 'CommodityAudit',
  data() {
    return {
      pageLoading: false,
      drawerVisible: false,
      tableData: [],
      detail: {},
      stats: {
        total: 0,
        pending: 0,
        onSale: 0,
        offShelf: 0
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
        { label: '待审核', value: 0 },
        { label: '在售', value: 1 },
        { label: '已下架', value: 3 }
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
    formatDiscount(value) {
      const numberValue = Number(value || 0)
      return numberValue > 0 ? `${numberValue.toFixed(1)} 折` : '无折扣'
    },
    degreeText(value) {
      const map = {
        1: '几乎全新',
        2: '成色较新',
        3: '正常使用',
        4: '有明显使用痕迹'
      }
      return map[value] || '未填写'
    },
    statusText(status) {
      if (status === 0 || status === '0') return '待审核'
      if (status === 1 || status === '1') return '在售'
      return '已下架'
    },
    statusTagType(status) {
      if (status === 1 || status === '1') return 'success'
      if (status === 0 || status === '0') return 'warning'
      return 'info'
    },
    primaryActionText(status) {
      if (status === 0 || status === '0') return '通过审核'
      if (status === 1 || status === '1') return '强制下架'
      return '恢复上架'
    },
    async fetchStats() {
      const response = await fetchCommodityStats(this)
      if (response.data.code === 0) {
        this.stats.total = response.data.data.total || 0
        this.stats.pending = response.data.data.pending || 0
        this.stats.onSale = response.data.data.onSale || 0
        this.stats.offShelf = (response.data.data.offShelf || 0) + (response.data.data.locked || 0)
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
        const response = await fetchCommodityManagement(this, params)
        if (response.data.code === 0) {
          const pageData = response.data.data
          const records = pageData.records || []
          this.tableData = records.map((item) => ({
            ...item,
            status: item.status === 2 ? 3 : item.status
          }))
          this.pagination.total = pageData.total || 0
          this.pagination.pageSize = pageData.size || 10
        }
      } catch (error) {
        this.$message.error(error.message || '商品列表加载失败')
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
        const response = await fetchCommodityDetail(this, id)
        if (response.data.code === 0) {
          const detail = response.data.data || {}
          this.detail = {
            ...detail,
            status: detail.status === 2 ? 3 : detail.status
          }
          this.drawerVisible = true
          return
        }
        this.$message.error(response.data.message || '商品详情加载失败')
      } catch (error) {
        this.$message.error(error.message || '商品详情加载失败')
      }
    },
    async handlePrimaryAction(row) {
      if (row.status === 0 || row.status === '0') {
        await this.runAction('确认通过该商品审核吗？', () => approveCommodity(this, row.id), '商品已通过审核')
        return
      }
      if (row.status === 1 || row.status === '1') {
        await this.runAction('确认强制下架该商品吗？', () => offShelfCommodity(this, row.id), '商品已强制下架')
        return
      }
      await this.runAction('确认恢复该商品上架吗？', () => enableCommodity(this, row.id), '商品已恢复上架')
    },
    async handleMoreCommand(row, command) {
      if (command === 'reject') {
        await this.runAction('确认驳回该商品上架申请吗？', () => rejectCommodityItem(this, row.id), '商品已驳回并下架')
        return
      }
      if (command === 'offShelf') {
        await this.runAction('确认强制下架该商品吗？', () => offShelfCommodity(this, row.id), '商品已强制下架')
        return
      }
      if (command === 'enable') {
        await this.runAction('确认恢复该商品上架吗？', () => enableCommodity(this, row.id), '商品已恢复上架')
        return
      }
      if (command === 'delete') {
        await this.runAction('删除后将无法恢复，确认继续吗？', () => deleteCommodityItem(this, row.id), '商品已删除')
      }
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
.commodityManagement {
  display: grid;
  gap: 20px;
}

.commodityManagement__stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.commodityManagement__statCard {
  padding: 22px 24px;
  display: grid;
  gap: 8px;
}

.commodityManagement__statCard--highlight {
  background: linear-gradient(135deg, rgba(224, 106, 60, 0.96), rgba(213, 131, 77, 0.92));
  color: #fff;
}

.commodityManagement__statCard--highlight .commodityManagement__statLabel,
.commodityManagement__statCard--highlight .commodityManagement__statNote {
  color: rgba(255, 255, 255, 0.82);
}

.commodityManagement__statLabel,
.commodityManagement__statNote,
.commodityManagement__header p,
.commodityManagement__commodityInfo span,
.commodityManagement__drawerEyebrow,
.commodityManagement__detailRow span {
  color: var(--color-text-soft);
}

.commodityManagement__statLabel,
.commodityManagement__statNote,
.commodityManagement__drawerEyebrow,
.commodityManagement__detailRow span {
  font-size: 13px;
}

.commodityManagement__statValue {
  font-size: 32px;
  line-height: 1.1;
}

.commodityManagement__panel {
  padding: 24px;
}

.commodityManagement__header h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.commodityManagement__header p {
  margin: 0;
}

.commodityManagement__toolbar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) 160px auto auto;
  gap: 12px;
  align-items: center;
  margin: 22px 0 18px;
}

.commodityManagement__search {
  width: 100%;
}

.commodityManagement__commodityCell {
  display: flex;
  gap: 14px;
  align-items: center;
}

.commodityManagement__cover {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  overflow: hidden;
  background: rgba(246, 247, 249, 0.92);
  border: 1px solid rgba(223, 227, 233, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
}

.commodityManagement__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.commodityManagement__coverFallback {
  color: var(--color-text-soft);
  font-size: 12px;
}

.commodityManagement__commodityInfo {
  display: grid;
  gap: 4px;
}

.commodityManagement__actions {
  display: inline-flex;
  align-items: center;
  gap: 14px;
}

.commodityManagement__more {
  display: inline-flex;
  align-items: center;
  color: var(--color-primary);
  cursor: pointer;
}

.commodityManagement__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.commodityManagement__drawer {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.commodityManagement__drawerHeader {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.commodityManagement__drawerHeader h4 {
  margin: 6px 0 0;
  font-size: 28px;
}

.commodityManagement__drawerCover {
  border-radius: 18px;
  overflow: hidden;
  background: rgba(246, 247, 249, 0.92);
  border: 1px solid rgba(223, 227, 233, 0.9);
  min-height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.commodityManagement__drawerCover img {
  width: 100%;
  height: 220px;
  object-fit: cover;
}

.commodityManagement__detailList {
  border: 1px solid rgba(215, 220, 226, 0.72);
  border-radius: 18px;
  overflow: hidden;
}

.commodityManagement__detailRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 16px 18px;
  background: #fff;
}

.commodityManagement__detailRow + .commodityManagement__detailRow {
  border-top: 1px solid rgba(226, 231, 236, 0.85);
}

.commodityManagement__detailRow strong {
  color: var(--color-text);
  font-weight: 600;
  text-align: right;
}

.commodityManagement__detailRow--top {
  align-items: flex-start;
}

@media (max-width: 1200px) {
  .commodityManagement__stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .commodityManagement__toolbar {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .commodityManagement__stats,
  .commodityManagement__toolbar {
    grid-template-columns: 1fr;
  }

  .commodityManagement__actions {
    flex-wrap: wrap;
  }

  .commodityManagement__detailRow {
    flex-direction: column;
    align-items: flex-start;
  }

  .commodityManagement__detailRow strong {
    text-align: left;
  }
}
</style>
