#!/bin/bash

# 云监控系统部署脚本
# 作者: Cloud Monitor Team
# 版本: 1.0.0

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查root权限
check_root() {
    if [[ $EUID -ne 0 ]]; then
        log_error "请使用root权限运行此脚本"
        exit 1
    fi
}

# 检查系统要求
check_requirements() {
    log_info "检查系统要求..."
    
    # 检查操作系统
    if [[ ! -f /etc/os-release ]]; then
        log_error "无法检测操作系统"
        exit 1
    fi
    
    . /etc/os-release
    OS=$ID
    VER=$VERSION_ID
    
    case $OS in
        ubuntu|debian)
            PACKAGE_MANAGER="apt-get"
            ;;
        centos|rhel|fedora)
            PACKAGE_MANAGER="yum"
            ;;
        *)
            log_error "不支持的操作系统: $OS"
            exit 1
            ;;
    esac
    
    log_success "操作系统检测完成: $OS $VER"
    
    # 检查内存
    MEMORY=$(free -m | awk 'NR==2{printf "%.0f", $2/1024}')
    if [[ $MEMORY -lt 2 ]]; then
        log_warning "内存不足2GB，可能影响性能"
    fi
    
    # 检查磁盘空间
    DISK_SPACE=$(df -h . | awk 'NR==2 {print $4}' | sed 's/G//')
    if [[ ${DISK_SPACE%.*} -lt 5 ]]; then
        log_warning "磁盘空间不足5GB，可能影响数据存储"
    fi
    
    log_success "系统要求检查通过"
}

# 安装依赖
install_dependencies() {
    log_info "安装系统依赖..."
    
    case $PACKAGE_MANAGER in
        apt-get)
            apt-get update
            apt-get install -y curl wget git unzip mysql-server openjdk-11-jdk maven nginx
            ;;
        yum)
            yum update -y
            yum install -y curl wget git unzip mysql-server java-11-openjdk maven nginx
            ;;
    esac
    
    log_success "系统依赖安装完成"
}

# 安装MySQL
install_mysql() {
    log_info "安装和配置MySQL..."
    
    # 启动MySQL服务
    systemctl start mysql
    systemctl enable mysql
    
    # 检查MySQL是否已安装
    if ! command -v mysql &> /dev/null; then
        log_info "正在安装MySQL..."
        
        case $PACKAGE_MANAGER in
            apt-get)
                apt-get install -y mysql-server
                ;;
            yum)
                yum install -y mysql-server
                ;;
        esac
        
        # 启动MySQL
        systemctl start mysql
        systemctl enable mysql
    fi
    
    # 等待MySQL启动
    sleep 5
    
    # 设置root密码
    MYSQL_ROOT_PASSWORD="CloudMonitor@2025"
    mysql -u root << EOF
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '${MYSQL_ROOT_PASSWORD}';
CREATE DATABASE IF NOT EXISTS cloud_monitor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON cloud_monitor.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
EOF
    
    log_success "MySQL安装和配置完成"
}

# 安装Java
install_java() {
    log_info "安装Java 11..."
    
    # 检查Java是否已安装
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [[ $JAVA_VERSION -ge 11 ]]; then
            log_success "Java已安装，版本: $(java -version 2>&1 | head -n 1)"
            return
        fi
    fi
    
    case $PACKAGE_MANAGER in
        apt-get)
            apt-get install -y openjdk-11-jdk
            ;;
        yum)
            yum install -y java-11-openjdk
            ;;
    esac
    
    # 设置JAVA_HOME
    JAVA_HOME=$(readlink -f /usr/bin/java | sed "s:/bin/java::")
    echo "export JAVA_HOME=$JAVA_HOME" >> /etc/profile
    echo "export PATH=\$PATH:\$JAVA_HOME/bin" >> /etc/profile
    
    log_success "Java 11安装完成"
}

# 安装Maven
install_maven() {
    log_info "安装Maven..."
    
    # 检查Maven是否已安装
    if command -v mvn &> /dev/null; then
        log_success "Maven已安装，版本: $(mvn -version | head -n 1)"
        return
    fi
    
    # 下载并安装Maven
    MAVEN_VERSION="3.8.6"
    wget https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz
    tar -xzf apache-maven-${MAVEN_VERSION}-bin.tar.gz
    mv apache-maven-${MAVEN_VERSION} /opt/maven
    
    # 创建符号链接
    ln -s /opt/maven/bin/mvn /usr/bin/mvn
    
    # 设置环境变量
    echo "export M2_HOME=/opt/maven" >> /etc/profile
    echo "export PATH=\$PATH:\$M2_HOME/bin" >> /etc/profile
    
    # 清理
    rm -f apache-maven-${MAVEN_VERSION}-bin.tar.gz
    
    log_success "Maven安装完成"
}

# 配置Nginx
configure_nginx() {
    log_info "配置Nginx..."
    
    # 创建Nginx配置文件
    cat > /etc/nginx/sites-available/cloud-monitor << 'EOF'
server {
    listen 80;
    server_name localhost;

    location / {
        root /var/www/cloud-monitor;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /monitor {
        proxy_pass http://localhost:8080/monitor;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /ws {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
    
    # 启用站点
    ln -sf /etc/nginx/sites-available/cloud-monitor /etc/nginx/sites-enabled/
    
    # 测试配置
    nginx -t
    
    # 重启Nginx
    systemctl restart nginx
    systemctl enable nginx
    
    log_success "Nginx配置完成"
}

# 创建应用目录
create_app_directory() {
    log_info "创建应用目录..."
    
    mkdir -p /opt/cloud-monitor
    mkdir -p /var/log/cloud-monitor
    mkdir -p /var/www/cloud-monitor
    
    # 设置权限
    chown -R www-data:www-data /var/www/cloud-monitor
    chown -R $USER:$USER /opt/cloud-monitor
    chown -R $USER:$USER /var/log/cloud-monitor
    
    log_success "应用目录创建完成"
}

# 构建项目
build_project() {
    log_info "构建项目..."
    
    # 复制项目文件
    cp -r . /opt/cloud-monitor/
    cd /opt/cloud-monitor
    
    # 构建项目
    mvn clean package -DskipTests
    
    if [[ $? -ne 0 ]]; then
        log_error "项目构建失败"
        exit 1
    fi
    
    # 复制静态文件到Nginx目录
    cp -r src/main/resources/static/* /var/www/cloud-monitor/
    
    log_success "项目构建完成"
}

# 初始化数据库
init_database() {
    log_info "初始化数据库..."
    
    # 执行数据库脚本
    mysql -u root -pCloudMonitor@2025 cloud_monitor < src/main/resources/db/schema.sql
    
    if [[ $? -ne 0 ]]; then
        log_error "数据库初始化失败"
        exit 1
    fi
    
    log_success "数据库初始化完成"
}

# 创建系统服务
create_system_service() {
    log_info "创建系统服务..."
    
    cat > /etc/systemd/system/cloud-monitor.service << 'EOF'
[Unit]
Description=Cloud Monitor Service
After=network.target mysql.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/cloud-monitor
ExecStart=/usr/bin/java -jar target/cloud-monitor-1.0.0.jar
Restart=always
RestartSec=10
StandardOutput=append:/var/log/cloud-monitor/app.log
StandardError=append:/var/log/cloud-monitor/error.log

[Install]
WantedBy=multi-user.target
EOF
    
    # 重新加载systemd
    systemctl daemon-reload
    
    log_success "系统服务创建完成"
}

# 配置防火墙
configure_firewall() {
    log_info "配置防火墙..."
    
    case $PACKAGE_MANAGER in
        apt-get)
            # Ubuntu/Debian
            ufw allow 80/tcp
            ufw allow 443/tcp
            ufw allow 8080/tcp
            ufw --force enable
            ;;
        yum)
            # CentOS/RHEL
            systemctl start firewalld
            systemctl enable firewalld
            firewall-cmd --permanent --add-port=80/tcp
            firewall-cmd --permanent --add-port=443/tcp
            firewall-cmd --permanent --add-port=8080/tcp
            firewall-cmd --reload
            ;;
    esac
    
    log_success "防火墙配置完成"
}

# 启动服务
start_services() {
    log_info "启动服务..."
    
    # 启动MySQL
    systemctl start mysql
    
    # 启动应用
    systemctl start cloud-monitor
    systemctl enable cloud-monitor
    
    # 等待应用启动
    sleep 10
    
    # 检查服务状态
    if systemctl is-active --quiet cloud-monitor; then
        log_success "云服务启动成功"
    else
        log_error "云服务启动失败"
        exit 1
    fi
    
    log_success "所有服务启动完成"
}

# 显示安装信息
show_install_info() {
    log_info "安装完成！系统信息如下："
    echo "=================================="
    echo "云监控系统安装完成！"
    echo "=================================="
    echo ""
    echo "📊 Web管理界面: http://$(hostname -I | awk '{print $1}')"
    echo "🔧 API接口: http://$(hostname -I | awk '{print $1}')/monitor/api"
    echo "📡 WebSocket: ws://$(hostname -I | awk '{print $1}')/ws/metrics"
    echo ""
    echo "📁 应用目录: /opt/cloud-monitor"
    echo "📋 日志文件: /var/log/cloud-monitor/"
    echo "💾 数据库: cloud_monitor"
    echo "🔑 MySQL root密码: CloudMonitor@2025"
    echo ""
    echo "🚀 服务管理命令:"
    echo "   启动: systemctl start cloud-monitor"
    echo "   停止: systemctl stop cloud-monitor"
    echo "   重启: systemctl restart cloud-monitor"
    echo "   状态: systemctl status cloud-monitor"
    echo ""
    echo "📖 查看日志:"
    echo "   应用日志: tail -f /var/log/cloud-monitor/app.log"
    echo "   错误日志: tail -f /var/log/cloud-monitor/error.log"
    echo ""
    echo "=================================="
}

# 清理函数
cleanup() {
    log_info "清理临时文件..."
    rm -rf /tmp/*
    log_success "清理完成"
}

# 主函数
main() {
    echo "=================================="
    echo "🚀 云监控系统部署脚本 v1.0.0"
    echo "=================================="
    echo ""
    
    check_root
    check_requirements
    install_dependencies
    install_mysql
    install_java
    install_maven
    configure_nginx
    create_app_directory
    build_project
    init_database
    create_system_service
    configure_firewall
    start_services
    show_install_info
    cleanup
    
    echo ""
    echo "🎉 部署完成！感谢使用云监控系统！"
    echo "=================================="
}

# 运行主函数
main "$@"