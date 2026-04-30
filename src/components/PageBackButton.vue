<template>
  <button class="page-back-button" type="button" @click="goBack">
    <span class="page-back-button__icon">&lt;</span>
    <span>{{ label }}</span>
  </button>
</template>

<script>
export default {
  name: 'PageBackButton',
  props: {
    label: {
      type: String,
      default: '返回上一页'
    },
    fallback: {
      type: String,
      default: '/home'
    }
  },
  methods: {
    goBack() {
      if (window.history.length > 1) {
        this.$router.back()
        return
      }
      this.$router.push(this.fallback)
    }
  }
}
</script>

<style scoped>
.page-back-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 16px;
  border: 1px solid rgba(181, 91, 53, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.86);
  color: var(--color-text-soft);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease,
    color 0.2s ease;
}

.page-back-button:hover {
  border-color: rgba(181, 91, 53, 0.28);
  color: var(--color-text);
  box-shadow: 0 10px 24px rgba(31, 24, 18, 0.07);
  transform: translateY(-1px);
}

.page-back-button__icon {
  font-size: 15px;
  line-height: 1;
  font-weight: 700;
}
</style>
