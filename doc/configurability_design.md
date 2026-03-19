# 系统可配置性设计文档

**版本**: 1.0  
**日期**: 2026-03-18  
**说明**: 本文档详细描述系统中所有可配置项的设计和实现方案

---

## 1. 核心设计原则

### 1.1 零硬编码原则
- **指标**: 所有指标通过数据库配置，代码中无硬编码
- **维度**: 维度支持动态扩展，不限于5大维度
- **权重**: 指标权重和维度权重均可动态调整
- **计算公式**: 默认Min-Max归一化公式，支持自定义公式（通过calculation_formula字段配置）

### 1.2 动态加载机制
- 系统启动时从数据库加载配置
- 配置变更后，无需重启即可生效
- 提供缓存刷新接口

---

## 2. 可配置项清单

### 2.1 指标定义 (Indicator)

**可配置属性**:
| 属性 | 类型 | 说明 | 是否可配置 |
|------|------|------|----------|
| indicator_name | String | 指标名称 | ✅ 增删改 |
| dimension | String | 所属维度 | ✅ 修改 |
| calculation_method | String | 计算公式描述 | ✅ 修改 |
| weight | Decimal(5,4) | 指标权重 | ✅ 修改 |
| nature | Enum | 正向/负向 | ✅ 修改 |
| min_value | Decimal | 极小值（归一化用） | ✅ 修改 |
| max_value | Decimal | 极大值（归一化用） | ✅ 修改 |
| data_source | String | 数据来源 | ✅ 修改 |
| extract_method | Enum | 提取方式（自动/人工） | ✅ 修改 |

**配置方式**:
1. **管理界面**: 通过前端页面增删改指标
2. **SQL脚本**: 直接操作indicator表（不推荐）
3. **Excel导入**: 批量导入指标定义

**实现要点**:
```java
// IndicatorService.java
@Transactional
public Indicator createIndicator(IndicatorDTO dto) {
    // 1. 验证名称唯一性
    // 2. 验证维度是否存在
    // 3. 验证权重范围0-1
    // 4. 保存到数据库
    // 5. 清除缓存（如使用）
    // 6. 记录审计日志
}
```

**前端配置界面**:
- 路径: `/sys/indicator/index`
- 功能: 新增、编辑、删除、批量导入、权重配置
- 权限: 管理员

---

### 2.2 维度配置 (Dimension)

**设计说明**: 维度不仅限于5大维度，支持动态扩展。

**数据库扩展**（可选）:
```sql
CREATE TABLE dimension_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dimension_name VARCHAR(50) NOT NULL UNIQUE COMMENT '维度名称（安全/稳定/实用/好用/智能/自定义）',
    dimension_desc TEXT COMMENT '维度描述',
    weight DECIMAL(5,4) NOT NULL DEFAULT 0.2 COMMENT '维度权重',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
);
```

**如果不使用维度表**:
- 维度信息直接从indicator表DISTINCT获取
- 优点: 简单，无需额外表
- 缺点: 维度无权重和描述信息

**维度权重配置**:
- 支持为每个维度设置权重（默认相等）
- 维度得分 = Σ(指标得分 × 指标权重) / Σ(指标权重)
- 系统总得分 = Σ(维度得分 × 维度权重)

**配置界面**:
- 路径: `/sys/dimension/index`（如需要）
- 功能: 维度管理（增删改）、权重配置

---

### 2.3 计算参数配置

#### 2.3.1 归一化极值 (min_value/max_value)

**配置方式**:
- 在indicator表中配置min_value和max_value字段
- 支持为每个指标单独配置
- 支持按周期调整（如不同月份/季度的极值不同）

**高级配置**（可选）:
```sql
CREATE TABLE indicator_threshold (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    period VARCHAR(20) NOT NULL COMMENT '统计周期 (YYYY-MM)',
    min_value DECIMAL(10,2) COMMENT '极小值',
    max_value DECIMAL(10,2) COMMENT '极大值',
    UNIQUE KEY uk_indicator_period (indicator_id, period),
    FOREIGN KEY fk_indicator (indicator_id) REFERENCES indicator(id)
);
```

**动态极值计算**:
- 如未配置min/max，系统可自动从历史数据计算
- 公式: min = P5分位数，max = P95分位数
- 避免极端值影响

#### 2.3.2 权重配置

**指标权重** (indicator.weight):
- 范围: 0.0000 - 1.0000
- 同一维度下所有指标权重之和应为1
- 支持批量调整

**维度权重** (dimension_config.weight):
- 范围: 0.0000 - 1.0000
- 所有维度权重之和应为1
- 影响系统总得分计算

**权重验证**:
```java
public void validateWeights(List<Indicator> indicators) {
    Map<String, Double> dimensionWeightSum = new HashMap<>();
    
    for (Indicator indicator : indicators) {
        dimensionWeightSum.merge(
            indicator.getDimension(),
            indicator.getWeight(),
            Double::sum
        );
    }
    
    // 验证每个维度的权重和≈1（允许0.0001误差）
    dimensionWeightSum.forEach((dimension, sum) -> {
        if (Math.abs(sum - 1.0) > 0.0001) {
            throw new BusinessException(ErrorCode.WEIGHT_SUM_INVALID,
                "维度[" + dimension + "]权重和不等于1，当前值: " + sum);
        }
    });
}
```

---

### 2.4 系统参数配置

**应用级配置** (application-evaluation.yml):
```yaml
evaluation:
  # 计算配置
  calculation:
    default-min-value: 0      # 默认极小值
    default-max-value: 100    # 默认极大值
    decimal-scale: 2          # 得分小数位数
    
  # 性能配置
  performance:
    cache-ttl: 3600           # 缓存有效期(秒)
    batch-size: 1000          # 批量处理大小
    
  # 安全配置
  security:
    max-systems-per-tenant: 100  # 每个租户最大系统数
    max-indicators-per-system: 50 # 每个系统最大指标数
```

---

### 2.5 前端可配置项

#### 2.5.1 雷达图配置

```javascript
// 雷达图配置（可从后端获取或前端配置）
const radarConfig = {
  // 维度标签
  dimensions: ['安全', '稳定', '实用', '好用', '智能'],
  
  // 颜色配置
  colors: {
    currentSystem: '#1890ff',  // 当前系统颜色
    average: '#52c41a',         // 平均值颜色
    target: '#faad14'           // 目标值颜色
  },
  
  // 样式配置
  style: {
    radius: '70%',              // 雷达图半径
    lineWidth: 2,               // 线条宽度
    splitNumber: 5              // 网格分割数
  }
};
```

**配置方式**:
- 后端配置: 在sys_config表中存储
- 前端配置: 在src/config/chart.js中配置

---

## 3. 可配置性实现方案

### 3.1 后端实现

#### 3.1.1 动态加载机制

```java
@Service
public class IndicatorService {
    
    // 使用缓存提升性能
    @Cacheable(value = "indicators", key = "'all_'+#tenantId")
    public List<Indicator> getAllIndicators(Long tenantId) {
        return indicatorRepository.findByTenantIdAndStatus(
            tenantId, IndicatorStatus.ACTIVE
        );
    }
    
    // 更新后清除缓存
    @CacheEvict(value = "indicators", key = "'all_'+#tenantId")
    public void updateIndicator(Long tenantId, IndicatorDTO dto) {
        // 更新逻辑
    }
}
```

**缓存刷新**:
```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private CacheManager cacheManager;
    
    @PostMapping("/cache/clear")
    public ResponseResult clearCache(@RequestParam String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
            return ResponseResult.success();
        }
        return ResponseResult.error(ErrorCode.CACHE_NOT_FOUND);
    }
}
```

#### 3.1.2 配置变更监听

```java
// 使用Spring事件机制
@Component
public class ConfigChangeListener {
    
    @EventListener
    public void handleIndicatorChange(IndicatorUpdateEvent event) {
        // 重新加载指标配置
        indicatorService.reloadIndicators();
        
        // 触发重新计算
        calculationService.recalculateAll();
        
        // 通知前端刷新
        websocketService.notifyClients("indicator_updated");
    }
}
```

---

### 3.2 前端实现

#### 3.2.1 动态表单配置

```vue
<!-- 指标表单 -->
<template>
  <el-form :model="form" :rules="rules">
    <!-- 动态字段 -->
    <el-form-item 
      v-for="field in dynamicFields" 
      :key="field.key"
      :label="field.label"
    >
      <component 
        :is="field.component" 
        v-model="form[field.key]"
        v-bind="field.props"
      />
    </el-form-item>
  </el-form>
</template>

<script>
export default {
  data() {
    return {
      dynamicFields: [],
      form: {}
    };
  },
  async mounted() {
    // 从后端加载表单配置
    const config = await api.getFormConfig('indicator');
    this.dynamicFields = config.fields;
  }
};
</script>
```

#### 3.2.2 动态路由和菜单

```javascript
// 动态生成评价系统菜单
// router/index.js

export const generateEvaluationRoutes = async () => {
  const dimensions = await api.getDimensions();
  
  const routes = dimensions.map(dimension => ({
    path: `evaluation/${dimension.code}`,
    component: () => import('@/views/evaluation/Dashboard'),
    meta: {
      title: dimension.name,
      icon: dimension.icon
    }
  }));
  
  return routes;
};
```

---

### 3.3 配置管理界面

#### 3.3.1 指标管理页面

**功能设计**:
1. **列表展示**: 显示所有指标，支持搜索、筛选、分页
2. **新增指标**: 表单填写指标信息
3. **编辑指标**: 修改指标属性
4. **删除指标**: 软删除（标记为INACTIVE）
5. **批量导入**: Excel批量导入指标
6. **权重配置**: 可视化调整指标权重

**页面布局**:
```
┌─────────────────────────────────────────────────────┐
│  指标管理                                           │
├─────────────────────────────────────────────────────┤
│  [搜索框] [维度筛选] [状态筛选] [新增] [导入] [导出] │
├─────────────────────────────────────────────────────┤
│  ┌──────────────┬────────┬────────┬────────┬──────┐ │
│  │ 指标名称      │ 维度    │ 权重   │ 性质   │ 操作 │ │
│  ├──────────────┼────────┼────────┼────────┼──────┤ │
│  │ 智能程度      │ 智能    │ 0.25   │ 正向   │ 编辑 │ │
│  │ 系统可用性    │ 稳定    │ 0.20   │ 正向   │ 编辑 │ │
│  └──────────────┴────────┴────────┴────────┴──────┘ │
│  [分页]                                             │
└─────────────────────────────────────────────────────┘
```

**关键交互**:
- 权重滑块: 拖动调整权重，实时显示百分比
- 权重验证: 同一维度权重和必须为1，否则提示错误
- 批量操作: 勾选多个指标，批量删除或导出

#### 3.3.2 维度配置页面（可选）

**功能设计**:
1. **维度列表**: 显示所有维度
2. **新增维度**: 添加自定义维度
3. **编辑维度**: 修改维度名称、描述、权重
4. **删除维度**: 删除维度（需检查是否有指标引用）

---

## 4. 配置版本管理

### 4.1 配置历史版本

```sql
CREATE TABLE indicator_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    indicator_id BIGINT NOT NULL COMMENT '指标ID',
    version INT NOT NULL COMMENT '版本号',
    indicator_name VARCHAR(200) NOT NULL COMMENT '指标名称',
    dimension VARCHAR(50) NOT NULL COMMENT '维度',
    weight DECIMAL(5,4) NOT NULL COMMENT '权重',
    nature ENUM('正向', '负向') NOT NULL COMMENT '性质',
    min_value DECIMAL(10,2) COMMENT '极小值',
    max_value DECIMAL(10,2) COMMENT '极大值',
    modified_by BIGINT NOT NULL COMMENT '修改人',
    modified_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    change_reason TEXT COMMENT '修改原因',
    INDEX idx_indicator_id (indicator_id),
    INDEX idx_modified_time (modified_time)
);
```

**版本管理策略**:
- 每次修改自动创建新版本
- 保留历史版本，可追溯
- 支持版本对比和回滚

### 4.2 配置审计

```sql
CREATE TABLE config_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_type VARCHAR(50) NOT NULL COMMENT '配置类型(indicator/dimension/weight)',
    config_id BIGINT NOT NULL COMMENT '配置ID',
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型(CREATE/UPDATE/DELETE)',
    old_value JSON COMMENT '旧值',
    new_value JSON COMMENT '新值',
    operator BIGINT NOT NULL COMMENT '操作人',
    operate_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    ip_address VARCHAR(45) COMMENT '操作IP',
    INDEX idx_config_type_id (config_type, config_id),
    INDEX idx_operator (operator),
    INDEX idx_operate_time (operate_time)
);
```

**审计内容**:
- 配置变更记录
- 变更前后对比
- 操作人和操作时间
- 操作IP地址

---

## 5. 多租户配置隔离

### 5.1 租户级配置

```java
public class TenantContext {
    private static ThreadLocal<Long> currentTenant = new ThreadLocal<>();
    
    public static void setCurrentTenant(Long tenantId) {
        currentTenant.set(tenantId);
    }
    
    public static Long getCurrentTenant() {
        return currentTenant.get();
    }
    
    public static void clear() {
        currentTenant.remove();
    }
}
```

**使用示例**:
```java
@Service
public class IndicatorService {
    
    public List<Indicator> getIndicators() {
        Long tenantId = TenantContext.getCurrentTenant();
        return indicatorRepository.findByTenantId(tenantId);
    }
}
```

### 5.2 配置隔离策略

1. **指标定义隔离**: 每个租户有自己的指标库
2. **维度配置隔离**: 每个租户可自定义维度
3. **权重配置隔离**: 每个租户独立设置权重
4. **计算参数隔离**: 每个租户独立配置计算参数

---

## 6. 配置导入导出

### 6.1 Excel导入模板

**模板结构**:
```
指标名称    | 维度  | 权重 | 性质 | 极小值 | 极大值 | 数据来源 | 提取方式
-----------|-------|------|------|--------|--------|----------|----------
智能程度   | 智能  | 0.25 | 正向 | 0      | 10     | 人工统计 | 人工
系统可用性 | 稳定  | 0.20 | 正向 | 0      | 100    | 系统监控 | 自动
```

**导入验证**:
- 必填字段验证
- 权重范围验证
- 维度有效性验证
- 名称唯一性验证

### 6.2 JSON配置导出

```json
{
  "version": "1.0",
  "export_time": "2026-03-18T10:00:00",
  "dimensions": [
    {
      "name": "智能",
      "weight": 0.2,
      "indicators": [
        {
          "name": "智能程度",
          "weight": 0.25,
          "nature": "正向",
          "min_value": 0,
          "max_value": 10
        }
      ]
    }
  ]
}
```

---

## 7. 最佳实践

### 7.1 配置修改流程

```
1. 测试环境验证
   ↓
2. 备份当前配置
   ↓
3. 执行配置变更
   ↓
4. 验证配置生效
   ↓
5. 触发重新计算（如需要）
   ↓
6. 生产环境发布
```

### 7.2 配置性能优化

1. **缓存策略**:
   - 指标配置缓存60秒
   - 维度配置缓存300秒
   - 权重配置缓存30秒

2. **批量操作**:
   - 批量更新权重（单次事务）
   - 批量导入指标（分批提交）

3. **异步计算**:
   - 配置变更后异步触发重新计算
   - 避免阻塞配置变更操作

### 7.3 配置安全性

1. **权限控制**:
   - 指标管理: ROLE_ADMIN
   - 权重配置: ROLE_ADMIN
   - 查看配置: ROLE_USER

2. **操作审计**:
   - 记录所有配置变更
   - 敏感操作二次确认

3. **数据备份**:
   - 每日备份配置表
   - 保留30天历史

---

## 8. 配置示例

### 8.1 初始配置（参考）

```sql
-- 维度配置（可选）
INSERT INTO dimension_config (dimension_name, dimension_desc, weight, sort_order) VALUES
('智能', '系统智能化程度', 0.20, 1),
('实用', '业务支撑能力', 0.20, 2),
('好用', '用户体验质量', 0.20, 3),
('安全', '系统安全性', 0.20, 4),
('稳定', '系统稳定性', 0.20, 5);

-- 指标配置（示例，实际通过管理界面配置）
INSERT INTO indicator (indicator_name, dimension, weight, nature, min_value, max_value, data_source, extract_method) VALUES
('智能程度', '智能', 0.25, 'POSITIVE', 0, 10, '人工统计', 'MANUAL'),
('智能覆盖度', '智能', 0.25, 'POSITIVE', 0, 100, '人工统计', 'MANUAL'),
('系统可用性', '稳定', 0.25, 'POSITIVE', 0, 100, '系统监控', 'AUTO'),
('生产缺陷数', '好用', 0.15, 'NEGATIVE', 0, 100, '人工统计', 'MANUAL');
```

### 8.2 配置文件

```yaml
evaluation:
  # 指标配置
  indicator:
    cache-ttl: 60  # 缓存60秒
    max-per-tenant: 100  # 每个租户最多100个指标
    
  # 维度配置
  dimension:
    default-dimensions: "智能,实用,好用,安全,稳定"  # 默认维度
    allow-custom: true  # 允许自定义维度
    
  # 计算配置
  calculation:
    auto-recalculate: true  # 配置变更后自动重新计算
    recalculate-delay: 30  # 延迟30秒触发（避免频繁计算）
```

---

## 9. 配置变更影响分析

### 9.1 指标变更

| 变更类型 | 影响范围 | 是否需要重新计算 | 说明 |
|----------|----------|------------------|------|
| 新增指标 | 该维度得分 | 是 | 需录入数据后重新计算 |
| 删除指标 | 该维度得分 | 是 | 删除历史数据后重新计算 |
| 修改名称 | 无 | 否 | 仅展示名称变化 |
| 修改权重 | 该维度得分 | 是 | 权重变化影响加权平均 |
| 修改min/max | 该指标得分 | 是 | 极值变化影响归一化结果 |
| 修改性质 | 该指标得分 | 是 | 正负向变化影响计算公式 |

### 9.2 维度变更

| 变更类型 | 影响范围 | 是否需要重新计算 | 说明 |
|----------|----------|------------------|------|
| 新增维度 | 系统总得分 | 是 | 需为该维度配置指标 |
| 删除维度 | 系统总得分 | 是 | 删除该维度下所有指标 |
| 修改权重 | 系统总得分 | 是 | 维度权重影响总分 |

### 9.3 权重调整

**批量权重调整策略**:
```java
@Transactional
public void batchUpdateWeights(Map<Long, Double> weightMap) {
    // 1. 验证权重总和≈1
    double sum = weightMap.values().stream().mapToDouble(Double::doubleValue).sum();
    if (Math.abs(sum - 1.0) > 0.0001) {
        throw new BusinessException(ErrorCode.WEIGHT_SUM_INVALID);
    }
    
    // 2. 批量更新
    weightMap.forEach((id, weight) -> {
        indicatorRepository.updateWeight(id, weight);
    });
    
    // 3. 清除缓存
    cacheManager.getCache("indicators").clear();
    
    // 4. 异步触发重新计算
    calculationService.asyncRecalculateAll();
}
```

---

## 10. 常见问题

### Q1: 如何添加新的评价维度？
**A**: 
1. 在indicator表中直接使用新的维度名称（无需修改代码）
2. 或在dimension_config表中添加新维度（如使用维度表）
3. 为该维度添加指标
4. 触发重新计算

### Q2: 如何调整指标权重？
**A**:
1. 进入指标管理页面
2. 使用权重滑块调整
3. 系统验证权重和为1
4. 保存后自动触发重新计算

### Q3: 配置错误如何回滚？
**A**:
1. 查询配置审计日志
2. 找到变更前的版本
3. 手动恢复或使用回滚功能
4. 触发重新计算

### Q4: 如何保证配置变更的安全性？
**A**:
1. 所有配置变更需管理员权限
2. 敏感操作二次确认
3. 配置变更记录审计日志
4. 测试环境验证后再发布到生产

---

**文档说明**: 本文档确保所有指标、维度、权重均可动态配置，无需修改代码。  
**关联文档**: specification.md, database_design.md, plan.md  
**最后更新**: 2026-03-18
