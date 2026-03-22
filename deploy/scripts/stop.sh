#!/bin/bash
# ==================== 智舆云 - 停止脚本 ====================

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
echo -e "${CYAN}智舆云 - 停止服务${NC}"
echo -e "${CYAN}========================================${NC}"

# Docker Compose命令
if docker compose version &> /dev/null; then
    DOCKER_COMPOSE="docker compose"
else
    DOCKER_COMPOSE="docker-compose"
fi

cd "$PROJECT_DIR"

# 停止服务 (保留数据卷)
echo -e "${YELLOW}正在停止服务...${NC}"
$DOCKER_COMPOSE -f "$COMPOSE_FILE" down

echo ""
echo -e "${GREEN}服务已停止${NC}"
echo ""
echo -e "${YELLOW}注意: 数据卷(数据库、Redis等)已保留${NC}"
echo -e "如需完全清理，请运行: ${CYAN}docker volume rm \$(docker volume ls -q -f name=zhiyu)${NC}"
echo ""
