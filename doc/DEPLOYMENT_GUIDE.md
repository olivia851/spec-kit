# 评价指标体系部署文档

**版本**: 1.0.0  
**更新日期**: 2026-03-18

---

## 📋 目录

1. [环境要求](#1-环境要求)
2. [后端部署](#2-后端部署)
3. [前端部署](#3-前端部署)
4. [数据库部署](#4-数据库部署)
5. [Nginx 配置](#5-nginx-配置)
6. [生产环境配置](#6-生产环境配置)
7. [启动与验证](#7-启动与验证)
8. [监控与运维](#8-监控与运维)

---

## 1. 环境要求

### 1.1 系统要求

| 组件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | 必需 |
| MySQL | 8.0+ | 必需 |
| Node.js | 16+ | 前端构建 |
| Nginx | 1.20+ | 反向代理 |
| Maven | 3.8+ | 构建工具 |
| Redis | 6.0+ | 可选，用于缓存 |
| Docker | 20+ | 可选，容器化部署 |

### 1.2 资源配置

**开发环境**:  
- CPU: 2核  
- 内存: 4GB  
- 磁盘: 20GB

**生产环境**:  
- CPU: 4核+  
- 内存: 8GB+  
- 磁盘: 100GB+

---

## 2. 后端部署

### 2.1 源码构建

```bash
# 克隆代码
git clone https://github.com/your-org/evaluation-system.git
cd evaluation-system

# 构建项目
mvn clean package -DskipTests

# 构建结果在 target/evaluation-system-1.0.0.jar
```

### 2.2 配置文件

**application-evaluation.yml**

```yaml
spring:
  application:
    name: evaluation-system
  
  datasource:
    url: jdbc:mysql://mysql-host:3306/evaluation_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your-username
    password: your-password
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

# 评价系统业务配置
evaluation:
  system:
    default-tenant-id: 1
    score-range:
      min: 0
      max: 100

# Actuator 配置
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

### 2.3 启动应用

**方式一：直接启动**

```bash
java -jar -Dspring.profiles.active=evaluation evaluation-system-1.0.0.jar
```

**方式二：systemd 服务**

创建 `/etc/systemd/system/evaluation-system.service`:

```ini
[Unit]
Description=Evaluation System
After=network.target

[Service]
Type=simple
User=appuser
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=evaluation /opt/evaluation-system/evaluation-system-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
sudo systemctl daemon-reload
sudo systemctl enable evaluation-system
sudo systemctl start evaluation-system
sudo systemctl status evaluation-system
```

---

## 3. 前端部署

### 3.1 构建前端

```bash
cd front-project-public

# 安装依赖
npm install

# 构建生产版本
npm run build:prod

# 构建结果在 dist/ 目录
```

### 3.2 配置环境

**.env.production**

```bash
# API 基础路径
VUE_APP_BASE_API = 'http://api.example.com'

# 应用标题
VUE_APP_TITLE = '评价指标体系'

# 是否启用 Mock
VUE_APP_MOCK = false
```

---

## 4. 数据库部署

### 4.1 初始化数据库

```bash
mysql -u root -p < scripts/db/init.sql
```

### 4.2 数据库优化

**创建索引**

```sql
-- 为常用查询添加索引
CREATE INDEX idx_indicator_data_system_period ON indicator_data(system_id, period);
CREATE INDEX idx_calculation_result_system_period ON calculation_result(system_id, period);
CREATE INDEX idx_indicator_dimension ON indicator(dimension);
```

---

## 5. Nginx 配置

### 5.1 基础配置

创建 `/etc/nginx/conf.d/evaluation.conf`:

```nginx
upstream backend {
    server 127.0.0.1:8080;
}

server {
    listen 80;
    server_name evaluation.example.com;
    
    # 前端静态资源
    location / {
        root /opt/evaluation-system/frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }
    
    # API 代理
    location /api/ {
        proxy_pass http://backend/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 超时设置
        proxy_connect_timeout 30s;
        proxy_send_timeout 30s;
        proxy_read_timeout 30s;
    }
    
    # Actuator 端点（内部访问）
    location /actuator/ {
        proxy_pass http://backend/actuator/;
        
        # 限制 IP 访问
        allow 10.0.0.0/8;
        allow 172.16.0.0/12;
        allow 192.168.0.0/16;
        deny all;
        
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
    
    # 日志
    access_log /var/log/nginx/evaluation-access.log;
    error_log /var/log/nginx/evaluation-error.log;
}
```

### 5.2 启动 Nginx

```bash
sudo nginx -t
sudo systemctl reload nginx
```

---

## 6. 生产环境配置

### 6.1 JVM 参数优化

```bash
java -jar \
  -Xms2g -Xmx2g \
  -XX:+UseG1GC \
  -XX:+UseStringDeduplication \
  -XX:+ParallelRefProcEnabled \
  -XX:MaxGCPauseMillis=200 \
  -XX:+UnlockExperimentalVMOptions \
  -XX:+DisableExplicitGC \
  -Dspring.profiles.active=prod \
  evaluation-system-1.0.0.jar
```

### 6.2 应用配置

**application-prod.yml**

```yaml
# 生产环境配置
spring:
  datasource:
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

# 日志配置
logging:
  level:
    citic.famc.evaluation: INFO
    org.springframework.web: WARN
    org.hibernate: ERROR
  file:
    path: /var/log/evaluation-system
    name: /var/log/evaluation-system/application.log

# Actuator 安全配置
management:
  endpoint:
    health:
      show-details: when-authorized
  security:
    enabled: true
```

---

## 7. 启动与验证

### 7.1 启动顺序

1. 启动 MySQL
2. 启动 Redis（如使用）
3. 启动后端服务
4. 启动 Nginx

### 7.2 健康检查

```bash
# 检查后端健康状态
curl http://localhost:8080/actuator/health

# 期望响应
{"status":"UP"}
```

### 7.3 功能验证

1. **访问系统**
   - 打开浏览器访问: `http://evaluation.example.com`
   - 应能看到登录页面

2. **API 测试**
   ```bash
   curl http://evaluation.example.com/api/systems/list?page=1&size=10 \
     -H "Authorization: Bearer your-token"
   ```

3. **数据库连接**
   ```bash
   # 检查数据表是否创建
   mysql -u your-user -p -e "USE evaluation_system; SHOW TABLES;"
   ```

---

## 8. 监控与运维

### 8.1 日志监控

**查看应用日志**

```bash
# 实时查看
tail -f /var/log/evaluation-system/application.log

# 按级别查看
grep ERROR /var/log/evaluation-system/application.log
```

**日志轮转**

使用 `logrotate` 配置日志轮转：

创建 `/etc/logrotate.d/evaluation-system`:

```bash
/var/log/evaluation-system/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 644 appuser appuser
    postrotate
        systemctl kill -s USR1 evaluation-system.service
    endscript
}
```

### 8.2 Prometheus 监控

**配置 Prometheus**

在 `prometheus.yml` 中添加：

```yaml
scrape_configs:
  - job_name: 'evaluation-system'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/actuator/prometheus'
    scrape_interval: 15s
```

**监控指标**

关键指标：
- `evaluation_systems_total` - 系统总数
- `evaluation_indicators_total` - 指标总数
- `evaluation_calculations_duration_seconds` - 计算耗时
- `http_server_requests_seconds` - HTTP请求耗时

### 8.3 告警规则

**示例告警**

```yaml
# Prometheus 告警规则
groups:
  - name: evaluation-alerts
    rules:
      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.1
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High error rate detected"
          
      - alert: SlowCalculations
        expr: histogram_quantile(0.95, evaluation_calculations_duration_seconds_bucket) > 5
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "Calculation performance degraded"
```

---

## 🔧 运维操作

### 服务重启

```bash
# 优雅重启
sudo systemctl restart evaluation-system

# 查看状态
sudo systemctl status evaluation-system
```

### 备份与恢复

**数据库备份**

```bash
# 备份
mysqldump -u your-user -p evaluation_system > backup_$(date +%Y%m%d).sql

# 恢复
mysql -u your-user -p evaluation_system < backup_file.sql
```

**配置文件备份**

```bash
# 备份配置
tar czf evaluation-config-$(date +%Y%m%d).tar.gz \
  /opt/evaluation-system/*.yml \
  /etc/nginx/conf.d/evaluation.conf
```

---

## 📞 故障排查

### 常见问题

1. **端口被占用**
   ```bash
   # 查看占用端口的进程
   sudo lsof -i :8080
   
   # 终止进程
   sudo kill -9 <pid>
   ```

2. **数据库连接失败**
   - 检查 MySQL 服务状态
   - 验证连接字符串和密码
   - 检查防火墙设置

3. **前端无法访问 API**
   - 检查 Nginx 配置
   - 验证后端服务状态
   - 检查跨域配置

### 日志分析

```bash
# 查看最近100条错误日志
tail -n 100 /var/log/evaluation-system/application.log | grep ERROR

# 查看特定时间的日志
sed -n '/2026-03-18 14:00:00/,/2026-03-18 15:00:00/p' \
  /var/log/evaluation-system/application.log
```

---

**文档维护**: 技术运维团队  
**最后更新**: 2026-03-18  
**版本**: 1.0.0
