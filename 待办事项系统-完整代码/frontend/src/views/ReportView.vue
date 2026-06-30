<template>
  <div class="report-container">
    <el-card class="search-card">
      <div class="search-form">
        <el-form :inline="true" :model="formData" class="search-form">
          <el-form-item label="报告类型">
            <el-select v-model="formData.type" placeholder="请选择报告类型" style="width: 150px">
              <el-option label="日报" value="daily" />
              <el-option label="周报" value="weekly" />
              <el-option label="月报" value="monthly" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="formData.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 300px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleGenerate" :loading="loading">
              <el-icon><Document /></el-icon>
              生成报告
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card class="result-card" v-if="reportData">
      <div class="result-header">
        <div class="result-info">
          <span class="report-type">{{ reportTypeName }}</span>
          <span class="date-range">{{ reportData.dateRange }}</span>
        </div>
        <span class="generate-time">生成时间: {{ formatTime(reportData.generateTime) }}</span>
      </div>
      <div class="report-content">
        <div class="content-text" v-html="formatContent(reportData.content)"></div>
      </div>
      <div class="result-actions">
        <el-button type="success" @click="handleCopy">
          <el-icon><CopyDocument /></el-icon>
          复制报告
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </el-card>

    <el-card class="empty-card" v-else>
      <div class="empty-content">
        <el-icon class="empty-icon"><Document /></el-icon>
        <p>选择报告类型，点击"生成报告"按钮获取AI智能总结</p>
        <p class="empty-hint">支持日报、周报、月报自动生成</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Document, CopyDocument, Download } from '@element-plus/icons-vue'
import { generateReport } from '@/api/report'
import { ElMessage } from 'element-plus'

const formData = ref({
  type: 'daily',
  dateRange: []
})

const loading = ref(false)
const reportData = ref(null)

const reportTypeName = computed(() => {
  const types = { daily: '日报', weekly: '周报', monthly: '月报' }
  return types[formData.value.type] || '日报'
})

function handleGenerate() {
  loading.value = true
  
  const data = {
    type: formData.value.type
  }
  
  if (formData.value.dateRange && formData.value.dateRange.length === 2) {
    data.startDate = formData.value.dateRange[0]
    data.endDate = formData.value.dateRange[1]
  }
  
  generateReport(data).then(res => {
    reportData.value = res
    loading.value = false
    ElMessage.success('报告生成成功')
  }).catch(err => {
    loading.value = false
    ElMessage.error('报告生成失败: ' + (err.message || '未知错误'))
  })
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

function formatContent(content) {
  if (!content) return ''
  return content.replace(/\n/g, '<br/>').replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

function handleCopy() {
  if (!reportData.value?.content) return
  
  navigator.clipboard.writeText(reportData.value.content).then(() => {
    ElMessage.success('报告内容已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

function handleExport() {
  if (!reportData.value?.content) return
  
  const content = `【${reportTypeName.value}】${reportData.value.dateRange}\n\n${reportData.value.content}\n\n生成时间：${formatTime(reportData.value.generateTime)}`
  
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${reportTypeName.value}_${reportData.value.dateRange.replace(/\s/g, '')}.txt`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  
  ElMessage.success('报告导出成功')
}
</script>

<style scoped>
.report-container {
  max-width: 900px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  align-items: center;
  gap: 15px;
}

.result-card {
  min-height: 400px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.result-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.report-type {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
}

.date-range {
  font-size: 14px;
  color: #606266;
}

.generate-time {
  font-size: 12px;
  color: #909399;
}

.report-content {
  min-height: 300px;
}

.content-text {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
}

.result-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.empty-card {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-content {
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: #c0c4cc;
  margin-bottom: 20px;
}

.empty-content p {
  color: #909399;
  margin: 5px 0;
}

.empty-hint {
  font-size: 12px;
}
</style>