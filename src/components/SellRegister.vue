<template>
  <div class="registerPage">
    <div class="registerPage__backdrop"></div>
    <div class="registerPage__scene">
      <span class="registerPage__shape registerPage__shape--guitar"></span>
      <span class="registerPage__shape registerPage__shape--camera"></span>
      <span class="registerPage__shape registerPage__shape--book"></span>
      <span class="registerPage__shape registerPage__shape--plant"></span>
    </div>
    <div class="registerPage__container page-shell">
      <div class="registerPage__panel glass-panel">
        <section class="registerPage__intro">
          <div class="registerPage__backRow">
            <router-link class="registerPage__back" to="/home">返回首页</router-link>
          </div>

          <div class="registerPage__copyGroup">
            <div class="registerPage__brand">
              <span class="registerPage__logo"></span>
              <div>
                <strong>物知音</strong>
                <p>让每一件闲置都拥有再次被看见和被需要的机会。</p>
              </div>
            </div>

            <div class="registerPage__copy">
              <h1>开通你的商家账号</h1>
              <p>完成资料和资质提交后，就能开始上架商品、管理订单和经营你的二手小店。</p>
            </div>
          </div>

          <div class="registerPage__loginRow">
            <router-link class="registerPage__loginLink" to="/login?identity=sell">已有商家账号，去登录</router-link>
          </div>
        </section>

        <section class="registerPage__formArea">
          <el-form ref="form" :model="form" :rules="rules" label-position="top" class="registerForm">
            <div class="registerForm__grid">
              <el-form-item label="商家名称" prop="name">
                <el-input v-model.trim="form.name" autocomplete="off"></el-input>
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model.trim="form.phone" maxlength="11" autocomplete="off"></el-input>
              </el-form-item>
              <el-form-item label="登录密码" prop="password">
                <el-input v-model="form.password" show-password autocomplete="new-password"></el-input>
              </el-form-item>
              <el-form-item label="确认密码" prop="checkPass">
                <el-input v-model="checkPass" show-password autocomplete="new-password"></el-input>
              </el-form-item>
              <el-form-item label="性别" prop="sex">
                <el-radio-group v-model="form.sex">
                  <el-radio label="0">男</el-radio>
                  <el-radio label="1">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="银行卡号" prop="card">
                <el-input v-model.trim="form.card" maxlength="16" autocomplete="off"></el-input>
              </el-form-item>
            </div>

            <div class="registerForm__uploads">
              <el-form-item label="营业执照" prop="license">
                <input ref="licenseFile" class="nativeUpload" type="file" accept="image/*" @change="syncFileName('licenseName', $event)">
                <p v-if="licenseName" class="uploadName">{{ licenseName }}</p>
              </el-form-item>
              <el-form-item label="身份证正面" prop="idCardUp">
                <input ref="idCardUpFile" class="nativeUpload" type="file" accept="image/*" @change="syncFileName('idCardUpName', $event)">
                <p v-if="idCardUpName" class="uploadName">{{ idCardUpName }}</p>
              </el-form-item>
              <el-form-item label="身份证反面" prop="idCardDown">
                <input ref="idCardDownFile" class="nativeUpload" type="file" accept="image/*" @change="syncFileName('idCardDownName', $event)">
                <p v-if="idCardDownName" class="uploadName">{{ idCardDownName }}</p>
              </el-form-item>
            </div>

            <el-form-item label="验证码" prop="imageValid">
              <div class="captchaRow">
                <el-input v-model.trim="imageValid" maxlength="4" autocomplete="off"></el-input>
                <canvas ref="canvas" width="120" height="42" @click="refreshCaptcha"></canvas>
              </div>
            </el-form-item>

            <div class="registerForm__switchRow">
              <router-link class="registerForm__switchLink" to="/register">我先作为买家注册</router-link>
            </div>

            <div class="registerForm__actions">
              <el-button class="registerForm__button" @click="resetForm">重置</el-button>
              <el-button class="registerForm__button registerForm__button--primary" type="primary" @click="register">提交入驻申请</el-button>
            </div>
          </el-form>
        </section>
      </div>
    </div>
  </div>
</template>

<script>
import { registerSeller } from '@/api/seller'

const CAPTCHA_CHARS = '0123456789ABCDEFGHJKLMNPQRSTUVWXYZ'

export default {
  name: 'SellRegister',
  data() {
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入密码'))
        return
      }
      if (this.checkPass) {
        this.$refs.form.validateField('checkPass')
      }
      callback()
    }

    const validateConfirmPassword = (rule, value, callback) => {
      if (!this.checkPass) {
        callback(new Error('请再次输入密码'))
        return
      }
      if (this.checkPass !== this.form.password) {
        callback(new Error('两次输入的密码不一致'))
        return
      }
      callback()
    }

    const validateCaptcha = (rule, value, callback) => {
      if (!this.imageValid) {
        callback(new Error('请输入验证码'))
        return
      }
      if (this.imageValid.toUpperCase() !== this.captchaCode) {
        this.refreshCaptcha()
        callback(new Error('验证码不正确'))
        return
      }
      callback()
    }

    const validateFile = (refName, label) => (rule, value, callback) => {
      const file = this.$refs[refName] && this.$refs[refName].files[0]
      if (!file) {
        callback(new Error(`请上传${label}`))
        return
      }
      callback()
    }

    return {
      captchaCode: '',
      form: {
        name: '',
        password: '',
        phone: '',
        sex: '0',
        card: ''
      },
      checkPass: '',
      imageValid: '',
      licenseName: '',
      idCardUpName: '',
      idCardDownName: '',
      rules: {
        name: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }],
        checkPass: [{ validator: validateConfirmPassword, trigger: 'blur' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^\d{11}$/, message: '手机号应为 11 位数字', trigger: 'blur' }
        ],
        card: [
          { required: true, message: '请输入银行卡号', trigger: 'blur' },
          { pattern: /^\d{16}$/, message: '银行卡号应为 16 位数字', trigger: 'blur' }
        ],
        license: [{ validator: validateFile('licenseFile', '营业执照'), trigger: 'change' }],
        idCardUp: [{ validator: validateFile('idCardUpFile', '身份证正面'), trigger: 'change' }],
        idCardDown: [{ validator: validateFile('idCardDownFile', '身份证反面'), trigger: 'change' }],
        imageValid: [{ validator: validateCaptcha, trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.refreshCaptcha()
  },
  methods: {
    syncFileName(key, event) {
      const file = event.target.files[0]
      this[key] = file ? file.name : ''
    },
    resetForm() {
      this.$refs.form.resetFields()
      this.checkPass = ''
      this.imageValid = ''
      this.licenseName = ''
      this.idCardUpName = ''
      this.idCardDownName = ''
      ;['licenseFile', 'idCardUpFile', 'idCardDownFile'].forEach((refName) => {
        if (this.$refs[refName]) {
          this.$refs[refName].value = ''
        }
      })
      this.refreshCaptcha()
    },
    async register() {
      const valid = await new Promise((resolve) => {
        this.$refs.form.validate(resolve)
      })
      if (!valid) {
        return
      }

      const formData = new FormData()
      formData.append('license', this.$refs.licenseFile.files[0])
      formData.append('idCardUp', this.$refs.idCardUpFile.files[0])
      formData.append('idCardBack', this.$refs.idCardDownFile.files[0])
      formData.append('sell', JSON.stringify(this.form))

      try {
        const response = await registerSeller(this, formData)
        if (response.data.code === 0) {
          this.$message.success('提交成功，审核通过后即可开始上架商品')
          this.resetForm()
          this.$router.replace('/login?identity=sell')
          return
        }
        this.$message.error(response.data.message || '提交失败，请稍后再试')
      } catch (error) {
        this.$message.error(error.message || '提交失败，请稍后再试')
      }
    },
    getRandomColor(alpha = 1) {
      const r = Math.floor(Math.random() * 200)
      const g = Math.floor(Math.random() * 200)
      const b = Math.floor(Math.random() * 200)
      return `rgba(${r}, ${g}, ${b}, ${alpha})`
    },
    refreshCaptcha() {
      const context = this.$refs.canvas.getContext('2d')
      context.clearRect(0, 0, 120, 42)
      context.fillStyle = '#fff7f0'
      context.fillRect(0, 0, 120, 42)
      context.strokeStyle = 'rgba(198, 79, 43, 0.2)'
      context.strokeRect(0, 0, 120, 42)

      const chars = []
      for (let i = 0; i < 4; i += 1) {
        const char = CAPTCHA_CHARS[Math.floor(Math.random() * CAPTCHA_CHARS.length)]
        chars.push(char)
        const x = 18 + i * 24
        const y = 26 + Math.random() * 8
        const rotation = (Math.random() - 0.5) * 0.5
        context.save()
        context.translate(x, y)
        context.rotate(rotation)
        context.font = 'bold 22px Microsoft YaHei'
        context.fillStyle = this.getRandomColor()
        context.fillText(char, 0, 0)
        context.restore()
      }

      for (let i = 0; i < 5; i += 1) {
        context.beginPath()
        context.moveTo(Math.random() * 120, Math.random() * 42)
        context.lineTo(Math.random() * 120, Math.random() * 42)
        context.strokeStyle = this.getRandomColor(0.4)
        context.stroke()
      }

      for (let i = 0; i < 18; i += 1) {
        context.beginPath()
        context.arc(Math.random() * 120, Math.random() * 42, 1, 0, Math.PI * 2)
        context.fillStyle = this.getRandomColor(0.5)
        context.fill()
      }

      this.captchaCode = chars.join('')
    }
  }
}
</script>

<style scoped>
.registerPage {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(44, 34, 28, 0.28), rgba(44, 34, 28, 0.12)),
    linear-gradient(180deg, #f6efe8 0%, #f2ece6 100%);
}

.registerPage__container {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  min-height: 100vh;
  padding: 36px 0;
}

.registerPage__backdrop {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 18% 25%, rgba(210, 145, 97, 0.24), transparent 18%),
    radial-gradient(circle at 78% 22%, rgba(108, 139, 124, 0.18), transparent 20%),
    radial-gradient(circle at 58% 76%, rgba(95, 67, 50, 0.12), transparent 24%);
  filter: blur(12px);
}

.registerPage__scene {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.registerPage__shape {
  position: absolute;
  border-radius: 24px;
  backdrop-filter: blur(4px);
  box-shadow: 0 22px 36px rgba(30, 22, 18, 0.12);
}

.registerPage__shape--guitar {
  left: 10%;
  top: 20%;
  width: 140px;
  height: 320px;
  background: linear-gradient(180deg, rgba(117, 79, 47, 0.35), rgba(69, 48, 34, 0.18));
  border-radius: 80px;
  transform: rotate(-16deg);
}

.registerPage__shape--camera {
  left: 24%;
  bottom: 18%;
  width: 180px;
  height: 110px;
  background: rgba(255, 255, 255, 0.18);
}

.registerPage__shape--book {
  right: 18%;
  top: 18%;
  width: 180px;
  height: 120px;
  background: rgba(244, 233, 224, 0.34);
  transform: rotate(12deg);
}

.registerPage__shape--plant {
  right: 10%;
  bottom: 16%;
  width: 140px;
  height: 180px;
  background: linear-gradient(180deg, rgba(102, 145, 120, 0.22), rgba(77, 114, 93, 0.12));
  border-radius: 32px 32px 48px 48px;
}

.registerPage__panel {
  display: grid;
  grid-template-columns: minmax(360px, 0.95fr) minmax(0, 1.05fr);
  gap: 44px;
  width: min(1260px, 100%);
  padding: 36px 40px;
}

.registerPage__intro {
  display: grid;
  grid-template-rows: auto 1fr auto;
  min-height: 100%;
  padding: 4px 8px 6px;
}

.registerPage__backRow {
  display: flex;
  align-items: center;
}

.registerPage__back {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 42px;
  padding: 0 16px;
  color: #7c5847;
  border-radius: 999px;
  border: 1px solid rgba(222, 194, 180, 0.72);
  background: rgba(255, 255, 255, 0.56);
  transition: all 0.2s ease;
}

.registerPage__back:hover {
  color: var(--color-primary-strong);
  border-color: rgba(224, 106, 60, 0.34);
  background: rgba(255, 255, 255, 0.8);
}

.registerPage__copyGroup {
  display: grid;
  align-content: center;
  gap: 30px;
  padding: 24px 0;
}

.registerPage__brand {
  display: inline-flex;
  align-items: center;
  gap: 18px;
}

.registerPage__logo {
  width: 60px;
  height: 60px;
  border-radius: 20px;
  border: 1px solid rgba(225, 216, 206, 0.95);
  background: #fcfaf7 url(../assets/logo.png) center/104% no-repeat;
  box-shadow: 0 16px 28px rgba(57, 42, 30, 0.12);
}

.registerPage__brand strong {
  display: block;
  color: #222;
  font-size: 24px;
  font-weight: 800;
}

.registerPage__brand p {
  margin: 6px 0 0;
  color: #666;
  line-height: 1.82;
}

.registerPage__copy h1 {
  margin: 0 0 18px;
  color: #202020;
  font-size: clamp(40px, 4.2vw, 54px);
  line-height: 1.08;
  letter-spacing: -0.04em;
}

.registerPage__copy p {
  max-width: 540px;
  margin: 0;
  color: #666;
  font-size: 17px;
  line-height: 1.95;
}

.registerPage__loginRow {
  display: flex;
  align-items: center;
  align-self: end;
  padding-bottom: 4px;
}

.registerPage__loginLink {
  color: var(--color-primary-strong);
  font-weight: 700;
}

.registerPage__formArea {
  display: flex;
  align-items: center;
  min-height: 100%;
}

.registerForm {
  width: 100%;
}

.registerForm :deep(.el-form-item) {
  margin-bottom: 24px;
}

.registerForm :deep(.el-form-item__label) {
  padding-bottom: 10px;
  color: #4d3c34;
  font-weight: 700;
  line-height: 1.4;
}

.registerForm :deep(.el-input__inner) {
  height: 50px;
  border-radius: 12px;
  border-color: rgba(212, 203, 195, 0.9);
  background: rgba(255, 255, 255, 0.88);
}

.registerForm :deep(.el-radio__label) {
  color: #544841;
}

.registerForm__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18px;
  row-gap: 6px;
}

.registerForm__uploads {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.registerForm__uploads :deep(.el-form-item) {
  padding: 16px 16px 14px;
  border-radius: 16px;
  border: 1px solid rgba(221, 211, 202, 0.9);
  background: rgba(255, 255, 255, 0.56);
}

.nativeUpload {
  width: 100%;
  font-size: 14px;
  color: #5e514b;
}

.uploadName {
  margin: 10px 0 0;
  color: #8a6a59;
  font-size: 13px;
  line-height: 1.5;
  word-break: break-all;
}

.captchaRow {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 120px;
  gap: 12px;
  align-items: center;
}

.captchaRow canvas {
  width: 120px;
  height: 42px;
  border-radius: 12px;
  cursor: pointer;
}

.registerForm__switchRow {
  margin-top: 4px;
}

.registerForm__switchLink {
  color: var(--color-primary-strong);
  font-weight: 700;
}

.registerForm__actions {
  display: flex;
  gap: 12px;
  margin-top: 18px;
}

.registerForm__button {
  min-width: 132px;
  height: 46px;
  border-radius: 12px;
}

.registerForm__button--primary {
  box-shadow: 0 16px 24px rgba(224, 106, 60, 0.18);
}

@media (max-width: 980px) {
  .registerPage__panel {
    grid-template-columns: 1fr;
    gap: 28px;
  }

  .registerPage__copyGroup {
    padding: 8px 0;
  }
}

@media (max-width: 760px) {
  .registerPage__container {
    padding: 24px 0;
  }

  .registerPage__panel {
    gap: 24px;
    padding: 22px 18px;
  }

  .registerPage__copy h1 {
    font-size: 38px;
  }

  .registerPage__copy p {
    font-size: 15px;
    line-height: 1.8;
  }

  .registerForm__grid,
  .registerForm__uploads,
  .captchaRow {
    grid-template-columns: 1fr;
  }

  .registerForm__actions {
    flex-direction: column;
  }
}
</style>
