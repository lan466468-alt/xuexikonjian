<template>
  <div class="sellRateManagement page-shell">
    <div class="page-section-heading">
      <div>
        <h3>商家等级管理</h3>
        <p>查看已审核商家的等级信息，并根据经营情况进行调整。</p>
      </div>
    </div>

    <div class="glass-panel sellRateManagement__table" v-loading="pageLoading" element-loading-text="商家等级数据加载中...">
      <el-empty v-if="sellList.length === 0" description="暂无已审核商家"></el-empty>
      <el-table v-else :data="sellList" stripe style="width: 100%">
        <el-table-column type="index" width="56"></el-table-column>
        <el-table-column prop="id" label="ID" width="100"></el-table-column>
        <el-table-column prop="name" label="商家名称" min-width="180"></el-table-column>
        <el-table-column prop="level" label="当前等级" width="160"></el-table-column>
        <el-table-column label="操作" width="160">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleChangeLevel(scope.row)">修改等级</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog title="调整商家等级" :visible.sync="dialogVisible" width="420px" :before-close="handleClose">
      <el-select v-model="level" style="width: 100%">
        <el-option v-for="item in ['1', '2', '3', '4', '5']" :key="item" :label="item" :value="item"></el-option>
      </el-select>
      <span slot="footer" class="dialog-footer">
        <el-button size="mini" @click="dialogVisible = false">取消</el-button>
        <el-button size="mini" type="primary" :loading="submitting" @click="changeLevel">确认修改</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { fetchSellers, updateSeller } from '@/api/admin'

export default {
  name: 'SellRateManagement',
  data() {
    return {
      sellList: [],
      dialogVisible: false,
      level: '5',
      sell: null,
      pageLoading: false,
      submitting: false
    }
  },
  async created() {
    this.pageLoading = true
    try {
      const response = await fetchSellers(this, 1)
      if (response.data.code === 0) {
        this.sellList = (response.data.data.records || []).filter((item) => Number(item.status) === 1)
      }
    } catch (error) {
      this.$message.error(error.message || '商家等级数据加载失败')
    } finally {
      this.pageLoading = false
    }
  },
  methods: {
    handleChangeLevel(row) {
      this.sell = { ...row }
      this.dialogVisible = true
      this.level = String(row.level)
    },
    handleClose() {
      this.$confirm('确认关闭窗口吗？')
        .then(() => {
          this.dialogVisible = false
        })
        .catch(() => {})
    },
    async changeLevel() {
      try {
        await this.$confirm('确认修改该商家的等级吗？')
        this.submitting = true
        const payload = { ...this.sell, level: this.level }
        const response = await updateSeller(this, payload)
        if (response.data.code === 0) {
          const index = this.sellList.findIndex((item) => item.id === payload.id)
          if (index !== -1) {
            this.$set(this.sellList, index, payload)
          }
          this.dialogVisible = false
          this.$message.success('修改成功')
        } else {
          this.$message.error(response.data.message || '修改失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '修改失败，请稍后再试')
        }
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.sellRateManagement {
  margin-top: 18px;
}

.sellRateManagement__table {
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
