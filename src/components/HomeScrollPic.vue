<template>
  <div class="hero-carousel">
    <el-carousel :interval="4200" height="100%" arrow="always">
      <el-carousel-item v-for="item in imgList" :key="item.id">
        <router-link class="hero-carousel__item" :to="'/commodity/' + item.id">
          <img :src="item.img" :alt="item.title">
          <div class="hero-carousel__overlay">
            <span>{{ item.tag }}</span>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </router-link>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script>
export default {
  name: 'HomeScrollPic',
  data() {
    return {
      imgList: [
        { img: require('../assets/img1.jpg'), id: 32, tag: '精选推荐', title: '数码尖货', desc: '从常用设备到学习装备，轻松发现值得带走的实用好物。' },
        { img: require('../assets/img2.jpg'), id: 31, tag: '日常好物', title: '护理与美妆', desc: '把闲置好物重新流转，也让日常选购更轻松。' },
        { img: require('../assets/img3.jpg'), id: 33, tag: '送礼灵感', title: '礼盒与惊喜', desc: '挑选更有心意的二手好物，让实用与温度同时在线。' },
        { img: require('../assets/img4.jpg'), id: 30, tag: '品质生活', title: '家居设备', desc: '实用家居、清爽布置与生活小电器，都能在这里慢慢发现。' },
        { img: require('../assets/img5.jpg'), id: 29, tag: '轻松入手', title: '日常小物', desc: '适合随手带走的精选小物，让二手挑选不费劲。' }
      ]
    }
  }
}
</script>

<style scoped>
.hero-carousel {
  height: 100%;
  min-height: 420px;
  padding: 4px;
}

.hero-carousel :deep(.el-carousel),
.hero-carousel :deep(.el-carousel__container) {
  height: 100%;
}

.hero-carousel :deep(.el-carousel__arrow) {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.78);
  color: var(--color-text);
  box-shadow: 0 10px 20px rgba(30, 30, 30, 0.08);
}

.hero-carousel :deep(.el-carousel__indicators) {
  bottom: 10px;
}

.hero-carousel :deep(.el-carousel__button) {
  width: 18px;
  height: 4px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.74);
}

.hero-carousel__item {
  position: relative;
  display: block;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: 24px;
  background: #f0f2f4;
}

.hero-carousel__item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-carousel__overlay {
  position: absolute;
  inset: auto 22px 22px 22px;
  padding: 20px 22px;
  border-radius: 20px;
  background: linear-gradient(180deg, rgba(20, 20, 20, 0.08), rgba(20, 20, 20, 0.56));
  color: #fff;
  text-align: left;
}

.hero-carousel__overlay span {
  display: inline-flex;
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.82);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.hero-carousel__overlay strong {
  display: block;
  font-size: 28px;
  line-height: 1.2;
}

.hero-carousel__overlay p {
  max-width: 360px;
  margin: 10px 0 0;
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
  line-height: 1.6;
}

@media (max-width: 640px) {
  .hero-carousel {
    min-height: 320px;
  }

  .hero-carousel__overlay {
    inset: auto 16px 16px 16px;
    padding: 16px 18px;
  }

  .hero-carousel__overlay strong {
    font-size: 22px;
  }
}
</style>
