<template>
  <div class="commodityCard">
    <router-link class="commodityCard__link" :to="sell ? '/shop/commodity/' + item.id : '/commodity/' + item.id">
      <div class="commodityCard__imageWrap">
        <img class="commodityCard__image" :src="HOST + item.photoOne" :alt="item.name">
        <span v-if="discountLabel" class="commodityCard__tag">{{ discountLabel }}</span>
      </div>

      <div class="commodityCard__body">
        <div class="commodityCard__price">
          <strong>{{ item.price * item.discount | currency }}</strong>
          <span v-if="item.discount !== 1">{{ item.price | currency }}</span>
        </div>

        <h3 class="commodityCard__title">{{ item.name }}</h3>

        <div class="commodityCard__shop">
          <span class="commodityCard__shopName">{{ item.shopName }} 店</span>
          <span class="commodityCard__score">评分 {{ item.score || 0 }}</span>
        </div>

        <div class="commodityCard__meta">
          <span>{{ item.evaluationCount || 0 }} 条评价</span>
          <span>库存 {{ item.inventory || 0 }}</span>
        </div>
      </div>
    </router-link>

    <div v-if="isNeedMask" class="mask">
      <div class="mask__actions">
        <el-button v-if="sell" size="mini" @click="checkCommodity(item.id)">查看详情</el-button>
        <el-button v-if="sell" size="mini" @click="emitUpdateCommodity">编辑商品</el-button>
        <el-button v-if="admin" size="mini" @click="auditCommodity('1')">审核通过</el-button>
        <el-button v-if="admin" size="mini" @click="auditCommodity('2')">审核驳回</el-button>
        <el-button size="mini" @click="deleteCommodity">下架商品</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { updateCommodity } from '@/api/commerce'

export default {
  name: 'CommodityCard',
  props: {
    item: {
      type: Object,
      default: () => ({})
    },
    isNeedMask: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    ...mapState('user', ['sell', 'admin']),
    discountLabel() {
      if (!this.item.discount || this.item.discount === 1) {
        return ''
      }
      return `${parseInt(this.item.discount * 10, 10)} 折`
    }
  },
  methods: {
    async deleteCommodity() {
      try {
        await this.$confirm('确认将该商品下架吗？')
        const payload = { ...this.item, status: 3 }
        const response = await updateCommodity(this, payload)
        if (response.data.code === 0) {
          this.$message.success('商品已下架')
          this.$emit('refresh')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '下架失败，请稍后重试')
        }
      }
    },
    checkCommodity(id) {
      this.$router.push('/shop/commodity/' + id)
    },
    emitUpdateCommodity() {
      this.$emit('updateCommodity', this.item)
    },
    async auditCommodity(status) {
      const message = status === '1' ? '确认审核通过该商品吗？' : '确认驳回该商品吗？'
      try {
        await this.$confirm(message)
        const payload = { ...this.item, status }
        const response = await updateCommodity(this, payload)
        if (response.data.code === 0) {
          this.$message.success('操作成功')
          this.$emit('refresh')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '审核失败，请稍后重试')
        }
      }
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
.commodityCard {
  position: relative;
  height: 100%;
  border-radius: var(--radius-lg);
  background: #fff;
  box-shadow: var(--shadow-card);
  overflow: hidden;
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.commodityCard:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hover);
}

.commodityCard__link {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.commodityCard__imageWrap {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background: #eef1f3;
}

.commodityCard__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}

.commodityCard:hover .commodityCard__image {
  transform: scale(1.03);
}

.commodityCard__tag {
  position: absolute;
  top: 14px;
  left: 14px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(224, 106, 60, 0.94);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 10px 18px rgba(224, 106, 60, 0.2);
}

.commodityCard__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 10px;
  padding: 18px 18px 20px;
}

.commodityCard__price {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.commodityCard__price strong {
  color: var(--color-primary);
  font-size: 28px;
  line-height: 1;
  letter-spacing: -0.02em;
}

.commodityCard__price span {
  color: var(--color-text-faint);
  font-size: 13px;
  text-decoration: line-through;
}

.commodityCard__title {
  display: -webkit-box;
  margin: 0;
  overflow: hidden;
  color: var(--color-text);
  font-size: 16px;
  font-weight: 700;
  line-height: 1.55;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.commodityCard__shop,
.commodityCard__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.commodityCard__shop {
  color: var(--color-text-soft);
  font-size: 13px;
}

.commodityCard__shopName {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.commodityCard__score,
.commodityCard__meta {
  color: var(--color-text-faint);
  font-size: 12px;
}

.mask {
  display: none;
  position: absolute;
  inset: 0;
  background: rgba(18, 18, 18, 0.5);
}

.commodityCard:hover .mask {
  display: flex;
  align-items: center;
  justify-content: center;
}

.mask__actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px;
  padding: 18px;
}
</style>
