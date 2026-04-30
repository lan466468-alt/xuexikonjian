<template>
  <div class="shoppingCart page-shell">
    <div class="shoppingCart__header">
      <div class="shoppingCart__titleBlock">
        <PageBackButton class="shoppingCart__back" label="返回首页" fallback="/home" />
        <h1 class="section-title">购物车</h1>
      </div>
      <div class="shoppingCart__tools">
        <button class="shoppingCart__toolButton shoppingCart__toolButton--muted" type="button" @click="handleSetCartItems">
          清空购物车
        </button>
        <button class="shoppingCart__toolButton shoppingCart__toolButton--danger" type="button" @click="handleDeleteCartItem">
          删除选中
        </button>
      </div>
    </div>

    <div class="shoppingCart__table glass-panel">
      <el-empty
        v-if="commodities.length === 0"
        description="购物车还是空的，先去挑几件喜欢的好物吧。"
      ></el-empty>

      <el-table
        v-else
        :data="commodities"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50"></el-table-column>
        <el-table-column label="商品" min-width="260">
          <template slot-scope="scope">
            <div class="shoppingCart__commodity">
              <img
                v-if="commodityImage(scope.row)"
                class="shoppingCart__commodityImage"
                :src="commodityImage(scope.row)"
                :alt="scope.row.name || '商品图片'"
              >
              <div v-else class="shoppingCart__commodityFallback">暂无图片</div>
              <div class="shoppingCart__commodityInfo">
                <strong>{{ scope.row.name || '购物车商品' }}</strong>
                <span>{{ scope.row.shopName || '店铺信息待补充' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" min-width="140">
          <template slot-scope="scope">
            {{ formatterPrice(scope.row) | currency }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="120"></el-table-column>
        <el-table-column label="数量调整" width="180">
          <template slot-scope="scope">
            <div class="shoppingCart__stepper">
              <el-button size="mini" @click="handleSubtract(scope.row)">-</el-button>
              <el-button size="mini" @click="handleAdd(scope.row)">+</el-button>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="小计" min-width="150">
          <template slot-scope="scope">
            {{ formatterAmount(scope.row) | currency }}
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="shoppingCart__footer glass-panel">
      <div>
        <strong>合计 {{ cartTotalPrice | currency }}</strong>
        <p>已选 {{ selectCartItems.length }} 件商品</p>
      </div>
      <button class="brand-button checkout" @click="checkout">去结算</button>
    </div>
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import { deleteCartItems, fetchCartItems, updateCartItem } from '@/api/user-center'
import PageBackButton from '@/components/PageBackButton'
import { resolveImageUrl } from '@/utils/profile'

export default {
  name: 'ShoppingCart',
  components: {
    PageBackButton
  },
  async created() {
    try {
      const response = await fetchCartItems(this, this.user.id, 1)
      if (response.data.code === 0) {
        this.getItems(response.data.data.records || [])
      }
    } catch (error) {
      this.$message.error(error.message || '购物车加载失败')
    }
  },
  data() {
    return {
      cartTotalPrice: 0,
      selectCartItems: []
    }
  },
  computed: {
    ...mapState('cart', {
      commodities: 'items'
    }),
    ...mapState('user', ['user'])
  },
  methods: {
    ...mapMutations('cart', ['getItems', 'reduceItemQuantity', 'deleteCartItem', 'incrementItemQuantity', 'setCartItems', 'getPayItems']),
    commodityImage(row) {
      return resolveImageUrl(row.photoOne || row.commodityPhoto, this.HOST)
    },
    formatterAmount(row) {
      return Number(row.quantity || 0) * Number(row.price || 0) * Number(row.discount || 1)
    },
    formatterPrice(row) {
      return Number(row.discount || 1) * Number(row.price || 0)
    },
    async handleSubtract(row) {
      const quantity = row.quantity - 1
      if (quantity <= 0) {
        try {
          await this.$confirm('确认删除这件商品吗？')
          const response = await deleteCartItems(this, [row])
          if (response.data.code === 0) {
            this.deleteCartItem([row])
          }
        } catch (error) {
          if (error !== 'cancel') {
            this.$message.error(error.message || '删除失败，请稍后再试')
          }
        }
        return
      }

      this.reduceItemQuantity({ id: row.id, quantity: 1 })
      await this.updateShoppingCartItem(row)
    },
    async handleAdd(row) {
      this.incrementItemQuantity({ id: row.id, quantity: 1 })
      await this.updateShoppingCartItem(row)
    },
    updateShoppingCartItem(row) {
      return updateCartItem(this, row)
    },
    handleSelectionChange(val) {
      this.selectCartItems = val
      this.cartTotalPrice = val
        .reduce((total, product) => total + product.price * product.discount * product.quantity, 0)
        .toFixed(2)
    },
    async handleDeleteCartItem() {
      if (this.selectCartItems.length === 0) {
        this.$message.warning('请先选择要删除的商品')
        return
      }

      const response = await deleteCartItems(this, this.selectCartItems)
      if (response.data.code === 0) {
        this.deleteCartItem(this.selectCartItems)
      }
    },
    async handleSetCartItems() {
      try {
        await this.$confirm('确定要清空购物车吗？')
        const response = await deleteCartItems(this, this.commodities)
        if (response.data.code === 0) {
          this.setCartItems()
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '清空失败，请稍后再试')
        }
      }
    },
    checkout() {
      if (this.selectCartItems.length === 0) {
        this.$message.warning('请先选择商品')
        return
      }
      this.getPayItems(this.selectCartItems)
      this.$router.push('/check')
    }
  },
  filters: {
    currency(value) {
      return `¥${Number(value || 0).toFixed(2)}`
    }
  }
}
</script>

<style scoped>
.shoppingCart {
  margin-top: 28px;
  padding-bottom: 40px;
}

.shoppingCart__header,
.shoppingCart__footer {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.shoppingCart__header {
  margin-bottom: 18px;
  padding: 6px 2px 0;
}

.shoppingCart__titleBlock {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.shoppingCart__back {
  align-self: flex-start;
}

.shoppingCart__tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  padding: 10px 14px;
  border: 1px solid rgba(101, 74, 56, 0.08);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.68);
}

.shoppingCart__toolButton {
  min-width: 116px;
  height: 40px;
  padding: 0 18px;
  border: 1px solid transparent;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform var(--transition-fast),
    box-shadow var(--transition-fast),
    border-color var(--transition-fast),
    background var(--transition-fast),
    color var(--transition-fast);
}

.shoppingCart__toolButton:hover {
  transform: translateY(-1px);
}

.shoppingCart__toolButton--muted {
  border-color: rgba(101, 74, 56, 0.1);
  background: rgba(255, 255, 255, 0.9);
  color: var(--color-text);
}

.shoppingCart__toolButton--muted:hover {
  border-color: rgba(181, 91, 53, 0.22);
  box-shadow: 0 10px 22px rgba(31, 24, 18, 0.06);
}

.shoppingCart__toolButton--danger {
  background: rgba(182, 64, 52, 0.1);
  color: var(--color-danger);
}

.shoppingCart__toolButton--danger:hover {
  background: rgba(182, 64, 52, 0.14);
  box-shadow: 0 10px 22px rgba(182, 64, 52, 0.12);
}

.shoppingCart__table {
  margin: 0 0 18px;
  padding: 18px;
}

.shoppingCart__commodity {
  display: flex;
  align-items: center;
  gap: 14px;
}

.shoppingCart__commodityImage,
.shoppingCart__commodityFallback {
  width: 68px;
  height: 68px;
  border-radius: 14px;
}

.shoppingCart__commodityImage {
  object-fit: cover;
}

.shoppingCart__commodityFallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eef1f3;
  color: var(--color-text-faint);
  font-size: 12px;
}

.shoppingCart__commodityInfo {
  display: grid;
  gap: 6px;
}

.shoppingCart__commodityInfo strong {
  color: var(--color-text);
  font-size: 15px;
}

.shoppingCart__commodityInfo span {
  color: var(--color-text-soft);
  font-size: 13px;
}

.shoppingCart__stepper {
  display: flex;
  gap: 8px;
}

.shoppingCart__footer {
  padding: 22px 24px;
}

.shoppingCart__footer strong {
  display: block;
  font-size: 24px;
}

.shoppingCart__footer p {
  margin: 6px 0 0;
  color: var(--color-text-soft);
}

.checkout {
  min-width: 148px;
  height: 50px;
  font-weight: 700;
}

@media (max-width: 900px) {
  .shoppingCart__header,
  .shoppingCart__footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .shoppingCart__titleBlock {
    width: 100%;
  }

  .shoppingCart__tools {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
