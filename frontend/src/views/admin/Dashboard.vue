<template>
  <div class="dashboard">
    <h2 class="page-title">仪表盘</h2>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="item in statsCards" :key="item.label"
           :style="{ '--card-accent': item.color }">
        <div class="stat-icon">
          <el-icon :size="28"><component :is="item.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ item.value }}</span>
          <span class="stat-label">{{ item.label }}</span>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="chart-section">
      <div class="chart-card">
        <h3 class="chart-title">近7天访问趋势</h3>
        <div ref="chartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { getDashboard } from '@/api/admin'
import { useThemeStore } from '@/stores/theme'
import * as echarts from 'echarts'

const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)
const chartRef = ref(null)
let chartInstance = null

const dashboardData = ref({
  articleCount: 0,
  categoryCount: 0,
  tagCount: 0,
  commentCount: 0,
  totalViews: 0,
  weeklyViews: []
})

const statsCards = computed(() => [
  { label: '文章总数', value: dashboardData.value.articleCount, icon: 'Document', color: '#9b7fd4' },
  { label: '分类数量', value: dashboardData.value.categoryCount, icon: 'Collection', color: '#f0a5c0' },
  { label: '标签数量', value: dashboardData.value.tagCount, icon: 'PriceTag', color: '#89c4e1' },
  { label: '评论总数', value: dashboardData.value.commentCount, icon: 'ChatDotRound', color: '#a3d9a5' },
  { label: '总阅读量', value: dashboardData.value.totalViews, icon: 'View', color: '#f5a97f' }
])

const fetchData = async () => {
  try {
    const res = await getDashboard()
    dashboardData.value = res.data
    initChart()
  } catch {}
}

const initChart = () => {
  if (!chartRef.value) return
  if (chartInstance) chartInstance.dispose()

  chartInstance = echarts.init(chartRef.value)

  const weeklyData = dashboardData.value.weeklyViews || []
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: isDark.value ? '#252840' : '#fff',
      borderColor: isDark.value ? '#323458' : '#ede4ff',
      textStyle: { color: isDark.value ? '#e8e3f0' : '#3d3155', fontSize: 13 }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: weeklyData.map(d => d.date),
      axisLine: { lineStyle: { color: isDark.value ? '#323458' : '#ede4ff' } },
      axisLabel: { color: isDark.value ? '#b8b0cc' : '#7b6b9a' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: isDark.value ? '#323458' : '#ede4ff', type: 'dashed' } },
      axisLabel: { color: isDark.value ? '#b8b0cc' : '#7b6b9a' }
    },
    series: [{
      name: '阅读量',
      type: 'line',
      smooth: true,
      data: weeklyData.map(d => d.view_count || 0),
      lineStyle: { color: '#9b7fd4', width: 3 },
      itemStyle: { color: '#9b7fd4' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(155,127,212,0.3)' },
          { offset: 1, color: 'rgba(155,127,212,0.02)' }
        ])
      },
      symbol: 'circle',
      symbolSize: 6
    }]
  }

  chartInstance.setOption(option)
}

const handleResize = () => chartInstance?.resize()

onMounted(async () => {
  await fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  chartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})

watch(isDark, () => initChart())
</script>

<style scoped>
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow);
  transition: all var(--transition);
  border-left: 3px solid var(--card-accent);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-hover);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(155, 127, 212, 0.1);
  color: var(--card-accent);
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 2px;
}

/* 图表 */
.chart-section {
  display: grid;
  gap: 16px;
}

.chart-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 24px;
  box-shadow: var(--shadow);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.chart-container {
  width: 100%;
  height: 350px;
}
</style>
