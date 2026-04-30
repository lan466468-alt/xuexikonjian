<template>
  <article class="commodityCommentListItem surface-card">
    <div class="commodityCommentListItem__head">
      <strong>{{ item.name || '匿名用户' }}</strong>
      <el-rate v-model="item.score" :colors="colors" disabled></el-rate>
    </div>
    <p class="commodityCommentListItem__content">{{ item.evaluation || '这位买家还没有留下具体评价内容。' }}</p>
  </article>
</template>

<script>
export default {
  name: 'CommodityCommentListItem',
  props: {
    item: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      colors: ['#99A9BF', '#F7BA2A', '#FF9900']
    }
  }
}
</script>

<style scoped>
.commodityCommentListItem {
  display: grid;
  gap: 12px;
  padding: 16px 18px;
  margin-bottom: 12px;
}

.commodityCommentListItem__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.commodityCommentListItem__head strong {
  font-size: 15px;
}

.commodityCommentListItem__content {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}
</style>
