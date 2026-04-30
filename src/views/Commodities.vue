<template>
  <div :class="['commodity', { 'page-shell': isStandalonePage }]" v-loading="pageLoading" element-loading-text="商品列表加载中...">
    <section class="commodity__hero glass-panel">
      <div class="commodity__titleBlock">
        <PageBackButton
          v-if="isStandalonePage && !isShopPage"
          class="commodity__back"
          :label="isSearchPage ? '返回首页' : '返回上一页'"
          fallback="/home"
        />
        <h2 class="section-title">{{ pageTitle }}</h2>
      </div>
      <div class="commodity__heroMeta">
        <span class="status-chip">共 {{ total }} 件商品</span>
        <span v-if="activeTag" class="status-chip commodity__chip--accent">{{ activeTag }}</span>
      </div>
    </section>

    <section v-if="showCategoryBar || commodities.length" class="commodity__controls glass-panel">
      <div v-if="showCategoryBar" class="commodity__category">
        <HeaderCategory />
      </div>

      <div v-if="commodities.length" class="commodity__toolbar">
        <div class="commodity__sort">
          <button
            v-for="button in sortButtons"
            :key="button.index"
            class="commodity__sortButton"
            :class="{ 'commodity__sortButton--active': state.index === button.index }"
            @click="handleGetCommodityList(button.type, button.key, button.index)"
          >
            <span>{{ button.label }}</span>
            <i class="el-icon-d-caret"></i>
          </button>
        </div>

        <div class="commodity__toolbarRight">
          <div class="commodity__pager">
            <button class="commodity__pageButton" type="button" @click="prevPage">&lt;</button>
            <button class="commodity__pageButton" type="button" @click="nextPage">&gt;</button>
          </div>
        </div>
      </div>
    </section>

    <div v-if="!commodities.length && !pageLoading" class="commodity__empty glass-panel">
      <h3>暂时没有找到合适的商品</h3>
      <p>{{ emptyDescription }}</p>
    </div>

    <commodityList
      v-if="sell && commodities.length"
      :list="commodities"
      :isNeedMask="true"
      @update="update"
      @updateCommodity="updateCommodity"
      @refresh="refreshCurrentList"
    />
    <Dialog
      v-if="sell"
      :dialogVisible="dialogVisible"
      :addFlag="false"
      :form="form"
      @update="update"
      @dialogHide="dialogHide"
      @submitted="refreshCurrentList"
    />

    <commodityList v-if="!sell && commodities.length" :list="commodities" />

    <el-pagination
      :hide-on-single-page="commodities.length === 0"
      :current-page="currentPage"
      :page-sizes="pageSizes"
      :page-size="pageSize"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @prev-click="handleCurrentChange"
      @next-click="handleCurrentChange"
    />
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { fetchCommodities } from '@/api/commerce'
import commodityList from '../components/CommodityList'
import Dialog from '../components/Dialog.vue'
import HeaderCategory from '../components/HeaderCategory.vue'
import PageBackButton from '@/components/PageBackButton'

export default {
  name: 'Commodities',
  components: {
    commodityList,
    Dialog,
    HeaderCategory,
    PageBackButton
  },
  data() {
    return {
      commodities: [],
      currentPage: 1,
      total: 0,
      pageSize: 10,
      pageSizes: [10],
      pageLoading: false,
      state: {
        index: -1,
        key: ''
      },
      sortButtons: [
        { type: '0', key: 'price', index: 0, label: '综合排序' },
        { type: '1', key: 'inventory', index: 1, label: '库存优先' },
        { type: '1', key: 'evaluation_count', index: 2, label: '评价最多' },
        { type: '1', key: 'price', index: 3, label: '价格从高到低' }
      ],
      form: {},
      item: {},
      dialogVisible: false
    }
  },
  computed: {
    ...mapState('user', ['sell']),
    isStandalonePage() {
      return this.$route.name !== 'home'
    },
    isSearchPage() {
      return this.$route.fullPath.indexOf('/searchOrder') !== -1
    },
    isShopPage() {
      return this.$route.path.indexOf('/shop') !== -1
    },
    showCategoryBar() {
      return !this.isShopPage
    },
    pageTitle() {
      if (this.isSearchPage) {
        return '搜索结果'
      }
      if (this.isShopPage) {
        return '店铺在售'
      }
      return '精选分类'
    },
    activeTag() {
      if (this.isSearchPage && this.$route.query.keyword) {
        return `关键词：${this.$route.query.keyword}`
      }
      if (this.$route.params.id && !this.isShopPage) {
        return `当前分类：${this.$route.params.id}`
      }
      return ''
    },
    emptyDescription() {
      if (this.isSearchPage) {
        return '换个关键词试试看，也许下一件就是你想找的好物。'
      }
      if (this.isShopPage) {
        return '这家店铺暂时还没有新的商品，可以稍后再来逛逛。'
      }
      return '这个分类下还没有心仪好物，不妨换个分类继续看看。'
    }
  },
  created() {
    this.refreshCurrentList()
  },
  beforeRouteUpdate(to, from, next) {
    this.currentPage = 1
    this.state = { index: -1, key: '' }
    this.refreshCurrentList(to)
    next()
  },
  methods: {
    async requestCommodities(payload) {
      this.pageLoading = true
      try {
        const response = await fetchCommodities(this, payload)
        this.commodities = response.data.data.records || []
        this.total = response.data.data.total || 0
      } catch (error) {
        this.$message.error(error.message || '商品加载失败，请稍后重试')
      } finally {
        this.pageLoading = false
      }
    },
    getCommoditiesByHome() {
      this.requestCommodities({ page: [this.currentPage] })
    },
    getCommoditiesByKind(kindID) {
      this.requestCommodities({ kind_id: [kindID], page: [this.currentPage] })
    },
    getCommoditiesBySearch(keyword) {
      this.requestCommodities({ keyword: [keyword], page: [this.currentPage] })
    },
    getCommoditiesByShop(shopID) {
      this.requestCommodities({ shop_id: [shopID], page: [this.currentPage] })
    },
    refreshCurrentList(route = this.$route) {
      if (route.fullPath.indexOf('/searchOrder') !== -1) {
        this.getCommoditiesBySearch(route.query.keyword)
      } else if (route.path.indexOf('/shop') !== -1) {
        this.getCommoditiesByShop(route.params.id)
      } else if (route.params.id) {
        this.getCommoditiesByKind(route.params.id)
      } else {
        this.getCommoditiesByHome()
      }
    },
    handleSizeChange() {},
    handleCurrentChange(val) {
      this.currentPage = val
      if (this.state.index !== -1) {
        this.getCommodityList(this.state.index === 0 ? '0' : '1', this.state.key, this.state.index)
      } else {
        this.refreshCurrentList()
      }
    },
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--
        this.handleCurrentChange(this.currentPage)
      }
    },
    nextPage() {
      if (this.currentPage < this.total / this.pageSize) {
        this.currentPage++
        this.handleCurrentChange(this.currentPage)
      }
    },
    handleGetCommodityList(type, key, index) {
      this.currentPage = 1
      this.getCommodityList(type, key, index)
    },
    getCommodityList(type, key, index) {
      this.state.index = index
      this.state.key = key
      const payload = { page: [this.currentPage] }
      if (this.isSearchPage) {
        payload.keyword = [this.$route.query.keyword]
      } else if (this.$route.path.indexOf('/kind') !== -1) {
        payload.kind_id = [this.$route.params.id]
      } else if (this.isShopPage) {
        payload.shop_id = [this.$route.params.id]
      }
      if (type === '1') {
        payload.desc = [key]
      } else if (type === '0') {
        payload.asc = [key]
      }
      this.requestCommodities(payload)
    },
    updateCommodity(value) {
      this.item = value
      this.form = Object.assign({}, value)
      this.dialogVisible = true
    },
    dialogHide() {
      this.dialogVisible = false
    },
    update(value) {
      this.item = value
    }
  }
}
</script>

<style scoped>
.commodity {
  padding-bottom: 52px;
  font-size: 14px;
}

.commodity:not(.page-shell) {
  width: 100%;
}

.commodity__hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 14px;
  padding: 28px 30px 22px;
}

.commodity__titleBlock {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.commodity__back {
  align-self: flex-start;
}

.commodity__heroMeta {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.commodity__chip--accent {
  background: var(--color-secondary-soft);
  color: var(--color-secondary);
}

.commodity__controls {
  display: grid;
  gap: 14px;
  margin-bottom: 18px;
  padding: 18px;
}

.commodity__category {
  padding-bottom: 14px;
  border-bottom: 1px solid rgba(34, 34, 34, 0.06);
}

.commodity__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.commodity__sort {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.commodity__sortButton,
.commodity__pageButton {
  border: 1px solid var(--color-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.94);
  color: var(--color-text-soft);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.commodity__sortButton {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-height: 40px;
  padding: 0 16px;
}

.commodity__sortButton:hover,
.commodity__pageButton:hover,
.commodity__sortButton--active {
  border-color: rgba(224, 106, 60, 0.18);
  color: var(--color-primary-strong);
  box-shadow: 0 10px 24px rgba(30, 30, 30, 0.04);
  transform: translateY(-1px);
}

.commodity__sortButton--active {
  background: var(--color-primary-soft);
}

.commodity__toolbarRight,
.commodity__pager {
  display: flex;
  align-items: center;
  gap: 10px;
}

.commodity__pageButton {
  width: 40px;
  height: 40px;
}

.commodity__empty {
  margin-bottom: 24px;
  padding: 42px 30px;
  text-align: center;
}

.commodity__empty h3 {
  margin: 0 0 10px;
  font-size: 24px;
}

.commodity__empty p {
  margin: 0;
  color: var(--color-text-soft);
}

.commodity :deep(.el-pagination) {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 22px;
  padding: 16px 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: var(--shadow-card);
}

.commodity :deep(.el-pagination .btn-prev),
.commodity :deep(.el-pagination .btn-next),
.commodity :deep(.el-pagination .el-pager li) {
  min-width: 38px;
  height: 38px;
  line-height: 38px;
  border-radius: 999px;
  border: 1px solid var(--color-border);
  background: #fff;
}

.commodity :deep(.el-pagination .el-pager li.active) {
  border-color: rgba(224, 106, 60, 0.18);
  background: var(--color-primary-soft);
  color: var(--color-primary-strong);
}

.commodity :deep(.el-pagination__total),
.commodity :deep(.el-pagination__jump) {
  color: var(--color-text-soft);
}

@media (max-width: 900px) {
  .commodity__hero,
  .commodity__toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .commodity__heroMeta {
    justify-content: flex-start;
  }
}
</style>
