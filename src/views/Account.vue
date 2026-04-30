<template>
  <div class="account page-shell" v-loading="pageLoading" element-loading-text="个人中心加载中...">
    <section class="account__hero">
      <div class="account__heroTop">
        <PageBackButton label="返回首页" fallback="/home" />
      </div>
      <div class="account__heroCopy">
        <h1 class="section-title">个人中心</h1>
        <p class="section-subtitle">在这里管理你的资料、查看最近订单，也能快速掌握账户状态和常用信息。</p>
      </div>
    </section>

    <section class="account__content">
      <aside class="account__profilePanel">
        <div class="account__profileHead">
          <div class="account__avatarWrap">
            <img v-if="avatarUrl" class="account__avatarImage" :src="avatarUrl" alt="用户头像">
            <div v-else class="account__avatarPlaceholder">{{ userInitial }}</div>
          </div>

          <div class="account__profileMain">
            <h2>{{ profile.name || '未设置昵称' }}</h2>
            <p>{{ cityText }} · {{ sexText }}</p>
          </div>

          <div class="account__actionRow">
            <button class="account__textAction" type="button" @click="triggerAvatarUpload">更换头像</button>
            <button class="account__textAction" type="button" @click="openEditDialog">编辑资料</button>
            <button class="account__textAction" type="button" @click="passwordDialogVisible = true">账户设置</button>
          </div>

          <input
            ref="avatarInput"
            class="account__hiddenInput"
            type="file"
            accept="image/*"
            @change="handleAvatarChange"
          >
        </div>

        <div class="account__assetRow">
          <article class="account__assetItem">
            <span>钱包余额</span>
            <strong>{{ wallet | currency }}</strong>
          </article>
          <article class="account__assetItem">
            <span>当前积分</span>
            <strong>{{ points | points }}</strong>
          </article>
        </div>

        <div class="account__infoList">
          <div class="account__infoItem">
            <span>手机号</span>
            <strong>{{ profile.phone || '暂未填写' }}</strong>
          </div>
          <div class="account__infoItem">
            <span>邮箱</span>
            <strong>{{ profile.email || '暂未填写' }}</strong>
          </div>
          <div class="account__infoItem">
            <span>银行卡号</span>
            <strong>{{ maskedCard }}</strong>
          </div>
        </div>

        <button class="account__logout" type="button" @click="handleLogout">退出登录</button>
      </aside>

      <section class="account__dashboard">
        <div class="account__summary">
          <div class="account__summaryCopy">
            <h3>欢迎回来，{{ profile.name || '老朋友' }}</h3>
            <p>最近的订单变化、账户状态和常用信息都集中在这里，查看起来更直观。</p>
          </div>

          <div class="account__summaryStats">
            <article class="account__summaryStat">
              <span>订单数</span>
              <strong>{{ orderCount }}</strong>
            </article>
            <article class="account__summaryStat">
              <span>账户状态</span>
              <strong>{{ statusText }}</strong>
            </article>
            <article class="account__summaryStat">
              <span>所在城市</span>
              <strong>{{ cityText }}</strong>
            </article>
          </div>
        </div>

        <div class="account__orders">
          <div class="account__ordersHead">
            <div>
              <h3>我的订单</h3>
              <p>查看最近订单、付款状态和交易进度。</p>
            </div>
            <button class="ghost-button account__entryButton" type="button" @click="$router.push('/order')">
              查看全部
            </button>
          </div>

          <el-empty v-if="recentOrders.length === 0" description="还没有订单记录，先去看看最近上新的好物吧。"></el-empty>

          <div v-else class="account__orderList">
            <article v-for="order in recentOrders" :key="order.id" class="account__orderItem">
              <div class="account__orderMedia">
                <img
                  v-if="orderImage(order)"
                  class="account__orderImage"
                  :src="orderImage(order)"
                  :alt="order.commodityName || '订单商品'"
                >
                <div v-else class="account__orderFallback">暂无图片</div>
              </div>

              <div class="account__orderBody">
                <h4>{{ order.commodityName || '订单商品' }}</h4>
                <p>{{ order.shopName || '店铺信息待补充' }}</p>
                <div class="account__orderMeta">
                  <span>订单号 #{{ order.id }}</span>
                  <span>数量 {{ order.quantity || 0 }}</span>
                </div>
              </div>

              <div class="account__orderAside">
                <span class="status-chip">{{ formatOrderStatus(order.status) }}</span>
                <strong>{{ order.amount | currency }}</strong>
              </div>
            </article>
          </div>
        </div>
      </section>
    </section>

    <el-dialog
      :visible.sync="dialogVisible"
      width="760px"
      append-to-body
      class="account__dialog"
    >
      <div class="account__dialogHead">
        <h3>编辑个人资料</h3>
        <p>更新昵称、联系方式和城市信息后，当前页面会同步展示最新内容。</p>
      </div>

      <div class="account__dialogBody">
        <el-form ref="profileForm" :model="form" :rules="rules" label-position="top">
          <div class="account__formGrid">
            <el-form-item label="昵称" prop="name">
              <el-input v-model.trim="form.name" maxlength="20" placeholder="请输入昵称"></el-input>
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model.trim="form.phone" maxlength="11" placeholder="请输入手机号"></el-input>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model.trim="form.email" maxlength="40" placeholder="请输入邮箱"></el-input>
            </el-form-item>
            <el-form-item label="城市" prop="city">
              <el-input v-model.trim="form.city" maxlength="20" placeholder="请输入所在城市"></el-input>
            </el-form-item>
            <el-form-item label="性别" prop="sex">
              <el-select v-model="form.sex" placeholder="请选择性别">
                <el-option label="男生" :value="0"></el-option>
                <el-option label="女生" :value="1"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="银行卡号" prop="card">
              <el-input v-model.trim="form.card" maxlength="30" placeholder="请输入银行卡号"></el-input>
            </el-form-item>
          </div>
        </el-form>
      </div>

      <div slot="footer" class="account__dialogFooter">
        <button class="ghost-button account__dialogButton" type="button" @click="dialogVisible = false">取消</button>
        <button
          class="ghost-button account__dialogButton account__dialogButton--confirm"
          type="button"
          :disabled="submitLoading"
          @click="submitProfile"
        >
          {{ submitLoading ? '保存中...' : '保存设置' }}
        </button>
      </div>
    </el-dialog>

    <PasswordDialog
      :visible.sync="passwordDialogVisible"
      title="账户设置"
      :loading="passwordLoading"
      @submit="submitPassword"
    />
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import PageBackButton from '@/components/PageBackButton'
import PasswordDialog from '@/components/PasswordDialog'
import {
  changeUserPassword,
  fetchUserOrders,
  fetchUserProfile,
  updateUserProfile,
  uploadUserAvatar
} from '@/api/user-center'
import { persistAuth } from '@/utils/auth'
import { getUserAvatar, getUserInitial, resolveImageUrl, saveUserAvatar } from '@/utils/profile'
import { logoutAndRedirect } from '@/utils/session'

const createEmptyProfile = () => ({
  id: null,
  name: '',
  phone: '',
  email: '',
  city: '',
  sex: 0,
  card: '',
  wallet: 0,
  points: 0,
  status: 0
})

export default {
  name: 'Account',
  components: {
    PageBackButton,
    PasswordDialog
  },
  data() {
    return {
      pageLoading: false,
      dialogVisible: false,
      passwordDialogVisible: false,
      submitLoading: false,
      passwordLoading: false,
      profile: createEmptyProfile(),
      form: createEmptyProfile(),
      avatarPath: '',
      recentOrders: [],
      orderCount: 0,
      rules: {
        name: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        city: [{ required: true, message: '请输入所在城市', trigger: 'blur' }],
        card: [{ required: true, message: '请输入银行卡号', trigger: 'blur' }]
      }
    }
  },
  computed: {
    ...mapState('user', ['user']),
    avatarUrl() {
      return resolveImageUrl(this.avatarPath, this.HOST)
    },
    userInitial() {
      return getUserInitial(this.profile.name || (this.user && this.user.name))
    },
    cityText() {
      return this.profile.city || '城市待完善'
    },
    sexText() {
      return Number(this.profile.sex) === 1 ? '女生' : '男生'
    },
    maskedCard() {
      if (!this.profile.card) {
        return '暂未填写'
      }
      const value = String(this.profile.card)
      if (value.length < 8) {
        return value
      }
      return `${value.slice(0, 4)} **** **** ${value.slice(-4)}`
    },
    wallet() {
      return Number(this.profile.wallet || 0)
    },
    points() {
      return Number(this.profile.points || 0)
    },
    statusText() {
      const map = {
        0: '审核中',
        1: '状态正常',
        2: '审核未通过'
      }
      return map[this.profile.status] || '状态未知'
    }
  },
  async created() {
    await Promise.all([this.loadProfile(), this.loadOrders()])
  },
  methods: {
    ...mapMutations('user', ['saveUser']),
    async loadProfile() {
      this.pageLoading = true
      try {
        const response = await fetchUserProfile(this, this.user.id)
        if (response.data.code === 0) {
          this.profile = Object.assign(createEmptyProfile(), response.data.data || {})
          this.form = Object.assign({}, this.profile)
          this.avatarPath = getUserAvatar(this.user.id)
          return
        }
        this.$message.error(response.data.message || '个人中心加载失败')
      } catch (error) {
        this.$message.error(error.message || '个人中心加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    async loadOrders() {
      try {
        const response = await fetchUserOrders(this, this.user.id, 1)
        if (response.data.code === 0) {
          const page = response.data.data || {}
          this.orderCount = Number(page.total || 0)
          this.recentOrders = (page.records || []).slice(0, 3)
        }
      } catch (error) {
        this.$message.error(error.message || '订单信息加载失败')
      }
    },
    triggerAvatarUpload() {
      if (this.$refs.avatarInput) {
        this.$refs.avatarInput.click()
      }
    },
    async handleAvatarChange(event) {
      const file = event.target.files && event.target.files[0]
      if (!file) return
      const formData = new FormData()
      formData.append('file', file)
      try {
        const response = await uploadUserAvatar(this, formData)
        if (response.data.code === 0) {
          this.avatarPath = response.data.data
          saveUserAvatar(this.user.id, response.data.data)
          this.$message.success('头像已更新')
        } else {
          this.$message.error(response.data.message || '头像上传失败')
        }
      } catch (error) {
        this.$message.error(error.message || '头像上传失败')
      } finally {
        event.target.value = ''
      }
    },
    openEditDialog() {
      this.form = Object.assign({}, this.profile)
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.profileForm) {
          this.$refs.profileForm.clearValidate()
        }
      })
    },
    submitProfile() {
      this.$refs.profileForm.validate(async (valid) => {
        if (!valid) return
        this.submitLoading = true
        try {
          const payload = {
            id: this.profile.id,
            name: this.form.name,
            phone: this.form.phone,
            email: this.form.email,
            city: this.form.city,
            sex: Number(this.form.sex),
            card: this.form.card
          }
          const response = await updateUserProfile(this, payload)
          if (response.data.code === 0) {
            this.profile = Object.assign({}, this.profile, payload)
            const nextUser = Object.assign({}, this.user, payload)
            this.saveUser(nextUser)
            persistAuth('user', nextUser)
            this.dialogVisible = false
            this.$message.success('个人资料已更新')
            return
          }
          this.$message.error(response.data.message || '保存失败')
        } catch (error) {
          this.$message.error(error.message || '保存失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    async submitPassword(payload) {
      this.passwordLoading = true
      try {
        const response = await changeUserPassword(this, payload)
        if (response.data.code === 0) {
          this.passwordDialogVisible = false
          this.$message.success('密码修改成功，请重新登录')
          logoutAndRedirect({ redirect: '/login', force: true })
          return
        }
        this.$message.error(response.data.message || '密码修改失败')
      } catch (error) {
        this.$message.error(error.message || '密码修改失败')
      } finally {
        this.passwordLoading = false
      }
    },
    orderImage(order) {
      return resolveImageUrl(order.commodityPhoto, this.HOST)
    },
    formatOrderStatus(status) {
      const map = {
        0: '待付款',
        1: '已取消',
        2: '待发货',
        3: '运输中',
        4: '已收货',
        5: '退款审核中',
        6: '已退款',
        7: '拒绝退款',
        8: '已完成'
      }
      return map[status] || '状态更新中'
    },
    handleLogout() {
      logoutAndRedirect({ redirect: '/login', force: true })
    }
  },
  filters: {
    currency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    },
    points(value) {
      return `${Number(value || 0).toFixed(0)} 积分`
    }
  }
}
</script>

<style scoped>
.account {
  display: grid;
  gap: 22px;
  padding-top: 28px;
  padding-bottom: 40px;
}

.account__hero {
  display: grid;
  gap: 12px;
  padding: 8px 2px 2px;
}

.account__heroTop {
  display: flex;
  justify-content: flex-start;
}

.account__heroCopy {
  display: grid;
  gap: 8px;
  max-width: 680px;
}

.account__content {
  display: grid;
  grid-template-columns: minmax(320px, 360px) minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.account__profilePanel,
.account__dashboard {
  background: #fff;
  border-radius: 28px;
  box-shadow: 0 18px 40px rgba(34, 25, 20, 0.06);
  border: 1px solid rgba(225, 218, 211, 0.82);
}

.account__profilePanel {
  display: grid;
  gap: 22px;
  padding: 28px 26px;
}

.account__profileHead {
  display: grid;
  gap: 16px;
  justify-items: center;
}

.account__avatarWrap {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-secondary), #4a958d);
  overflow: hidden;
}

.account__avatarImage {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.account__avatarPlaceholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #fff;
  font-size: 42px;
  font-weight: 700;
}

.account__profileMain {
  display: grid;
  gap: 6px;
  text-align: center;
}

.account__profileMain h2 {
  margin: 0;
  color: #222;
  font-size: 28px;
  line-height: 1.15;
}

.account__profileMain p {
  margin: 0;
  color: var(--color-text-soft);
}

.account__actionRow {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 16px;
  padding-bottom: 2px;
}

.account__textAction {
  padding: 0;
  border: none;
  background: transparent;
  color: var(--color-primary-strong);
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.account__textAction + .account__textAction {
  position: relative;
}

.account__textAction + .account__textAction::before {
  content: '';
  position: absolute;
  left: -8px;
  top: 50%;
  width: 1px;
  height: 12px;
  background: rgba(214, 205, 196, 0.95);
  transform: translateY(-50%);
}

.account__textAction:hover {
  opacity: 0.82;
}

.account__hiddenInput {
  display: none;
}

.account__assetRow {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  padding: 4px 0 8px;
  align-items: start;
}

.account__assetItem {
  display: grid;
  gap: 6px;
  justify-items: start;
  text-align: left;
}

.account__assetItem span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.account__assetItem strong {
  color: var(--color-primary-strong);
  font-size: 24px;
  line-height: 1.1;
}

.account__infoList {
  display: grid;
}

.account__infoItem {
  display: grid;
  grid-template-columns: 92px minmax(0, 1fr);
  align-items: center;
  gap: 16px;
  padding: 22px 0;
  border-bottom: 1px solid rgba(231, 226, 221, 0.9);
}

.account__infoItem:first-child {
  border-top: 1px solid rgba(231, 226, 221, 0.9);
}

.account__infoItem span {
  color: var(--color-text-faint);
  font-size: 13px;
}

.account__infoItem strong {
  color: #222;
  font-size: 15px;
  font-weight: 600;
  text-align: right;
  word-break: break-all;
}

.account__logout {
  min-height: 44px;
  border-radius: 12px;
  border: 1px solid rgba(198, 73, 57, 0.34);
  background: #fff;
  color: var(--color-danger);
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}

.account__logout:hover {
  background: rgba(198, 73, 57, 0.04);
}

.account__dashboard {
  display: grid;
  gap: 18px;
  padding: 24px 26px;
}

.account__summary {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 20px;
  align-items: center;
  padding-bottom: 0;
}

.account__summaryCopy {
  display: grid;
  gap: 8px;
}

.account__summaryCopy h3 {
  margin: 0;
  color: #222;
  font-size: 26px;
  line-height: 1.2;
}

.account__summaryCopy p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.68;
}

.account__summaryStats {
  display: grid;
  grid-template-columns: repeat(3, minmax(132px, 1fr));
  gap: 16px;
}

.account__summaryStat {
  display: grid;
  gap: 6px;
  min-width: 128px;
  padding: 13px 16px;
  border-radius: 16px;
  background: rgba(248, 249, 250, 0.92);
  border: 1px solid rgba(232, 226, 220, 0.88);
}

.account__summaryStat span {
  color: var(--color-text-faint);
  font-size: 12px;
}

.account__summaryStat strong {
  color: #222;
  font-size: 22px;
  line-height: 1.15;
}

.account__orders {
  display: grid;
  gap: 14px;
}

.account__ordersHead {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}

.account__ordersHead h3 {
  margin: 0 0 6px;
  color: #222;
  font-size: 22px;
}

.account__ordersHead p {
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.65;
}

.account__orderList {
  display: grid;
}

.account__orderItem {
  display: grid;
  grid-template-columns: 92px minmax(0, 1fr) auto;
  gap: 18px;
  align-items: center;
  padding: 15px 0;
  border-top: 1px solid rgba(231, 226, 221, 0.9);
}

.account__orderItem:last-child {
  border-bottom: 1px solid rgba(231, 226, 221, 0.9);
}

.account__orderMedia,
.account__orderImage,
.account__orderFallback {
  width: 92px;
  height: 92px;
  border-radius: 18px;
}

.account__orderImage {
  object-fit: cover;
}

.account__orderFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f3f4f6;
  color: var(--color-text-faint);
  font-size: 12px;
}

.account__orderBody {
  display: grid;
  gap: 6px;
  min-width: 0;
}

.account__orderBody h4,
.account__orderBody p {
  margin: 0;
}

.account__orderBody h4 {
  color: #222;
  font-size: 17px;
}

.account__orderBody p,
.account__orderMeta {
  color: var(--color-text-soft);
}

.account__orderMeta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 12px;
  font-size: 13px;
}

.account__orderAside {
  display: grid;
  justify-items: end;
  align-items: end;
  gap: 8px;
}

.account__orderAside strong {
  color: var(--color-primary-strong);
  font-size: 20px;
}

.account__dialogHead h3,
.account__dialogHead p {
  margin: 0;
}

.account__dialogHead {
  display: grid;
  gap: 8px;
}

.account__dialogHead p {
  color: var(--color-text-soft);
  line-height: 1.75;
}

.account__dialogBody {
  margin-top: 24px;
}

.account__formGrid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.account__dialogFooter {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.account__dialogButton {
  min-width: 112px;
  min-height: 42px;
}

.account__dialogButton--confirm {
  border-color: rgba(181, 91, 53, 0.22);
  background: rgba(255, 244, 235, 0.96);
  color: var(--color-primary-strong);
}

.account__dialogButton--confirm:hover {
  border-color: rgba(181, 91, 53, 0.28);
  background: rgba(255, 238, 226, 1);
  color: var(--color-primary-strong);
}

@media (max-width: 1080px) {
  .account__content {
    grid-template-columns: 1fr;
  }

  .account__summary {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .account__assetRow,
  .account__summaryStats,
  .account__formGrid {
    grid-template-columns: 1fr;
  }

  .account__dashboard,
  .account__profilePanel {
    padding: 22px 18px;
  }

  .account__orderItem {
    grid-template-columns: 1fr;
  }

  .account__orderAside,
  .account__ordersHead {
    justify-items: start;
    align-items: flex-start;
    flex-direction: column;
  }

  .account__infoItem {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .account__infoItem strong {
    text-align: left;
  }
}
</style>
