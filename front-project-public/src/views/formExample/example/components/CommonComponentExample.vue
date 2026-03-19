<template>
  <div class="test-search-form">
    <common-anchor ref="dynamicAnchor" :anchor-list="anchorList" />
    <el-collapse v-model="activeName">
      <el-collapse-item title="1、搜索表单" name="searchFormDemo">
        <!-- 1、搜索表单 -->
        <common-search-form
          class="has-org-picker-title"
          button-one-line
          @reset-callback="resetForm"
          @query-callback="queryList"
        >
          <!-- 这里是标题后面的提示信息 -->
          <template>
            <span class="tip-line">(这是一行小字)</span>
          </template>
          <!-- 这里是搜索表单 -->
          <template #searchFormSlot>
            <el-form :model="formModel" size="small" inline label-width="75px">
              <el-form-item label="条件1">
                <el-input />
              </el-form-item>
              <el-form-item label="条件2">
                <el-input />
              </el-form-item>
              <el-form-item label="条件3">
                <el-input />
              </el-form-item>
              <el-form-item label="机构">
                <org-selector />
              </el-form-item>
            </el-form>
          </template>
          <!-- 这里是重置、查询按钮后面添加的其他按钮 -->
          <template #searchButtonSlot>
            <common-button type="plain">朴素按钮</common-button>
            <common-button type="cancel">取消按钮</common-button>
          </template>
        </common-search-form>
        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item id="topId" title="2、标题组件" name="commonTitleDemo">
        <!-- 2、标题组件 -->
        <!-- 这里是向标题行添加按钮,自定义标题行的fontSize为24px，且不展示标题下方的分割线 -->
        <common-title :show-line="false" :font-size="24" title="添加按钮的标题">
          <template #resultButtonSlot>
            <common-button type="plain" @click="clickNewButton">新增</common-button>
            <common-icon-button icon="el-icon-delete" @click="clickIconButton">图标按钮</common-icon-button>
            <common-icon-button
              disabled
              icon="iconfont ic-wangpan-f"
              @click="clickIconButton"
            >禁用图标按钮</common-icon-button>
          </template>
        </common-title>

        <div class="divide-line-10" />

        <!-- 这里是向标题行添加搜索框 -->
        <common-title class="has-org-picker-title" title="添加搜索框的标题行">
          <template #resultButtonSlot>
            <el-row>
              <el-col :span="10" class="left-input">
                <org-selector :show-org-list="showOrgList" />
              </el-col>
              <el-col :span="10">
                <el-input size="small" placeholder="请输入搜索内容" />
              </el-col>
            </el-row>
          </template>
        </common-title>

        <!-- 这是分割线公共样式 -->
        <div class="divide-line-10" />

        <!-- 这里是添加tip的标题内容 -->
        <common-title title="这是添加tip的标题">
          <template id="tip-line">
            <span class="tip-line">(这是一行小字)</span>
          </template>
        </common-title>

        <div class="divide-line-10" />

        <!-- 这里是纯标题内容 -->
        <common-title title="这里是自定义标题内容" />
        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="3、多行标题组件" name="commonFormTitleDemo">
        <!-- 3、多行标题组件 -->
        <div class="divide-line-10" />
        <common-form-title
          title="联合海南省分公司商业化收购并充足盛京银行等对沈阳筑成房地产发现有限公司不良债权项目"
          left-content="这是非html内容"
        >
          <!-- 这里是第二行左侧显示的内容 -->
          <template #leftSlot>
            <span>单位：元</span>
          </template>
          <!-- 这里是第二行右侧显示的内容 -->
          <template #rightSlot>
            <i class="iconfont ic-bangzhu-yuan-l1" style="margin-right: 5px" /><span>帮助说明与使用问题</span>
          </template>
        </common-form-title>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="4、按钮组件" name="commonButtonDemo">
        <!-- 4、按钮组件 -->
        <div class="common-component-div">
          <common-button type="cancel" @click="consoleTotal('name')">取消</common-button>
          <common-button type="reset">重置</common-button>
          <common-button>保存</common-button>
          <common-button type="plain">朴素按钮</common-button>
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="5、图标按钮组件" name="iconButtonDemo">
        <!-- 5、图标按钮组件 -->
        <div class="common-component-div">
          <common-icon-button icon="el-icon-delete" @click="clickIconButton">图标按钮</common-icon-button>
          <common-icon-button
            disabled
            icon="iconfont ic-wangpan-f"
            @click="clickIconButton"
          >禁用图标按钮</common-icon-button>
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item id="secondId" title="6、尚无数据组件" name="nodataDemo">
        <!-- 6、尚无数据组件 -->
        <div class="common-component-div nodata-div">
          <nodata />
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="7、附件上传组件" name="uploaderDemo">
        <!-- 7、附件上传组件 -->
        <div class="common-component-div">
          <common-uploader ref="uploader" download-url="/business/demo/formDemo/attachmentDownload" editable />
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="8、机构选择器" name="orgPickerDemo">
        <!-- 8、机构下拉选择器 -->
        <div class="common-component-div has-org-picker-title demo-org-selector">
          <org-selector
            key-type="code"
            placeholder="选择机构并返回code"
            :selected-org-code.sync="selectedOrg"
            @select-callback="selectedOrgCallback"
          />
          <org-selector
            key-type="id"
            placeholder="选择机构并返回id"
            :selected-org-id.sync="selectedOrgId"
            @select-callback="selectedOrgIdCallback"
          />
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="9、表格组件" name="tableDemo">
        <!-- 9、表格组件 -->
        <common-title title="测试表格组件" />
        <div class="test-table-page">
          <common-table
            :data="tableData"
            :total="totalElements"
            :column-list="jobTableColumn"
            show-radio
            :checked-rows.sync="checkedRows"
            height="200px"
            @handle-button="operateButton"
            @query-table-list="queryTable"
          />
        </div>

        <div class="divide-line-10" />

        <common-title title="测试自定义表格slot组件" />
        <div class="test-table-page">
          <common-table :total="totalElements" height="200px" @query-table-list="queryTable">
            <template #tableSlot>
              <el-table
                border
                :data="tableData"
                height="200px"
                style="width: 100%"
                cell-class-name="table-cell"
                header-cell-class-name="table-cell header-cell"
              >
                <el-table-column prop="jobContent" label="工作内容" />
                <el-table-column prop="jobDate" label="工作日期" align="right" width="150" />
                <el-table-column label="状态" width="100">
                  <template slot-scope="scope">
                    {{ scope.row | filterUsingStatus(getFilterParams()) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template slot-scope="scope">
                    <el-button type="text" size="small" @click="removeRow(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </template>
          </common-table>
        </div>

        <div class="divide-line-10" />
      </el-collapse-item>

      <el-collapse-item title="10、分页" name="pageDemo">
        <!-- 10、分页 -->
        <div class="test-page">
          <el-pagination
            background
            small
            :current-page="page"
            :page-sizes="[20, 100, 200, 300, 400]"
            :page-size="size"
            layout="total, sizes, prev, pager, next, jumper"
            :total="1000"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-collapse-item>
    </el-collapse>
    <common-table
      :data="tableData"
      :total="totalElements"
      :column-list="filterJobTableColumn"
      show-multi-checkbox
      :checked-rows.sync="checkedRows"
      :merge-row-keys="['jobDate', 'stopUsing']"
      height="200px"
      @handle-button="operateButton"
      @query-table-list="queryTable"
    />
  </div>
</template>
<script>
// import CommonTable from '../../../Leave/CommonTable'
export default {
  // components: {
  //   CommonTable
  // },
  filters: {
    filterUsingStatus: function(row, filterParam) {
      let operateName = ''
      if (filterParam) {
        filterParam.forEach(dict => {
          if (dict.code === row.stopUsing) {
            operateName = dict.name
          }
        })
      }
      return operateName
    }
  },
  data: function() {
    return {
      showOrgList: ['ORG100000005'],
      activeName: [
        'searchFormDemo',
        'commonTitleDemo',
        'commonFormTitleDemo',
        'commonButtonDemo',
        'iconButtonDemo',
        'nodataDemo',
        'uploaderDemo',
        'orgPickerDemo'
      ],
      formModel: {},
      selectedOrg: null,
      selectedOrgId: null,
      page: 1,
      size: 20,
      tableData: [],
      dict: [
        { code: false, name: '停用' },
        { code: true, name: '启用' }
      ],
      totalElements: 0,
      filterJobTableColumn: [
        {
          label: '工作内容',
          prop: 'jobContent',
          headerAlign: 'left',
          align: 'left',
          render: row => {
            return '<a>' + row.jobContent + '</a>'
          },
          clickEvent: this.clickRowTitle
        },
        {
          label: '工作日期',
          prop: 'jobDate',
          width: '150'
        },
        {
          label: '状态',
          prop: 'stopUsing',
          width: '100',
          render: row => {
            return this.getDictName('data_status', row.stopUsing)
          }
        },
        {
          label: 'filter状态',
          width: '100',
          filter: 'filterUsingStatus',
          filterParams: this.getFilterParams()
        },
        {
          label: '操作',
          width: '120',
          operations: [
            {
              label: '删除',
              methodName: 'removeRow',
              type: 'danger'
            },
            {
              label: '新增',
              methodName: 'addRow'
            }
          ]
        }
      ],
      checkedRows: [],
      anchorList: [
        {
          id: 'topId',
          name: '头部锚点',
          shortName: '头部'
        },
        {
          id: 'secondId',
          name: '第二个锚点',
          shortName: '二毛'
        },
        {
          id: 'test',
          name: '第三个锚点'
        }
      ],
      jobTableColumn: [
        {
          label: '工作内容',
          prop: 'jobContent',
          headerAlign: 'left',
          align: 'left',
          render: row => {
            return '<a>' + row.jobContent + '</a>'
          },
          clickEvent: this.clickRowTitle
        },
        {
          label: '工作日期',
          prop: 'jobDate',
          width: '150'
        },
        {
          label: '状态',
          prop: 'stopUsing',
          width: '100',
          render: row => {
            return this.getDictName('data_status', row.stopUsing)
          }
        },
        {
          label: '操作',
          width: '120',
          operations: [
            {
              label: '删除',
              methodName: 'removeRow',
              type: 'danger'
            },
            {
              label: '新增',
              methodName: 'addRow'
            }
          ]
        }
      ]
    }
  },
  created: function() {
    this.queryTable()
  },
  methods: {
    clickTop: function() {
      console.info('clickTop')
      // 继续进行页面定位
      return false
    },
    clickSecond: function() {
      console.info('clickSecond')
      return false
    },
    getFilterParams: function() {
      return this.$store.getters.allLeafDict['data_status']
    },
    clickRowTitle: function(row) {
      console.info('clickRow', row)
    },
    getDictName: function(dictType, code) {
      const res =
        this.$store.getters.allLeafDict[dictType] instanceof Array &&
        this.$store.getters.allLeafDict[dictType].find(item => item.code === code)
      return res ? res.name : ''
    },
    selectedOrgCallback: function() {
      console.info('selectedOrgCode is: ' + this.selectedOrg)
    },
    selectedOrgIdCallback: function() {
      console.info('selectedOrgId is: ' + this.selectedOrgId)
    },
    queryTable: function(param) {
      if (param) {
        param = { page: param.page - 1, size: param.size }
      } else {
        param = { page: 0, size: 20 }
      }
      this.totalElements = 15
      this.tableData = [
        {
          id: '291631465856287328',
          jobContent:
            'afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容afdsfadfera测试特别长的内容',
          jobDate: '2020-05-07',
          stopUsing: '0'
        },
        {
          id: '268793065742844512',
          jobContent: '这是测试新增工作内容0144444',
          jobDate: '2020-05-07',
          stopUsing: '0'
        },
        {
          id: '268803976771715680',
          jobContent: 'aa',
          jobDate: '2020-05-11',
          stopUsing: '0'
        }
      ]
    },
    clickIconButton: function() {
      console.info('点击图标按钮')
    },
    operateButton: function(row, methodName) {
      if (methodName === 'removeRow') {
        this.removeRow(row)
      }
    },
    removeRow: function(row) {
      console.info('删除数据', row)
    },
    resetForm: function() {
      console.info('resetForm')
    },
    queryList: function() {
      console.info('queryList')
    },
    clickNewButton: function() {
      console.info('clickNewButton')
    },
    handleSizeChange: function() {
      console.info('handleSizeChange')
    },
    handleCurrentChange: function() {
      console.info('handleCurrentChange')
    },
    consoleTotal: function(content) {
      console.info('clicked', content)
    }
  }
}
</script>
<style scoped>
.test-search-form {
  padding: 15px;
  overflow: hidden;
}
.test-page {
  background-color: #ffffff;
}
.nodata-div {
  height: 400px;
}
.left-input {
  margin-right: 50px;
}
.has-org-picker-title .el-row {
  right: 0;
  bottom: 5px;
}
.demo-org-selector {
  width: 800px;
}
.demo-org-selector ::v-deep .org-selector {
  display: inline-block;
  width: 380px;
}
.test-search-form ::v-deep .el-collapse-item__wrap {
  overflow: visible;
}
</style>
