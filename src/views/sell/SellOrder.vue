<template>
  <div class="order glass-panel" v-loading="pageLoading" element-loading-text="订单加载中...">
    <div class="order__header">
      <div>
        <h2 class="section-title">商家订单</h2>
        <p class="section-subtitle">集中处理待发货订单和退货申请，随时查看履约进度。</p>
      </div>
    </div>

    <el-empty v-if="orders.length === 0" description="当前没有需要处理的订单"></el-empty>
    <el-table v-else :data="orders" stripe style="width: 100%">
      <el-table-column prop="commodityId" label="商品 ID" width="100"></el-table-column>
      <el-table-column prop="quantity" label="数量" width="90"></el-table-column>
      <el-table-column prop="amount" label="总价" width="120">
        <template slot-scope="scope">{{ formatCurrency(scope.row.amount) }}</template>
      </el-table-column>
      <el-table-column prop="creatTime" label="创建时间" width="180"></el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="180">
        <template slot-scope="scope">{{ scope.row.endTime || '订单完成后更新' }}</template>
      </el-table-column>
      <el-table-column
        prop="status"
        label="状态"
        width="140"
        :filters="statusFilters"
        :filter-method="filterTag"
        filter-placement="bottom-end"
      >
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 8 ? 'success' : 'primary'" disable-transitions>
            {{ scope.row.status | formatStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="scope">
          <el-button v-if="determineType(scope.row.status, 'send')" size="mini" type="danger" :loading="actionId === `${scope.row.id}-send`" @click="handleSend(scope.row)">发货</el-button>
          <el-button v-if="determineType(scope.row.status, 'agreeReturn')" size="mini" :loading="actionId === `${scope.row.id}-agree`" @click="handleAgreeReturn(scope.row)">同意退货</el-button>
          <el-button v-if="determineType(scope.row.status, 'rejectReturn')" size="mini" :loading="actionId === `${scope.row.id}-reject`" @click="handleNotAgreeReturn(scope.row)">拒绝退货</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { fetchCurrentSellerOrders, updateOrder } from '../../api/commerce'

export default {
  name: 'SellOrder',
  data() {
    return {
      orders: [],
      pageLoading: false,
      actionId: '',
      statusFilters: [
        { text: '待发货', value: 2 },
        { text: '已收货', value: 4 },
        { text: '退货待审', value: 5 },
        { text: '已完成', value: 8 }
      ]
    }
  },
  async created() {
    this.pageLoading = true
    try {
      const response = await fetchCurrentSellerOrders(this, 1)
      if (response.data.code === 0) {
        this.orders = response.data.data.records || []
      }
    } catch (error) {
      this.$message.error(error.message || '商家订单加载失败')
    } finally {
      this.pageLoading = false
    }
  },
  methods: {
    filterTag(value, row) {
      return row.status === value
    },
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    async handleSend(row) {
      try {
        await this.$confirm('确认发货吗？')
        this.actionId = `${row.id}-send`
        const response = await updateOrder(this, { id: row.id, status: 3 })
        if (response.data.code === 0) {
          row.status = 3
          this.$message.success('发货成功')
        } else {
          this.$message.error(response.data.message || '发货失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '发货失败')
        }
      } finally {
        this.actionId = ''
      }
    },
    async handleAgreeReturn(row) {
      try {
        await this.$confirm('确认同意退货吗？')
        this.actionId = `${row.id}-agree`
        const response = await updateOrder(this, { id: row.id, status: 6 })
        if (response.data.code === 0) {
          row.status = 6
          this.$message.success('退货处理成功')
        } else {
          this.$message.error(response.data.message || '退货处理失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '退货处理失败')
        }
      } finally {
        this.actionId = ''
      }
    },
    async handleNotAgreeReturn(row) {
      try {
        await this.$confirm('确认拒绝退货吗？')
        this.actionId = `${row.id}-reject`
        const response = await updateOrder(this, { id: row.id, status: 7 })
        if (response.data.code === 0) {
          row.status = 7
          this.$message.success('已拒绝退货')
        } else {
          this.$message.error(response.data.message || '操作失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '操作失败')
        }
      } finally {
        this.actionId = ''
      }
    },
    determineType(status, operation) {
      if (operation === 'send') return status === 2
      return status === 5
    }
  },
  filters: {
    formatStatus(val) {
      const map = { 2: '待发货', 3: '运输中', 4: '已收货', 5: '退货待审', 6: '已退款', 7: '拒绝退货', 8: '已完成' }
      return map[val] || val
    }
  }
}
</script>

<style scoped>
.order {
  padding: 24px;
}

.order__header {
  margin-bottom: 18px;
}
</style>
