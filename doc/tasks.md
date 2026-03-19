# 系统"好不好"评价指标体系 - 开发任务清单

**版本**: 2.0 | **日期**: 2026-03-18 | **基于**: plan.md (技术实现方案)

---

## 📊 任务统计

- **总任务数**: 88个 | **已完成**: 13个 (15%) | **待开始**: 75个

### 阶段分布
| 阶段 | 任务数 | 状态 | 优先级 | 说明 |
|------|--------|------|--------|------|
| Phase 0: 脚手架验证 | 13 | ✅ 完成 | P0 | 脚手架验证完成 |
| Phase 1: 基础架构 | 12 | ⏳ 待开始 | P0 | 创建可配置的指标模型 |
| Phase 2: US-1 系统管理 | 6 | ⏳ 待开始 | P1 |  |
| Phase 3: US-2 指标管理 | 8 | ⏳ 待开始 | P1 | **支持动态增删改，无数量限制，维度可配置** |
| Phase 4: US-3 数据录入 | 7 | ⏳ 待开始 | P1 |  |
| Phase 5: US-4 雷达图 | 6 | ⏳ 待开始 | P1 | 动态读取指标计算 |
| Phase 6: US-5 对比分析 | 5 | ⏳ 待开始 | P2 |  |
| Phase 7: US-6 导入导出 | 4 | ⏳ 待开始 | P2 |  |
| Phase 8: US-7 可观测性 | 5 | ⏳ 待开始 | P1 |  |
| Phase 9: 集成测试 | 6 | ⏳ 待开始 | P1 |  |
| Phase 10: 部署上线 | 7 | ⏳ 待开始 | P1 |  |
| Phase 11: 文档完善 | 7 | ⏳ 待开始 | P2 |  |

**重要设计原则**: 所有指标、维度、权重均**支持动态配置，无需修改代码**

---

## 📋 Phase 0: 脚手架验证 (✅ 已完成)

### 后端验证
- **T-0001**: 验证Spring Boot包结构 - ✅ 完成
- **T-0002**: 验证TestController接口 - ✅ 完成  
- **T-0003**: 验证配置文件加载 - ✅ 完成
- **T-0004**: 验证ChamcCommonAutoConfiguration - ✅ 完成

### 前端验证
- **T-0005**: 验证Node.js依赖安装 - ✅ 完成
- **T-0006**: 验证开发服务器启动 - ✅ 完成
- **T-0007**: 验证登录页面 - ✅ 完成
- **T-0008**: 验证dashboard路由和布局 - ✅ 完成
- **T-0009**: 验证Element UI组件 - ✅ 完成
- **T-0010**: 验证Vuex状态管理 - ✅ 完成

### 脚手架确认
- **T-0011**: 确认后端脚手架位置 - ✅ 完成
- **T-0012**: 确认前端脚手架位置 - ✅ 完成
- **T-0013**: 确认req目录只读 - ✅ 完成

---

## 🔧 Phase 1: 基础架构搭建 (12个任务)

### 1.1 数据库设计与初始化

#### T-0101: 创建System实体类
**描述**: 创建系统管理JPA实体类  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/entity/System.java`  
**验收**: ✅ @Entity注解，包含id/systemName/systemCode等字段，JPA配置正确  
**依赖**: T-0004 | **工时**: 2h | **P1**

#### T-0102: 创建DimensionConfig实体类
**描述**: 创建维度配置JPA实体类（支持动态配置维度）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/entity/DimensionConfig.java`  
**验收**: ✅ @Entity注解，包含dimensionCode/dimensionName/weight等字段，无枚举硬编码  
**依赖**: T-0101 | **工时**: 2h | **P1**

#### T-0103: 创建Indicator实体类
**描述**: 创建指标定义JPA实体类（支持动态配置，无数量限制）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/entity/Indicator.java`  
**验收**: ✅ dimension字段使用String类型（关联dimensionCode），支持动态增删改，无枚举硬编码  
**依赖**: T-0102 | **工时**: 2h | **P1**

#### T-0104: 创建IndicatorData实体类
**描述**: 创建指标数据JPA实体类  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/entity/IndicatorData.java`  
**验收**: ✅ 包含systemId/indicatorId/period/actualValue等，复合索引优化  
**依赖**: T-0103 | **工时**: 2h | **P1**

#### T-0104: 创建CalculationResult实体类
**描述**: 创建计算结果JPA实体类  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/entity/CalculationResult.java`  
**验收**: ✅ 维度得分存储，唯一约束避免重复计算  
**依赖**: T-0103 | **工时**: 2h | **P1**

#### T-0105: 创建Repository接口
**描述**: 创建4个JPA Repository接口  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/repository/`  
**验收**: ✅ 继承JpaRepository和JpaSpecificationExecutor，自定义查询方法  
**依赖**: T-0104 | **工时**: 2h | **P1**

#### T-0106: 配置数据库连接
**描述**: 创建application-evaluation.yml配置文件  
**路径**: `evaluation-system/src/main/resources/application-evaluation.yml`  
**验收**: ✅ MySQL连接配置，JPA参数，HikariCP连接池  
**依赖**: T-0105 | **工时**: 1h | **P1**

#### T-0107: 创建数据库初始化SQL
**描述**: 创建数据库建表SQL脚本  
**路径**: `scripts/db/init.sql`  
**验收**: ✅ 4张核心表CREATE语句，**可选的示例指标INSERT**（实际指标通过管理界面动态配置），索引和约束  
**依赖**: T-0106 | **工时**: 3h | **P1**

### 1.2 通用组件与配置

#### T-0110: 创建DTO基类
**描述**: 创建BaseDTO包含公共字段  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/dto/BaseDTO.java`  
**验收**: ✅ id/createTime/updateTime字段，Lombok @Data  
**依赖**: T-0004 | **工时**: 1h | **P1**

#### T-0111: 创建统一响应类
**描述**: 创建ResponseResult统一API响应格式  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/common/ResponseResult.java`  
**验收**: ✅ code/message/data/timestamp字段，静态工厂方法，泛型支持  
**依赖**: T-0110 | **工时**: 1.5h | **P1**

#### T-0112: 创建业务异常类
**描述**: 创建BusinessException及错误码枚举  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/exception/`  
**验收**: ✅ 继承RuntimeException，ErrorCode枚举，错误码规范  
**依赖**: T-0111 | **工时**: 1.5h | **P1**

#### T-0113: 创建全局异常处理器
**描述**: 创建GlobalExceptionHandler统一处理异常  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/exception/GlobalExceptionHandler.java`  
**验收**: ✅ @RestControllerAdvice，处理BusinessException/ValidationException/Exception，返回ResponseResult  
**依赖**: T-0112 | **工时**: 2h | **P1**

#### T-0114: 创建Excel配置类
**描述**: 配置Apache POI，提供工具类  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/config/ExcelConfig.java`  
**验收**: ✅ @Configuration，WorkbookFactory Bean，ExcelUtil工具类，单元测试  
**依赖**: T-0113 | **工时**: 2h | **P1**

### 1.3 前端基础设施

#### T-0120: 创建API请求拦截器
**描述**: 完善request.js，配置Axios拦截器  
**路径**: `front-project-public/src/utils/request.js`  
**验收**: ✅ baseURL配置，请求/响应拦截器，错误处理（401/403/500），超时设置  
**依赖**: T-0009 | **工时**: 2h | **P1**

#### T-0121: 创建Excel工具函数
**描述**: 创建excel.js工具库  
**路径**: `front-project-public/src/utils/excel.js`  
**验收**: ✅ exportExcel/importExcel函数，支持xlsx库，自定义表头映射  
**依赖**: T-0120 | **工时**: 2h | **P1**

#### T-0122: 配置评价系统Vuex模块
**描述**: 创建evaluation.js Vuex模块  
**路径**: `front-project-public/src/store/modules/evaluation.js`  
**验收**: ✅ state/mutations/actions定义，namespaced，在store/index.js注册  
**依赖**: T-0010 | **工时**: 2h | **P1**

#### T-0123: 完善路由配置
**描述**: 在router/index.js中添加评价系统路由菜单  
**路径**: `front-project-public/src/router/index.js`  
**验收**: ✅ 评价系统路由对象配置，path/meta/component，子路由dashboard  
**依赖**: T-0122 | **工时**: 1.5h | **P1**

---

## Phase 2: US-1 系统基础管理 (6个任务)

#### T-0201: 创建SystemService
**描述**: 实现系统管理业务逻辑（CRUD、验证、事务）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/SystemService.java`  
**验收**: ✅ create/update/delete/get/list方法，@Transactional，唯一性验证，Specification分页  
**依赖**: T-0105 | **工时**: 3h | **P1**

#### T-0202: 创建SystemController
**描述**: 实现系统管理REST API（5个接口）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/SystemController.java`  
**验收**: ✅ POST/PUT/DELETE/GET接口，ResponseResult封装，@PathVariable/@RequestBody正确绑定  
**依赖**: T-0201, T-0113 | **工时**: 3h | **P1**

#### T-0203: 创建SystemDTO
**描述**: 创建系统管理DTO  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/dto/SystemDTO.java`  
**验收**: ✅ 继承BaseDTO，字段验证@NotBlank/@NotNull，Javadoc注释  
**依赖**: T-0110 | **工时**: 1.5h | **P1**

#### T-0210: 创建系统管理API
**描述**: 创建system.js封装API  
**路径**: `front-project-public/src/api/system.js`  
**验收**: ✅ CRUD函数封装，URL前缀'/api/systems'，Promise返回，JSDoc注释  
**依赖**: T-0120 | **工时**: 1.5h | **P1**

#### T-0211: 创建系统列表页面
**描述**: 实现系统列表展示（表格、搜索、分页、操作）  
**路径**: `front-project-public/src/views/sys/system/index.vue`  
**验收**: ✅ el-table展示，Pagination组件，顶部搜索，操作列（编辑/删除），el-popconfirm确认  
**依赖**: T-0210, T-0123 | **工时**: 4h | **P1**

#### T-0212: 创建系统表单页面
**描述**: 实现系统信息编辑表单（新增/修改）  
**路径**: `front-project-public/src/views/sys/system/form.vue`  
**验收**: ✅ el-form字段验证，新增/编辑模式，提交/重置，FormBuilder集成  
**依赖**: T-0211 | **工时**: 3h | **P1**

---

## Phase 3: US-2 评价指标管理 (8个任务)

#### T-0301: 创建IndicatorService
**描述**: 实现指标管理业务逻辑（动态CRUD、权重验证、无数量限制）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/IndicatorService.java`  
**验收**: ✅ CRUD方法，updateWeights批量更新，权重总和验证，@Transactional，支持动态增删改无需重启  
**依赖**: T-0105 | **工时**: 3h | **P1**

#### T-0302: 创建IndicatorController
**描述**: 实现指标管理REST API（支持动态配置）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/IndicatorController.java`  
**验收**: ✅ CRUD接口，/weights批量更新，维度筛选，ResponseResult，无硬编码限制  
**依赖**: T-0301, T-0113 | **工时**: 3h | **P1**

#### T-0303: 创建IndicatorDTO
**描述**: 创建指标管理DTO  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/dto/IndicatorDTO.java`  
**验收**: ✅ 继承BaseDTO，dimension/nature枚举，weight验证0-1，唯一约束  
**依赖**: T-0110 | **工时**: 1.5h | **P1**

#### T-0310: 创建指标管理API
**描述**: 创建indicator.js封装API  
**路径**: `front-project-public/src/api/indicator.js`  
**验收**: ✅ CRUD函数，updateWeights批量更新，JSDoc注释  
**依赖**: T-0120 | **工时**: 1.5h | **P1**

#### T-0311: 创建指标列表页面
**描述**: 实现指标列表（维度筛选、权重进度条、批量配置）  
**路径**: `front-project-public/src/views/sys/indicator/index.vue`  
**验收**: ✅ 维度筛选下拉框，el-progress权重显示，批量权重配置，权重总和验证  
**依赖**: T-0310, T-0123 | **工时**: 4h | **P1**

#### T-0312: 创建指标表单页面
**描述**: 实现指标编辑表单  
**路径**: `front-project-public/src/views/sys/indicator/form.vue`  
**验收**: ✅ 表单字段（名称/维度/计算方式/权重/性质），权重滑块，维度图标，计算方式说明  
**依赖**: T-0311 | **工时**: 3h | **P1**

---

## Phase 4: US-3 指标数据录入 (7个任务)

#### T-0401: 创建DataService
**描述**: 实现数据录入业务逻辑（单条/批量/Excel导入）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/DataService.java`  
**验收**: ✅ CRUD方法，batchCreate批量插入，importFromExcel，事务管理，验证  
**依赖**: T-0105 | **工时**: 4h | **P1**

#### T-0402: 创建DataController
**描述**: 实现数据录入REST API  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/DataController.java`  
**验收**: ✅ CRUD接口，/batch批量，/import Excel上传，/template下载，ResponseResult  
**依赖**: T-0401, T-0113 | **工时**: 3h | **P1**

#### T-0403: 创建DataEntryDTO
**描述**: 创建数据录入DTO  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/dto/DataEntryDTO.java`  
**验收**: ✅ 继承BaseDTO，period格式验证YYYY-MM，source枚举，actualValue验证  
**依赖**: T-0110 | **工时**: 1.5h | **P1**

#### T-0404: 创建ImportExportService
**描述**: 实现Excel导入导出服务（SAX解析、批量插入）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java`  
**验收**: ✅ SAX模式解析，validateData验证，batchInsert分批提交（1000条），generateTemplate模板  
**依赖**: T-0114, T-0201, T-0301 | **工时**: 5h | **P1**

#### T-0410: 创建数据录入API
**描述**: 创建data.js封装API  
**路径**: `front-project-public/src/api/data.js`  
**验收**: ✅ CRUD函数，batchCreate批量，importExcel文件上传，downloadTemplate，JSDoc  
**依赖**: T-0120 | **工时**: 2h | **P1**

#### T-0411: 创建数据列表页面
**描述**: 实现数据列表（筛选、表格、分页、操作）  
**路径**: `front-project-public/src/views/sys/data-entry/index.vue`  
**验收**: ✅ 系统/指标/周期筛选，DataTable展示，操作列，分页，添加/批量导入按钮  
**依赖**: T-0410, T-0123 | **工时**: 4h | **P1**

#### T-0412: 创建数据表单页面
**描述**: 实现单条数据录入表单  
**路径**: `front-project-public/src/views/sys/data-entry/form.vue`  
**验收**: ✅ 系统下拉框联动，指标下拉框，周期月份选择器，actualValue验证，提交/清空  
**依赖**: T-0411 | **工时**: 3h | **P1**

#### T-0413: 创建Excel导入组件
**描述**: 实现通用导入导出组件  
**路径**: `front-project-public/src/components/ExportImport.vue`  
**验收**: ✅ Upload组件，拖拽上传，文件验证（类型/大小10MB），导入结果展示，下载模板  
**依赖**: T-0412, T-0121 | **工时**: 4h | **P1**

---

## Phase 5: US-4 雷达图可视化 (6个任务)

#### T-0501: 创建CalculationService
**描述**: 实现指标得分计算核心逻辑（归一化、维度聚合）  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java`  
**验收**: ✅ normalizeValue() Min-Max归一化，calculateDimensionScore()加权平均，calculateSystemScore()，@Async异步，单元测试≥80%  
**依赖**: T-0105 | **工时**: 5h | **P1**

#### T-0502: 创建CalculationController
**描述**: 实现计算API接口  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/CalculationController.java`  
**验收**: ✅ /system计算，/recalculate全部重算，/results查询，Future异步返回  
**依赖**: T-0501, T-0113 | **工时**: 3h | **P1**

#### T-0503: 创建DashboardController
**描述**: 实现仪表板数据查询API  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/DashboardController.java`  
**验收**: ✅ GET /api/dashboard，参数systemId/period，返回dimensionScores/indicators/radarData（ECharts格式）  
**依赖**: T-0502 | **工时**: 2h | **P1**

#### T-0504: 实现Min-Max归一化算法
**描述**: 完善normalizeValue()实现  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java`  
**验收**: ✅ 正向/负向公式，边界处理(max=min)，范围限制0-100，单元测试覆盖所有分支  
**依赖**: T-0501 | **工时**: 2h | **P1**

#### T-0511: 创建RadarChart组件
**描述**: 基于ECharts 5.x实现雷达图组件  
**路径**: `front-project-public/src/components/RadarChart.vue`  
**验收**: ✅ Vue组件props:data/dimensions/title，ECharts Radar，多数据对比，resize响应式，按需加载，loading/空状态，销毁  
**依赖**: T-0009 | **工时**: 4h | **P1**

#### T-0513: 完善仪表板页面
**描述**: 实现评价仪表板主页面  
**路径**: `front-project-public/src/views/dashboard/evaluation.vue`  
**验收**: ✅ 筛选区（系统/周期），5个维度统计卡片，RadarChart集成，ChartContainer，响应式，刷新/导出  
**依赖**: T-0511, T-0510, T-0123 | **工时**: 5h | **P1**

---

## Phase 6: US-5 对比分析 (5个任务)

#### T-0601: 扩展CalculationService（对比分析）
**描述**: 添加多系统对比分析功能  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java`  
**验收**: ✅ compareSystems()最多5个系统，返回Map结构，计算排名和差异，单元测试  
**依赖**: T-0501 | **工时**: 3h | **P2**

#### T-0602: 创建对比分析Controller
**描述**: 实现对比分析API  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/controller/ComparisonController.java`  
**验收**: ✅ POST /api/compare，接收systemIds数组，返回comparisonData/ranking/average，验证数量≤5  
**依赖**: T-0601, T-0113 | **工时**: 2h | **P2**

#### T-0610: 创建对比分析页面
**描述**: 实现多系统对比分析页面  
**路径**: `front-project-public/src/views/comparison/index.vue`  
**验收**: ✅ 多选系统（≤5），周期选择，雷达图多系统对比，对比表格，导出Excel/PDF  
**依赖**: T-0602, T-0511 | **工时**: 5h | **P2**

---

## Phase 7: US-6 导入导出 (4个任务)

#### T-0701: 扩展ImportExportService（导出）
**描述**: 完善导出功能  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java`  
**验收**: ✅ exportSystemData/exportIndicatorData/exportCalculationResults/exportComparisonResult，SXSSFWorkbook流式写入，自定义样式，单元测试  
**依赖**: T-0404 | **工时**: 4h | **P2**

#### T-0710: 完善ExportImport组件
**描述**: 增强导入导出组件  
**路径**: `front-project-public/src/components/ExportImport.vue`  
**验收**: ✅ 导出格式选择（Excel/CSV/PDF），配置对话框，进度条，批量导出，错误处理  
**依赖**: T-0413 | **工时**: 3h | **P2**

---

## Phase 8: US-7 可观测性 (5个任务)

#### T-0801: 配置Actuator健康检查
**描述**: 添加Actuator依赖和配置  
**路径**: `evaluation-system/pom.xml`, `evaluation-system/src/main/resources/application-evaluation.yml`  
**验收**: ✅ health/metrics/prometheus/info端点暴露，/actuator/health返回UP，probes.enabled  
**依赖**: T-0113 | **工时**: 2h | **P1**

#### T-0802: 配置结构化日志
**描述**: 配置Logback输出JSON格式日志  
**路径**: `evaluation-system/src/main/resources/logback-spring.xml`  
**验收**: ✅ JSONLayout，包含traceId/userId，MDC过滤器，环境日志级别，文件归档30天  
**依赖**: T-0801 | **工时**: 3h | **P1**

#### T-0803: 配置Micrometer指标收集
**描述**: 添加Prometheus依赖，收集业务指标  
**路径**: `evaluation-system/pom.xml`, `evaluation-system/src/main/java/citic/famc/evaluation/config/MetricsConfig.java`  
**验收**: ✅ micrometer-registry-prometheus依赖，Counter/Histogram指标，/actuator/prometheus，Grafana Dashboard  
**依赖**: T-0802 | **工时**: 3h | **P1**

---

## Phase 9: 集成测试 (6个任务)

#### T-0901: 编写SystemService单元测试
**描述**: SystemService单元测试，覆盖率≥80%  
**路径**: `evaluation-system/src/test/java/citic/famc/evaluation/service/SystemServiceTest.java`  
**验收**: ✅ @MockBean Repository，Assertions验证，verify()调用次数，覆盖率检查，测试通过  
**依赖**: T-0201 | **工时**: 3h | **P1**

#### T-0902: 编写IndicatorService单元测试
**描述**: IndicatorService单元测试  
**路径**: `evaluation-system/src/test/java/citic/famc/evaluation/service/IndicatorServiceTest.java`  
**验收**: ✅ CRUD和权重更新测试，Repository模拟，覆盖率≥80%  
**依赖**: T-0301 | **工时**: 3h | **P1**

#### T-0903: 编写CalculationService单元测试
**描述**: 核心计算逻辑单元测试  
**路径**: `evaluation-system/src/test/java/citic/famc/evaluation/service/CalculationServiceTest.java`  
**验收**: ✅ normalizeValue正向/负向/边界测试，calculateDimensionScore加权平均，手工计算对比，覆盖率≥90%  
**依赖**: T-0501 | **工时**: 4h | **P1**

---

## Phase 10: 部署上线 (7个任务)

#### T-1002: 部署后端到开发环境
**描述**: 打包部署后端到开发服务器  
**路径**: `evaluation-system/`  
**验收**: ✅ mvn clean package，application-dev.yml配置，启动Spring Boot，端口监听，日志正常  
**依赖**: T-0803 | **工时**: 2h | **P1**

#### T-1003: 部署前端到开发环境
**描述**: 打包部署前端到开发服务器  
**路径**: `front-project-public/`  
**验收**: ✅ npm run build:dev，dist文件生成，Nginx配置，静态资源访问，页面正常  
**依赖**: T-0710 | **工时**: 2h | **P1**

---

## Phase 11: 文档完善 (7个任务)

#### T-1101: 编写API文档 (Swagger)
**描述**: 配置OpenAPI文档  
**路径**: `evaluation-system/src/main/java/citic/famc/evaluation/config/OpenApiConfig.java`  
**验收**: ✅ springdoc-openapi依赖，@OpenAPIDefinition配置，Controller接口@Operation注释，/swagger-ui.html可访问  
**依赖**: T-0503 | **工时**: 3h | **P2**

#### T-1102: 编写数据库设计文档
**描述**: ER图和表结构说明  
**路径**: `doc/database_design.md`  
**验收**: ✅ ER图（mermaid），表结构（字段/类型/约束/索引），设计说明  
**依赖**: T-0107 | **工时**: 3h | **P2**

---

## 🎯 关键路径与里程碑

### 关键路径（最长路径）
```
Phase 0 (13h) → Phase 1 (12h) → Phase 2 (6h) → Phase 4 (7h) → Phase 5 (6h) → Phase 9 (6h) → Phase 10 (7h)
```
**总时长**: 57小时（约7.1工作日）

### 里程碑节点

| 里程碑 | 包含任务 | 完成标准 | 预计时间 |
|--------|----------|----------|----------|
| **M1: 基础架构完成** | Phase 0 + Phase 1 | 数据库就绪，基础设施可用 | Week 1 |
| **M2: 核心功能完成** | Phase 2 + Phase 3 + Phase 4 | 系统/指标/数据/雷达图可用 | Week 2-3 |
| **M3: 高级功能完成** | Phase 5 + Phase 6 | 对比/导入导出完成 | Week 4 |
| **M4: 质量达标** | Phase 8 + Phase 9 | 可观测性+测试完成 | Week 5 |
| **M5: 生产就绪** | Phase 10 + Phase 11 | 部署+文档完成 | Week 6 |

---

## 📈 执行建议

### 并行执行策略
1. **前后端并行**: Phase 2-7的前后端任务可并行开发
2. **模块并行**: 不同用户故事（US-1/US-2/US-3）可并行（需Phase 1完成）
3. **测试并行**: 单元测试可与开发同步进行

### 资源分配建议
- **后端开发**: 1人负责Phase 1-5, 8, 10（约60%工作量）
- **前端开发**: 1人负责Phase 1, 6-7, 10（约40%工作量）
- **测试**: 前后端开发自测，Phase 9专职测试

### 风险应对
- **风险**: Excel导入内存溢出 → **应对**: 使用SAX模式分批处理（已设计）
- **风险**: 计算性能慢 → **应对**: @Async异步 + Redis缓存（已设计）
- **风险**: 图表大数据卡顿 → **应对**: 虚拟滚动 + 数据抽样（已设计）

---

**文档生成**: 2026-03-18  
**生成工具**: /speckit.plan + 任务细化  
**关联文档**: plan.md（技术实现方案）