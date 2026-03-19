# 后端服务快速启动指南

## 前置条件检查

确保已安装以下软件：
- ✅ JDK 17+
- ✅ Maven 3.6+
- ✅ MySQL 8.0+
- ✅ Git

## 第一步：初始化数据库

```bash
# 连接MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/demo1/scripts/init_db.sql

# 验证数据库创建
SHOW DATABASES;
USE evaluation_system;
SHOW TABLES;
```

## 第二步：配置数据库连接

编辑 `evaluation-system/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/evaluation_system?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password  # 修改为你的密码
```

## 第三步：编译项目

```bash
cd evaluation-system

# 清理并编译
mvn clean install

# 跳过测试（如果需要）
mvn clean install -DskipTests
```

## 第四步：启动应用

```bash
# 方式1: 使用Maven
mvn spring-boot:run

# 方式2: 使用JAR
java -jar target/evaluation-system-1.0.0.jar
```

## 第五步：验证启动

应用启动成功后，访问以下URL验证：

### 1. 健康检查
```bash
curl http://localhost:8080/api/mgmt/health
```

预期输出：
```json
{
  "status": "UP"
}
```

### 2. 获取指标列表
```bash
curl http://localhost:8080/api/indicators?page=1&size=5
```

预期输出应包含31个指标中的前5个。

### 3. 访问Swagger文档
浏览器打开：
```
http://localhost:8080/api/swagger-ui.html
```

## 第六步：运行完整测试

```bash
cd ../scripts

# 赋予执行权限
chmod +x test_api.sh

# 运行测试
./test_api.sh
```

## 常见问题

### Q1: 数据库连接失败
```
检查MySQL是否启动
检查数据库密码是否正确
检查3306端口是否开放
```

### Q2: Flyway迁移失败
```
检查数据库是否已创建
检查数据库字符集是否为utf8mb4
查看logs/evaluation-system.log获取详细错误
```

### Q3: 端口被占用
```
修改application.yml中的server.port
或者停止占用8080端口的进程
```

### Q4: JDK版本不兼容
```bash
# 检查JDK版本
java -version

# 应该显示: 17.x.x
```

## 日志查看

```bash
# 实时查看日志
tail -f evaluation-system/logs/evaluation-system.log

# 查看错误日志
grep ERROR evaluation-system/logs/evaluation-system.log
```

## 停止应用

```bash
# 如果使用Maven启动
Ctrl + C

# 如果使用JAR启动
# 找到进程ID
ps aux | grep evaluation-system

# 停止进程
kill <pid>
```

## 下一步

后端启动成功后，可以：
1. 使用Swagger文档测试API
2. 查看API设计文档: doc/api_design.md
3. 查看开发指南: evaluation-system/DEVELOPER_GUIDE.md
4. 准备前端开发环境

## 联系与支持

如有问题，请检查：
1. 日志文件: logs/evaluation-system.log
2. Swagger文档: http://localhost:8080/api/swagger-ui.html
3. 完整文档: evaluation-system/README.md
