<template>
  <div class="dict-manage-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="分类管理" name="category">
        <DictTable
          title="分类管理"
          :list="categoryList"
          :loading="categoryLoading"
          @add="handleAddCategory"
          @edit="handleEditCategory"
          @delete="handleDeleteCategory"
        />
      </el-tab-pane>
      <el-tab-pane label="重要程度管理" name="importance">
        <DictTable
          title="重要程度管理"
          :list="importanceList"
          :loading="importanceLoading"
          @add="handleAddImportance"
          @edit="handleEditImportance"
          @delete="handleDeleteImportance"
        />
      </el-tab-pane>
      <el-tab-pane label="状态管理" name="status">
        <DictTable
          title="状态管理"
          :list="statusList"
          :loading="statusLoading"
          @add="handleAddStatus"
          @edit="handleEditStatus"
          @delete="handleDeleteStatus"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px">
      <el-form :model="form" :rules="rules" ref="dictForm" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import DictTable from '@/components/DictTable.vue'
import {
  getCategoryList,
  addCategory,
  updateCategory,
  deleteCategory,
  getImportanceList,
  addImportance,
  updateImportance,
  deleteImportance,
  getStatusList,
  addStatus,
  updateStatus,
  deleteStatus
} from '@/api/dict'

const activeTab = ref('category')
const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const dictForm = ref(null)

const categoryList = ref([])
const categoryLoading = ref(false)
const importanceList = ref([])
const importanceLoading = ref(false)
const statusList = ref([])
const statusLoading = ref(false)

const form = reactive({
  id: null,
  name: '',
  type: ''
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

onMounted(() => {
  loadCategoryList()
  loadImportanceList()
  loadStatusList()
})

async function loadCategoryList() {
  categoryLoading.value = true
  try {
    categoryList.value = await getCategoryList()
  } catch (error) {
    console.error(error)
  } finally {
    categoryLoading.value = false
  }
}

async function loadImportanceList() {
  importanceLoading.value = true
  try {
    importanceList.value = await getImportanceList()
  } catch (error) {
    console.error(error)
  } finally {
    importanceLoading.value = false
  }
}

async function loadStatusList() {
  statusLoading.value = true
  try {
    statusList.value = await getStatusList()
  } catch (error) {
    console.error(error)
  } finally {
    statusLoading.value = false
  }
}

function handleAddCategory() {
  form.id = null
  form.name = ''
  form.type = 'category'
  dialogTitle.value = '新增分类'
  dialogVisible.value = true
}

function handleEditCategory(row) {
  form.id = row.id
  form.name = row.name
  form.type = 'category'
  dialogTitle.value = '编辑分类'
  dialogVisible.value = true
}

function handleDeleteCategory(row) {
  ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCategory(row.id)
      ElMessage.success('删除成功')
      loadCategoryList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

function handleAddImportance() {
  form.id = null
  form.name = ''
  form.type = 'importance'
  dialogTitle.value = '新增重要程度'
  dialogVisible.value = true
}

function handleEditImportance(row) {
  form.id = row.id
  form.name = row.name
  form.type = 'importance'
  dialogTitle.value = '编辑重要程度'
  dialogVisible.value = true
}

function handleDeleteImportance(row) {
  ElMessageBox.confirm('确定要删除这个重要程度吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteImportance(row.id)
      ElMessage.success('删除成功')
      loadImportanceList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

function handleAddStatus() {
  form.id = null
  form.name = ''
  form.type = 'status'
  dialogTitle.value = '新增状态'
  dialogVisible.value = true
}

function handleEditStatus(row) {
  form.id = row.id
  form.name = row.name
  form.type = 'status'
  dialogTitle.value = '编辑状态'
  dialogVisible.value = true
}

function handleDeleteStatus(row) {
  ElMessageBox.confirm('确定要删除这个状态吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteStatus(row.id)
      ElMessage.success('删除成功')
      loadStatusList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

async function handleSubmit() {
  try {
    await dictForm.value.validate()
    submitLoading.value = true
    if (form.type === 'category') {
      if (form.id) {
        await updateCategory(form.id, form.name)
        ElMessage.success('修改成功')
      } else {
        await addCategory(form.name)
        ElMessage.success('新增成功')
      }
      loadCategoryList()
    } else if (form.type === 'importance') {
      if (form.id) {
        await updateImportance(form.id, form.name)
        ElMessage.success('修改成功')
      } else {
        await addImportance(form.name)
        ElMessage.success('新增成功')
      }
      loadImportanceList()
    } else if (form.type === 'status') {
      if (form.id) {
        await updateStatus(form.id, form.name)
        ElMessage.success('修改成功')
      } else {
        await addStatus(form.name)
        ElMessage.success('新增成功')
      }
      loadStatusList()
    }
    dialogVisible.value = false
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}
</script>

<style scoped>
.dict-manage-container {
  padding: 0;
}
</style>
