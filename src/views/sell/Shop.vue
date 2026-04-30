<template>
  <div class="shop" v-loading="panelLoading" element-loading-text="店铺数据加载中...">
    <section class="shop__sectionHeader">
      <div>
        <h2 class="section-title">{{ sell.name }} 的店铺</h2>
        <p class="section-subtitle">统一查看待审商品、已下架商品和当前在售内容，方便持续维护店铺展示。</p>
      </div>
      <el-button class="shop__addButton" icon="el-icon-plus" size="mini" @click="addCommodity">添加商品</el-button>
    </section>

    <Dialog
      :dialogVisible="dialogVisible"
      :addFlag="addFlag"
      :form="form"
      @update="update"
      @dialogHide="dialogHide"
      @submitted="refreshPanels"
    />

    <section class="shop__panel glass-panel">
      <h3>待审核商品</h3>
      <el-empty v-if="waitCheck.length === 0" description="暂无待审核商品"></el-empty>
      <CommodityList
        v-else
        :list="waitCheck"
        :isNeedMask="true"
        @update="update"
        @updateCommodity="updateCommodity"
        @refresh="refreshPanels"
      />
    </section>

    <section class="shop__panel glass-panel">
      <h3>已下架商品</h3>
      <el-empty v-if="soldOut.length === 0" description="暂无已下架商品"></el-empty>
      <CommodityList
        v-else
        :list="soldOut"
        @update="update"
        @updateCommodity="updateCommodity"
        @refresh="refreshPanels"
      />
    </section>

    <section class="shop__panel">
      <h3>店铺在售</h3>
      <Commodities />
    </section>
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import CommodityList from '../../components/CommodityList.vue'
import Dialog from '../../components/Dialog.vue'
import Commodities from '../Commodities.vue'
import { fetchCommodities } from '../../api/commerce'

export default {
  name: 'Shop',
  components: { Commodities, CommodityList, Dialog },
  data() {
    return {
      form: {},
      dialogVisible: false,
      addFlag: true,
      item: {},
      panelLoading: false
    }
  },
  computed: {
    ...mapState(['waitCheck', 'soldOut']),
    ...mapState('user', ['sell'])
  },
  async created() {
    await this.refreshPanels()
  },
  methods: {
    ...mapMutations(['getWaitCheck', 'getSoldOut']),
    addCommodity() {
      this.form = {
        shopId: '',
        name: '校园数码好物',
        kindId: '1',
        price: '299',
        discount: '1',
        instruction: '成色良好，功能正常，适合日常学习和生活使用。',
        bargain: false
      }
      this.addFlag = true
      this.dialogVisible = true
    },
    async refreshPanels() {
      this.panelLoading = true
      try {
        await Promise.all([this.getWaitCheckList(), this.getSoldOutList()])
      } finally {
        this.panelLoading = false
      }
    },
    async getWaitCheckList() {
      try {
        const response = await fetchCommodities(this, { status: [0], shop_id: [this.$route.params.id] })
        if (response.data.code === 0) {
          this.getWaitCheck(response.data.data.records || [])
        }
      } catch (error) {
        this.$message.error(error.message || '待审核商品加载失败')
      }
    },
    async getSoldOutList() {
      try {
        const response = await fetchCommodities(this, { status: [3], shop_id: [this.$route.params.id] })
        if (response.data.code === 0) {
          this.getSoldOut(response.data.data.records || [])
        }
      } catch (error) {
        this.$message.error(error.message || '已下架商品加载失败')
      }
    },
    dialogHide() {
      this.dialogVisible = false
    },
    updateCommodity(item) {
      this.item = item
      this.form = Object.assign({}, item)
      this.addFlag = false
      this.dialogVisible = true
    },
    update(item) {
      this.item = item
    }
  }
}
</script>

<style scoped>
.shop {
  color: var(--color-text);
}

.shop__sectionHeader {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 18px;
}

.shop__sectionHeader .section-title {
  margin: 0;
}

.shop__panel {
  margin-bottom: 22px;
  padding: 24px;
}

.shop__addButton {
  min-width: 118px;
  min-height: 42px;
  border: none;
  border-radius: 999px;
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary), #d67d46);
  box-shadow: 0 16px 30px rgba(193, 112, 63, 0.24);
}

.shop__addButton:hover,
.shop__addButton:focus {
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary-strong), #cc6d35);
}

.shop h3 {
  margin: 0 0 18px;
  text-align: left;
}

@media (max-width: 900px) {
  .shop__sectionHeader {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
