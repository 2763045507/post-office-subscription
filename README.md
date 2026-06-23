# 邮局报刊杂志订阅管理系统

一个基于 Spring Boot + Vue 3 的计算机辅助信息管理系统，用于管理邮局发行的报刊和杂志的订阅、付款、投递及统计分析。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7 + MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 3 + Vite + Element Plus |
| API规范 | RESTful |

## 系统功能

### 客户服务子系统
- **订阅模块**：订阅者填写订单 → 信息输入 → 收费确认 → 保存到数据库 → 输出订单
- **顾客事务处理**：报刊/杂志信息查询、订阅者订阅情况查询

### 内务管理子系统
- **订单管理**：多条件查询（按出版社/报刊名/订单号/订阅者/年份等）、按出版社汇总统计
- **投递管理**：按季度+地址查询投递列表、导出投递列表
- **报费管理**：收费记录统计核查、收费清单

### 原始数据管理子系统
- **报刊/杂志信息维护**：增删改查
- **报社/杂志社信息维护**：增删改查

## 快速启动

### 1. 数据库初始化
```bash
mysql -u root -p < backend/src/main/resources/sql/init.sql
```

### 2. 启动后端
```bash
cd backend
mvn spring-boot:run
```
后端运行在 `http://localhost:8080`

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```
前端运行在 `http://localhost:5173`

### 4. 访问
打开浏览器访问 `http://localhost:5173`

## 业务规则
- 订单一旦确认，不得取消、退款
- 订阅最短周期为季度（≥90天）
- 订单编号格式：`SUB-YYYYMMDD-XXXXX`
- 创建订阅时自动按季度生成投递记录

## 项目结构
```
post-office-subscription/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/pos/
│   │   ├── config/          # 配置（CORS、MyBatis-Plus分页）
│   │   ├── common/          # 统一响应、异常处理
│   │   ├── entity/          # 7个数据实体
│   │   ├── dto/             # 请求体
│   │   ├── vo/              # 视图对象
│   │   ├── mapper/          # MyBatis Mapper
│   │   ├── service/         # 业务服务
│   │   └── controller/      # REST控制器
│   │       ├── customer/    # 客户服务子系统
│   │       ├── internal/    # 内务管理子系统
│   │       └── data/        # 原始数据管理子系统
│   └── src/main/resources/
│       ├── application.yml
│       └── sql/init.sql     # 建表+初始数据
│
└── frontend/                # Vue 3 前端
    └── src/
        ├── api/             # Axios接口封装
        ├── router/          # 路由配置
        └── views/           # 页面组件
            ├── subscription/  # 订阅模块
            ├── customer/      # 顾客事务处理
            ├── order/         # 订单管理+汇总
            ├── delivery/      # 投递管理
            ├── fee/           # 报费管理
            ├── publication/   # 报刊杂志维护
            └── publisher/     # 报社杂志社维护
```
