<template>
  <div class="addSubtractButton">
    <input v-model.number="quantity" type="number" min="0">
    <div class="addSubtractButton__actions">
      <a class="add" href="javascript:;" @click="handleAdd">+</a>
      <a
        class="sub"
        @click="handleSubtract"
        :class="{ disabled: quantity === 0, actived: quantity > 0 }"
        href="javascript:;"
      >
        -
      </a>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AddSubtractButton',
  data() {
    return {
      quantity: 0
    }
  },
  watch: {
    quantity(value) {
      const next = value < 0 ? 0 : value
      if (next !== value) {
        this.quantity = next
        return
      }
      this.$emit('updateQuantity', next)
    }
  },
  methods: {
    handleAdd() {
      this.quantity++
    },
    handleSubtract() {
      if (this.quantity > 0) {
        this.quantity--
      }
    }
  }
}
</script>

<style scoped>
.addSubtractButton {
  display: inline-flex;
  align-items: center;
  overflow: hidden;
  border: 1px solid var(--color-border);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.82);
}

.addSubtractButton input {
  height: 44px;
  width: 60px;
  border: none;
  text-align: center;
  background: transparent;
  color: var(--color-text);
}

.addSubtractButton__actions {
  display: flex;
  flex-direction: column;
  width: 34px;
  border-left: 1px solid var(--color-border);
}

.addSubtractButton a {
  text-align: center;
  height: 22px;
  line-height: 22px;
  background-color: rgba(198, 79, 43, 0.08);
  text-decoration: none;
  color: var(--color-text);
}

.addSubtractButton a.sub {
  border-top: 1px solid var(--color-border);
}

input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none !important;
  margin: 0;
}

.disabled {
  pointer-events: none;
  color: gray;
  cursor: default;
}

.actived {
  color: var(--color-primary-dark);
}
</style>
