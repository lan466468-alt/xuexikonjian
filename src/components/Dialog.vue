<template>
  <div>
    <el-dialog
      :title="addFlag ? '新增商品' : '编辑商品'"
      :visible.sync="dialogVisible"
      width="620px"
      :before-close="handleClose"
    >
      <el-form :model="localForm" size="small" label-width="88px">
        <el-form-item label="商品名称">
          <el-input v-model="localForm.name"></el-input>
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="localForm.kindId" placeholder="请选择商品分类">
            <el-option v-for="kind in kinds" :key="kind.id" :label="kind.name" :value="kind.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格">
          <el-input v-model="localForm.price" type="number"></el-input>
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input v-model="localForm.inventory" type="number"></el-input>
        </el-form-item>
        <el-form-item label="优惠力度">
          <el-select v-model="localForm.discount">
            <el-option label="原价" :value="1"></el-option>
            <el-option label="9 折" :value="0.9"></el-option>
            <el-option label="8 折" :value="0.8"></el-option>
            <el-option label="3 折" :value="0.3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="允许议价">
          <el-switch v-model="localForm.bargain"></el-switch>
        </el-form-item>
        <el-form-item label="商品介绍">
          <el-input v-model="localForm.instruction" type="textarea" :rows="4"></el-input>
        </el-form-item>

        <el-form-item label="当前图片" v-if="!addFlag">
          <div v-if="existingPhotos.length" class="dialog__photoGrid">
            <div v-for="photo in existingPhotos" :key="photo.id" class="dialog__photoCard">
              <img :src="HOST + photo.photo" alt="商品图片" @click="previewUrl = HOST + photo.photo; previewVisible = true">
              <div class="dialog__photoActions">
                <span v-if="photo.photo === localForm.photoOne" class="dialog__photoBadge">主图</span>
                <el-button type="text" class="dialog__deleteLink" @click="deleteExistingPhoto(photo)">删除</el-button>
              </div>
            </div>
          </div>
          <p v-else class="dialog__tip">当前还没有上传商品图片。</p>
        </el-form-item>

        <el-form-item :label="addFlag ? '商品图片' : '补充图片'">
          <el-upload
            ref="upload"
            class="upload-demo"
            accept="image/*"
            :auto-upload="false"
            :limit="5"
            list-type="picture-card"
            :file-list="fileList"
            :on-preview="handlePreview"
            :on-exceed="handleExceed"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
          >
            <i class="el-icon-plus"></i>
          </el-upload>
          <p class="dialog__tip">
            {{ addFlag ? '支持最多 5 张图片，提交后会自动上传。' : '上传新图后会补充到商品相册，并把第一张新图设为最新主图。' }}
          </p>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogHide">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">
          {{ addFlag ? '创建商品' : '保存修改' }}
        </el-button>
      </span>
    </el-dialog>

    <el-dialog :visible.sync="previewVisible" width="460px" append-to-body>
      <img :src="previewUrl" alt="预览图" class="dialog__previewImage">
    </el-dialog>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { createCommodity, fetchKinds, updateCommodity } from '@/api/commerce'

export default {
  name: 'Dialog',
  props: {
    form: {
      type: Object,
      default: () => ({})
    },
    addFlag: {
      type: Boolean,
      default: false
    },
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      kinds: [],
      localForm: {},
      fileList: [],
      existingPhotos: [],
      previewVisible: false,
      previewUrl: '',
      submitting: false
    }
  },
  computed: {
    ...mapState('user', {
      sell: 'sell'
    })
  },
  watch: {
    form: {
      immediate: true,
      deep: true,
      handler(value) {
        this.localForm = {
          ...value,
          discount: value && value.discount !== undefined ? Number(value.discount) : 1,
          bargain: value && Number(value.bargain) === 1
        }
      }
    },
    dialogVisible: {
      immediate: true,
      handler(value) {
        if (!value) {
          this.resetUploadState()
          return
        }
        if (!this.addFlag && this.localForm.id) {
          this.fetchExistingPhotos(this.localForm.id)
        }
      }
    }
  },
  async created() {
    try {
      const response = await fetchKinds(this)
      if (response.data.code === 0) {
        this.kinds = response.data.data || []
      }
    } catch (error) {
      this.$message.error(error.message || '商品分类加载失败')
    }
  },
  methods: {
    normalizeForm() {
      return {
        ...this.localForm,
        bargain: this.localForm.bargain ? 1 : 0,
        discount: Number(this.localForm.discount || 1),
        price: Number(this.localForm.price || 0),
        inventory: Number(this.localForm.inventory || 0)
      }
    },
    async fetchExistingPhotos(commodityId) {
      try {
        const response = await this.axios.get('/commodityPhoto/' + commodityId)
        if (response.data.code === 0) {
          this.existingPhotos = response.data.data || []
          if (!this.localForm.photoOne && this.existingPhotos.length) {
            this.localForm.photoOne = this.existingPhotos[0].photo
          }
        }
      } catch (error) {
        this.$message.error(error.message || '商品图片加载失败')
      }
    },
    validateForm() {
      const payload = this.normalizeForm()
      if (!payload.name) {
        this.$message.warning('请先填写商品名称')
        return false
      }
      if (!payload.kindId) {
        this.$message.warning('请选择商品分类')
        return false
      }
      if (payload.price <= 0) {
        this.$message.warning('商品价格必须大于 0')
        return false
      }
      if (payload.inventory < 0) {
        this.$message.warning('库存数量不能小于 0')
        return false
      }
      return true
    },
    async submit() {
      if (!this.validateForm()) {
        return
      }
      this.submitting = true
      try {
        if (this.addFlag) {
          await this.addCommodity()
          return
        }
        await this.saveCommodity()
      } finally {
        this.submitting = false
      }
    },
    async addCommodity() {
      const payload = {
        ...this.normalizeForm(),
        shopId: this.sell.id
      }
      try {
        const response = await createCommodity(this, payload)
        if (response.data.code === 0) {
          const commodityId = response.data.data
          await this.uploadPhotos(commodityId)
          this.$message.success('商品创建成功')
          this.notifySubmitted()
          return
        }
        this.$message.error(response.data.message || '商品创建失败')
      } catch (error) {
        this.$message.error(error.message || '商品创建失败')
      }
    },
    async saveCommodity() {
      try {
        await this.$confirm('确认保存本次修改吗？')
        const payload = this.normalizeForm()
        const response = await updateCommodity(this, payload)
        if (response.data.code === 0) {
          await this.uploadPhotos(payload.id)
          this.$message.success('修改成功')
          this.notifySubmitted(payload)
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '修改失败')
        }
      }
    },
    async uploadPhotos(commodityId) {
      if (!commodityId || this.fileList.length === 0) {
        return
      }
      const formData = new FormData()
      this.fileList.forEach((file) => {
        if (file.raw) {
          formData.append('file', file.raw)
        }
      })
      formData.append('commodityId', commodityId)
      const response = await this.axios.post('/commodityPhoto', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
      if (response.data.code !== 0) {
        throw new Error(response.data.message || '图片上传失败')
      }
    },
    async deleteExistingPhoto(photo) {
      try {
        await this.$confirm('确认删除这张图片吗？')
        const response = await this.axios.post('/commodityPhoto/delete', { id: photo.id })
        if (response.data.code === 0) {
          this.$message.success('图片已删除')
          await this.fetchExistingPhotos(this.localForm.id)
          this.localForm.photoOne = this.existingPhotos.length ? this.existingPhotos[0].photo : ''
          this.$emit('submitted')
        } else {
          this.$message.error(response.data.message || '删除图片失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '删除图片失败')
        }
      }
    },
    notifySubmitted(payload) {
      this.$emit('update', payload)
      this.$emit('submitted')
      this.dialogHide()
    },
    handlePreview(file) {
      this.previewUrl = file.url
      this.previewVisible = true
    },
    handleExceed() {
      this.$message.warning('最多只能上传 5 张图片')
    },
    handleFileChange(file, fileList) {
      this.fileList = fileList
    },
    handleFileRemove(file, fileList) {
      this.fileList = fileList
    },
    resetUploadState() {
      this.fileList = []
      this.existingPhotos = []
      this.previewVisible = false
      this.previewUrl = ''
      this.submitting = false
      if (this.$refs.upload) {
        this.$refs.upload.clearFiles()
      }
    },
    dialogHide() {
      this.resetUploadState()
      this.$emit('dialogHide')
    },
    handleClose() {
      this.$confirm('确认关闭窗口吗？')
        .then(() => {
          this.dialogHide()
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.dialog__tip {
  margin: 10px 0 0;
  color: var(--color-text-soft);
  font-size: 12px;
}

.dialog__photoGrid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
  gap: 12px;
}

.dialog__photoCard {
  display: grid;
  gap: 8px;
}

.dialog__photoCard img {
  width: 100%;
  height: 110px;
  border-radius: 16px;
  object-fit: cover;
  cursor: pointer;
  background: #f1e8de;
}

.dialog__photoActions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.dialog__photoBadge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 24px;
  padding: 0 8px;
  border-radius: 999px;
  background: rgba(198, 79, 43, 0.12);
  color: var(--color-primary-strong);
  font-size: 12px;
  font-weight: 700;
}

.dialog__deleteLink {
  padding: 0;
}

.dialog__previewImage {
  display: block;
  width: 100%;
  border-radius: 18px;
}
</style>
