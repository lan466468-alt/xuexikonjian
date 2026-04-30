<template>
  <div class="commodityQa">
    <h3>商品问答</h3>
    <p>如果你对成色、规格或交易方式还有疑问，可以先与卖家沟通后再决定是否下单。</p>
    <el-empty description="问答功能正在完善中，当前可先通过商品描述和评价了解更多信息。"></el-empty>
  </div>
</template>

<script>
export default {
  name: 'CommodityQA'
}
</script>

<style scoped>
.commodityQa {
  display: grid;
  gap: 12px;
}

.commodityQa h3 {
  margin: 0;
  font-size: 22px;
}

.commodityQa p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}
</style>
