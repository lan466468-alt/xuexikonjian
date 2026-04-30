<template>
  <div class="userManagement" v-loading="pageLoading" element-loading-text="用户列表加载中...">
    <section class="userManagement__stats">
      <article class="glass-panel userManagement__statCard userManagement__statCard--highlight">
        <span class="userManagement__statLabel">用户总数</span>
        <strong class="userManagement__statValue">{{ stats.total }}</strong>
        <p class="userManagement__statNote">平台当前全部普通用户</p>
      </article>
      <article class="glass-panel userManagement__statCard">
        <span class="userManagement__statLabel">正常用户</span>
        <strong class="userManagement__statValue">{{ stats.normal }}</strong>
        <p class="userManagement__statNote">可正常登录与下单</p>
      </article>
      <article class="glass-panel userManagement__statCard">
        <span class="userManagement__statLabel">已禁用</span>
        <strong class="userManagement__statValue">{{ stats.disabled }}</strong>
        <p class="userManagement__statNote">已被平台停用</p>
      </article>
      <article class="glass-panel userManagement__statCard">
        <span class="userManagement__statLabel">待审核</span>
        <strong class="userManagement__statValue">{{ stats.pending }}</strong>
        <p class="userManagement__statNote">等待管理员处理</p>
      </article>
    </section>

    <section class="glass-panel userManagement__panel">
      <div class="userManagement__header">
        <div>
          <h3>用户管理</h3>
          <p>集中查看普通用户账号状态，并支持审核、禁用、恢复、重置密码和移出列表。</p>
        </div>
      </div>

      <div class="userManagement__toolbar">
        <el-input
          v-model.trim="filters.keyword"
          class="userManagement__search"
          clearable
          placeholder="搜索用户名、手机号或邮箱"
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

      <el-empty v-if="tableData.length === 0" description="当前没有符合条件的用户记录" />

      <template v-else>
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />

          <el-table-column label="用户信息" min-width="220">
            <template slot-scope="{ row }">
              <div class="userManagement__userCell">
                <strong>{{ row.name || `用户 ${row.id}` }}</strong>
                <span>{{ row.phone || '未填写手机号' }}</span>
                <span>{{ row.email || '未填写邮箱' }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="所在城市" min-width="120">
            <template slot-scope="{ row }">
              {{ row.city || '未填写' }}
            </template>
          </el-table-column>

          <el-table-column label="钱包余额" min-width="120">
            <template slot-scope="{ row }">
              {{ formatCurrency(row.wallet) }}
            </template>
          </el-table-column>

          <el-table-column label="当前积分" min-width="110">
            <template slot-scope="{ row }">
              {{ formatPoints(row.points) }}
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110">
            <template slot-scope="{ row }">
              <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" min-width="300" fixed="right">
            <template slot-scope="{ row }">
              <div class="userManagement__actions">
                <el-button type="text" @click="openDetail(row.id)">查看详情</el-button>
                <el-button type="text" @click="handlePrimaryAction(row)">{{ primaryActionText(row.status) }}</el-button>

                <el-dropdown @command="handleMoreCommand(row, $event)">
                  <span class="userManagement__more">
                    更多<i class="el-icon-arrow-down el-icon--right"></i>
                  </span>
                  <el-dropdown-menu slot="dropdown">
                    <el-dropdown-item v-if="row.status === 0" command="reject">驳回审核</el-dropdown-item>
                    <el-dropdown-item command="reset">重置密码</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>移出列表</el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="userManagement__pagination">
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
      size="420px"
      :with-header="false"
    >
      <div class="userManagement__drawer">
        <div class="userManagement__drawerHeader">
          <div>
            <p class="userManagement__drawerEyebrow">用户详情</p>
            <h4>{{ detail.name || `用户 ${detail.id || ''}` }}</h4>
          </div>
          <el-tag size="small" :type="statusTagType(detail.status)">{{ statusText(detail.status) }}</el-tag>
        </div>

        <div class="userManagement__detailList">
          <div class="userManagement__detailRow">
            <span>用户编号</span>
            <strong>{{ detail.id || '--' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>手机号</span>
            <strong>{{ detail.phone || '未填写' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>邮箱</span>
            <strong>{{ detail.email || '未填写' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>所在城市</span>
            <strong>{{ detail.city || '未填写' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>性别</span>
            <strong>{{ detail.sex === 0 ? '男' : detail.sex === 1 ? '女' : '未填写' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>银行卡号</span>
            <strong>{{ detail.card || '未填写' }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>钱包余额</span>
            <strong>{{ formatCurrency(detail.wallet) }}</strong>
          </div>
          <div class="userManagement__detailRow">
            <span>当前积分</span>
            <strong>{{ formatPoints(detail.points) }}</strong>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import {
  deleteUserAccount,
  disableUserAccount,
  enableUserAccount,
  fetchUserDetail,
  fetchUserManagement,
  fetchUserStats,
  rejectUserAccount,
  resetUserAccountPassword
} from '@/api/admin'

export default {
  name: 'UserManagement',
  data() {
    return {
      pageLoading: false,
      drawerVisible: false,
      tableData: [],
      detail: {},
      stats: {
        total: 0,
        normal: 0,
        disabled: 0,
        pending: 0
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
        { label: '正常', value: 1 },
        { label: '已禁用', value: 2 },
        { label: '已驳回', value: 3 }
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
    formatPoints(value) {
      return Number(value || 0).toFixed(0)
    },
    statusText(status) {
      if (status === 0 || status === '0') return '待审核'
      if (status === 1 || status === '1') return '正常'
      if (status === 2 || status === '2') return '已禁用'
      return '已驳回'
    },
    statusTagType(status) {
      if (status === 1 || status === '1') return 'success'
      if (status === 0 || status === '0') return 'warning'
      return 'danger'
    },
    primaryActionText(status) {
      if (status === 0 || status === '0') return '通过审核'
      if (status === 1 || status === '1') return '禁用账号'
      return '恢复账号'
    },
    async fetchStats() {
      const response = await fetchUserStats(this)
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
        const response = await fetchUserManagement(this, params)
        if (response.data.code === 0) {
          const pageData = response.data.data
          this.tableData = pageData.records || []
          this.pagination.total = pageData.total || 0
          this.pagination.pageSize = pageData.size || 10
        }
      } catch (error) {
        this.$message.error(error.message || '用户列表加载失败')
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
        const response = await fetchUserDetail(this, id)
        if (response.data.code === 0) {
          this.detail = response.data.data || {}
          this.drawerVisible = true
          return
        }
        this.$message.error(response.data.message || '用户详情加载失败')
      } catch (error) {
        this.$message.error(error.message || '用户详情加载失败')
      }
    },
    async handlePrimaryAction(row) {
      if (row.status === 0 || row.status === '0') {
        await this.runAction('确认通过该用户审核吗？', () => enableUserAccount(this, row.id), '用户已通过审核')
        return
      }
      if (row.status === 1 || row.status === '1') {
        await this.runAction('确认禁用该用户账号吗？', () => disableUserAccount(this, row.id), '用户账号已禁用')
        return
      }
      await this.runAction('确认恢复该用户账号吗？', () => enableUserAccount(this, row.id), '用户账号已恢复')
    },
    async handleMoreCommand(row, command) {
      if (command === 'reject') {
        await this.runAction('确认驳回该用户审核吗？', () => rejectUserAccount(this, row.id), '已驳回该用户')
        return
      }
      if (command === 'reset') {
        await this.runAction('确认将该用户密码重置为 123456 吗？', () => resetUserAccountPassword(this, row.id), '密码已重置为 123456')
        return
      }
      if (command === 'delete') {
        await this.runAction('移出后账号将不再出现在管理列表中，确认继续吗？', () => deleteUserAccount(this, row.id), '账号已移出列表')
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
.userManagement {
  display: grid;
  gap: 20px;
}

.userManagement__stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.userManagement__statCard {
  padding: 22px 24px;
  display: grid;
  gap: 8px;
}

.userManagement__statCard--highlight {
  background: linear-gradient(135deg, rgba(224, 106, 60, 0.96), rgba(213, 131, 77, 0.92));
  color: #fff;
}

.userManagement__statCard--highlight .userManagement__statLabel,
.userManagement__statCard--highlight .userManagement__statNote {
  color: rgba(255, 255, 255, 0.82);
}

.userManagement__statLabel,
.userManagement__statNote,
.userManagement__header p,
.userManagement__userCell span,
.userManagement__drawerEyebrow,
.userManagement__detailRow span {
  color: var(--color-text-soft);
}

.userManagement__statLabel,
.userManagement__statNote,
.userManagement__drawerEyebrow,
.userManagement__detailRow span {
  font-size: 13px;
}

.userManagement__statValue {
  font-size: 32px;
  line-height: 1.1;
}

.userManagement__panel {
  padding: 24px;
}

.userManagement__header h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.userManagement__header p {
  margin: 0;
}

.userManagement__toolbar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) 160px auto auto;
  gap: 12px;
  align-items: center;
  margin: 22px 0 18px;
}

.userManagement__search {
  width: 100%;
}

.userManagement__userCell {
  display: grid;
  gap: 4px;
}

.userManagement__actions {
  display: inline-flex;
  align-items: center;
  gap: 14px;
}

.userManagement__more {
  display: inline-flex;
  align-items: center;
  color: var(--color-primary);
  cursor: pointer;
}

.userManagement__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.userManagement__drawer {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.userManagement__drawerHeader {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.userManagement__drawerHeader h4 {
  margin: 6px 0 0;
  font-size: 28px;
}

.userManagement__detailList {
  border: 1px solid rgba(215, 220, 226, 0.72);
  border-radius: 18px;
  overflow: hidden;
}

.userManagement__detailRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 16px 18px;
  background: #fff;
}

.userManagement__detailRow + .userManagement__detailRow {
  border-top: 1px solid rgba(226, 231, 236, 0.85);
}

.userManagement__detailRow strong {
  color: var(--color-text);
  font-weight: 600;
  text-align: right;
}

@media (max-width: 1200px) {
  .userManagement__stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .userManagement__toolbar {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .userManagement__stats,
  .userManagement__toolbar {
    grid-template-columns: 1fr;
  }

  .userManagement__actions {
    flex-wrap: wrap;
  }

  .userManagement__detailRow {
    flex-direction: column;
    align-items: flex-start;
  }

  .userManagement__detailRow strong {
    text-align: left;
  }
}
</style>
