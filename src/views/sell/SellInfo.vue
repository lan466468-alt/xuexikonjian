<template>
  <div class="sellInfo" v-loading="pageLoading" element-loading-text="商家信息加载中...">
    <section class="sellInfo__hero glass-panel">
      <div class="sellInfo__heroMain">
        <div class="sellInfo__heroCopy">
          <h1 class="section-title">{{ profile.name || (sell && sell.name) || '商家信息' }}</h1>
          <p class="sellInfo__heroHint">在这里统一查看结算信息、商家资料和资质材料，方便日常经营时随时核对与更新。</p>
        </div>

        <div class="sellInfo__heroActions">
          <button class="ghost-button sellInfo__headerAction" type="button" @click="openEditDialog">编辑资料与资质</button>
          <button class="ghost-button sellInfo__headerAction" type="button" @click="passwordDialogVisible = true">账户设置</button>
        </div>
      </div>

      <div class="sellInfo__heroStats">
        <article class="sellInfo__statCard">
          <span>钱包余额</span>
          <strong>{{ wallet | currency }}</strong>
        </article>
        <article class="sellInfo__statCard">
          <span>当前等级</span>
          <strong>Lv. {{ level }}</strong>
        </article>
        <article class="sellInfo__statCard">
          <span>审核状态</span>
          <strong>{{ formatStatus(profile.status) }}</strong>
        </article>
      </div>
    </section>

    <section class="sellInfo__grid">
      <article class="sellInfo__card glass-panel">
        <div class="sellInfo__cardHeader">
          <h3>商家资料</h3>
          <div class="sellInfo__cardActions">
            <span class="status-chip">编号 #{{ profile.id || '--' }}</span>
            <button class="ghost-button sellInfo__inlineAction" type="button" @click="copySellerId">复制编号</button>
          </div>
        </div>

        <div class="sellInfo__infoGrid">
          <div class="sellInfo__infoItem">
            <span>商家名称</span>
            <strong>{{ profile.name || '未填写' }}</strong>
          </div>
          <div class="sellInfo__infoItem">
            <span>手机号</span>
            <strong>{{ profile.phone || '未填写' }}</strong>
          </div>
          <div class="sellInfo__infoItem">
            <span>性别</span>
            <strong>{{ formatSex(profile.sex) }}</strong>
          </div>
          <div class="sellInfo__infoItem">
            <span>银行卡号</span>
            <strong>{{ maskCard(profile.card) }}</strong>
          </div>
          <div class="sellInfo__infoItem">
            <span>账户状态</span>
            <strong>{{ formatStatus(profile.status) }}</strong>
          </div>
          <div class="sellInfo__infoItem">
            <span>店铺负责人</span>
            <strong>{{ profile.name || '未填写' }}</strong>
          </div>
        </div>
      </article>

      <article class="sellInfo__card glass-panel">
        <div class="sellInfo__cardHeader">
          <h3>资质材料</h3>
          <span class="sellInfo__cardHint">支持点击查看大图</span>
        </div>

        <div class="sellInfo__licenseGrid">
          <div v-for="item in materialItems" :key="item.key" class="sellInfo__licenseCard">
            <span class="sellInfo__licenseTitle">{{ item.label }}</span>
            <div class="sellInfo__licenseMedia" @click="previewImage(profile[item.key])">
              <img v-if="profile[item.key]" :src="HOST + profile[item.key]" :alt="item.label">
              <div v-else class="sellInfo__licenseFallback">暂无图片</div>
            </div>
            <div class="sellInfo__licenseMeta">
              <strong>{{ materialDisplayStatus(item.key) }}</strong>
              <span>最近同步：{{ syncTimeText }}</span>
            </div>
          </div>
        </div>
      </article>
    </section>

    <el-dialog :visible.sync="dialogVisible" width="780px" append-to-body class="sellInfo__dialog">
      <div class="sellInfo__dialogHead">
        <h3>编辑资料与资质</h3>
        <p>更新联系人、结算信息和资质材料后，当前页面会同步展示最新内容。</p>
      </div>

      <div class="sellInfo__dialogBody">
        <el-form ref="profileForm" :model="form" :rules="rules" label-position="top" class="sellInfo__form">
          <div class="sellInfo__formSection">
            <h4>商家资料</h4>
            <div class="sellInfo__formGrid">
              <el-form-item label="商家名称" prop="name">
                <el-input v-model.trim="form.name" maxlength="20" placeholder="请输入商家名称"></el-input>
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model.trim="form.phone" maxlength="11" placeholder="请输入常用联系电话"></el-input>
              </el-form-item>
              <el-form-item label="性别" prop="sex">
                <el-select v-model="form.sex" placeholder="请选择性别">
                  <el-option label="男" :value="0"></el-option>
                  <el-option label="女" :value="1"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="银行卡号" prop="card">
                <el-input v-model.trim="form.card" maxlength="30" placeholder="请输入结算银行卡号"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="sellInfo__formSection">
            <div class="sellInfo__sectionHead">
              <h4>资质材料</h4>
              <span class="sellInfo__sectionHint">更换后保存即可同步生效</span>
            </div>

            <div class="sellInfo__materialGrid">
              <div v-for="item in materialItems" :key="item.key" class="sellInfo__materialCard">
                <div class="sellInfo__materialPreview">
                  <img v-if="materialPreview(item.key)" :src="materialPreview(item.key)" :alt="item.label">
                  <div v-else class="sellInfo__licenseFallback">暂无图片</div>
                </div>
                <div class="sellInfo__materialMeta">
                  <strong>{{ item.label }}</strong>
                  <span>{{ materialStatus(item.key) }}</span>
                  <span>最近同步：{{ materialSyncText(item.key) }}</span>
                </div>
                <el-upload
                  class="sellInfo__upload"
                  action=""
                  :show-file-list="false"
                  :auto-upload="false"
                  :on-change="(file) => handleMaterialChange(item.key, file)"
                >
                  <button class="ghost-button sellInfo__uploadButton" type="button">更换图片</button>
                </el-upload>
              </div>
            </div>
          </div>
        </el-form>
      </div>

      <div slot="footer" class="sellInfo__dialogFooter">
        <button class="ghost-button sellInfo__action" type="button" @click="dialogVisible = false">取消</button>
        <button class="ghost-button sellInfo__action sellInfo__action--confirm" type="button" :disabled="submitLoading" @click="submitProfile">
          {{ submitLoading ? '保存中...' : '保存修改' }}
        </button>
      </div>
    </el-dialog>

    <el-dialog :visible.sync="previewVisible" width="520px" append-to-body>
      <img :src="previewUrl" alt="资质图片预览" class="sellInfo__previewImage">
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
import PasswordDialog from '@/components/PasswordDialog'
import { persistAuth } from '../../utils/auth'
import { changeSellerPassword, fetchSellerInfo, updateSellerProfile, uploadSellerMaterial } from '../../api/seller'
import { logoutAndRedirect } from '../../utils/session'

const createEmptyProfile = () => ({
  id: null,
  name: '',
  phone: '',
  sex: 0,
  card: '',
  status: 0,
  wallet: 0,
  level: 0,
  license: '',
  idCardUp: '',
  idCardBack: ''
})

const createEmptyMaterials = () => ({
  license: '',
  idCardUp: '',
  idCardBack: ''
})

const createEmptyMaterialTimes = () => ({
  license: '',
  idCardUp: '',
  idCardBack: ''
})

export default {
  name: 'SellInfo',
  components: {
    PasswordDialog
  },
  data() {
    return {
      profile: createEmptyProfile(),
      form: {
        id: null,
        name: '',
        phone: '',
        sex: 0,
        card: ''
      },
      materialForm: createEmptyMaterials(),
      materialFiles: {
        license: null,
        idCardUp: null,
        idCardBack: null
      },
      materialUpdatedAt: createEmptyMaterialTimes(),
      lastSyncedAt: '',
      wallet: 0,
      level: 0,
      pageLoading: false,
      dialogVisible: false,
      passwordDialogVisible: false,
      submitLoading: false,
      passwordLoading: false,
      previewVisible: false,
      previewUrl: '',
      materialItems: [
        { key: 'license', label: '营业执照' },
        { key: 'idCardUp', label: '身份证正面' },
        { key: 'idCardBack', label: '身份证反面' }
      ],
      rules: {
        name: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1\\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        card: [{ required: true, message: '请输入银行卡号', trigger: 'blur' }]
      }
    }
  },
  computed: {
    ...mapState('user', { sell: 'sell' }),
    syncTimeText() {
      return this.lastSyncedAt || '刚刚'
    }
  },
  async created() {
    await this.loadProfile()
    this.syncSettingPanel(this.$route.query.setting)
  },
  watch: {
    '$route.query.setting'(value) {
      this.syncSettingPanel(value)
    }
  },
  methods: {
    ...mapMutations('user', ['saveSell']),
    async loadProfile() {
      this.pageLoading = true
      try {
        const response = await fetchSellerInfo(this, this.sell.id)
        if (response.data.code === 0) {
          this.profile = Object.assign(createEmptyProfile(), response.data.data || {})
          this.wallet = this.profile.wallet || 0
          this.level = this.profile.level || 0
          this.lastSyncedAt = this.formatDateTime(new Date())
          this.resetForm()
        } else {
          this.$message.error(response.data.message || '商家信息加载失败')
        }
      } catch (error) {
        this.$message.error(error.message || '商家信息加载失败')
      } finally {
        this.pageLoading = false
      }
    },
    resetForm() {
      this.form = {
        id: this.profile.id,
        name: this.profile.name || '',
        phone: this.profile.phone || '',
        sex: Number(this.profile.sex || 0),
        card: this.profile.card || ''
      }
      this.materialForm = {
        license: this.profile.license || '',
        idCardUp: this.profile.idCardUp || '',
        idCardBack: this.profile.idCardBack || ''
      }
      this.materialFiles = {
        license: null,
        idCardUp: null,
        idCardBack: null
      }
      this.materialUpdatedAt = createEmptyMaterialTimes()
    },
    syncSettingPanel(value) {
      if (value === 'password') {
        this.passwordDialogVisible = true
      }
    },
    openEditDialog() {
      this.resetForm()
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.profileForm) {
          this.$refs.profileForm.clearValidate()
        }
      })
    },
    materialPreview(key) {
      const path = this.materialForm[key]
      if (!path) {
        return ''
      }
      if (String(path).startsWith('blob:') || String(path).startsWith('data:')) {
        return path
      }
      return this.HOST + path
    },
    materialDisplayStatus(key) {
      return this.profile[key] ? '已上传' : '待补充'
    },
    materialStatus(key) {
      return this.materialFiles[key] ? '已选择新图片，保存后生效' : '当前展示中'
    },
    materialSyncText(key) {
      return this.materialUpdatedAt[key] || this.syncTimeText
    },
    handleMaterialChange(key, file) {
      const rawFile = file.raw || file
      this.materialFiles[key] = rawFile
      this.materialForm[key] = URL.createObjectURL(rawFile)
      this.materialUpdatedAt = Object.assign({}, this.materialUpdatedAt, {
        [key]: this.formatDateTime(new Date())
      })
    },
    async uploadMaterialIfNeeded(key) {
      if (!this.materialFiles[key]) {
        return this.profile[key]
      }
      const formData = new FormData()
      formData.append('file', this.materialFiles[key])
      formData.append('sellerId', this.profile.id)
      const response = await uploadSellerMaterial(this, formData)
      if (response.data.code !== 0) {
        throw new Error(response.data.message || '资质图片上传失败')
      }
      return response.data.data
    },
    submitProfile() {
      this.$refs.profileForm.validate(async (valid) => {
        if (!valid) {
          return
        }
        this.submitLoading = true
        try {
          const [license, idCardUp, idCardBack] = await Promise.all([
            this.uploadMaterialIfNeeded('license'),
            this.uploadMaterialIfNeeded('idCardUp'),
            this.uploadMaterialIfNeeded('idCardBack')
          ])

          const payload = {
            id: this.form.id,
            name: this.form.name,
            phone: this.form.phone,
            sex: Number(this.form.sex),
            card: this.form.card,
            license,
            idCardUp,
            idCardBack
          }
          const response = await updateSellerProfile(this, payload)
          if (response.data.code === 0) {
            this.profile = Object.assign({}, this.profile, payload)
            const nextSell = Object.assign({}, this.sell, {
              name: payload.name,
              phone: payload.phone,
              sex: payload.sex,
              card: payload.card,
              license: payload.license,
              idCardUp: payload.idCardUp,
              idCardBack: payload.idCardBack
            })
            this.saveSell(nextSell)
            persistAuth('sell', nextSell)
            this.lastSyncedAt = this.formatDateTime(new Date())
            this.dialogVisible = false
            this.$message.success('商家资料已更新')
          } else {
            this.$message.error(response.data.message || '保存失败')
          }
        } catch (error) {
          this.$message.error(error.message || '保存失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    formatSex(value) {
      return Number(value) === 1 ? '女' : '男'
    },
    formatStatus(value) {
      const map = {
        0: '审核中',
        1: '正常',
        2: '审核未通过'
      }
      return map[value] || '未知'
    },
    maskCard(value) {
      if (!value) {
        return '未填写'
      }
      const stringValue = String(value)
      if (stringValue.length < 8) {
        return stringValue
      }
      return `${stringValue.slice(0, 4)} **** **** ${stringValue.slice(-4)}`
    },
    formatDateTime(date) {
      const current = date instanceof Date ? date : new Date(date)
      const year = current.getFullYear()
      const month = String(current.getMonth() + 1).padStart(2, '0')
      const day = String(current.getDate()).padStart(2, '0')
      const hour = String(current.getHours()).padStart(2, '0')
      const minute = String(current.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    previewImage(path) {
      if (!path) {
        return
      }
      this.previewUrl = this.HOST + path
      this.previewVisible = true
    },
    async submitPassword(payload) {
      this.passwordLoading = true
      try {
        const response = await changeSellerPassword(this, payload)
        if (response.data.code === 0) {
          this.passwordDialogVisible = false
          this.$message.success('密码修改成功，请重新登录')
          logoutAndRedirect({ redirect: '/login', query: { identity: 'sell' }, force: true })
          return
        }
        this.$message.error(response.data.message || '密码修改失败')
      } catch (error) {
        this.$message.error(error.message || '密码修改失败')
      } finally {
        this.passwordLoading = false
      }
    },
    async copySellerId() {
      const text = `商家编号：${this.profile.id || '--'}`
      try {
        await navigator.clipboard.writeText(text)
        this.$message.success('商家编号已复制')
      } catch (error) {
        this.$message.info(text)
      }
    }
  },
  filters: {
    currency(value) {
      return `¥ ${Number(value || 0).toFixed(2)}`
    }
  }
}
</script>

<style scoped>
.sellInfo {
  display: grid;
  gap: 20px;
}

.sellInfo__hero {
  display: grid;
  gap: 22px;
  padding: 30px 32px;
}

.sellInfo__heroMain {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}

.sellInfo__heroCopy {
  display: grid;
  gap: 10px;
}

.sellInfo__heroHint {
  max-width: 660px;
  margin: 0;
  color: var(--color-text-soft);
  line-height: 1.8;
}

.sellInfo__heroActions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.sellInfo__heroActions .sellInfo__headerAction:last-child {
  display: none;
}

.sellInfo__headerAction,
.sellInfo__inlineAction {
  min-height: 38px;
  min-width: 108px;
  border-color: rgba(181, 91, 53, 0.16);
  background: rgba(255, 250, 245, 0.88);
  color: var(--color-primary-strong);
}

.sellInfo__headerAction:hover,
.sellInfo__inlineAction:hover {
  border-color: rgba(181, 91, 53, 0.24);
  background: rgba(255, 243, 234, 0.96);
  color: var(--color-primary-strong);
}

.sellInfo__action {
  min-height: 44px;
  min-width: 118px;
}

.sellInfo__action--confirm {
  border-color: rgba(181, 91, 53, 0.22);
  background: rgba(255, 244, 235, 0.96);
  color: var(--color-primary-strong);
}

.sellInfo__action--confirm:hover {
  border-color: rgba(181, 91, 53, 0.28);
  background: rgba(255, 238, 226, 1);
  color: var(--color-primary-strong);
}

.sellInfo__heroStats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.sellInfo__statCard {
  display: grid;
  gap: 8px;
  padding: 18px 20px;
  border-radius: 22px;
  background: rgba(255, 248, 240, 0.88);
}

.sellInfo__statCard span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.sellInfo__statCard strong {
  color: var(--color-primary-strong);
  font-size: 28px;
}

.sellInfo__grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 1fr);
  gap: 20px;
}

.sellInfo__card {
  padding: 26px;
}

.sellInfo__cardHeader {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.sellInfo__cardHeader h3 {
  margin: 0;
  font-size: 24px;
}

.sellInfo__cardActions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.sellInfo__cardHint {
  color: var(--color-text-soft);
  font-size: 13px;
}

.sellInfo__infoGrid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.sellInfo__infoItem {
  display: grid;
  gap: 8px;
  padding: 16px 18px;
  border: 1px solid var(--color-border);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.76);
}

.sellInfo__infoItem span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.sellInfo__infoItem strong {
  line-height: 1.7;
}

.sellInfo__licenseGrid,
.sellInfo__materialGrid {
  display: grid;
  gap: 16px;
}

.sellInfo__licenseGrid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.sellInfo__licenseCard,
.sellInfo__materialCard {
  display: grid;
  gap: 10px;
}

.sellInfo__licenseTitle {
  color: var(--color-text-soft);
  font-size: 13px;
}

.sellInfo__licenseMedia,
.sellInfo__materialPreview {
  height: 150px;
  overflow: hidden;
  border-radius: 20px;
  background: #f1e8de;
  cursor: pointer;
}

.sellInfo__licenseMedia img,
.sellInfo__materialPreview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.sellInfo__licenseMeta,
.sellInfo__materialMeta {
  display: grid;
  gap: 4px;
}

.sellInfo__licenseMeta strong,
.sellInfo__materialMeta strong {
  font-size: 15px;
}

.sellInfo__licenseMeta span,
.sellInfo__materialMeta span {
  color: var(--color-text-soft);
  font-size: 12px;
}

.sellInfo__licenseFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: var(--color-text-soft);
}

.sellInfo__dialog :deep(.el-dialog) {
  border-radius: 28px;
  overflow: hidden;
}

.sellInfo__dialog :deep(.el-dialog__header) {
  display: none;
}

.sellInfo__dialog :deep(.el-dialog__body) {
  padding: 0;
}

.sellInfo__dialogHead {
  padding: 26px 28px 10px;
}

.sellInfo__dialogHead h3 {
  margin: 0 0 8px;
  font-size: 28px;
}

.sellInfo__dialogHead p {
  margin: 0;
  color: var(--color-text-soft);
}

.sellInfo__dialogBody {
  padding: 0 28px 18px;
}

.sellInfo__form {
  display: grid;
  gap: 24px;
}

.sellInfo__formSection {
  display: grid;
  gap: 16px;
}

.sellInfo__formSection h4 {
  margin: 0;
  font-size: 18px;
}

.sellInfo__sectionHead {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.sellInfo__sectionHint {
  color: var(--color-text-soft);
  font-size: 13px;
}

.sellInfo__formGrid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 18px;
}

.sellInfo__materialGrid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.sellInfo__uploadButton {
  width: 100%;
  min-height: 38px;
}

.sellInfo__upload {
  width: 100%;
}

.sellInfo__upload :deep(.el-upload) {
  width: 100%;
}

.sellInfo__dialogFooter {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 28px 28px;
}

.sellInfo__previewImage {
  display: block;
  width: 100%;
  border-radius: 18px;
}

@media (max-width: 960px) {
  .sellInfo__heroMain,
  .sellInfo__grid {
    grid-template-columns: 1fr;
    flex-direction: column;
    align-items: stretch;
  }

  .sellInfo__heroActions {
    justify-content: flex-start;
  }

  .sellInfo__licenseGrid,
  .sellInfo__materialGrid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .sellInfo__heroStats,
  .sellInfo__infoGrid,
  .sellInfo__formGrid {
    grid-template-columns: 1fr;
  }

  .sellInfo__cardActions,
  .sellInfo__dialogFooter,
  .sellInfo__sectionHead {
    justify-content: stretch;
  }

  .sellInfo__headerAction,
  .sellInfo__inlineAction,
  .sellInfo__action {
    width: 100%;
  }
}
</style>
