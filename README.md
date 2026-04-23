# 装修预约微信小程序 - 规格说明书

## 1. 项目概述

### 1.1 项目名称
装修预约系统 (DecorationAppointment)

### 1.2 项目类型
微信小程序 + Spring Boot 后端 + MySQL 数据库

### 1.3 核心功能
集用户信息管理、装修商家资质管理、装修品类管理、预约订单管理、施工节点管理、评价管理、统计管理于一体的装修预约平台

### 1.4 目标用户
- 普通用户（业主）：预约装修服务
- 装修商家：发布服务、接收订单、施工管理
- 管理员：平台管理、审核商家、统计数据分析

---

## 2. 功能模块设计

### 2.1 用户信息管理
- 用户注册/登录（微信授权）
- 用户信息查看与修改
- 角色分配：普通用户、商家、管理员
- 权限控制：
  - 普通用户：预约、下单、评价、查看自己的订单
  - 商家：管理自己的资质、查看接收的订单、施工管理、回复评价
  - 管理员：管理所有用户、审核商家、品类管理、统计查看

### 2.2 装修商家资质管理
- 商家入驻申请
- 资质信息：营业执照、资质证书、从业年限、服务区域
- 资质审核（管理员审核）
- 商家信息展示

### 2.3 装修品类管理
- 装修品类：全包、半包、清包
- 装修类型：水电工程、泥木工程、油漆工程、安装工程
- 品类状态：启用/禁用
- 品类价格区间管理

### 2.4 预约订单管理
- 用户发起预约（选择商家、品类、预约时间）
- 订单状态：待接单、已接单、进行中、已完成、已取消
- 订单详情查看
- 订单取消（用户可取消待接单订单）

### 2.5 施工节点管理
- 施工阶段：开工交底、水电验收、泥木验收、油漆验收、竣工验收
- 节点状态：待施工、施工中、已验收
- 节点图片上传
- 施工备注记录

### 2.6 评价管理
- 用户对订单进行评价（1-5星评分）
- 评价内容：服务态度、施工质量、准时程度
- 商家回复评价
- 评价展示

### 2.7 统计管理
- 订单统计：按时间、按商家、按品类
- 用户统计：注册用户数、活跃用户数
- 商家统计：入驻数量、订单成交量
- 数据可视化图表

---

## 3. 数据库设计（3NF）

### 3.1 实体关系图

```
用户表(user) 1--N 订单表(order) N--1 商家表(merchant)
商家表(merchant) 1--N 资质表(qualification)
品类表(category) 1--N 订单表(order)
订单表(order) 1--N 施工节点表(construction_node)
订单表(order) 1--N 评价表(review)
```

### 3.2 表结构设计

#### 3.2.1 用户表 (user)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| openid | VARCHAR(64) | 微信openid |
| nickname | VARCHAR(100) | 昵称 |
| avatar | VARCHAR(255) | 头像URL |
| phone | VARCHAR(20) | 手机号 |
| role | TINYINT | 角色：1-普通用户 2-商家 3-管理员 |
| status | TINYINT | 状态：1-正常 0-禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 3.2.2 商家资质表 (merchant)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| user_id | BIGINT | 用户ID（外键） |
| merchant_name | VARCHAR(100) | 商家名称 |
| license_no | VARCHAR(50) | 营业执照号 |
| license_img | VARCHAR(255) | 营业执照图片 |
| qualification_imgs | TEXT | 资质证书图片（JSON数组） |
| years | INT | 从业年限 |
| service_area | VARCHAR(200) | 服务区域 |
| description | TEXT | 商家简介 |
| status | TINYINT | 审核状态：0-待审核 1-通过 2-拒绝 |
| reject_reason | VARCHAR(255) | 拒绝原因 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 3.2.3 品类表 (category)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| parent_id | BIGINT | 父级ID |
| category_name | VARCHAR(50) | 品类名称 |
| category_type | TINYINT | 类型：1-装修方式 2-装修工程 |
| sort_order | INT | 排序 |
| status | TINYINT | 状态：1-启用 0-禁用 |
| create_time | DATETIME | 创建时间 |

#### 3.2.4 预约订单表 (appointment_order)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| order_no | VARCHAR(32) | 订单编号 |
| user_id | BIGINT | 用户ID（外键） |
| merchant_id | BIGINT | 商家ID（外键） |
| category_id | BIGINT | 品类ID（外键） |
| house_address | VARCHAR(255) | 房屋地址 |
| house_area | DECIMAL(10,2) | 房屋面积 |
| budget_min | DECIMAL(10,2) | 预算下限 |
| budget_max | DECIMAL(10,2) | 预算上限 |
| appointment_time | DATETIME | 预约时间 |
| remark | VARCHAR(500) | 备注 |
| status | TINYINT | 状态：0-待接单 1-已接单 2-进行中 3-已完成 4-已取消 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 3.2.5 施工节点表 (construction_node)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| order_id | BIGINT | 订单ID（外键） |
| node_name | VARCHAR(50) | 节点名称 |
| node_stage | TINYINT | 阶段：1-开工交底 2-水电验收 3-泥木验收 4-油漆验收 5-竣工验收 |
| status | TINYINT | 状态：0-待施工 1-施工中 2-已验收 |
| images | TEXT | 施工图片（JSON数组） |
| remark | VARCHAR(500) | 备注 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### 3.2.6 评价表 (review)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| order_id | BIGINT | 订单ID（外键） |
| user_id | BIGINT | 用户ID（外键） |
| merchant_id | BIGINT | 商家ID（外键） |
| rating | DECIMAL(2,1) | 评分（1-5） |
| service_score | TINYINT | 服务态度评分 |
| quality_score | TINYINT | 施工质量评分 |
| punctual_score | TINYINT | 准时程度评分 |
| content | TEXT | 评价内容 |
| reply | VARCHAR(500) | 商家回复 |
| reply_time | DATETIME | 回复时间 |
| create_time | DATETIME | 创建时间 |

#### 3.2.7 系统配置表 (sys_config)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| config_key | VARCHAR(50) | 配置键 |
| config_value | VARCHAR(255) | 配置值 |
| create_time | DATETIME | 创建时间 |

---

## 4. 技术架构

### 4.1 后端技术栈
- Java 17
- Spring Boot 3.x
- MyBatis Plus
- MySQL 8.0
- Redis（缓存优化查询性能）
- Maven

### 4.2 前端技术栈
- 微信小程序原生开发
- Vant Weapp（UI组件库）

### 4.3 项目结构
```
decoration-appointment/
├── backend/                    # Spring Boot后端
│   ├── src/main/java/
│   │   └── com/decoration/
│   │       ├── controller/      # 控制器（每个模块独立一个）
│   │       ├── service/         # 服务层
│   │       ├── mapper/          # 数据访问层
│   │       ├── entity/          # 实体类
│   │       ├── dto/             # 数据传输对象
│   │       ├── common/         # 公共类
│   │       └── config/         # 配置类
│   └── resources/
│       └── mapper/              # MyBatis映射文件
├── wechat-mini/                 # 微信小程序前端
│   ├── pages/                   # 页面（每个模块独立一个目录）
│   ├── components/              # 组件
│   ├── utils/                   # 工具类
│   └── api/                     # API接口
└── database/                    # 数据库脚本
    └── init.sql
```

---

## 5. 接口设计

### 5.1 用户管理接口
- POST /api/user/login - 微信登录
- GET /api/user/info - 获取用户信息
- PUT /api/user/info - 更新用户信息

### 5.2 商家资质接口
- POST /api/merchant/apply - 商家入驻申请
- GET /api/merchant/list - 商家列表
- GET /api/merchant/{id} - 商家详情
- PUT /api/merchant/audit - 审核商家（管理员）
- GET /api/merchant/my - 我的商家信息

### 5.3 品类管理接口
- GET /api/category/list - 品类列表
- POST /api/category - 添加品类（管理员）
- PUT /api/category/{id} - 修改品类（管理员）
- DELETE /api/category/{id} - 删除品类（管理员）

### 5.4 订单管理接口
- POST /api/order/create - 创建订单
- GET /api/order/list - 订单列表
- GET /api/order/{id} - 订单详情
- PUT /api/order/{id}/accept - 接单（商家）
- PUT /api/order/{id}/status - 更新订单状态
- PUT /api/order/{id}/cancel - 取消订单

### 5.5 施工节点接口
- POST /api/node - 添加施工节点
- GET /api/node/list/{orderId} - 订单施工节点列表
- PUT /api/node/{id} - 更新施工节点
- PUT /api/node/{id}/complete - 验收节点

### 5.6 评价接口
- POST /api/review - 提交评价
- GET /api/review/list/{merchantId} - 商家评价列表
- PUT /api/review/{id}/reply - 商家回复

### 5.7 统计接口
- GET /api/stats/overview - 概览统计
- GET /api/stats/order - 订单统计
- GET /api/stats/user - 用户统计
- GET /api/stats/merchant - 商家统计

---

## 6. 性能要求

- 信息查询与统计响应时间不超过1秒
- 使用Redis缓存热点数据
- 合理使用索引优化查询
- 分页查询限制单页数量

---

## 7. 安全要求

- 微信登录验证openid
- 接口权限校验
- 敏感数据脱敏
- SQL注入防护
- XSS防护
