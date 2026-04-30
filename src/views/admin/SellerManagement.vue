<template>
  <div class="sellerManagement" v-loading="pageLoading" element-loading-text="商家列表加载中...">
    <section class="sellerManagement__stats">
      <article class="glass-panel sellerManagement__statCard sellerManagement__statCard--highlight">
        <span class="sellerManagement__statLabel">商家总数</span>
        <strong class="sellerManagement__statValue">{{ stats.total }}</strong>
        <p class="sellerManagement__statNote">平台当前全部商家账号</p>
      </article>
      <article class="glass-panel sellerManagement__statCard">
        <span class="sellerManagement__statLabel">正常商家</span>
        <strong class="sellerManagement__statValue">{{ stats.normal }}</strong>
        <p class="sellerManagement__statNote">可正常上架和接单</p>
      </article>
      <article class="glass-panel sellerManagement__statCard">
        <span class="sellerManagement__statLabel">已禁用</span>
        <strong class="sellerManagement__statValue">{{ stats.disabled }}</strong>
        <p class="sellerManagement__statNote">已被平台停用</p>
      </article>
      <article class="glass-panel sellerManagement__statCard">
        <span class="sellerManagement__statLabel">待审核</span>
        <strong class="sellerManagement__statValue">{{ stats.pending }}</strong>
        <p class="sellerManagement__statNote">等待审核资质材料</p>
      </article>
    </section>

    <section class="glass-panel sellerManagement__panel">
      <div class="sellerManagement__header">
        <div>
          <h3>商家管理</h3>
          <p>集中查看商家账号、资质材料、等级和经营状态，支持审核、禁用、恢复、调级、重置密码和移出列表。</p>
        </div>
      </div>

      <div class="sellerManagement__toolbar">
        <el-input
          v-model.trim="filters.keyword"
          class="sellerManagement__search"
          clearable
          placeholder="搜索商家名称或手机号"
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

      <el-empty v-if="tableData.length === 0" description="当前没有符合条件的商家记录" />

      <template v-else>
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />

          <el-table-column label="商家信息" min-width="220">
            <template slot-scope="{ row }">
              <div class="sellerManagement__sellerCell">
                <strong>{{ row.name || `商家 ${row.id}` }}</strong>
                <span>{{ row.phone || '未填写手机号' }}</span>
                <span>{{ row.card ? maskCard(row.card) : '未填写银行卡' }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="当前等级" width="110">
            <template slot-scope="{ row }">
              <span class="sellerManagement__levelBadge">Lv. {{ row.level || 0 }}</span>
            </template>
          </el-table-column>

          <el-table-column label="店铺余额" min-width="120">
            <template slot-scope="{ row }">
              {{ formatCurrency(row.wallet) }}
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110">
            <template slot-scope="{ row }">
              <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" min-width="360" fixed="right">
            <template slot-scope="{ row }">
              <div class="sellerManagement__actions">
                <el-button type="text" @click="openDetail(row.id)">查看详情</el-button>
                <el-button type="text" @click="openLevelDialog(row)">调整等级</el-button>
                <el-button type="text" @click="handlePrimaryAction(row)">{{ primaryActionText(row.status) }}</el-button>

                <el-dropdown @command="handleMoreCommand(row, $event)">
                  <span class="sellerManagement__more">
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

        <div class="sellerManagement__pagination">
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
      size="460px"
      :with-header="false"
    >
      <div class="sellerManagement__drawer">
        <div class="sellerManagement__drawerHeader">
          <div>
            <p class="sellerManagement__drawerEyebrow">商家详情</p>
            <h4>{{ detail.name || `商家 ${detail.id || ''}` }}</h4>
          </div>
          <div class="sellerManagement__drawerActions">
            <el-button type="text" @click="openLevelDialog(detail)">调整等级</el-button>
            <el-tag size="small" :type="statusTagType(detail.status)">{{ statusText(detail.status) }}</el-tag>
          </div>
        </div>

        <div class="sellerManagement__detailList">
          <div class="sellerManagement__detailRow">
            <span>商家编号</span>
            <strong>{{ detail.id || '--' }}</strong>
          </div>
          <div class="sellerManagement__detailRow">
            <span>手机号</span>
            <strong>{{ detail.phone || '未填写' }}</strong>
          </div>
          <div class="sellerManagement__detailRow">
            <span>性别</span>
            <strong>{{ detail.sex === 0 ? '男' : detail.sex === 1 ? '女' : '未填写' }}</strong>
          </div>
          <div class="sellerManagement__detailRow">
            <span>银行卡号</span>
            <strong>{{ detail.card || '未填写' }}</strong>
          </div>
          <div class="sellerManagement__detailRow">
            <span>当前等级</span>
            <strong>Lv. {{ detail.level || 0 }}</strong>
          </div>
          <div class="sellerManagement__detailRow">
            <span>店铺余额</span>
            <strong>{{ formatCurrency(detail.wallet) }}</strong>
          </div>
        </div>

        <div class="sellerManagement__materials">
          <h5>资质材料</h5>
          <div class="sellerManagement__materialGrid">
            <div v-for="item in materialItems" :key="item.key" class="sellerManagement__materialCard">
              <span class="sellerManagement__materialTitle">{{ item.label }}</span>
              <div class="sellerManagement__materialPreview" @click="previewMaterial(detail[item.key])">
                <img v-if="detail[item.key]" :src="HOST + detail[item.key]" :alt="item.label">
                <div v-else class="sellerManagement__materialFallback">暂无图片</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog :visible.sync="previewVisible" width="540px" append-to-body>
      <img :src="previewUrl" alt="资质图片预览" class="sellerManagement__previewImage">
    </el-dialog>

    <el-dialog
      :visible.sync="levelDialogVisible"
      width="420px"
      append-to-body
      custom-class="sellerManagement__levelDialog"
    >
      <div class="sellerManagement__levelBox">
        <div class="sellerManagement__levelHeader">
          <h4>调整商家等级</h4>
          <p>{{ levelForm.name || `商家 ${levelForm.id || ''}` }}</p>
        </div>

        <el-form label-position="top">
          <el-form-item label="当前等级">
            <div class="sellerManagement__levelCurrent">Lv. {{ levelForm.level || 0 }}</div>
          </el-form-item>

          <el-form-item label="调整后的等级">
            <el-select v-model="levelForm.nextLevel" placeholder="请选择等级" style="width: 100%">
              <el-option v-for="item in levelOptions" :key="item" :label="`Lv. ${item}`" :value="item" />
            </el-select>
          </el-form-item>
        </el-form>

        <div class="sellerManagement__levelFooter">
          <el-button @click="levelDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="levelLoading" @click="submitLevel">保存等级</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  deleteSellerAccount,
  disableSellerAccount,
  enableSellerAccount,
  fetchSellerDetail,
  fetchSellerManagement,
  fetchSellerStats,
  rejectSellerAccount,
  resetSellerAccountPassword,
  updateSeller
} from '@/api/admin'

export default {
  name: 'SellerManagement',
  data() {
    return {
      pageLoading: false,
      drawerVisible: false,
      previewVisible: false,
      previewUrl: '',
      levelDialogVisible: false,
      levelLoading: false,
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
      ],
      materialItems: [
        { key: 'license', label: '营业执照' },
        { key: 'idCardUp', label: '身份证正面' },
        { key: 'idCardBack', label: '身份证反面' }
      ],
      levelOptions: [1, 2, 3, 4, 5],
      levelForm: {
        id: null,
        name: '',
        level: 0,
        nextLevel: null
      }
    }
  },
  async created() {
    await Promise.all([this.fetchStats(), this.fetchList(1)])
  },
  methods: {
    formatCurrency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    maskCard(value) {
      const stringValue = String(value || '')
      if (stringValue.length < 8) {
        return stringValue || '未填写'
      }
      return `${stringValue.slice(0, 4)} **** **** ${stringValue.slice(-4)}`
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
      if (status === 1 || status === '1') return '禁用商家'
      return '恢复商家'
    },
    async fetchStats() {
      const response = await fetchSellerStats(this)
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
        const response = await fetchSellerManagement(this, params)
        if (response.data.code === 0) {
          const pageData = response.data.data
          this.tableData = pageData.records || []
          this.pagination.total = pageData.total || 0
          this.pagination.pageSize = pageData.size || 10
        }
      } catch (error) {
        this.$message.error(error.message || '商家列表加载失败')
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
        const response = await fetchSellerDetail(this, id)
        if (response.data.code === 0) {
          this.detail = response.data.data || {}
          this.drawerVisible = true
          return
        }
        this.$message.error(response.data.message || '商家详情加载失败')
      } catch (error) {
        this.$message.error(error.message || '商家详情加载失败')
      }
    },
    previewMaterial(path) {
      if (!path) return
      this.previewUrl = this.HOST + path
      this.previewVisible = true
    },
    openLevelDialog(row) {
      if (!row || !row.id) return
      this.levelForm = {
        id: row.id,
        name: row.name || '',
        level: Number(row.level || 0),
        nextLevel: Number(row.level || 0)
      }
      this.levelDialogVisible = true
    },
    async submitLevel() {
      if (!this.levelForm.id) return
      this.levelLoading = true
      try {
        const response = await updateSeller(this, {
          id: this.levelForm.id,
          level: this.levelForm.nextLevel
        })
        if (response.data.code === 0) {
          this.$message.success('商家等级已更新')
          this.levelDialogVisible = false
          await Promise.all([this.fetchStats(), this.fetchList(this.pagination.page)])
          if (this.drawerVisible && this.detail.id === this.levelForm.id) {
            this.detail = {
              ...this.detail,
              level: this.levelForm.nextLevel
            }
          }
          return
        }
        this.$message.error(response.data.message || '等级更新失败')
      } catch (error) {
        this.$message.error(error.message || '等级更新失败')
      } finally {
        this.levelLoading = false
      }
    },
    async handlePrimaryAction(row) {
      if (row.status === 0 || row.status === '0') {
        await this.runAction('确认通过该商家审核吗？', () => enableSellerAccount(this, row.id), '商家已通过审核')
        return
      }
      if (row.status === 1 || row.status === '1') {
        await this.runAction('确认禁用该商家账号吗？', () => disableSellerAccount(this, row.id), '商家账号已禁用')
        return
      }
      await this.runAction('确认恢复该商家账号吗？', () => enableSellerAccount(this, row.id), '商家账号已恢复')
    },
    async handleMoreCommand(row, command) {
      if (command === 'reject') {
        await this.runAction('确认驳回该商家审核吗？', () => rejectSellerAccount(this, row.id), '已驳回该商家')
        return
      }
      if (command === 'reset') {
        await this.runAction('确认将该商家密码重置为 123456 吗？', () => resetSellerAccountPassword(this, row.id), '密码已重置为 123456')
        return
      }
      if (command === 'delete') {
        await this.runAction('移出后账号将不再出现在管理列表中，确认继续吗？', () => deleteSellerAccount(this, row.id), '商家账号已移出列表')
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
.sellerManagement {
  display: grid;
  gap: 20px;
}

.sellerManagement__stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.sellerManagement__statCard {
  padding: 22px 24px;
  display: grid;
  gap: 8px;
}

.sellerManagement__statCard--highlight {
  background: linear-gradient(135deg, rgba(45, 123, 116, 0.96), rgba(79, 154, 145, 0.92));
  color: #fff;
}

.sellerManagement__statCard--highlight .sellerManagement__statLabel,
.sellerManagement__statCard--highlight .sellerManagement__statNote {
  color: rgba(255, 255, 255, 0.82);
}

.sellerManagement__statLabel,
.sellerManagement__statNote,
.sellerManagement__header p,
.sellerManagement__sellerCell span,
.sellerManagement__drawerEyebrow,
.sellerManagement__detailRow span,
.sellerManagement__materialTitle {
  color: var(--color-text-soft);
}

.sellerManagement__statLabel,
.sellerManagement__statNote,
.sellerManagement__drawerEyebrow,
.sellerManagement__detailRow span,
.sellerManagement__materialTitle {
  font-size: 13px;
}

.sellerManagement__statValue {
  font-size: 32px;
  line-height: 1.1;
}

.sellerManagement__panel {
  padding: 24px;
}

.sellerManagement__header h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.sellerManagement__header p {
  margin: 0;
}

.sellerManagement__toolbar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) 160px auto auto;
  gap: 12px;
  align-items: center;
  margin: 22px 0 18px;
}

.sellerManagement__search {
  width: 100%;
}

.sellerManagement__sellerCell {
  display: grid;
  gap: 4px;
}

.sellerManagement__levelBadge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 64px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(224, 106, 60, 0.12);
  color: var(--color-primary);
  font-weight: 600;
}

.sellerManagement__actions {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.sellerManagement__more {
  display: inline-flex;
  align-items: center;
  color: var(--color-primary);
  cursor: pointer;
}

.sellerManagement__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.sellerManagement__drawer {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.sellerManagement__drawerHeader,
.sellerManagement__drawerActions {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.sellerManagement__drawerHeader h4 {
  margin: 6px 0 0;
  font-size: 28px;
}

.sellerManagement__drawerActions {
  align-items: center;
}

.sellerManagement__detailList {
  border: 1px solid rgba(215, 220, 226, 0.72);
  border-radius: 18px;
  overflow: hidden;
}

.sellerManagement__detailRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 16px 18px;
  background: #fff;
}

.sellerManagement__detailRow + .sellerManagement__detailRow {
  border-top: 1px solid rgba(226, 231, 236, 0.85);
}

.sellerManagement__detailRow strong {
  color: var(--color-text);
  font-weight: 600;
  text-align: right;
}

.sellerManagement__materials {
  display: grid;
  gap: 12px;
}

.sellerManagement__materials h5 {
  margin: 0;
  font-size: 18px;
}

.sellerManagement__materialGrid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.sellerManagement__materialCard {
  display: grid;
  gap: 10px;
}

.sellerManagement__materialPreview {
  border-radius: 16px;
  overflow: hidden;
  background: rgba(246, 247, 249, 0.92);
  border: 1px solid rgba(223, 227, 233, 0.9);
  min-height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.sellerManagement__materialPreview img {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.sellerManagement__materialFallback {
  color: var(--color-text-soft);
}

.sellerManagement__previewImage {
  width: 100%;
  display: block;
}

.sellerManagement__levelBox {
  display: grid;
  gap: 18px;
}

.sellerManagement__levelHeader h4 {
  margin: 0 0 8px;
  font-size: 24px;
}

.sellerManagement__levelHeader p {
  margin: 0;
  color: var(--color-text-soft);
}

.sellerManagement__levelCurrent {
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(246, 247, 249, 0.92);
  border: 1px solid rgba(223, 227, 233, 0.9);
  color: var(--color-text);
  font-weight: 600;
}

.sellerManagement__levelFooter {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 1200px) {
  .sellerManagement__stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .sellerManagement__toolbar {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .sellerManagement__stats,
  .sellerManagement__toolbar,
  .sellerManagement__materialGrid {
    grid-template-columns: 1fr;
  }

  .sellerManagement__detailRow {
    flex-direction: column;
    align-items: flex-start;
  }

  .sellerManagement__detailRow strong {
    text-align: left;
  }

  .sellerManagement__levelFooter {
    flex-direction: column;
  }
}
</style>
