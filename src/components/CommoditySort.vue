<template>
  <div class="commoditySort">
    <div class="commoditySort__tabs">
      <button
        v-for="option in options"
        :key="option.key"
        class="commoditySort__tab"
        :class="{ 'commoditySort__tab--active': activeKey === option.key }"
        @click="getCommodityList(option)"
      >
        {{ option.label }}
      </button>
    </div>
  </div>
</template>

<script>
import { fetchCommodityRoute } from '@/api/commerce'

export default {
  name: 'CommoditySort',
  data() {
    return {
      activeKey: 'default',
      priceAsc: true,
      options: [
        { key: 'default', label: '综合排序' },
        { key: 'sales', label: '销量优先' },
        { key: 'comment', label: '评价最多' },
        { key: 'price', label: '价格切换' }
      ]
    }
  },
  methods: {
    async getCommodityList(option) {
      this.activeKey = option.key
      let url = this.$route.fullPath
      if (url.indexOf('/category') !== -1) {
        url = '/commodity' + url
      }

      try {
        const response = await fetchCommodityRoute(this, url)
        const list = Array.isArray(response.data.data) ? response.data.data.slice() : response.data.slice()
        const sortedList = this.sortList(list, option.key)
        this.$emit('sortList', sortedList)
      } catch (error) {
        this.$message.error(error.message || '商品排序失败')
      }
    },
    sortList(list, key) {
      if (key === 'sales') {
        return list.sort((a, b) => (b.sales || 0) - (a.sales || 0))
      }
      if (key === 'comment') {
        return list.sort((a, b) => (b.evaluationCount || 0) - (a.evaluationCount || 0))
      }
      if (key === 'price') {
        const direction = this.priceAsc ? 1 : -1
        this.priceAsc = !this.priceAsc
        return list.sort((a, b) => ((a.price || 0) - (b.price || 0)) * direction)
      }
      return list
    }
  }
}
</script>

<style scoped>
.commoditySort {
  padding: 8px 0 18px;
}

.commoditySort__tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.commoditySort__tab {
  padding: 10px 18px;
  border: 1px solid rgba(108, 76, 57, 0.18);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.78);
  color: var(--color-text);
  cursor: pointer;
  transition: all 0.18s ease;
}

.commoditySort__tab--active,
.commoditySort__tab:hover {
  border-color: rgba(198, 79, 43, 0.28);
  background: rgba(198, 79, 43, 0.12);
  color: var(--color-primary);
}
</style>
