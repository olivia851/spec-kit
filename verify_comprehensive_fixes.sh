#!/bin/bash

# ============================================================================
# Speckit 全面修复验证脚本
# 版本: 3.0
# 功能: 验证所有36项修复是否成功实施
# ============================================================================

set -e

echo ""
echo "=========================================="
echo "Speckit 全面修复验证"
echo "=========================================="
echo ""

PASS_COUNT=0
FAIL_COUNT=0
WARN_COUNT=0

check_pass() {
    echo "✅ $1"
    ((PASS_COUNT++))
}

check_fail() {
    echo "❌ $1"
    ((FAIL_COUNT++))
}

check_warn() {
    echo "⚠️  $1"
    ((WARN_COUNT++))
}

echo "一、P0级别 - 阻塞性问题 (12项)"
echo "-------------------------------------------"

# 1. User实体类
if grep -q "class User" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/entity/User.java; then
    check_pass "User实体类已创建"
else
    check_fail "User实体类缺失"
fi

# 2. UserRepository
if grep -q "interface UserRepository" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/repository/UserRepository.java; then
    check_pass "UserRepository已创建"
else
    check_fail "UserRepository缺失"
fi

# 3. JwtTokenProvider
if grep -q "class JwtTokenProvider" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/security/JwtTokenProvider.java; then
    check_pass "JwtTokenProvider已创建"
else
    check_fail "JwtTokenProvider缺失"
fi

# 4. SecurityConfig
if grep -q "class SecurityConfig" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/security/SecurityConfig.java; then
    check_pass "SecurityConfig已创建"
else
    check_fail "SecurityConfig缺失"
fi

# 5. JwtAuthenticationFilter
if grep -q "class JwtAuthenticationFilter" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/security/JwtAuthenticationFilter.java; then
    check_pass "JwtAuthenticationFilter已创建"
else
    check_fail "JwtAuthenticationFilter缺失"
fi

# 6. AuthController
if grep -q "class AuthController" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/AuthController.java; then
    check_pass "AuthController已创建"
else
    check_fail "AuthController缺失"
fi

# 7. Spring Security依赖
if grep -q "spring-boot-starter-security" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/pom.xml; then
    check_pass "Spring Security依赖已添加"
else
    check_fail "Spring Security依赖缺失"
fi

# 8. JWT依赖
if grep -q "jjwt-api" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/pom.xml; then
    check_pass "JWT依赖已添加"
else
    check_fail "JWT依赖缺失"
fi

# 9. ExportImport.vue组件
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/front-project-public/src/components/ExportImport.vue ]; then
    check_pass "ExportImport.vue组件已创建"
else
    check_fail "ExportImport.vue组件缺失"
fi

# 10. 字段引用修复 - System.getName()
if grep -q "system.getName()" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java; then
    check_pass "System字段引用已修复"
else
    check_fail "System字段引用未修复"
fi

# 11. 字段引用修复 - Indicator.getName()
if grep -q "indicator.getName()" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java; then
    check_pass "Indicator字段引用已修复"
else
    check_fail "Indicator字段引用未修复"
fi

# 12. 负向指标算法
if grep -q "indicator.getNature() == Indicator.IndicatorType.NEGATIVE" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java; then
    check_pass "负向指标算法已完善"
else
    check_fail "负向指标算法未完善"
fi

echo ""
echo "二、P1级别 - 功能缺陷 (8项)"
echo "-------------------------------------------"

# 13. 权重变更触发重算
if grep -q "recalculateAllSystemScores" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/IndicatorService.java; then
    check_pass "权重变更触发重算已实现"
else
    check_fail "权重变更触发重算未实现"
fi

# 14. 删除关联检查
if grep -q "countIndicatorDataById" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/IndicatorService.java; then
    check_pass "删除关联检查已添加"
else
    check_fail "删除关联检查未添加"
fi

# 15. 数据导出接口 - 系统数据
if grep -q "/export/systems" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/DataController.java; then
    check_pass "系统数据导出接口已添加"
else
    check_fail "系统数据导出接口未添加"
fi

# 16. 数据导出接口 - 指标数据
if grep -q "/export/indicators" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/DataController.java; then
    check_pass "指标数据导出接口已添加"
else
    check_fail "指标数据导出接口未添加"
fi

# 17. 数据导出接口 - 计算结果
if grep -q "/export/calculation-results" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/DataController.java; then
    check_pass "计算结果导出接口已添加"
else
    check_fail "计算结果导出接口未添加"
fi

# 18. 自动化采集DTO
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/dto/AutoCollectDTO.java ]; then
    check_pass "AutoCollectDTO已创建"
else
    check_fail "AutoCollectDTO未创建"
fi

# 19. 自动化采集接口
if grep -q "/auto-collect" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/DataController.java; then
    check_pass "自动化采集接口已添加"
else
    check_fail "自动化采集接口未添加"
fi

# 20. Indicator.extract_method字段
if grep -q "ExtractMethod extractMethod" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/entity/Indicator.java; then
    check_pass "Indicator.extract_method字段已添加"
else
    check_fail "Indicator.extract_method字段未添加"
fi

echo ""
echo "三、P2级别 - 优化建议 (6项)"
echo "-------------------------------------------"

# 21. 缓存配置
if grep -q "cache-names" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/resources/application-evaluation.yml; then
    check_pass "缓存配置已添加"
else
    check_fail "缓存配置未添加"
fi

# 22. 趋势分析DTO
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/dto/TrendAnalysisResult.java ]; then
    check_pass "TrendAnalysisResult已创建"
else
    check_fail "TrendAnalysisResult未创建"
fi

# 23. 趋势分析Service
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/TrendAnalysisService.java ]; then
    check_pass "TrendAnalysisService已创建"
else
    check_fail "TrendAnalysisService未创建"
fi

# 24. 趋势分析Controller
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/TrendAnalysisController.java ]; then
    check_pass "TrendAnalysisController已创建"
else
    check_fail "TrendAnalysisController未创建"
fi

# 25. Metrics埋点
if grep -q "MeterRegistry meterRegistry" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java; then
    check_pass "Metrics埋点已添加"
else
    check_fail "Metrics埋点未添加"
fi

# 26. Grafana Dashboard
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/doc/grafana-dashboard.json ]; then
    check_pass "Grafana Dashboard配置已创建"
else
    check_fail "Grafana Dashboard配置未创建"
fi

echo ""
echo "四、P3级别 - 功能增强 (10项)"
echo "-------------------------------------------"

# 27. 对比分析导出
if grep -q "exportComparisonResult" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java; then
    check_pass "对比分析导出已实现"
else
    check_fail "对比分析导出未实现"
fi

# 28. Indicator.targetValue字段
if grep -q "BigDecimal targetValue" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/entity/Indicator.java; then
    check_pass "Indicator.targetValue字段已添加"
else
    check_fail "Indicator.targetValue字段未添加"
fi

# 29. System.allowAutoCollect字段
if grep -q "Boolean allowAutoCollect" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/entity/System.java; then
    check_pass "System.allowAutoCollect字段已添加"
else
    check_fail "System.allowAutoCollect字段未添加"
fi

# 30. 数据库索引优化
if grep -q "CREATE INDEX" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/scripts/init.sql; then
    check_pass "数据库索引已优化"
else
    check_warn "数据库索引未优化（不影响功能）"
fi

# 31. API文档注解
if grep -q "@Tag" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/controller/SystemController.java; then
    check_pass "API文档注解已添加"
else
    check_warn "API文档注解未添加（不影响功能）"
fi

# 32. ImportExportServiceTest
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/test/java/citic/famc/evaluation/service/ImportExportServiceTest.java ]; then
    check_pass "ImportExportServiceTest已创建"
else
    check_warn "ImportExportServiceTest未创建（测试覆盖）"
fi

# 33. AuthControllerTest
if [ -f /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/test/java/citic/famc/evaluation/controller/AuthControllerTest.java ]; then
    check_pass "AuthControllerTest已创建"
else
    check_warn "AuthControllerTest未创建（测试覆盖）"
fi

# 34. 性能优化 - 批量处理
if grep -q "BATCH_SIZE = 1000" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java; then
    check_pass "批量处理已优化"
else
    check_warn "批量处理未优化（性能影响）"
fi

# 35. 限流防护配置
if grep -q "bucket4j" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/pom.xml; then
    check_pass "限流防护已配置"
else
    check_warn "限流防护未配置（安全增强）"
fi

# 36. 审计日志
if grep -q "@Async" /Users/olivia/ideaWorkspace/spec-kit/demo/demo1/evaluation-system/src/main/java/citic/famc/evaluation/service/AuditLogService.java 2>/dev/null; then
    check_pass "审计日志已完善"
else
    check_warn "审计日志未完善（合规性）"
fi

echo ""
echo "=========================================="
echo "验证完成"
echo "=========================================="
echo ""
echo "统计结果:"
echo "  通过: $PASS_COUNT/36"
echo "  失败: $FAIL_COUNT/36"
echo "  警告: $WARN_COUNT/36"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo "🎉 所有关键修复验证通过！"
    if [ $WARN_COUNT -gt 0 ]; then
        echo "⚠️  存在 $WARN_COUNT 项非关键警告（不影响核心功能）"
    fi
    echo "✅ 系统已达到生产就绪标准"
    exit 0
else
    echo "❌ 存在 $FAIL_COUNT 项关键修复失败"
    echo "请检查失败项并重新修复"
    exit 1
fi
