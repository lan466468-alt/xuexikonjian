<template>
  <div class="recharge page-shell">
    <div class="page-section-heading">
      <div>
        <h3>账户充值</h3>
        <p>按用户名搜索账户后，可以快速为用户或商家补充余额。</p>
      </div>
    </div>

    <div class="glass-panel recharge__panel" v-loading="pageLoading" element-loading-text="账户信息处理中...">
      <el-form ref="form" :inline="true" :model="form" class="recharge__filters">
        <el-form-item label="用户名" prop="name">
          <el-input v-model.trim="form.name" placeholder="输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="用户类型" prop="identity">
          <el-select v-model="form.identity" placeholder="用户类型">
            <el-option label="普通用户" value="user"></el-option>
            <el-option label="商家" value="sell"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchUser">查询</el-button>
        </el-form-item>
      </el-form>

      <div v-if="userInfo" class="recharge__info">
        <p><span>用户名：</span>{{ userInfo.name }}</p>
        <p><span>类型：</span>{{ currentIdentity | formatIdentity }}</p>
        <p><span>当前余额：</span>{{ userInfo.wallet }}</p>

        <el-form ref="info" :model="{ rechargeAmount }" :rules="rules" inline>
          <el-form-item label="充值金额" prop="rechargeAmount">
            <el-input v-model="rechargeAmount" type="number" placeholder="输入充值金额"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="recharge">确认充值</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-empty v-else description="先搜索一个需要充值的账户"></el-empty>
    </div>
  </div>
</template>

<script>
import { searchSellers, searchUsers, updateSeller, updateUser } from '@/api/admin'

export default {
  name: 'RechargeManagement',
  data() {
    const checkRechargeAmount = (rule, value, callback) => {
      if (!this.rechargeAmount) {
        callback(new Error('充值金额不能为空'))
        return
      }
      if (Number(this.rechargeAmount) <= 0) {
        callback(new Error('充值金额必须大于 0'))
        return
      }
      callback()
    }

    return {
      form: {
        name: '',
        identity: 'user'
      },
      currentIdentity: '',
      userInfo: null,
      rechargeAmount: '',
      pageLoading: false,
      submitting: false,
      rules: {
        rechargeAmount: [{ validator: checkRechargeAmount, trigger: 'blur' }]
      }
    }
  },
  methods: {
    async searchUser() {
      this.pageLoading = true
      try {
        const payload = { name: this.form.name }
        const requester = this.form.identity === 'user' ? searchUsers : searchSellers
        const response = await requester(this, payload)
        if (response.data.code === 0) {
          if ((response.data.data || []).length === 1) {
            this.userInfo = response.data.data[0]
            this.currentIdentity = this.form.identity
            this.rechargeAmount = ''
            return
          }
          this.userInfo = null
          this.$message.warning('没有找到唯一匹配的账户，请调整搜索条件')
          return
        }
        this.$message.error(response.data.message || '查询失败')
      } catch (error) {
        this.$message.error(error.message || '查询失败')
      } finally {
        this.pageLoading = false
      }
    },
    recharge() {
      this.$refs.info.validate(async (valid) => {
        if (!valid) {
          return false
        }
        this.submitting = true
        try {
          const payload = {
            ...this.userInfo,
            wallet: Number(this.userInfo.wallet) + Number(this.rechargeAmount)
          }
          const requester = this.currentIdentity === 'user' ? updateUser : updateSeller
          const response = await requester(this, payload)
          if (response.data.code === 0) {
            this.userInfo.wallet = payload.wallet
            this.rechargeAmount = ''
            this.$message.success('充值成功')
          } else {
            this.$message.error(response.data.message || '充值失败')
          }
        } catch (error) {
          this.$message.error(error.message || '充值失败')
        } finally {
          this.submitting = false
        }
      })
    }
  },
  filters: {
    formatIdentity(value) {
      if (value === 'user') return '普通用户'
      if (value === 'sell') return '商家'
      return value
    }
  }
}
</script>

<style scoped>
.recharge {
  margin-top: 18px;
}

.recharge__panel {
  padding: 28px;
}

.recharge__filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 18px;
}

.recharge__info {
  margin-top: 18px;
  color: var(--color-text);
}

.recharge__info p {
  margin: 16px 0;
}

.recharge__info span {
  color: var(--color-text-soft);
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
