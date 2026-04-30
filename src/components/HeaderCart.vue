<template>
  <router-link class="headerCart" to="/cart">
    <span class="headerCart__icon"><i class="el-icon-shopping-cart-2"></i></span>
    <span class="headerCart__text">购物车</span>
    <span v-if="cartItemsCount !== 0" class="headerCart__badge">{{ cartItemsCount }}</span>
  </router-link>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'HeaderCart',
  computed: {
    ...mapGetters('cart', {
      cartItemsCount: 'itemsCount'
    })
  }
}
</script>

<style scoped>
.headerCart {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-width: 140px;
  height: 56px;
  padding: 0 22px;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--color-secondary), #3d897f);
  color: #fff;
  box-shadow: 0 12px 24px rgba(45, 123, 116, 0.18);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.headerCart:hover {
  transform: translateY(-1px);
  box-shadow: 0 16px 30px rgba(45, 123, 116, 0.22);
}

.headerCart__icon {
  font-size: 18px;
}

.headerCart__text {
  font-weight: 700;
  letter-spacing: 0.02em;
}

.headerCart__badge {
  min-width: 24px;
  height: 24px;
  padding: 0 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  text-align: center;
  line-height: 24px;
  font-size: 12px;
  font-weight: 700;
}
</style>
