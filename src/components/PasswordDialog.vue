<template>
  <el-dialog
    :visible="visible"
    :title="title"
    width="440px"
    append-to-body
    :close-on-click-modal="false"
    class="passwordDialog"
    @close="handleClose"
  >
    <el-form ref="form" :model="form" :rules="rules" label-position="top" class="passwordDialog__form">
      <el-form-item label="原密码" prop="oldPassword">
        <el-input v-model="form.oldPassword" show-password autocomplete="current-password" placeholder="请输入原密码"></el-input>
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="form.newPassword" show-password autocomplete="new-password" placeholder="请输入新密码"></el-input>
      </el-form-item>
      <el-form-item label="确认新密码" prop="confirmPassword">
        <el-input v-model="form.confirmPassword" show-password autocomplete="new-password" placeholder="请再次输入新密码"></el-input>
      </el-form-item>
    </el-form>

    <div slot="footer" class="passwordDialog__footer">
      <button class="ghost-button passwordDialog__button" type="button" @click="handleClose">取消</button>
      <button class="ghost-button passwordDialog__button passwordDialog__button--confirm" type="button" :disabled="loading" @click="handleSubmit">
        {{ loading ? '保存中...' : '保存修改' }}
      </button>
    </div>
  </el-dialog>
</template>

<script>
const createEmptyForm = () => ({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

export default {
  name: 'PasswordDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    title: {
      type: String,
      default: '修改密码'
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请再次输入新密码'))
        return
      }
      if (value !== this.form.newPassword) {
        callback(new Error('两次输入的新密码不一致'))
        return
      }
      callback()
    }

    return {
      form: createEmptyForm(),
      rules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
        confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
      }
    }
  },
  watch: {
    visible(value) {
      if (value) {
        this.resetForm()
      }
    }
  },
  methods: {
    resetForm() {
      this.form = createEmptyForm()
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.clearValidate()
        }
      })
    },
    handleClose() {
      this.$emit('update:visible', false)
      this.resetForm()
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) {
          return
        }
        this.$emit('submit', {
          oldPassword: this.form.oldPassword,
          newPassword: this.form.newPassword
        })
      })
    }
  }
}
</script>

<style scoped>
.passwordDialog__form {
  margin-top: 8px;
}

.passwordDialog__footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.passwordDialog__button {
  min-width: 112px;
  min-height: 42px;
}

.passwordDialog__button--confirm {
  border-color: rgba(181, 91, 53, 0.22);
  background: rgba(255, 244, 235, 0.96);
  color: var(--color-primary-strong);
}

.passwordDialog__button--confirm:hover {
  border-color: rgba(181, 91, 53, 0.28);
  background: rgba(255, 238, 226, 1);
  color: var(--color-primary-strong);
}
</style>
