<template>
  <div class="todo-list-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryForm" @submit.prevent>
        <el-form-item label="搜索">
          <el-input v-model="queryForm.keyword" placeholder="搜索事项内容" clearable @keyup.enter="fetchList" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryForm.categoryId" placeholder="全部分类" clearable @change="fetchList">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.statusId" placeholder="全部状态" clearable @change="fetchList">
            <el-option v-for="item in statusList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="重要程度">
          <el-select v-model="queryForm.importanceId" placeholder="全部重要程度" clearable @change="fetchList">
            <el-option v-for="item in importanceList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="queryForm.sortOrder" @change="fetchList">
            <el-option label="创建时间倒序" value="desc" />
            <el-option label="创建时间正序" value="asc" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <div class="card-header">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增待办
        </el-button>
        <div class="batch-actions">
          <el-button type="success" @click="handleBatchComplete" :disabled="selectedIds.length === 0">
            <el-icon><Check /></el-icon>
            批量完成
          </el-button>
          <el-button type="danger" @click="handleBatchDelete" :disabled="selectedIds.length === 0">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </div>
      </div>

      <el-table :data="tableData" @selection-change="handleSelectionChange" v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="待办内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.categoryName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="importanceName" label="重要程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getImportanceTagType(row.importanceId)">{{ row.importanceName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.statusId)">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="completeTime" label="完成时间" width="180">
          <template #default="{ row }">
            {{ row.completeTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.statusId !== 3" type="success" link @click="handleComplete(row)">标记完成</el-button>
            <el-button v-else type="warning" link @click="handleUncomplete(row)">取消完成</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="todoForm" label-width="100px">
        <el-form-item label="待办内容" prop="content">
          <el-input type="textarea" v-model="form.content" :rows="3" placeholder="请输入待办内容" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="重要程度" prop="importanceId">
          <el-select v-model="form.importanceId" placeholder="请选择重要程度" style="width: 100%">
            <el-option v-for="item in importanceList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.id" label="状态" prop="statusId">
          <el-select v-model="form.statusId" placeholder="请选择状态" style="width: 100%">
            <el-option v-for="item in statusList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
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
import {
  getTodoList,
  createTodo,
  updateTodo,
  deleteTodo,
  completeTodo,
  uncompleteTodo,
  batchDeleteTodo,
  batchCompleteTodo
} from '@/api/todo'
import { getAllDict } from '@/api/dict'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const todoForm = ref(null)
const selectedIds = ref([])
const tableData = ref([])
const total = ref(0)

const categoryList = ref([])
const statusList = ref([])
const importanceList = ref([])

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: null,
  statusId: null,
  importanceId: null,
  sortOrder: 'desc',
  sortField: 'createTime'
})

const form = reactive({
  id: null,
  content: '',
  categoryId: null,
  importanceId: null,
  statusId: null
})

const rules = {
  content: [{ required: true, message: '请输入待办内容', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  importanceId: [{ required: true, message: '请选择重要程度', trigger: 'change' }]
}

onMounted(() => {
  loadDictData()
  fetchList()
})

async function loadDictData() {
  try {
    const result = await getAllDict()
    categoryList.value = result.categoryList
    statusList.value = result.statusList
    importanceList.value = result.importanceList
  } catch (error) {
    console.error(error)
  }
}

async function fetchList() {
  loading.value = true
  try {
    const result = await getTodoList(queryForm)
    tableData.value = result.list
    total.value = result.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryForm.pageNum = 1
  queryForm.keyword = ''
  queryForm.categoryId = null
  queryForm.statusId = null
  queryForm.importanceId = null
  queryForm.sortOrder = 'desc'
  fetchList()
}

function handleSizeChange(size) {
  queryForm.pageSize = size
  queryForm.pageNum = 1
  fetchList()
}

function handleCurrentChange(page) {
  queryForm.pageNum = page
  fetchList()
}

function handleSelectionChange(selection) {
  selectedIds.value = selection.map(item => item.id)
}

function handleAdd() {
  dialogTitle.value = '新增待办事项'
  form.id = null
  form.content = ''
  form.categoryId = null
  form.importanceId = null
  form.statusId = null
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑待办事项'
  form.id = row.id
  form.content = row.content
  form.categoryId = row.categoryId
  form.importanceId = row.importanceId
  form.statusId = row.statusId
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await todoForm.value.validate()
    submitLoading.value = true
    if (form.id) {
      await updateTodo(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createTodo(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确定要删除这个待办事项吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteTodo(row.id)
      ElMessage.success('删除成功')
      fetchList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

async function handleComplete(row) {
  try {
    await completeTodo(row.id)
    ElMessage.success('标记完成成功')
    fetchList()
  } catch (error) {
    console.error(error)
  }
}

async function handleUncomplete(row) {
  try {
    await uncompleteTodo(row.id)
    ElMessage.success('取消完成成功')
    fetchList()
  } catch (error) {
    console.error(error)
  }
}

function handleBatchDelete() {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个待办事项吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteTodo(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      fetchList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

async function handleBatchComplete() {
  try {
    await batchCompleteTodo(selectedIds.value)
    ElMessage.success('批量标记成功')
    selectedIds.value = []
    fetchList()
  } catch (error) {
    console.error(error)
  }
}

function getStatusTagType(statusId) {
  const map = {
    3: 'success',
    4: 'primary',
    5: 'info'
  }
  return map[statusId] || 'info'
}

function getImportanceTagType(importanceId) {
  const map = {
    6: 'danger',
    7: 'warning'
  }
  return map[importanceId] || 'info'
}
</script>

<style scoped>
.todo-list-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.batch-actions {
  display: flex;
  gap: 10px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
