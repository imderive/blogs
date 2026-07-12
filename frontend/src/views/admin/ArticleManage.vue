<template>
  <div class="article-manage">
    <div class="page-header">
      <h2 class="page-title">文章管理</h2>
      <el-button type="primary" @click="openEditor(null)" :icon="Plus" round>
        写文章
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索文章标题..."
        clearable
        :prefix-icon="Search"
        @clear="fetchArticles"
        @keyup.enter="fetchArticles"
        style="width: 260px"
      />
      <el-select v-model="searchForm.status" placeholder="状态" clearable @change="fetchArticles" style="width: 120px">
        <el-option label="已发布" :value="1" />
        <el-option label="草稿" :value="0" />
      </el-select>
      <el-select v-model="searchForm.categoryId" placeholder="分类" clearable @change="fetchArticles" style="width: 160px">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
    </div>

    <!-- 数据表格 -->
    <el-table :data="articles" stripe style="width: 100%" v-loading="loading"
              :header-cell-style="{ background: isDark ? '#21233a' : '#faf9ff', color: isDark ? '#e8e3f0' : '#3d3155' }">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:6px">
            <el-tag v-if="row.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
            <el-tag v-if="row.status === 0" type="info" size="small">草稿</el-tag>
            <span>{{ row.title }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="110" />
      <el-table-column prop="viewCount" label="阅读" width="80" align="center" />
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEditor(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="handleDeleteClick(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-bar">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        v-model:page-size="searchForm.pageSize"
        v-model:current-page="searchForm.page"
      />
    </div>

    <!-- 文章编辑弹窗 -->
    <el-dialog
      v-model="editorVisible"
      :title="editorForm.id ? '编辑文章' : '写文章'"
      width="900px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="editorForm" label-position="top">
        <el-form-item label="标题" required>
          <el-input v-model="editorForm.title" placeholder="输入文章标题" size="large" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="分类">
              <el-select v-model="editorForm.categoryId" placeholder="选择分类" style="width:100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="标签">
              <el-select v-model="editorForm.tagIds" placeholder="选择标签" multiple style="width:100%">
                <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="设置">
              <el-checkbox v-model="editorForm.isTop" :true-value="1" :false-value="0">置顶</el-checkbox>
              <el-radio-group v-model="editorForm.status" style="margin-left:12px">
                <el-radio :value="1">发布</el-radio>
                <el-radio :value="0">草稿</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="摘要">
          <el-input v-model="editorForm.summary" type="textarea" :rows="2" placeholder="文章摘要（选填）" />
        </el-form-item>
        <el-form-item label="封面图片">
          <div style="display:flex;align-items:center;gap:12px">
            <el-input v-model="editorForm.coverImage" placeholder="输入图片URL" style="flex:1" />
            <el-upload
              :show-file-list="false"
              :before-upload="handleUpload"
              accept="image/*"
            >
              <el-button>本地上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="内容 (Markdown)" required>
          <el-input
            v-model="editorForm.content"
            type="textarea"
            :rows="18"
            placeholder="支持 Markdown 语法..."
            style="font-family:'Fira Code',Consolas,monospace;font-size:13px"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editorVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { getAdminArticles, saveArticle, deleteArticle } from '@/api/article'
import { getCategories } from '@/api/category'
import { getTags } from '@/api/tag'
import { uploadImage } from '@/api/admin'
import { useThemeStore } from '@/stores/theme'
import { ElMessage, ElMessageBox } from 'element-plus'

const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const articles = ref([])
const loading = ref(false)
const total = ref(0)
const categories = ref([])
const tags = ref([])

const searchForm = ref({
  page: 1,
  pageSize: 10,
  keyword: '',
  status: null,
  categoryId: null
})

const editorVisible = ref(false)
const saving = ref(false)
const editorForm = ref({
  id: null,
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: null,
  tagIds: [],
  isTop: 0,
  status: 1
})

const fetchArticles = async () => {
  loading.value = true
  try {
    const res = await getAdminArticles(searchForm.value)
    articles.value = res.data.list || []
    total.value = res.data.total || 0
  } catch {
    // 拦截器已弹窗提示错误
  } finally {
    loading.value = false
  }
}

// 监听页码变化请求数据；pageSize 变化时自动回到第1页
watch(() => searchForm.value.pageSize, () => {
  searchForm.value.page = 1
})

watch([() => searchForm.value.page, () => searchForm.value.pageSize], () => {
  fetchArticles()
})

const fetchMeta = async () => {
  try {
    const [catRes, tagRes] = await Promise.all([getCategories(), getTags()])
    categories.value = catRes.data || []
    tags.value = tagRes.data || []
  } catch {}
}

const openEditor = (row) => {
  if (row) {
    editorForm.value = {
      id: row.id,
      title: row.title,
      summary: row.summary || '',
      content: row.content || '',
      coverImage: row.coverImage || '',
      categoryId: row.categoryId,
      tagIds: row.tagNames ? [] : [],
      isTop: row.isTop,
      status: row.status
    }
  } else {
    editorForm.value = {
      id: null,
      title: '',
      summary: '',
      content: '',
      coverImage: '',
      categoryId: null,
      tagIds: [],
      isTop: 0,
      status: 1
    }
  }
  editorVisible.value = true
}

const handleSave = async () => {
  if (!editorForm.value.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!editorForm.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  saving.value = true
  try {
    const isNew = !editorForm.value.id
    await saveArticle(editorForm.value)
    ElMessage.success(isNew ? '发布成功' : '更新成功')
    editorVisible.value = false
    if (isNew) {
      searchForm.value.page = 1  // 新文章在列表最前面
    }
    await fetchArticles()
  } finally {
    saving.value = false
  }
}

const handleDeleteClick = (row) => {
  ElMessageBox.confirm(
    `确定删除文章「${row.title}」？删除后不可恢复。`,
    '确认删除',
    { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteArticle(row.id)
      ElMessage.success('删除成功')
      await fetchArticles()
      // 如果当前页已无数据且不是第一页，回到上一页
      if (articles.value.length === 0 && searchForm.value.page > 1) {
        searchForm.value.page--
        await fetchArticles()
      }
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleUpload = async (file) => {
  try {
    const res = await uploadImage(file)
    editorForm.value.coverImage = res.data.url
    ElMessage.success('上传成功')
  } catch {
    ElMessage.error('上传失败')
  }
  return false
}

onMounted(() => {
  fetchArticles()
  fetchMeta()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
