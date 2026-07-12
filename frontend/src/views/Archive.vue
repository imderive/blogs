<template>
  <div class="archive-page">
    <BlogNavbar />
    <div class="archive-container">
      <!-- 顶部统计 -->
      <div class="archive-header">
        <h1 class="archive-title">归档</h1>
        <p class="archive-count">共 <span>{{ totalCount }}</span> 篇文章</p>
      </div>

      <!-- 时间轴 -->
      <div class="timeline" v-if="grouped.length > 0">
        <div class="year-group" v-for="year in grouped" :key="year.year">
          <div class="year-label">{{ year.year }}</div>
          <div class="year-items">
            <div class="timeline-item" v-for="item in year.articles" :key="item.id">
              <div class="timeline-dot"></div>
              <div class="timeline-date">{{ formatDate(item.createTime) }}</div>
              <router-link :to="`/article/${item.id}`" class="timeline-title">
                {{ item.title }}
              </router-link>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="empty-state">
        <span class="empty-icon">📭</span>
        <p>还没有文章</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getArchive } from '@/api/article'
import BlogNavbar from '@/components/BlogNavbar.vue'

const articles = ref([])

const totalCount = computed(() => articles.value.length)

const grouped = computed(() => {
  const map = {}
  articles.value.forEach(a => {
    const year = new Date(a.createTime).getFullYear()
    if (!map[year]) map[year] = []
    map[year].push(a)
  })
  return Object.entries(map)
    .sort(([a], [b]) => b - a)
    .map(([year, items]) => ({ year: Number(year), articles: items }))
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${mm}-${dd}`
}

onMounted(async () => {
  try {
    const res = await getArchive()
    articles.value = res.data || []
  } catch {}
})
</script>

<style scoped>
.archive-page {
  min-height: 100vh;
  background: var(--bg-primary);
  transition: background var(--transition);
}

.archive-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 100px 24px 60px;
}

/* 顶部 */
.archive-header {
  text-align: center;
  margin-bottom: 48px;
}

.archive-title {
  font-size: 32px;
  font-weight: 300;
  letter-spacing: 0.1em;
  color: var(--text-primary);
  margin: 0 0 12px;
}

.archive-count {
  font-size: 14px;
  color: var(--text-muted);
  margin: 0;
}

.archive-count span {
  color: var(--text-secondary);
  font-weight: 600;
}

/* 年份组 */
.year-group {
  margin-bottom: 40px;
}

.year-label {
  font-size: 22px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 20px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
}

/* 时间轴条目 */
.year-items {
  position: relative;
  padding-left: 28px;
}

.year-items::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: var(--border-color);
}

.timeline-item {
  position: relative;
  display: flex;
  align-items: baseline;
  gap: 14px;
  padding: 10px 0;
}

.timeline-dot {
  position: absolute;
  left: -24px;
  top: 16px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--text-muted);
  border: 2px solid var(--border-color);
  flex-shrink: 0;
  transition: background 0.2s, border-color 0.2s;
}

.timeline-item:hover .timeline-dot {
  background: var(--accent);
  border-color: var(--accent);
}

.timeline-date {
  font-size: 13px;
  color: var(--text-muted);
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
  min-width: 42px;
}

.timeline-title {
  font-size: 15px;
  color: var(--text-secondary);
  text-decoration: none;
  transition: color 0.2s;
  line-height: 1.5;
}

.timeline-title:hover {
  color: var(--accent);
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

@media (max-width: 768px) {
  .archive-container {
    padding: 80px 16px 40px;
  }
  .archive-title {
    font-size: 26px;
  }
  .year-label {
    font-size: 18px;
  }
}
</style>
