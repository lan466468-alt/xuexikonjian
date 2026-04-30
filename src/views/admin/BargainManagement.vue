<template>
  <div class="bargain page-shell">
    <div class="page-section-heading">
      <div>
        <h3>抽成记录</h3>
        <p>查看已完成订单的抽成金额和成交时间，方便平台核对交易收益。</p>
      </div>
    </div>

    <div class="glass-panel bargain__table" v-loading="pageLoading" element-loading-text="抽成记录加载中...">
      <el-empty v-if="successedOrders.length === 0" description="暂无已完成订单记录"></el-empty>
      <el-table v-else :data="successedOrders" stripe style="width: 100%">
        <el-table-column type="index" width="56"></el-table-column>
        <el-table-column prop="id" label="订单 ID" width="100"></el-table-column>
        <el-table-column prop="amount" label="订单金额" width="120">
          <template slot-scope="scope">{{ formatCurrency(scope.row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="level" label="商家等级" width="120"></el-table-column>
        <el-table-column prop="creatTime" label="下单时间" min-width="180"></el-table-column>
        <el-table-column prop="endTime" label="完成时间" min-width="180"></el-table-column>
        <el-table-column label="抽成金额" width="120" :formatter="formatterCommission"></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import { fetchAllOrders } from '@/api/admin'

export default {
  name: 'BargainManagement',
  data() {
    return {
      successedOrders: [],
      pageLoading: false
    }
  },
  async created() {
    this.pageLoading = true
    try {
      const response = await fetchAllOrders(this, 1)
      if (response.data.code === 0) {
        this.successedOrders = response.data.data.records || []
      }
    } catch (error) {
      this.$message.error(error.message || '抽成记录加载失败')
    } finally {
      this.pageLoading = false
    }
  },
  methods: {
    formatterCommission(row) {
      let commission = 0
      if (row.level === 1) commission = row.amount * 0.001
      else if (row.level === 2) commission = row.amount * 0.002
      else if (row.level === 3) commission = row.amount * 0.005
      else if (row.level === 4) commission = row.amount * 0.0075
      else commission = row.amount * 0.01
      return `¥${commission.toFixed(2)}`
    },
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    }
  }
}
</script>

<style scoped>
.bargain {
  margin-top: 18px;
}

.bargain__table {
  padding: 18px;
}

.page-section-heading h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.page-section-heading p {
  margin: 0 0 18px;
  color: var(--color-text-soft);
}
</style>
