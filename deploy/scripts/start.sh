#!/bin/bash
# ==================== 智舆云 - 启动脚本 ====================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
COMPOSE_FILE="$PROJECT_DIR/docker-compose/docker-compose.yml"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${CYAN}========================================${NC}"
echo -e "${CYAN}智舆云 - 启动服务${NC}"
echo -e "${CYAN}========================================${NC}"

# 检查Docker
if ! command -v docker &> /dev/null; then
    echo -e "${RED}Docker未安装，请先运行 init.sh${NC}"
    exit 1
fi

if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo -e "${RED}Docker Compose未安装${NC}"
    exit 1
fi

# Docker Compose命令
if docker compose version &> /dev/null; then
    DOCKER_COMPOSE="docker compose"
else
    DOCKER_COMPOSE="docker-compose"
fi

# 切换到项目目录
cd "$PROJECT_DIR"

# 创建必要目录
mkdir -p logs/{admin,spider,nginx}
mkdir -p data/{mysql,redis,es}

# 检查配置文件
if [ ! -f "zhiyu-admin/src/main/resources/application-prod.yml" ]; then
    echo -e "${YELLOW}未找到生产配置文件，正在创建默认配置...${NC}"
    cp "zhiyu-admin/src/main/resources/application-dev.yml" "zhiyu-admin/src/main/resources/application-prod.yml" 2>/dev/null || true
fi

echo ""
echo -e "${YELLOW}正在启动服务...${NC}"
echo ""

# 启动服务
$DOCKER_COMPOSE -f "$COMPOSE_FILE" up -d

echo ""
echo -e "${YELLOW}等待服务启动...${NC}"
sleep 10

# 检查服务状态
echo ""
echo -e "${CYAN}服务状态:${NC}"
$DOCKER_COMPOSE -f "$COMPOSE_FILE" ps

# 检查关键服务健康状态
echo ""
echo -e "${CYAN}健康检查:${NC}"

check_service() {
    local name=$1
    local url=$2
    local max_attempts=30
    local attempt=1

    while [ $attempt -le $max_attempts ]; do
        if curl -sf "$url" > /dev/null 2>&1; then
            echo -e "  ${GREEN}[OK]${NC} $name"
            return 0
        fi
        sleep 2
        attempt=$((attempt + 1))
    done
    echo -e "  ${RED}[FAIL]${NC} $name"
    return 1
}

check_service "Elasticsearch" "http://localhost:9200"
check_service "MySQL" "tcp://localhost:3306" || echo -e "  ${YELLOW}[WARN]${NC} MySQL (可能需要更多时间)"
check_service "Redis" "tcp://localhost:6379" || echo -e "  ${YELLOW}[WARN]${NC} Redis (可能需要更多时间)"

# 如果Nacos/MySQL/Redis未就绪，继续等待
sleep 5

echo ""
echo "=========================================="
echo -e "${GREEN}智舆云启动完成！${NC}"
echo "=========================================="
echo ""
echo -e "访问地址:"
echo -e "  ${CYAN}前端界面:${NC}   http://localhost"
echo -e "  ${CYAN}API文档:${NC}    http://localhost:8080/swagger-ui.html"
echo -e "  ${CYAN}Nacos控制台:${NC} http://localhost:8848/nacos (nacos/nacos)"
echo -e "  ${CYAN}Grafana:${NC}    http://localhost:3000 (admin/admin123)"
echo -e "  ${CYAN}Kibana:${NC}     http://localhost:5601"
echo -e "  ${CYAN}Prometheus:${NC} http://localhost:9090"
echo ""
echo -e "常用命令:"
echo -e "  查看日志: ${CYAN}docker compose -f $COMPOSE_FILE logs -f${NC}"
echo -e "  停止服务: ${CYAN}./stop.sh${NC}"
echo -e "  重启服务: ${CYAN}./restart.sh${NC}"
echo ""
