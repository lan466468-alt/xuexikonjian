<template>
  <div class="userAudit" v-loading="pageLoading" element-loading-text="待审核账号加载中...">
    <section class="userAudit__panel glass-panel">
      <div class="userAudit__header">
        <div>
          <h3>待审核用户</h3>
          <p>集中处理等待审核的普通用户账号，快速完成通过或驳回。</p>
        </div>
      </div>

      <el-empty v-if="userList.length === 0" description="当前没有待审核用户"></el-empty>
      <el-table v-else :data="userList" stripe>
        <el-table-column prop="id" label="ID" width="90"></el-table-column>
        <el-table-column label="用户信息" min-width="240">
          <template slot-scope="{ row }">
            <div class="userAudit__infoCell">
              <strong>{{ row.name || `用户 ${row.id}` }}</strong>
              <span>{{ row.phone || '未填写手机号' }}</span>
              <span>{{ row.city || '未填写城市' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="钱包余额" width="120">
          <template slot-scope="{ row }">
            {{ formatCurrency(row.wallet) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="{ row }">
            <el-button size="mini" :loading="actionId === `user-${row.id}-pass`" @click="handleApprove(row.id, 'user')">通过</el-button>
            <el-button size="mini" type="danger" :loading="actionId === `user-${row.id}-reject`" @click="handleReject(row.id, 'user')">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="userAudit__panel glass-panel">
      <div class="userAudit__header">
        <div>
          <h3>待审核商家</h3>
          <p>集中处理等待入驻审核的商家账号，查看基础资料后完成通过或驳回。</p>
        </div>
      </div>

      <el-empty v-if="sellList.length === 0" description="当前没有待审核商家"></el-empty>
      <el-table v-else :data="sellList" stripe>
        <el-table-column prop="id" label="ID" width="90"></el-table-column>
        <el-table-column label="商家信息" min-width="240">
          <template slot-scope="{ row }">
            <div class="userAudit__infoCell">
              <strong>{{ row.name || `商家 ${row.id}` }}</strong>
              <span>{{ row.phone || '未填写手机号' }}</span>
              <span>{{ maskCard(row.card) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="当前等级" width="120">
          <template slot-scope="{ row }">
            Lv. {{ row.level || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="{ row }">
            <el-button size="mini" :loading="actionId === `sell-${row.id}-pass`" @click="handleApprove(row.id, 'sell')">通过</el-button>
            <el-button size="mini" type="danger" :loading="actionId === `sell-${row.id}-reject`" @click="handleReject(row.id, 'sell')">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
import {
  enableSellerAccount,
  enableUserAccount,
  fetchSellerManagement,
  fetchUserManagement,
  rejectSellerAccount,
  rejectUserAccount
} from '@/api/admin'

export default {
  name: 'UserAudit',
  data() {
    return {
      userList: [],
      sellList: [],
      pageLoading: false,
      actionId: ''
    }
  },
  async created() {
    await this.fetchAuditList()
  },
  methods: {
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    maskCard(value) {
      const stringValue = String(value || '')
      if (!stringValue) return '未填写银行卡'
      if (stringValue.length < 8) return stringValue
      return `${stringValue.slice(0, 4)} **** **** ${stringValue.slice(-4)}`
    },
    async fetchAuditList() {
      this.pageLoading = true
      try {
        const [userResponse, sellerResponse] = await Promise.all([
          fetchUserManagement(this, { page: 1, status: 0 }),
          fetchSellerManagement(this, { page: 1, status: 0 })
        ])
        if (userResponse.data.code === 0) {
          this.userList = userResponse.data.data.records || []
        }
        if (sellerResponse.data.code === 0) {
          this.sellList = sellerResponse.data.data.records || []
        }
      } catch (error) {
        this.$message.error(error.message || '待审核账号加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    async handleApprove(id, identity) {
      const confirmText = identity === 'user' ? '确认通过该用户审核吗？' : '确认通过该商家审核吗？'
      const request = identity === 'user'
        ? () => enableUserAccount(this, id)
        : () => enableSellerAccount(this, id)
      const successText = identity === 'user' ? '用户已通过审核' : '商家已通过审核'
      const loadingKey = `${identity}-${id}-pass`
      await this.runAction(confirmText, loadingKey, request, successText, identity, id)
    },
    async handleReject(id, identity) {
      const confirmText = identity === 'user' ? '确认驳回该用户审核吗？' : '确认驳回该商家审核吗？'
      const request = identity === 'user'
        ? () => rejectUserAccount(this, id)
        : () => rejectSellerAccount(this, id)
      const successText = identity === 'user' ? '用户已驳回' : '商家已驳回'
      const loadingKey = `${identity}-${id}-reject`
      await this.runAction(confirmText, loadingKey, request, successText, identity, id)
    },
    async runAction(confirmText, loadingKey, request, successText, identity, id) {
      try {
        await this.$confirm(confirmText, '提示', { type: 'warning' })
        this.actionId = loadingKey
        const response = await request()
        if (response.data.code === 0) {
          this.$message.success(successText)
          this.removeRow(identity, id)
          return
        }
        this.$message.error(response.data.message || '操作失败')
      } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
          this.$message.error(error.message || '操作失败')
        }
      } finally {
        this.actionId = ''
      }
    },
    removeRow(identity, id) {
      if (identity === 'user') {
        this.userList = this.userList.filter((item) => item.id !== id)
        return
      }
      this.sellList = this.sellList.filter((item) => item.id !== id)
    }
  }
}
</script>

<style scoped>
.userAudit {
  display: grid;
  gap: 20px;
}

.userAudit__panel {
  padding: 24px;
}

.userAudit__header {
  margin-bottom: 18px;
}

.userAudit__header h3 {
  margin: 0 0 8px;
  font-size: 26px;
}

.userAudit__header p {
  margin: 0;
  color: var(--color-text-soft);
}

.userAudit__infoCell {
  display: grid;
  gap: 4px;
}

.userAudit__infoCell strong {
  color: var(--color-text);
}

.userAudit__infoCell span {
  color: var(--color-text-soft);
  font-size: 13px;
}
</style>
