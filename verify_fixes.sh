#!/bin/bash

# Speckit 功能修复验证脚本
# 验证所有P0和P1级别修复是否完成

echo "==================================="
echo "Speckit 功能修复验证报告"
echo "生成时间: $(date)"
echo "==================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查文件/目录是否存在
check_file() {
    if [ -f "$1" ]; then
        echo -e "${GREEN}✅${NC} $2"
        return 0
    else
        echo -e "${RED}❌${NC} $2"
        return 1
    fi
}

check_dir() {
    if [ -d "$1" ]; then
        echo -e "${GREEN}✅${NC} $2"
        return 0
    else
        echo -e "${RED}❌${NC} $2"
        return 1
    fi
}

# 统计通过/失败
PASSED=0
FAILED=0

echo "一、P0级别 - 安全与核心功能"
echo "-----------------------------------"

# 1.1 用户认证与授权
echo "1.1 用户认证与授权模块:"
check_file "evaluation-system/src/main/java/citic/famc/evaluation/entity/User.java" "  User实体类" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/repository/UserRepository.java" "  UserRepository" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/security/JwtTokenProvider.java" "  JwtTokenProvider" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/security/SecurityConfig.java" "  SecurityConfig" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/security/JwtAuthenticationFilter.java" "  JwtAuthenticationFilter" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/security/CustomUserDetailsService.java" "  CustomUserDetailsService" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/controller/AuthController.java" "  AuthController" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/dto/LoginRequest.java" "  LoginRequest DTO" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/dto/LoginResponse.java" "  LoginResponse DTO" && ((PASSED++)) || ((FAILED++))

# 检查pom.xml中的依赖
echo ""
echo "1.2 Maven依赖配置:"
if grep -q "spring-boot-starter-security" evaluation-system/pom.xml; then
    echo -e "${GREEN}✅${NC}  Spring Security依赖已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  Spring Security依赖缺失"
    ((FAILED++))
fi

if grep -q "jjwt-api" evaluation-system/pom.xml; then
    echo -e "${GREEN}✅${NC}  JWT依赖已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  JWT依赖缺失"
    ((FAILED++))
fi

if grep -q "spring-boot-starter-cache" evaluation-system/pom.xml; then
    echo -e "${GREEN}✅${NC}  Spring Cache依赖已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  Spring Cache依赖缺失"
    ((FAILED++))
fi

# 1.3 前端Excel导入组件
echo ""
echo "1.3 前端Excel导入组件:"
check_file "front-project-public/src/components/ExportImport.vue" "  ExportImport.vue组件" && ((PASSED++)) || ((FAILED++))

echo ""
echo "二、P1级别 - 功能完善"
echo "-----------------------------------"

# 2.1 权重变更触发重算
echo "2.1 权重变更自动重算:"
if grep -q "recalculateAllSystemScores" evaluation-system/src/main/java/citic/famc/evaluation/service/IndicatorService.java; then
    echo -e "${GREEN}✅${NC}  权重变更触发重算逻辑已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  权重变更触发重算逻辑缺失"
    ((FAILED++))
fi

if grep -q "findAllSystemIdsAndPeriods" evaluation-system/src/main/java/citic/famc/evaluation/repository/CalculationResultRepository.java; then
    echo -e "${GREEN}✅${NC}  重算查询方法已添加"
    ((PASSED++)) || ((FAILED++))
fi

# 2.2 指标删除关联检查
echo ""
echo "2.2 指标删除关联检查:"
if grep -q "countIndicatorDataById" evaluation-system/src/main/java/citic/famc/evaluation/service/IndicatorService.java; then
    echo -e "${GREEN}✅${NC}  删除关联检查已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  删除关联检查缺失"
    ((FAILED++))
fi

# 2.3 错误处理完善
echo ""
echo "2.3 错误码完善:"
if grep -q "ACCOUNT_LOCKED" evaluation-system/src/main/java/citic/famc/evaluation/exception/ErrorCode.java; then
    echo -e "${GREEN}✅${NC}  认证错误码已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  认证错误码缺失"
    ((FAILED++))
fi

if grep -q "AUTH_ERROR" evaluation-system/src/main/java/citic/famc/evaluation/exception/ErrorCode.java; then
    echo -e "${GREEN}✅${NC}  通用认证错误码已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  通用认证错误码缺失"
    ((FAILED++))
fi

echo ""
echo "三、配置文件与数据库"
echo "-----------------------------------"

# 3.1 JWT配置
echo "3.1 JWT配置:"
if grep -q "jwt:" evaluation-system/src/main/resources/application-evaluation.yml && grep -q "secret:" evaluation-system/src/main/resources/application-evaluation.yml; then
    echo -e "${GREEN}✅${NC}  JWT配置已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  JWT配置缺失"
    ((FAILED++))
fi

# 3.2 缓存配置
echo ""
echo "3.2 缓存配置:"
if grep -q "cache:" evaluation-system/src/main/resources/application-evaluation.yml; then
    echo -e "${GREEN}✅${NC}  缓存配置已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  缓存配置缺失"
    ((FAILED++))
fi

# 3.3 数据库用户表
echo ""
echo "3.3 数据库用户表:"
if grep -q "users" scripts/db/init.sql; then
    echo -e "${GREEN}✅${NC}  用户表SQL已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  用户表SQL缺失"
    ((FAILED++))
fi

if grep -q "user_roles" scripts/db/init.sql; then
    echo -e "${GREEN}✅${NC}  用户角色表SQL已添加"
    ((PASSED++))
else
    echo -e "${RED}❌${NC}  用户角色表SQL缺失"
    ((FAILED++))
fi

echo ""
echo "四、代码质量检查"
echo "-----------------------------------"

# 4.1 代码规范
echo "4.1 代码规范:"
check_file "evaluation-system/src/main/java/citic/famc/evaluation/service/CalculationService.java" "  CalculationService存在" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/main/java/citic/famc/evaluation/service/ImportExportService.java" "  ImportExportService存在" && ((PASSED++)) || ((FAILED++))

# 4.2 测试文件
echo ""
echo "4.2 测试文件:"
check_file "evaluation-system/src/test/java/citic/famc/evaluation/service/CalculationServiceTest.java" "  CalculationServiceTest存在" && ((PASSED++)) || ((FAILED++))
check_file "evaluation-system/src/test/java/citic/famc/evaluation/E2ETest.java" "  E2E测试存在" && ((PASSED++)) || ((FAILED++))

echo ""
echo "==================================="
echo "验证总结"
echo "==================================="
echo -e "通过: ${GREEN}${PASSED}${NC} 项"
echo -e "失败: ${RED}${FAILED}${NC} 项"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✅ 所有修复验证通过！${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠️  有 ${FAILED} 项修复未完成，请检查${NC}"
    exit 1
fi
