<template>
  <div class="export-import-container">
    <!-- 导入区域 -->
    <div class="import-section" v-if="showImport">
      <el-upload
        ref="upload"
        class="upload-demo"
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :before-upload="beforeUpload"
        :on-success="handleSuccess"
        :on-error="handleError"
        :on-progress="handleProgress"
        :file-list="fileList"
        :limit="1"
        accept=".xlsx,.xls"
        :auto-upload="false"
        :on-change="handleFileChange"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <div class="el-upload__tip" slot="tip">
          只能上传Excel文件（.xlsx/.xls），且不超过10MB
        </div>
      </el-upload>

      <!-- 进度条 -->
      <el-progress
        v-if="uploading"
        :percentage="uploadPercentage"
        :status="uploadStatus"
        class="upload-progress"
      ></el-progress>

      <!-- 操作按钮 -->
      <div class="operation-buttons">
        <el-button
          type="primary"
          @click="submitUpload"
          :loading="uploading"
          :disabled="fileList.length === 0"
        >
          确认导入
        </el-button>
        <el-button @click="downloadTemplate" type="success">
          下载模板
        </el-button>
        <el-button @click="clearFiles" :disabled="fileList.length === 0">
          清空
        </el-button>
      </div>

      <!-- 导入结果 -->
      <div v-if="importResult" class="import-result">
        <el-alert
          :title="importResult.message"
          :type="importResult.success ? 'success' : 'error'"
          :closable="false"
          show-icon
          class="result-alert"
        ></el-alert>

        <!-- 错误详情 -->
        <div v-if="importResult.errors && importResult.errors.length > 0" class="error-details">
          <h4>错误详情（{{ importResult.errors.length }}条）：</h4>
          <el-table
            :data="importResult.errors.slice(0, 10)"
            border
            size="small"
            max-height="300"
          >
            <el-table-column prop="row" label="行号" width="80"></el-table-column>
            <el-table-column prop="column" label="列名" width="120"></el-table-column>
            <el-table-column prop="value" label="值" width="150"></el-table-column>
            <el-table-column prop="error" label="错误信息"></el-table-column>
          </el-table>
          <p v-if="importResult.errors.length > 10" class="error-tip">
            显示前10条错误，共{{ importResult.errors.length }}条错误
          </p>
        </div>

        <!-- 统计信息 -->
        <div v-if="importResult.statistics" class="statistics">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-label">总记录数</div>
                <div class="stat-value">{{ importResult.statistics.total }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item success">
                <div class="stat-label">成功</div>
                <div class="stat-value">{{ importResult.statistics.success }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item error">
                <div class="stat-label">失败</div>
                <div class="stat-value">{{ importResult.statistics.error }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="stat-item">
                <div class="stat-label">成功率</div>
                <div class="stat-value">
                  {{ calculateSuccessRate(importResult.statistics) }}%
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
    </div>

    <!-- 导出区域 -->
    <div class="export-section" v-if="showExport">
      <div class="export-options">
        <el-form :model="exportForm" label-width="100px">
          <el-form-item label="导出格式">
            <el-select v-model="exportForm.format" placeholder="请选择">
              <el-option label="Excel" value="excel"></el-option>
              <el-option label="CSV" value="csv"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="导出范围" v-if="showExportRange">
            <el-radio-group v-model="exportForm.range">
              <el-radio label="all">全部</el-radio>
              <el-radio label="selected">已选</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>

      <div class="operation-buttons">
        <el-button
          type="success"
          @click="handleExport"
          :loading="exporting"
        >
          导出数据
        </el-button>
        <el-button @click="cancel">取消</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { downloadTemplate } from '@/api/data'

export default {
  name: 'ExportImport',

  props: {
    // 显示导入区域
    showImport: {
      type: Boolean,
      default: true
    },
    // 显示导出区域
    showExport: {
      type: Boolean,
      default: false
    },
    // 显示导出范围选择
    showExportRange: {
      type: Boolean,
      default: false
    },
    // 上传URL
    uploadUrl: {
      type: String,
      required: true
    },
    // 导出函数
    exportFunction: {
      type: Function,
      default: null
    }
  },

  data() {
    return {
      fileList: [],
      uploading: false,
      uploadPercentage: 0,
      uploadStatus: null,
      importResult: null,
      exporting: false,
      exportForm: {
        format: 'excel',
        range: 'all'
      }
    }
  },

  computed: {
    uploadHeaders() {
      const token = localStorage.getItem('token')
      return token ? { 'Authorization': `Bearer ${token}` } : {}
    }
  },

  methods: {
    // 上传前验证
    beforeUpload(file) {
      const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                      file.type === 'application/vnd.ms-excel'
      const isLt10M = file.size / 1024 / 1024 < 10

      if (!isExcel) {
        this.$message.error('只能上传Excel文件！')
        return false
      }
      if (!isLt10M) {
        this.$message.error('文件大小不能超过10MB！')
        return false
      }

      return true
    },

    // 文件状态改变
    handleFileChange(file, fileList) {
      this.fileList = fileList
    },

    // 上传进度
    handleProgress(event) {
      this.uploadPercentage = Math.round(event.percent)
    },

    // 上传成功
    handleSuccess(response) {
      this.uploading = false
      this.uploadStatus = 'success'

      if (response.code === 200) {
        this.importResult = {
          success: true,
          message: '导入成功',
          statistics: response.data.statistics || null,
          errors: []
        }
        this.$emit('import-success', response.data)
        this.$message.success('导入成功')
      } else {
        this.importResult = {
          success: false,
          message: response.message || '导入失败',
          statistics: response.data?.statistics || null,
          errors: response.data?.errors || []
        }
        this.$emit('import-error', response)
        this.$message.error(response.message || '导入失败')
      }
    },

    // 上传失败
    handleError(error) {
      this.uploading = false
      this.uploadStatus = 'exception'
      this.importResult = {
        success: false,
        message: '上传失败',
        statistics: null,
        errors: []
      }
      this.$emit('import-error', error)
      this.$message.error('上传失败：' + error.message)
    },

    // 提交上传
    submitUpload() {
      if (this.fileList.length === 0) {
        this.$message.warning('请先选择文件')
        return
      }

      this.uploading = true
      this.uploadPercentage = 0
      this.importResult = null
      this.$refs.upload.submit()
    },

    // 清空文件
    clearFiles() {
      this.$refs.upload.clearFiles()
      this.fileList = []
      this.importResult = null
    },

    // 下载模板
    async downloadTemplate() {
      try {
        const response = await downloadTemplate()
        const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '数据导入模板_' + new Date().toLocaleDateString() + '.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('模板下载成功')
      } catch (error) {
        this.$message.error('模板下载失败')
      }
    },

    // 处理导出
    async handleExport() {
      if (!this.exportFunction) {
        this.$message.error('未配置导出函数')
        return
      }

      this.exporting = true
      try {
        await this.exportFunction(this.exportForm)
        this.$emit('export-success')
        this.$message.success('导出成功')
      } catch (error) {
        this.$emit('export-error', error)
        this.$message.error('导出失败：' + error.message)
      } finally {
        this.exporting = false
      }
    },

    // 取消
    cancel() {
      this.$emit('cancel')
    },

    // 计算成功率
    calculateSuccessRate(statistics) {
      if (!statistics || statistics.total === 0) {
        return 0
      }
      return Math.round((statistics.success / statistics.total) * 100)
    },

    // 重置组件状态
    reset() {
      this.clearFiles()
      this.uploading = false
      this.uploadPercentage = 0
      this.uploadStatus = null
      this.importResult = null
      this.exporting = false
    }
  }
}
</script>

<style scoped>
.export-import-container {
  padding: 20px;
}

.import-section, .export-section {
  margin-bottom: 30px;
}

.upload-demo {
  margin-bottom: 20px;
}

.upload-progress {
  margin-top: 20px;
  margin-bottom: 20px;
}

.operation-buttons {
  margin-top: 20px;
  text-align: center;
}

.operation-buttons .el-button {
  margin: 0 10px;
}

.import-result {
  margin-top: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.result-alert {
  margin-bottom: 20px;
}

.error-details {
  margin-top: 20px;
}

.error-details h4 {
  margin-bottom: 10px;
  color: #606266;
}

.error-tip {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}

.statistics {
  margin-top: 20px;
}

.stat-item {
  text-align: center;
  padding: 15px;
  background-color: #fff;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.stat-item.success {
  border-color: #67c23a;
}

.stat-item.error {
  border-color: #f56c6c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.export-options {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>
