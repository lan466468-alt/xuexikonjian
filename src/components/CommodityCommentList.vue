<template>
  <div class="comment">
    <div class="comment__header">
      <div>
        <h3>商品评价</h3>
        <p>
          {{ comments.length === 0
            ? '当前还没有评价，欢迎成为第一个分享体验的人。'
            : `已收到 ${comments.length} 条评价` }}
        </p>
      </div>
      <button v-if="user" class="ghost-button comment__button" type="button" @click="writeComment">
        写评价
      </button>
    </div>

    <el-empty v-if="comments.length === 0" description="暂时还没有评价内容"></el-empty>

    <el-dialog title="发布评价" :visible.sync="dialogVisible" width="420px" :before-close="handleClose">
      <div class="comment__dialog">
        <span>评分</span>
        <el-rate v-model="score" :colors="colors"></el-rate>
        <el-input
          v-model="evaluationText"
          type="textarea"
          :autosize="{ minRows: 4, maxRows: 6 }"
          placeholder="分享一下商品成色、使用体验和交易感受"
        ></el-input>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addSubmit">提交评价</el-button>
      </span>
    </el-dialog>

    <CommodityCommentListItem
      v-for="comment in comments"
      :key="comment.id || `${comment.userId}-${comment.evaluation}`"
      :item="comment"
    />
  </div>
</template>

<script>
import { mapMutations, mapState } from 'vuex'
import { createCommodityEvaluation, fetchCommodityEvaluations } from '@/api/commerce'
import CommodityCommentListItem from './CommodityCommentListItem'

export default {
  name: 'CommodityCommentList',
  components: { CommodityCommentListItem },
  data() {
    return {
      dialogVisible: false,
      evaluationText: '',
      score: 5,
      colors: ['#99A9BF', '#F7BA2A', '#FF9900']
    }
  },
  computed: {
    ...mapState('user', ['user']),
    ...mapState({ comments: 'evaluation' })
  },
  async created() {
    await this.loadComments()
  },
  methods: {
    ...mapMutations(['addEvaluation', 'getEvaluation']),
    async loadComments() {
      try {
        const response = await fetchCommodityEvaluations(this, this.$route.params.id, 1)
        if (response.data.code === 0) {
          this.getEvaluation(response.data.data.records || [])
        }
      } catch (error) {
        this.$message.error(error.message || '评价加载失败')
      }
    },
    writeComment() {
      if (this.user) {
        this.dialogVisible = true
        return
      }
      this.$router.push('/login')
    },
    async addSubmit() {
      if (!this.evaluationText.trim()) {
        this.$message.warning('请输入评价内容')
        return
      }
      const payload = {
        commodityId: this.$route.params.id,
        score: this.score,
        evaluation: this.evaluationText.trim(),
        userId: this.user.id
      }
      try {
        const response = await createCommodityEvaluation(this, payload)
        if (response.data.code === 0) {
          this.addEvaluation(payload)
          this.dialogVisible = false
          this.evaluationText = ''
          this.score = 5
          this.$message.success('评价提交成功')
        } else {
          this.$message.error(response.data.message || '评价提交失败')
        }
      } catch (error) {
        this.$message.error(error.message || '评价提交失败，请稍后再试')
      }
    },
    handleClose(done) {
      this.$confirm('确认关闭评价窗口吗？').then(() => done()).catch(() => {})
    }
  }
}
</script>

<style scoped>
.comment {
  position: relative;
}

.comment__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.comment__header h3 {
  margin: 0 0 6px;
  font-size: 22px;
}

.comment__header p {
  margin: 0;
  color: var(--color-text-soft);
}

.comment__button {
  min-width: 104px;
  min-height: 40px;
}

.comment__dialog {
  display: grid;
  gap: 14px;
}
</style>
