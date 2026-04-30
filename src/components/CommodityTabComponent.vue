<template>
  <div class="tabComponent">
    <button
      v-for="tab in tabs"
      :key="tab.title"
      :class="['tab-button', { active: currentTab === tab.title }]"
      @click="currentTab = tab.title"
    >
      {{ tab.displayName }}
    </button>

    <keep-alive>
      <component :is="currentTabComponent" :content="content" class="tab"></component>
    </keep-alive>
  </div>
</template>

<script>
import CommodityIntroduction from './CommodityIntroduction'

export default {
  name: 'TabComponent',
  props: {
    content: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      currentTab: 'introduction',
      tabs: [
        { title: 'introduction', displayName: '商品介绍' },
        { title: 'comment', displayName: '商品评价' },
        { title: 'qa', displayName: '商品问答' }
      ]
    }
  },
  components: {
    CommodityIntroduction,
    CommodityComment: () => import('./CommodityCommentList'),
    CommodityQa: () => import('./CommodityQA')
  },
  computed: {
    currentTabComponent() {
      return 'Commodity-' + this.currentTab
    }
  }
}
</script>

<style scoped>
.tabComponent {
  width: 100%;
  text-align: left;
}

.tab-button {
  min-height: 42px;
  padding: 0 18px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  cursor: pointer;
  background: rgba(248, 249, 250, 0.9);
  margin-right: 10px;
  color: var(--color-text-soft);
  font-weight: 600;
  transition:
    background var(--transition-fast),
    border-color var(--transition-fast),
    color var(--transition-fast),
    box-shadow var(--transition-fast);
}

.tab-button:hover {
  background: rgba(255, 255, 255, 0.98);
  border-color: rgba(224, 106, 60, 0.16);
  color: var(--color-text);
  box-shadow: var(--shadow-card);
}

.tab-button.active {
  background: rgba(255, 243, 236, 1);
  border-color: rgba(224, 106, 60, 0.18);
  color: var(--color-primary-strong);
}

.tab {
  margin-top: 18px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  background: rgba(255, 255, 255, 0.82);
}
</style>
