<template>
  <div class="authPage">
    <div class="authPage__backdrop"></div>
    <div class="authPage__scene">
      <span class="authPage__shape authPage__shape--guitar"></span>
      <span class="authPage__shape authPage__shape--camera"></span>
      <span class="authPage__shape authPage__shape--book"></span>
      <span class="authPage__shape authPage__shape--plant"></span>
    </div>

    <div class="authPage__container page-shell">
      <div class="authPage__panel">
        <section class="authPage__intro">
          <div class="authPage__brand">
            <span class="authPage__logo"></span>
            <div>
              <strong>物知音</strong>
              <p>让闲置好物继续发光</p>
            </div>
          </div>

          <div class="authPage__copy">
            <h1>让闲置重获新生，让心仪触手可及</h1>
            <p>一键切换买家、商家与后台身份。在这里，你可以轻松发现高性价比好物，也能快速上架闲置、管理订单。</p>
          </div>
        </section>

        <section class="authCard">
          <div class="authCard__tabs">
            <button
              v-for="option in identityOptions"
              :key="option.value"
              class="authCard__tab"
              :class="{ 'authCard__tab--active': identity === option.value }"
              type="button"
              @click="identity = option.value"
            >
              {{ option.label }}
            </button>
          </div>

          <form class="authCard__form">
            <label class="authCard__field">
              <span class="authCard__icon"><i class="el-icon-user-solid"></i></span>
              <input v-model.trim="name" type="text" placeholder="请输入手机号/用户名">
            </label>

            <label class="authCard__field">
              <span class="authCard__icon"><i class="el-icon-lock"></i></span>
              <input v-model.trim="password" type="password" placeholder="请输入密码">
            </label>

            <button class="authCard__submit" type="submit" @click.prevent="login">登录</button>
          </form>

          <p class="authCard__switch">
            还没账号？
            <router-link :to="identity === 'sell' ? '/sellRegister' : '/register'">立即注册</router-link>
          </p>
        </section>
      </div>
    </div>
  </div>
</template>

<script>
import { mapMutations } from 'vuex'
import { loginByIdentity } from '@/api/auth'
import { persistAuth } from '../utils/auth'

const VALID_IDENTITIES = ['user', 'sell', 'admin']

export default {
  name: 'UserLogin',
  data() {
    return {
      name: '',
      password: '',
      identity: 'user',
      identityOptions: [
        { value: 'user', label: '我是买家' },
        { value: 'sell', label: '我是商家' },
        { value: 'admin', label: '系统后台' }
      ]
    }
  },
  created() {
    this.syncIdentityFromRoute(this.$route.query.identity)
  },
  watch: {
    '$route.query.identity'(value) {
      this.syncIdentityFromRoute(value)
    }
  },
  methods: {
    ...mapMutations('user', ['saveUser', 'saveSell', 'saveAdmin']),
    syncIdentityFromRoute(value) {
      if (VALID_IDENTITIES.includes(value)) {
        this.identity = value
      }
    },
    checkForm() {
      if (!this.name || !this.password) {
        this.$message.warning('账号和密码不能为空')
        return false
      }
      return true
    },
    async login() {
      if (!this.checkForm()) {
        return
      }

      try {
        const response = await loginByIdentity(this, this.identity, {
          name: this.name,
          password: this.password
        })

        if (response.data.code !== 0) {
          this.$message.error(response.data.msg || response.data.message || '登录失败')
          return
        }

        const currentUser = response.data.data
        this.name = ''
        this.password = ''

        if (this.identity === 'user') {
          this.saveUser(currentUser)
          persistAuth('user', currentUser)
          this.$message.success('登录成功')
          this.$router.replace(this.$route.query.redirect || '/home')
          return
        }

        if (this.identity === 'sell') {
          this.saveSell(currentUser)
          persistAuth('sell', currentUser)
          this.$message.success('登录成功')
          this.$router.replace(this.$route.query.redirect || '/shop/dashboard')
          return
        }

        this.saveAdmin(currentUser)
        persistAuth('admin', currentUser)
        this.$message.success('登录成功')
        this.$router.replace('/admin')
      } catch (error) {
        this.$message.error(error.message || '登录失败，请稍后再试')
      }
    }
  }
}
</script>

<style scoped>
.authPage {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(44, 34, 28, 0.28), rgba(44, 34, 28, 0.12)),
    linear-gradient(180deg, #f6efe8 0%, #f2ece6 100%);
}

.authPage__backdrop {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 18% 25%, rgba(210, 145, 97, 0.24), transparent 18%),
    radial-gradient(circle at 78% 22%, rgba(108, 139, 124, 0.18), transparent 20%),
    radial-gradient(circle at 58% 76%, rgba(95, 67, 50, 0.12), transparent 24%);
  filter: blur(12px);
}

.authPage__scene {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.authPage__shape {
  position: absolute;
  border-radius: 24px;
  backdrop-filter: blur(4px);
  box-shadow: 0 22px 36px rgba(30, 22, 18, 0.12);
}

.authPage__shape--guitar {
  left: 10%;
  top: 20%;
  width: 140px;
  height: 320px;
  background: linear-gradient(180deg, rgba(117, 79, 47, 0.35), rgba(69, 48, 34, 0.18));
  border-radius: 80px;
  transform: rotate(-16deg);
}

.authPage__shape--camera {
  left: 24%;
  bottom: 18%;
  width: 180px;
  height: 110px;
  background: rgba(255, 255, 255, 0.18);
}

.authPage__shape--book {
  right: 18%;
  top: 18%;
  width: 180px;
  height: 120px;
  background: rgba(244, 233, 224, 0.34);
  transform: rotate(12deg);
}

.authPage__shape--plant {
  right: 10%;
  bottom: 16%;
  width: 140px;
  height: 180px;
  background: linear-gradient(180deg, rgba(102, 145, 120, 0.22), rgba(77, 114, 93, 0.12));
  border-radius: 32px 32px 48px 48px;
}

.authPage__container {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  min-height: 100vh;
  padding-top: 48px;
  padding-bottom: 48px;
}

.authPage__panel {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(360px, 430px);
  gap: 36px;
  width: min(1180px, 100%);
  padding: 34px;
  border: 1px solid rgba(255, 255, 255, 0.38);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.52);
  box-shadow: 0 24px 60px rgba(30, 22, 18, 0.12);
  backdrop-filter: blur(22px);
}

.authPage__intro {
  display: grid;
  align-content: center;
  gap: 34px;
  padding: 18px 8px;
}

.authPage__brand {
  display: inline-flex;
  align-items: center;
  gap: 16px;
}

.authPage__logo {
  width: 60px;
  height: 60px;
  border-radius: 18px;
  border: 1px solid rgba(225, 216, 206, 0.95);
  background: #fcfaf7 url(../assets/logo.png) center/104% no-repeat;
  box-shadow: 0 16px 30px rgba(57, 42, 30, 0.12);
}

.authPage__brand strong {
  display: block;
  color: #222;
  font-size: 22px;
  font-weight: 800;
}

.authPage__brand p {
  margin: 4px 0 0;
  color: #666;
  font-size: 14px;
}

.authPage__copy {
  display: grid;
  gap: 18px;
  max-width: 560px;
}

.authPage__copy h1 {
  margin: 0;
  color: #222;
  font-size: clamp(34px, 4vw, 52px);
  line-height: 1.16;
  letter-spacing: -0.03em;
}

.authPage__copy p {
  margin: 0;
  color: #666;
  font-size: 16px;
  line-height: 1.9;
}

.authCard {
  display: grid;
  gap: 22px;
  padding: 26px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.74);
  border: 1px solid rgba(255, 255, 255, 0.48);
  box-shadow: 0 18px 38px rgba(30, 22, 18, 0.08);
}

.authCard__tabs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  padding: 6px;
  border-radius: 999px;
  background: rgba(239, 239, 239, 0.7);
}

.authCard__tab {
  min-height: 46px;
  border: none;
  border-radius: 999px;
  background: transparent;
  color: #444;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}

.authCard__tab--active {
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary), #db7b49);
  box-shadow: 0 14px 24px rgba(224, 106, 60, 0.2);
}

.authCard__form {
  display: grid;
  gap: 16px;
}

.authCard__field {
  display: grid;
  grid-template-columns: 46px minmax(0, 1fr);
  align-items: center;
  min-height: 56px;
  border: 1px solid rgba(34, 34, 34, 0.08);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.94);
  overflow: hidden;
}

.authCard__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8e8e8e;
  font-size: 16px;
}

.authCard__field input {
  width: 100%;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: #222;
  font-size: 15px;
  padding-right: 16px;
}

.authCard__field input::placeholder {
  color: #aaa;
}

.authCard__submit {
  min-height: 54px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--color-primary), #db7b49);
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 16px 30px rgba(224, 106, 60, 0.2);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.authCard__submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 20px 36px rgba(224, 106, 60, 0.24);
}

.authCard__switch {
  margin: 0;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.authCard__switch a {
  color: var(--color-primary-strong);
  font-weight: 700;
}

@media (max-width: 980px) {
  .authPage__panel {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .authPage__intro {
    padding: 0;
  }
}

@media (max-width: 720px) {
  .authPage__container {
    padding-top: 24px;
    padding-bottom: 24px;
  }

  .authPage__panel {
    padding: 18px;
  }

  .authCard {
    padding: 18px;
  }

  .authCard__tabs {
    grid-template-columns: 1fr;
    border-radius: 18px;
  }
}
</style>
