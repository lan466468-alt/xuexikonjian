<template>
  <div class="commodityList">
    <div class="commodityList__grid">
      <div class="commodityList__item" v-for="commodity in list" :key="commodity.id">
        <CommodityCard
          :item="commodity"
          :isNeedMask="isNeedMask"
          @updateCommodity="updateCommodity"
          @update="update"
          @refresh="refresh"
        />
      </div>
    </div>
  </div>
</template>

<script>
import CommodityCard from '../components/CommodityCard'

export default {
  name: 'CommodityList',
  components: {
    CommodityCard
  },
  props: {
    list: {
      type: Array,
      default: () => []
    },
    isNeedMask: {
      type: Boolean,
      default: () => false
    }
  },
  methods: {
    updateCommodity(value) {
      this.$emit('updateCommodity', value)
    },
    update(value) {
      this.$emit('update', value)
    },
    refresh() {
      this.$emit('refresh')
    }
  }
}
</script>

<style scoped>
.commodityList {
  width: 100%;
  margin-top: 18px;
}

.commodityList__grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 22px;
}

.commodityList__item {
  min-width: 0;
}

@media (min-width: 1280px) {
  .commodityList__grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .commodityList__grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }
}

@media (max-width: 520px) {
  .commodityList__grid {
    grid-template-columns: 1fr;
  }
}
</style>
