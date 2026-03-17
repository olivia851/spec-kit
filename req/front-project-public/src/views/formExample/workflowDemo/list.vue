<template>
  <div
    v-loading="loading"
    element-loading-text="请稍候"
    element-loading-spinner="el-icon-loading"
    element-loading-background="rgba(0, 0, 0, 0.6)"
  >
    <CommonSearchForm
      :title="searchTitle"
      :button-one-line="buttonOneLine"
      :table-height.sync="tableHeight"
      :button-span="buttonSpan"
      @reset-callback="resetSearch"
      @query-callback="getListData"
    >
      <el-form
        ref="workflowFormSearch"
        slot="searchFormSlot"
        inline
        size="small"
        :model="workflowFormSearch"
        label-width="120px"
        class="inline-form workflow-form"
      >
        <el-row class="row-bg">
          <el-col :span="8">
            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="workflowFormSearch.projectName" placeholder="请输入需要查询的项目名称" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="项目类型" prop="projectType">
              <el-select v-model="workflowFormSearch.projectType" placeholder="请选择项目类型">
                <el-option v-for="item in projectType" :key="item.code" :label="item.name" :value="item.code" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="项目编号" prop="projectId">
              <el-select v-model="workflowFormSearch.vocation" placeholder="请选择项目类型">
                <el-option v-for="item in vocationType" :key="item.code" :label="item.name" :value="item.code" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </CommonSearchForm>

    <common-title title="查询结果" :class="{ borderTop: showBorderTop }">
      <el-button slot="resultButtonSlot" type="primary" @click="addData">新增</el-button>
    </common-title>
    <div class="list-result">
      <el-table
        :data="demoListData"
        border
        cell-class-name="table-cell"
        header-cell-class-name="table-cell header-cell"
        :height.sync="tableHeight"
        style="width: 100%"
      >
        <el-table-column fixed prop="projectId" label="项目编号" width="120" />
        <el-table-column prop="projectName" label="项目名称" />
        <el-table-column prop="projectType" label="项目类型" width="120">
          <template slot-scope="scope">
            {{ getDictCodeName('project_type', scope.row.projectType) }}
          </template>
        </el-table-column>
        <el-table-column prop="vocation" label="行业" width="120">
          <template slot-scope="scope">
            {{ getDictCodeName('vocation_type', scope.row.vocation) }}
          </template>
        </el-table-column>
        <el-table-column prop="projectAuthority" label="项目权限" width="120">
          <template slot-scope="scope">
            {{ getDictCodeName('project_authority', scope.row.projectAuthority) }}
          </template>
        </el-table-column>
        <el-table-column prop="formStatus" label="表单状态" width="120">
          <template slot-scope="scope">
            <span
              class="form-status_draft"
              :class="{
                'form-status_approving': scope.row.formStatus == 'FS03',
                'form-status_success': scope.row.formStatus == 'FS04',
                'form-status_reject': scope.row.formStatus == 'FS05',
              }"
            >
              {{ getDictCodeName('form_status', scope.row.formStatus) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" align="left" width="200">
          <template slot-scope="scope">
            <el-button type="text" @click="viewData(scope.row)">查看</el-button>
            <el-button
              v-if="scope.row.formStatus === 'FS01'"
              type="text"
              size="small"
              @click="editData(scope.row)"
            >编辑</el-button>
            <el-button
              v-if="scope.row.formStatus === 'FS01'"
              type="text"
              class="text-button-danger"
              @click="deleteData(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-pagination
      background
      small
      :current-page="page"
      :page-sizes="[10, 20, 30, 40, 80]"
      :page-size="size"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="changePageSize"
      @current-change="changeCurrentPage"
    />
  </div>
</template>

<script>
import request from '@/utils/request'
import { getDictName } from '@/utils/dict'
import { computeTableHeight } from 'chamc-web-modules/lib/modulesCommonJs'

export default {
  name: 'WorkflowDemo',
  data: function() {
    return {
      page: 1,
      size: 20,
      searchTitle: '查询条件',
      buttonOneLine: false,
      buttonSpan: 3,
      projectType: '',
      vocationType: '',
      workflowFormSearch: {},
      demoListData: [],
      total: 0,
      showBorderTop: true,
      allSelectDict: [],
      tableHeight: 0,
      loading: true
    }
  },
  created: function() {
    const self = this
    this.initDict()
    this.getListData()
    this.$nextTick(function() {
      self.tableHeight = computeTableHeight()
    })
  },
  mounted: function() {
    const self = this
    window.onresize = () => {
      return (() => {
        self.tableHeight = computeTableHeight()
      })()
    }
  },
  methods: {
    initDict: function() {
      this.allSelectDict = this.$store.getters.selectDict
      this.projectType = this.allSelectDict['project_type']
      this.vocationType = this.allSelectDict['vocation_type']
    },
    // 获取列表数据
    getListData: function(page) {
      const self = this
      if (!page) {
        this.page = 1
      }
      this.workflowFormSearch['page'] = this.page - 1
      this.workflowFormSearch['size'] = this.size
      request({
        method: 'get',
        url: '/business/demo/formDemo',
        params: this.workflowFormSearch
      }).then(res => {
        self.demoListData = res.data.content
        self.total = parseInt(res.data.totalElements)
        self.loading = false
      })
    },
    operateData: function(row, method) {
      const self = this
      self[method](row)
    },
    getDictCodeName: function(type, code) {
      return getDictName(this.$store.getters.selectDict[type], code)
    },
    addData: function() {
      this.$router.push({
        name: 'WorkflowDemoManage',
        params: { formId: '', oper: 'add' }
      })
    },
    viewData: function(row) {
      this.$router.push({
        name: 'WorkflowDemoManage',
        params: { formId: row.id, oper: 'view' }
      })
    },
    editData: function(row) {
      this.$router.push({
        name: 'WorkflowDemoManage',
        params: { formId: row.id, oper: 'edit' }
      })
    },
    deleteData: function(row) {
      console.log('deleteData 被调用了')
    },
    changePageSize: function(val) {
      this.size = val
      this.page = 1
      this.getListData()
    },
    changeCurrentPage: function(val) {
      this.page = val
      this.getListData(val)
    },
    // computeTableHeight: function() {
    //   const self = this
    //   const navbarHeight = parseInt(document.getElementsByClassName('navbar')[0].offsetHeight)
    //   const tagsHeigth = parseInt(document.getElementsByClassName('tags-view-container')[0].offsetHeight)
    //   const searchTitle = parseInt(document.getElementsByClassName('common-search-form')[0].offsetHeight)
    //   const contentTitle = parseInt(document.getElementsByClassName('content-title')[0].offsetHeight)
    //   const pageContent = parseInt(document.getElementsByClassName('el-pagination')[0].offsetHeight)
    //   const totalHeight = navbarHeight + tagsHeigth + searchTitle + contentTitle + pageContent + 50
    //   const tableHeight = window.innerHeight - totalHeight
    //   self.tableHeight = tableHeight
    // },
    resetSearch: function() {
      for (const item in this.workflowFormSearch) {
        this.workflowFormSearch[item] = ''
      }
      this.getListData()
    }
  }
}
</script>

<style scoped>
.borderTop {
  border-top: 10px solid #f1f2f5;
}
.inline-form ::v-deep .el-form-item {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content {
  width: calc(100% - 120px);
}
.inline-form ::v-deep .el-form-item__content .el-select {
  width: 100%;
}
.danger-text-button {
  color: #f56c6c;
}
.list-result {
  padding: 0 10px;
  background: #ffffff;
}
</style>
