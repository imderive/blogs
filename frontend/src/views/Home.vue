<template>
  <div class="home-page">
    <!-- Banner 区域 -->
    <section class="hero-banner" ref="bannerRef">
      <img src="@/assets/imgs/bg.jpg" alt="" class="hero-bg" />
      <div class="hero-navbar">
        <BlogNavbar :scroll-threshold="scrollThreshold" />
      </div>
      <div class="hero-overlay">
        <div class="hero-content">
          <h1 class="hero-title">derive</h1>
          <p class="hero-subtitle">hello world！</p>
          <div class="hero-line"></div>
        </div>
      </div>
      <div class="hero-fade"></div>
    </section>

    <div class="page-container">
      <div class="content-layout">
        <!-- 左侧文章列表 -->
        <main class="article-list">
          <article v-for="article in articles" :key="article.id" class="article-card el-card">
            <div class="card-body">
              <div class="card-meta">
                <span v-if="article.isTop" class="top-badge">
                  <el-icon><Top /></el-icon> 置顶
                </span>
                <span class="category-tag">{{ article.categoryName || '未分类' }}</span>
                <span class="date-text">{{ formatDate(article.createTime) }}</span>
              </div>

              <router-link :to="`/article/${article.id}`" class="card-title-link">
                <h2 class="card-title">{{ article.title }}</h2>
              </router-link>

              <p class="card-summary" v-if="article.summary">{{ article.summary }}</p>

              <div class="card-footer">
                <div class="card-tags" v-if="article.tagNames">
                  <span class="tag-item" v-for="tag in article.tagNames.split(',')" :key="tag">
                    #{{ tag }}
                  </span>
                </div>
                <div class="card-stats">
                  <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                  <span><el-icon><ChatLineSquare /></el-icon> {{ article.likeCount || 0 }}</span>
                </div>
              </div>
            </div>
          </article>

          <div v-if="articles.length === 0 && !loading" class="empty-state">
            <span class="empty-icon">📝</span>
            <p>还没有文章，博主正在努力创作中...</p>
          </div>

          <div class="pagination-wrap" v-if="total > pageSize">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              :current-page="currentPage"
              @current-change="handlePageChange"
            />
          </div>
        </main>

        <!-- 右侧侧边栏 -->
        <aside class="sidebar">
          <!-- 博主信息卡片 -->
          <el-card class="sidebar-card profile-card">
            <div class="profile-avatar">
              <img src="../assets/imgs/touxaing.jpg" alt="博主头像" />
            </div>
            <h3 class="profile-name">derive
            </h3>
            <p class="profile-bio">初出茅庐</p>
            <div class="profile-stats">
              <div class="stat-item">
                <span class="stat-num">{{ articleCount }}</span>
                <span class="stat-label">文章</span>
              </div>
              <div class="stat-item">
                <span class="stat-num">{{ totalViews }}</span>
                <span class="stat-label">阅读</span>
              </div>
              <div class="stat-item">
                <span class="stat-num">{{ categoryCount }}</span>
                <span class="stat-label">分类</span>
              </div>
            </div>
          </el-card>

          <!-- 热门文章 -->
          <el-card class="sidebar-card hot-card">
            <template #header>
              <div class="card-header">
                <el-icon><TrendCharts /></el-icon>
                <span>热门文章</span>
              </div>
            </template>
            <div class="hot-list">
              <router-link
                v-for="(item, idx) in hotArticles"
                :key="item.id"
                :to="`/article/${item.id}`"
                class="hot-item"
              >
                <span class="hot-rank" :class="{ 'top3': idx < 3 }">{{ idx + 1 }}</span>
                <span class="hot-title">{{ item.title }}</span>
                <span class="hot-views">{{ item.viewCount }} 阅读</span>
              </router-link>
              <div v-if="hotArticles.length === 0" class="empty-hot">暂无数据</div>
            </div>
          </el-card>

          <!-- 标签云 -->
          <el-card class="sidebar-card tags-card">
            <template #header>
              <div class="card-header">
                <el-icon><CollectionTag /></el-icon>
                <span>标签云</span>
              </div>
            </template>
            <div class="tag-cloud">
              <span class="cloud-tag" v-for="tag in tags" :key="tag.id"
                    :style="{ background: tag.color + '20', color: tag.color, borderColor: tag.color + '40' }">
                {{ tag.name }}
              </span>
            </div>
          </el-card>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles, getHotArticles } from '@/api/article'
import { getCategories } from '@/api/category'
import { getTags } from '@/api/tag'
import BlogNavbar from '@/components/BlogNavbar.vue'

const bannerRef = ref(null)
const scrollThreshold = ref(50)

const articles = ref([])
const hotArticles = ref([])
const tags = ref([])
const currentPage = ref(1)
const total = ref(0)
const pageSize = ref(10)
const loading = ref(false)
const articleCount = ref(0)
const categoryCount = ref(0)
const totalViews = ref(0)

const calcThreshold = () => {
  if (bannerRef.value) {
    scrollThreshold.value = bannerRef.value.offsetHeight / 2
  }
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  if (diff < 86400000) return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return d.toLocaleDateString('zh-CN')
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const res = await getArticles({ page: currentPage.value, pageSize: pageSize.value })
    articles.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const fetchHot = async () => {
  try {
    const res = await getHotArticles()
    hotArticles.value = res.data || []
  } catch {}
}

const fetchMeta = async () => {
  try {
    const [catRes, tagRes] = await Promise.all([getCategories(), getTags()])
    categoryCount.value = (catRes.data || []).length
    tags.value = tagRes.data || []
  } catch {}
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(async () => {
  calcThreshold()
  window.addEventListener('resize', calcThreshold)
  await Promise.all([fetchArticles(), fetchHot(), fetchMeta()])
  articleCount.value = total.value
  totalViews.value = articles.value.reduce((sum, a) => sum + (a.viewCount || 0), 0)
})
</script>

<style scoped>
/* Banner */
.hero-banner {
  position: relative;
  width: 100%;
  overflow: hidden;
}

.hero-bg {
  display: block;
  width: 100%;
  height: 40vh;
  max-height: 480px;
  object-fit: cover;
  object-position: center center;
}

/* 底部白色渐变过渡 */
.hero-fade {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 100px;
  background: linear-gradient(180deg, transparent 0%, #ffffff 100%);
  pointer-events: none;
  z-index: 1;
}

html.dark .hero-fade {
  background: linear-gradient(180deg, transparent 0%, #000000 100%);
}

/* 导航栏覆盖在 banner 上方 */
.hero-navbar {
  position: relative;
  z-index: 2;
}

/* 隐藏 navbar 的占位 div */
.hero-navbar :deep(.navbar-placeholder) {
  display: none;
}

/* 顶部：透明背景 + 白色文字（图片上可见） */
.hero-navbar :deep(.blog-navbar:not(.is-scrolled)) {
  background: transparent !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
  box-shadow: none !important;
  border-bottom-color: transparent !important;
}

.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .logo-text) {
  background: none !important;
  -webkit-text-fill-color: #fff !important;
  text-shadow: 0 1px 4px rgba(0,0,0,0.25);
}

.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .nav-item) {
  color: rgba(255,255,255,0.9);
  text-shadow: 0 1px 3px rgba(0,0,0,0.2);
}

.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .nav-item:hover),
.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .nav-item.router-link-active) {
  color: #fff;
  background: rgba(255,255,255,0.15);
}

.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .theme-toggle),
.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .admin-link) {
  color: rgba(255,255,255,0.85);
}

.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .theme-toggle:hover),
.hero-navbar :deep(.blog-navbar:not(.is-scrolled) .admin-link:hover) {
  color: #fff;
  background: rgba(255,255,255,0.15);
}

/* 滚动后：纯白背景自动由 --bg-nav: #ffffff + is-scrolled 类处理 */

.hero-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 32px;
  z-index: 2;
  pointer-events: none; /* 让点击穿透到导航栏 */
}

.hero-content {
  text-align: center;
  padding: 0 24px;
}

.hero-title {
  font-size: 44px;
  font-weight: 300;
  letter-spacing: 0.15em;
  color: #4a4458;
  margin: 0 0 12px;
  text-shadow: 0 1px 4px rgba(255,255,255,0.6);
}

html.dark .hero-title {
  color: #ffffff;
  text-shadow: 0 1px 4px rgba(0,0,0,0.6);
}

.hero-subtitle {
  font-size: 15px;
  font-weight: 300;
  letter-spacing: 0.2em;
  color: #8b7fa8;
  margin: 0 0 20px;
  text-shadow: 0 1px 3px rgba(255,255,255,0.5);
}

html.dark .hero-subtitle {
  color: #cccccc;
  text-shadow: 0 1px 3px rgba(0,0,0,0.5);
}

.hero-line {
  width: 60px;
  height: 1px;
  margin: 0 auto;
  background: rgba(139,127,168,0.5);
}

/* 内容布局 */
.content-layout {
  display: flex;
  gap: 24px;
  padding-top: 24px;
}

.article-list {
  flex: 1;
  min-width: 0;
}

.sidebar {
  width: 320px;
  flex-shrink: 0;
}

/* 文章卡片 */
.article-card {
  border: 1px solid var(--border-color);
  transition: all var(--transition);
}

.article-card:hover {
  transform: translateY(-2px);
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 13px;
}

.top-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #f56c6c;
  font-weight: 600;
}

.category-tag {
  color: var(--accent);
  background: rgba(155, 127, 212, 0.1);
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
}

.date-text {
  color: var(--text-muted);
}

.card-title-link {
  text-decoration: none;
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 10px;
  line-height: 1.4;
  transition: color var(--transition);
}

.card-title:hover {
  color: var(--accent);
}

.card-summary {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.tag-item {
  font-size: 12px;
  color: var(--text-muted);
}

.card-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-muted);
}

.card-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding-bottom: 32px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 0;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

/* 侧边栏 */
.sidebar-card {
  margin-bottom: 20px;
}

.sidebar-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom-color: var(--border-color);
}

.sidebar-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: var(--text-primary);
}

/* 博主信息 */
.profile-card {
  text-align: center;
}

.profile-avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 12px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid var(--accent-light);
}

.profile-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.profile-bio {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.8;
  margin-bottom: 16px;
}

.profile-stats {
  display: flex;
  justify-content: center;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: var(--accent);
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

/* 热门文章 */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 8px;
  transition: all var(--transition);
  color: var(--text-secondary);
}

.hot-item:hover {
  background: rgba(155, 127, 212, 0.06);
}

.hot-rank {
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  border-radius: 4px;
  background: var(--border-color);
  color: var(--text-muted);
  flex-shrink: 0;
}

.hot-rank.top3 {
  background: var(--accent);
  color: #fff;
}

.hot-title {
  flex: 1;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hot-views {
  font-size: 11px;
  color: var(--text-muted);
  flex-shrink: 0;
}

.empty-hot {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
  padding: 16px 0;
}

/* 标签云 */
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.cloud-tag {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  border: 1px solid;
  transition: all var(--transition);
  cursor: default;
}

.cloud-tag:hover {
  transform: scale(1.05);
}

/* 响应式 */
@media (max-width: 900px) {
  .content-layout {
    flex-direction: column;
  }
  .sidebar {
    width: 100%;
  }
  .hero-bg {
    height: 40vh;
    max-height: 400px;
  }
  .hero-title {
    font-size: 28px;
  }
  .hero-subtitle {
    font-size: 13px;
  }
}
</style>
