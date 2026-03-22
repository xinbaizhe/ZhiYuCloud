#!/bin/bash
# ==================== 智舆云 - 环境初始化脚本 ====================
# 支持: Ubuntu 18.04+ / CentOS 7+ / macOS

set -e

echo "=========================================="
echo "智舆云 - 环境初始化"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查是否为root用户
check_root() {
    if [ "$EUID" -ne 0 ]; then
        echo -e "${RED}请使用root权限运行此脚本${NC}"
        exit 1
    fi
}

# 检测操作系统
detect_os() {
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        OS=$ID
    elif [ -f /etc/centos-release ]; then
        OS="centos"
    else
        OS="unknown"
    fi
    echo -e "${GREEN}检测到操作系统: $OS${NC}"
}

# 安装Docker
install_docker() {
    if command -v docker &> /dev/null; then
        echo -e "${GREEN}Docker已安装${NC}"
        docker --version
        return
    fi

    echo -e "${YELLOW}开始安装Docker...${NC}"

    if [ "$OS" == "ubuntu" ] || [ "$OS" == "debian" ]; then
        apt-get update
        apt-get install -y apt-transport-https ca-certificates curl gnupg lsb-release

        curl -fsSL https://download.docker.com/linux/$OS/gpg | gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

        echo "deb [arch=amd64 signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/$OS $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

        apt-get update
        apt-get install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

    elif [ "$OS" == "centos" ] || [ "$OS" == "rhel" ]; then
        yum install -y yum-utils
        yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
        yum install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

    elif [ "$OS" == "darwin" ]; then
        echo -e "${YELLOW}macOS系统请手动安装Docker Desktop: https://docs.docker.com/desktop/mac/install/${NC}"
        return
    fi

    # 启动Docker
    systemctl start docker
    systemctl enable docker

    echo -e "${GREEN}Docker安装完成${NC}"
    docker --version
}

# 安装Docker Compose
install_docker_compose() {
    if command -v docker-compose &> /dev/null; then
        echo -e "${GREEN}Docker Compose已安装${NC}"
        docker-compose --version
        return
    fi

    echo -e "${YELLOW}安装Docker Compose...${NC}"

    if [ "$OS" == "ubuntu" ] || [ "$OS" == "debian" ]; then
        apt-get install -y docker-compose
    elif [ "$OS" == "centos" ]; then
        yum install -y docker-compose
    fi

    echo -e "${GREEN}Docker Compose安装完成${NC}"
}

# 配置系统参数
configure_system() {
    echo -e "${YELLOW}配置系统参数...${NC}"

    # 关闭防火墙 (可选)
    if command -v ufw &> /dev/null; then
        ufw disable 2>/dev/null || true
    fi

    # 增加文件描述符限制
    if ! grep -q "fs.file-max" /etc/sysctl.conf; then
        echo "fs.file-max=655360" >> /etc/sysctl.conf
    fi

    if ! grep -q "* soft nofile" /etc/security/limits.conf; then
        cat >> /etc/security/limits.conf << EOF
* soft nofile 655360
* hard nofile 655360
* soft nproc 655360
* hard nproc 655360
EOF
    fi

    # 应用配置
    sysctl -p 2>/dev/null || true

    echo -e "${GREEN}系统参数配置完成${NC}"
}

# 创建必要目录
create_directories() {
    echo -e "${YELLOW}创建必要目录...${NC}"

    BASE_DIR="/opt/zhiyu-cloud"

    mkdir -p $BASE_DIR/{logs,data,config}
    mkdir -p $BASE_DIR/logs/{admin,spider,nginx}
    mkdir -p $BASE_DIR/data/{mysql,redis,es}

    # 设置权限
    chmod -R 777 $BASE_DIR/logs
    chmod -R 777 $BASE_DIR/data

    echo -e "${GREEN}目录创建完成: $BASE_DIR${NC}"
}

# 下载项目
download_project() {
    echo -e "${YELLOW}下载智舆云项目...${NC}"

    BASE_DIR="/opt/zhiyu-cloud"

    # 如果使用git克隆
    if command -v git &> /dev/null; then
        cd $BASE_DIR
        # 实际部署时替换为实际仓库地址
        # git clone https://github.com/your-org/ZhiyuCloud.git
        echo -e "${GREEN}请将项目文件放置在 $BASE_DIR 目录${NC}"
    else
        echo -e "${YELLOW}Git未安装，跳过下载${NC}"
    fi

    echo -e "${GREEN}项目目录: $BASE_DIR${NC}"
}

# 主函数
main() {
    check_root
    detect_os

    echo ""
    echo -e "${YELLOW}步骤1: 安装Docker${NC}"
    install_docker

    echo ""
    echo -e "${YELLOW}步骤2: 安装Docker Compose${NC}"
    install_docker_compose

    echo ""
    echo -e "${YELLOW}步骤3: 配置系统参数${NC}"
    configure_system

    echo ""
    echo -e "${YELLOW}步骤4: 创建目录${NC}"
    create_directories

    echo ""
    echo -e "${YELLOW}步骤5: 下载项目${NC}"
    download_project

    echo ""
    echo "=========================================="
    echo -e "${GREEN}初始化完成！${NC}"
    echo "=========================================="
    echo ""
    echo "下一步操作:"
    echo "  1. 将项目文件复制到 /opt/zhiyu-cloud"
    echo "  2. 修改配置文件 (见 config/ 目录)"
    echo "  3. 运行启动脚本: ./start.sh"
    echo ""
    echo "默认端口:"
    echo "  - 前端:      http://localhost"
    echo "  - 后端API:   http://localhost:8080"
    echo "  - Nacos:     http://localhost:8848"
    echo "  - Grafana:   http://localhost:3000"
    echo "  - Kibana:    http://localhost:5601"
    echo "  - Prometheus: http://localhost:9090"
    echo ""
}

main "$@"
