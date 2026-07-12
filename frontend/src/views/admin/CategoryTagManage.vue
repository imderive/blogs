<template>
  <div class="category-tag-manage">
    <h2 class="page-title">分类 & 标签管理</h2>

    <el-row :gutter="24">
      <!-- 分类管理 -->
      <el-col :span="12">
        <div class="manage-card">
          <div class="card-header">
            <h3>
              <el-icon><Collection /></el-icon> 文章分类
            </h3>
            <el-button type="primary" size="small" :icon="Plus" @click="openCatDialog(null)" round>
              新增
            </el-button>
          </div>

          <el-table :data="categories" stripe size="small" style="width:100%">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="sort" label="排序" width="70" align="center" />
            <el-table-column prop="articleCount" label="文章数" width="70" align="center" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="openCatDialog(row)">编辑</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDelCat(row.id)">
                  <template #reference>
                    <el-button text type="danger" size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <!-- 标签管理 -->
      <el-col :span="12">
        <div class="manage-card">
          <div class="card-header">
            <h3>
              <el-icon><PriceTag /></el-icon> 文章标签
            </h3>
            <el-button type="primary" size="small" :icon="Plus" @click="openTagDialog(null)" round>
              新增
            </el-button>
          </div>

          <el-table :data="tags" stripe size="small" style="width:100%">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="名称">
              <template #default="{ row }">
                <span :style="{ display:'inline-flex',alignItems:'center',gap:'6px' }">
                  <span class="tag-dot" :style="{ background: row.color }"></span>
                  {{ row.name }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="articleCount" label="文章数" width="70" align="center" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="openTagDialog(row)">编辑</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDelTag(row.id)">
                  <template #reference>
                    <el-button text type="danger" size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- 分类弹窗 -->
    <el-dialog v-model="catVisible" :title="catForm.id ? '编辑分类' : '新增分类'" width="460px">
      <el-form :model="catForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="catForm.name" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="catForm.description" placeholder="分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="catForm.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCat" :loading="savingCat">保存</el-button>
      </template>
    </el-dialog>

    <!-- 标签弹窗 -->
    <el-dialog v-model="tagVisible" :title="tagForm.id ? '编辑标签' : '新增标签'" width="460px">
      <el-form :model="tagForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="tagForm.name" placeholder="标签名称" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="tagForm.color" />
          <span style="margin-left:8px;font-size:12px;color:var(--text-muted)">{{ tagForm.color }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tagVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTag" :loading="savingTag">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategories, saveCategory, deleteCategory } from '@/api/category'
import { getTags, saveTag, deleteTag } from '@/api/tag'
import { ElMessage } from 'element-plus'

const categories = ref([])
const tags = ref([])

// 分类表单
const catVisible = ref(false)
const savingCat = ref(false)
const catForm = ref({ id: null, name: '', description: '', sort: 0 })

const openCatDialog = (row) => {
  if (row) {
    catForm.value = { ...row }
  } else {
    catForm.value = { id: null, name: '', description: '', sort: 0 }
  }
  catVisible.value = true
}

const handleSaveCat = async () => {
  if (!catForm.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  savingCat.value = true
  try {
    await saveCategory(catForm.value)
    ElMessage.success('保存成功')
    catVisible.value = false
    fetchCategories()
  } finally {
    savingCat.value = false
  }
}

const handleDelCat = async (id) => {
  try {
    await deleteCategory(id)
    ElMessage.success('删除成功')
    fetchCategories()
  } catch {}
}

// 标签表单
const tagVisible = ref(false)
const savingTag = ref(false)
const tagForm = ref({ id: null, name: '', color: '#409EFF' })

const openTagDialog = (row) => {
  if (row) {
    tagForm.value = { ...row }
  } else {
    tagForm.value = { id: null, name: '', color: '#409EFF' }
  }
  tagVisible.value = true
}

const handleSaveTag = async () => {
  if (!tagForm.value.name.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  savingTag.value = true
  try {
    await saveTag(tagForm.value)
    ElMessage.success('保存成功')
    tagVisible.value = false
    fetchTags()
  } finally {
    savingTag.value = false
  }
}

const handleDelTag = async (id) => {
  try {
    await deleteTag(id)
    ElMessage.success('删除成功')
    fetchTags()
  } catch {}
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch {}
}

const fetchTags = async () => {
  try {
    const res = await getTags()
    tags.value = res.data || []
  } catch {}
}

onMounted(() => {
  fetchCategories()
  fetchTags()
})
</script>

<style scoped>
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
}

.manage-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius);
  padding: 20px;
  box-shadow: var(--shadow);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}
</style>
