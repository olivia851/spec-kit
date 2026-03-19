#!/bin/bash

# 系统"好不好"评价指标体系 - API测试脚本

BASE_URL="http://localhost:8080/api"
TENANT_ID="0"

echo "========================================="
echo "开始测试 API 接口"
echo "========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local name=$1
    local method=$2
    local url=$3
    local data=$4

    echo -e "${YELLOW}测试: $name${NC}"
    echo "请求: $method $url"

    if [ -z "$data" ]; then
        response=$(curl -s -X $method "$BASE_URL$url" -H "X-Tenant-Id: $TENANT_ID" -H "Content-Type: application/json")
    else
        response=$(curl -s -X $method "$BASE_URL$url" -H "X-Tenant-Id: $TENANT_ID" -H "Content-Type: application/json" -d "$data")
    fi

    if echo "$response" | grep -q '"code":200'; then
        echo -e "${GREEN}✓ 成功${NC}"
    else
        echo -e "${RED}✗ 失败${NC}"
        echo "响应: $response"
    fi
    echo ""
}

# 1. 创建系统
echo "========================================="
echo "1. 测试系统管理"
echo "========================================="

test_api "创建系统" "POST" "/systems" '{
    "systemName": "用户管理系统",
    "systemDesc": "管理用户账户和权限的系统"
}'

test_api "创建系统2" "POST" "/systems" '{
    "systemName": "订单管理系统",
    "systemDesc": "管理订单处理流程的系统"
}'

test_api "获取系统列表" "GET" "/systems?page=1&size=10"

test_api "获取系统详情" "GET" "/systems/1"

# 2. 测试指标管理
echo "========================================="
echo "2. 测试指标管理"
echo "========================================="

test_api "获取指标列表" "GET" "/indicators?page=1&size=10"

test_api "按维度获取指标" "GET" "/indicators/category/安全"

# 3. 测试数据录入
echo "========================================="
echo "3. 测试数据录入"
echo "========================================="

test_api "录入指标数据" "POST" "/data" '{
    "systemId": 1,
    "indicatorId": 1,
    "actualValue": 99.5,
    "period": "2026-03"
}'

test_api "获取系统数据" "GET" "/data/system/1?period=2026-03"

# 4. 测试批量录入
echo "========================================="
echo "4. 测试批量数据录入"
echo "========================================="

test_api "批量录入数据" "POST" "/data/batch" '[
    {
        "systemId": 1,
        "indicatorId": 2,
        "actualValue": 95.2,
        "period": "2026-03"
    },
    {
        "systemId": 1,
        "indicatorId": 3,
        "actualValue": 88.5,
        "period": "2026-03"
    }
]'

# 5. 测试计算服务
echo "========================================="
echo "5. 测试计算服务"
echo "========================================="

test_api "触发得分计算" "POST" "/calculate/1?period=2026-03"

sleep 2

test_api "获取计算结果" "GET" "/calculate/results/1?period=2026-03"

# 6. 测试仪表板
echo "========================================="
echo "6. 测试仪表板"
echo "========================================="

test_api "获取仪表板数据" "GET" "/dashboard/1?period=2026-03"

# 7. 测试更新
echo "========================================="
echo "7. 测试更新操作"
echo "========================================="

test_api "更新系统" "PUT" "/systems/1" '{
    "systemName": "用户管理系统（更新）",
    "systemDesc": "更新后的系统描述"
}'

# 8. 测试健康检查
echo "========================================="
echo "8. 测试健康检查"
echo "========================================="

test_api "健康检查" "GET" "/mgmt/health"

echo "========================================="
echo "API 测试完成"
echo "========================================="
echo ""
echo "Swagger文档地址: $BASE_URL/swagger-ui.html"
echo ""
