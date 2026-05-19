# 装修预约系统 (Decoration Appointment)

基于微信小程序的装修预约平台，为业主提供便捷的装修服务预约体验。

## 项目简介

本系统采用 Spring Boot 后端 + 微信小程序前端架构，实现用户、商家、管理员三方交互的装修预约服务。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.x
- MyBatis Plus
- MySQL 8.0
- Redis

### 前端
- 微信小程序原生开发
- Vant Weapp UI组件库

## 功能模块

- 用户管理：注册登录、角色分配
- 商家管理：入驻申请、资质审核
- 品类管理：装修方式、工程类型
- 订单管理：预约、接单、施工、验收
- 施工节点：开工交底、水电/泥木/油漆/竣工验收
- 评价系统：评分、商家回复
- 数据统计：订单、用户、商家统计分析

## 项目结构

```
├── backend/                 # Spring Boot后端
│   ├── src/main/java/      # Java源码
│   └── pom.xml
├── wechat-mini/             # 微信小程序前端
│   ├── pages/              # 页面文件
│   ├── components/         # 组件
│   └── utils/              # 工具类
├── database/                # 数据库脚本
│   └── init.sql
├── SPEC.md                  # 规格说明书
└── start.bat                # 启动脚本
```

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis
- 微信开发者工具

### 启动步骤

1. 创建数据库并导入数据
```bash
mysql -u root -p < database/init.sql
```

2. 配置数据库连接
编辑 `backend/src/main/resources/application.yml`

3. 启动后端
```bash
cd backend
mvn spring-boot:run
```

4. 导入小程序并运行
用微信开发者工具打开 `wechat-mini` 目录

## 数据库表

- `user` - 用户表
- `merchant` - 商家资质表
- `category` - 品类表
- `appointment_order` - 预约订单表
- `construction_node` - 施工节点表
- `review` - 评价表
- `address` - 地址簿表
- `sys_config` - 系统配置表

## 接口文档

详见 SPEC.md

## 许可证

MIT