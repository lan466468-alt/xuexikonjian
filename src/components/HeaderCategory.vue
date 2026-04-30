<template>
  <div class="category">
    <router-link
      v-for="category in categories"
      :key="category.id"
      class="category__link"
      :class="{ 'category__link--active': Number($route.params.id) === category.id }"
      :to="'/kind/' + category.id"
    >
      {{ category.name }}
    </router-link>
  </div>
</template>

<script>
import { fetchKinds } from '@/api/commerce'

export default {
  name: 'HeaderCategory',
  data() {
    return {
      categories: []
    }
  },
  async created() {
    try {
      const response = await fetchKinds(this)
      if (response.data.code === 0) {
        this.categories = response.data.data || []
      }
    } catch (error) {
      this.$message.error(error.message || '分类加载失败')
    }
  }
}
</script>

<style scoped>
.category {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  width: 100%;
}

.category__link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 38px;
  padding: 0 16px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.94);
  color: var(--color-text-soft);
  font-size: 14px;
  transition: transform var(--transition-fast), border-color var(--transition-fast), background var(--transition-fast), color var(--transition-fast);
}

.category__link:hover {
  transform: translateY(-1px);
  border-color: rgba(224, 106, 60, 0.18);
  color: var(--color-primary-strong);
}

.category__link--active {
  border-color: transparent;
  background: linear-gradient(135deg, var(--color-primary), #ee8a59);
  color: #fff;
  box-shadow: 0 12px 22px rgba(224, 106, 60, 0.16);
}
</style>
