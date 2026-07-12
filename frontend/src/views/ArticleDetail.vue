<template>
  <div class="detail-page">
    <BlogNavbar />

    <div class="page-container" v-if="article">
      <div class="detail-layout">
        <!-- 主内容区 -->
        <main class="detail-main">
          <!-- 文章头部 -->
          <div class="article-header">
            <div class="article-meta-top">
              <span class="meta-cat">{{ article.categoryName || '未分类' }}</span>
              <span class="meta-date">{{ formatFullDate(article.createTime) }}</span>
              <span class="meta-views">
                <el-icon><View /></el-icon> {{ article.viewCount }} 阅读
              </span>
            </div>
            <h1 class="article-title">{{ article.title }}</h1>
            <div class="article-tags" v-if="article.tagNames">
              <span class="article-tag" v-for="tag in article.tagNames.split(',')" :key="tag">
                #{{ tag }}
              </span>
            </div>
          </div>

          <!-- Markdown 正文 -->
          <div class="article-content markdown-body" v-html="renderedContent"></div>

          <!-- 评论区域 -->
          <div class="comment-section">
            <h3 class="comment-title">
              <el-icon><ChatDotRound /></el-icon> 评论 ({{ comments.length }})
            </h3>

            <!-- 评论输入框 -->
            <div class="comment-form">
              <div class="form-row">
                <el-input v-model="commentForm.nickname" placeholder="昵称 *" size="large" />
                <el-input v-model="commentForm.email" placeholder="邮箱 (选填)" size="large" />
                <el-input v-model="commentForm.website" placeholder="网站 (选填)" size="large" />
              </div>
              <el-input
                v-model="commentForm.content"
                type="textarea"
                :rows="3"
                placeholder="写下你的想法..."
                resize="none"
              />
              <div class="form-actions">
                <el-button type="primary" @click="submitComment" :loading="submitting" round>
                  发表评论
                </el-button>
              </div>
            </div>

            <!-- 评论列表 -->
            <div class="comment-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-avatar">
                  <img :src="comment.avatar || `https://api.dicebear.com/7.x/thumbs/svg?seed=${comment.nickname}`" alt="" />
                </div>
                <div class="comment-body">
                  <div class="comment-meta">
                    <span class="comment-nickname">{{ comment.nickname }}</span>
                    <span v-if="comment.isAdmin" class="admin-badge">博主</span>
                    <span class="comment-time">{{ formatRelativeTime(comment.createTime) }}</span>
                  </div>
                  <p class="comment-content">{{ comment.content }}</p>
                  <button class="reply-btn" @click="startReply(comment)">回复</button>

                  <!-- 回复 -->
                  <div v-if="comment.children && comment.children.length" class="reply-list">
                    <div v-for="reply in comment.children" :key="reply.id" class="reply-item">
                      <div class="comment-avatar small">
                        <img :src="reply.avatar || `https://api.dicebear.com/7.x/thumbs/svg?seed=${reply.nickname}`" alt="" />
                      </div>
                      <div class="reply-body">
                        <div class="comment-meta">
                          <span class="comment-nickname">{{ reply.nickname }}</span>
                          <span v-if="reply.isAdmin" class="admin-badge">博主</span>
                          <span class="comment-time">{{ formatRelativeTime(reply.createTime) }}</span>
                        </div>
                        <p class="comment-content">{{ reply.content }}</p>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="comments.length === 0" class="no-comments">
                <p>还没有评论，来说两句吧~ 💬</p>
              </div>
            </div>
          </div>
        </main>

        <!-- 右侧悬浮目录 -->
        <aside class="detail-sidebar">
          <nav class="toc-nav" :class="{ 'is-fixed': tocFixed }">
            <h4 class="toc-title">
              <el-icon><List /></el-icon> 目录
            </h4>
            <ul class="toc-list">
              <li v-for="(item, idx) in tocItems" :key="idx"
                  :class="['toc-item', `level-${item.level}`, { active: activeToc === item.id }]"
                  @click="scrollToHeading(item.id)">
                {{ item.text }}
              </li>
            </ul>
            <div v-if="tocItems.length === 0" class="toc-empty">暂无目录</div>
          </nav>
        </aside>
      </div>
    </div>

    <!-- 加载中 -->
    <div class="loading-wrap" v-else-if="loading">
      <el-skeleton :rows="15" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { getArticle } from '@/api/article'
import { getComments, addComment } from '@/api/comment'
import { ElMessage } from 'element-plus'
import BlogNavbar from '@/components/BlogNavbar.vue'

const route = useRoute()
const themeStore = useThemeStore()

const article = ref(null)
const loading = ref(true)
const comments = ref([])
const submitting = ref(false)
const tocFixed = ref(false)

const commentForm = ref({
  articleId: null,
  nickname: '',
  email: '',
  website: '',
  content: '',
  parentId: null
})

// Markdown 渲染
marked.setOptions({
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  },
  breaks: true,
  gfm: true
})

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  return marked(article.value.content)
})

// TOC 提取
const tocItems = computed(() => {
  if (!article.value?.content) return []
  const headings = []
  const regex = /^(#{1,3})\s+(.+)$/gm
  let match
  while ((match = regex.exec(article.value.content)) !== null) {
    const id = 'heading-' + headings.length
    headings.push({
      id,
      level: match[1].length,
      text: match[2].replace(/[`*_~\[\]()]/g, '')
    })
  }
  return headings
})

const activeToc = ref('')

const formatFullDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric'
  })
}

const formatRelativeTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + ' 分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + ' 小时前'
  return d.toLocaleDateString('zh-CN')
}

const fetchArticle = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getArticle(id)
    article.value = res.data
    commentForm.value.articleId = res.data.id
  } catch {
    ElMessage.error('文章加载失败')
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  try {
    const res = await getComments(route.params.id)
    comments.value = res.data || []
  } catch {}
}

const submitComment = async () => {
  if (!commentForm.value.nickname.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  if (!commentForm.value.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await addComment({ ...commentForm.value })
    ElMessage.success('评论成功')
    commentForm.value.nickname = ''
    commentForm.value.email = ''
    commentForm.value.website = ''
    commentForm.value.content = ''
    commentForm.value.parentId = null
    await fetchComments()
  } catch {} finally {
    submitting.value = false
  }
}

const startReply = (comment) => {
  commentForm.value.parentId = comment.id
  commentForm.value.content = `@${comment.nickname} `
  window.scrollTo({ top: document.querySelector('.comment-form').offsetTop - 100, behavior: 'smooth' })
}

// TOC 交互
const scrollToHeading = (id) => {
  nextTick(() => {
    const headings = document.querySelector('.markdown-body')?.querySelectorAll('h1, h2, h3')
    const idx = parseInt(id.replace('heading-', ''))
    if (headings?.[idx]) {
      headings[idx].scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  })
}

const handleScroll = () => {
  tocFixed.value = window.scrollY > 350

  // 更新活跃标题
  const headings = document.querySelector('.markdown-body')?.querySelectorAll('h1, h2, h3')
  if (!headings?.length) return
  let current = ''
  headings.forEach((h, i) => {
    if (h.getBoundingClientRect().top < 120) {
      current = 'heading-' + i
    }
  })
  activeToc.value = current
}

onMounted(async () => {
  await Promise.all([fetchArticle(), fetchComments()])
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => window.removeEventListener('scroll', handleScroll))

watch(() => route.params.id, async () => {
  await Promise.all([fetchArticle(), fetchComments()])
})
</script>

<style scoped>
.detail-layout {
  display: flex;
  gap: 24px;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

/* 文章头部 */
.article-header {
  background: var(--bg-card);
  border-radius: var(--radius);
  padding: 32px;
  margin-bottom: 24px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
}

.article-meta-top {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 13px;
}

.meta-cat {
  color: var(--accent);
  background: rgba(155, 127, 212, 0.1);
  padding: 2px 12px;
  border-radius: 10px;
}

.meta-date, .meta-views {
  color: var(--text-muted);
}

.article-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
}

.article-tags {
  margin-top: 16px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.article-tag {
  font-size: 12px;
  color: var(--accent);
  background: rgba(155, 127, 212, 0.08);
  padding: 2px 10px;
  border-radius: 10px;
}

/* Markdown 正文 */
.article-content {
  background: var(--bg-card);
  border-radius: var(--radius);
  padding: 32px 40px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
  line-height: 1.8;
  font-size: 15px;
  color: var(--text-primary);
}

.article-content :deep(h1),
.article-content :deep(h2),
.article-content :deep(h3) {
  margin-top: 28px;
  margin-bottom: 14px;
  font-weight: 700;
  color: var(--text-primary);
  scroll-margin-top: 80px;
}

.article-content :deep(h1) { font-size: 24px; }
.article-content :deep(h2) { font-size: 20px; padding-bottom: 6px; border-bottom: 2px solid var(--border-color); }
.article-content :deep(h3) { font-size: 17px; }

.article-content :deep(p) {
  margin-bottom: 14px;
}

.article-content :deep(code) {
  background: rgba(155, 127, 212, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
  font-family: 'Fira Code', 'Consolas', monospace;
}

.article-content :deep(pre) {
  background: #1e1e2e;
  border-radius: 10px;
  padding: 20px;
  overflow-x: auto;
  margin-bottom: 16px;
}

.article-content :deep(pre code) {
  background: none;
  color: #cdd6f4;
  font-size: 13px;
  line-height: 1.6;
}

.article-content :deep(blockquote) {
  border-left: 4px solid var(--accent);
  padding: 8px 16px;
  margin: 16px 0;
  background: rgba(155, 127, 212, 0.05);
  border-radius: 0 8px 8px 0;
  color: var(--text-secondary);
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: 10px;
  margin: 12px 0;
}

.article-content :deep(a) {
  color: var(--accent);
  border-bottom: 1px dashed var(--accent-light);
}

.article-content :deep(a:hover) {
  border-bottom-style: solid;
}

/* 评论 */
.comment-section {
  margin-top: 24px;
  background: var(--bg-card);
  border-radius: var(--radius);
  padding: 28px 32px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
}

.comment-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
}

.comment-form {
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color);
}

.form-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.form-row > * {
  flex: 1;
}

.form-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

/* 评论列表 */
.comment-item {
  display: flex;
  gap: 14px;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-color);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  background: var(--border-color);
}

.comment-avatar.small {
  width: 32px;
  height: 32px;
}

.comment-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.comment-nickname {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
}

.admin-badge {
  font-size: 11px;
  background: var(--accent);
  color: #fff;
  padding: 1px 8px;
  border-radius: 8px;
}

.comment-time {
  font-size: 12px;
  color: var(--text-muted);
}

.comment-content {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 6px;
  word-break: break-word;
}

.reply-btn {
  font-size: 12px;
  color: var(--accent);
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
}

.reply-btn:hover {
  text-decoration: underline;
}

.reply-list {
  margin-top: 12px;
  padding: 12px 0 0 16px;
  border-left: 2px solid var(--border-color);
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 8px 0;
}

.reply-body {
  flex: 1;
  min-width: 0;
}

.no-comments {
  text-align: center;
  padding: 40px 0;
  color: var(--text-muted);
  font-size: 14px;
}

/* 右侧 TOC */
.detail-sidebar {
  width: 240px;
  flex-shrink: 0;
}

.toc-nav {
  position: sticky;
  top: 84px;
  background: var(--bg-card);
  border-radius: var(--radius);
  padding: 20px;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
}

.toc-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.toc-list {
  list-style: none;
  padding: 0;
}

.toc-item {
  font-size: 13px;
  color: var(--text-secondary);
  padding: 5px 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: all var(--transition);
  border-left: 2px solid transparent;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.toc-item:hover {
  color: var(--accent);
  background: rgba(155, 127, 212, 0.06);
}

.toc-item.active {
  color: var(--accent);
  background: rgba(155, 127, 212, 0.08);
  border-left-color: var(--accent);
}

.toc-item.level-2 { padding-left: 16px; }
.toc-item.level-3 { padding-left: 28px; }

.toc-empty {
  color: var(--text-muted);
  font-size: 12px;
  text-align: center;
  padding: 16px 0;
}

/* 加载状态 */
.loading-wrap {
  max-width: 800px;
  margin: 80px auto;
  padding: 24px;
}

@media (max-width: 900px) {
  .detail-sidebar {
    display: none;
  }
  .form-row {
    flex-direction: column;
  }
  .article-content {
    padding: 20px;
  }
}
</style>
