#!/bin/bash
# ==================== 智舆云 - 健康检查脚本 ====================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${CYAN}========================================${NC}"
echo -e "${CYAN}智舆云 - 健康检查${NC}"
echo -e "${CYAN}========================================${NC}"
echo ""

# 计数
OK_COUNT=0
FAIL_COUNT=0

# 检查函数
check_service() {
    local name=$1
    local url=$2
    local method=${3:-"GET"}

    printf "  %-30s ... " "$name"

    if [ "$method" == "TCP" ]; then
        if nc -z localhost ${url#tcp://} &>/dev/null; then
            echo -e "${GREEN}[OK]${NC}"
            OK_COUNT=$((OK_COUNT + 1))
            return 0
        fi
    elif curl -sf -m 5 "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}[OK]${NC}"
        OK_COUNT=$((OK_COUNT + 1))
        return 0
    fi

    echo -e "${RED}[FAIL]${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
    return 1
}

echo -e "${CYAN}核心服务检查:${NC}"
check_service "Java后端" "http://localhost:8080/actuator/health"
check_service "Elasticsearch" "http://localhost:9200/_cluster/health"
check_service "MySQL" "tcp://localhost:3306" "TCP"
check_service "Redis" "tcp://localhost:6379" "TCP"
check_service "MongoDB" "tcp://localhost:27017" "TCP"

echo ""
echo -e "${CYAN}配置中心检查:${NC}"
check_service "Nacos" "http://localhost:8848/nacos/v1/console/health/readiness"

echo ""
echo -e "${CYAN}监控组件检查:${NC}"
check_service "Prometheus" "http://localhost:9090/-/healthy"
check_service "Grafana" "http://localhost:3000/api/health"
check_service "Kibana" "http://localhost:5601/api/status"

echo ""
echo -e "${CYAN}前端检查:${NC}"
check_service "Nginx前端" "http://localhost/"

echo ""
echo "=========================================="
echo -e "${CYAN}爬虫服务状态:${NC}"
echo ""

# 检查爬虫容器
if command -v docker &> /dev/null; then
    docker ps --filter "name=zhiyu-" --format "{{.Names}}: {{.Status}}" | while read line; do
        echo -e "  $line"
    done
else
    echo -e "  ${YELLOW}Docker未安装${NC}"
fi

echo ""
echo "=========================================="
echo -e "${CYAN}磁盘使用情况:${NC}"
echo ""
df -h / | tail -1 | awk '{printf "  根分区: %s (已用 %s, 可用 %s)\n", $1, $3, $4}'

echo ""
echo "=========================================="
echo -e "${CYAN}内存使用情况:${NC}"
echo ""
free -h | awk '/^Mem:/ {printf "  总内存: %s, 已用: %s, 可用: %s\n", $2, $3, $7}'

echo ""
echo "=========================================="
echo -e "${CYAN}检查结果汇总:${NC}"
echo -e "  ${GREEN}成功: $OK_COUNT${NC}"
echo -e "  ${RED}失败: $FAIL_COUNT${NC}"
echo ""

if [ $FAIL_COUNT -gt 0 ]; then
    echo -e "${YELLOW}部分服务可能存在问题，请检查日志${NC}"
    echo -e "查看日志: ${CYAN}docker compose -f docker-compose/docker-compose.yml logs -f --tail=100${NC}"
    exit 1
else
    echo -e "${GREEN}所有服务运行正常！${NC}"
    exit 0
fi
