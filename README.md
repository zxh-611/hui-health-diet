# 个性化健康饮食系统（DietCare）

![CI](https://github.com/zxh-611/hui-health-diet/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.5-42b883)
![License](https://img.shields.io/badge/License-MIT-yellow)

基于 **Spring Boot 3.2 + MyBatis-Plus + MySQL 8 + Vue 3 + Vite + Element Plus** 的前后端分离课程大作业。
系统按用户的身体数据计算每日目标热量与三大营养素，据此推荐食谱、一键生成饮食计划，并记录每日摄入、统计趋势。

## 一、功能概览

| 模块 | 说明 |
| --- | --- |
| 登录注册 | BCrypt 加密存储密码，JWT 无状态鉴权，登录后按角色区分菜单 |
| 健康档案 | 身高体重年龄性别活动量目标过敏史，自动算 BMI / 基础代谢 / 目标热量 |
| 食材库 | 食材营养成分（每 100g）增删改查、按名称与类别检索 |
| 食谱库 | 食谱主表 + 食材清单（多对多）+ 标签（多对多），营养值由食材用量自动汇总 |
| 饮食记录 | 选食谱按份数自动折算营养，也支持手填；按餐次与全天汇总 |
| 饮食计划 | 按目标热量把每天拆成 3:4:3 三餐预算，自动挑选食谱生成 1~14 天计划，支持打卡 |
| 数据看板 | 今日摄入、目标完成度、近七天热量柱状图、BMI |
| 用户管理 | 管理员查看用户、启停用、重置密码、调整角色 |


## 界面预览

| 数据看板 | 食谱库 |
| :---: | :---: |
| ![数据看板](docs/images/界面-dashboard.png) | ![食谱库](docs/images/界面-recipes.png) |

| 饮食计划 | 打卡记录 |
| :---: | :---: |
| ![饮食计划](docs/images/界面-plans.png) | ![打卡记录](docs/images/界面-records.png) |

更多界面见 `docs/images/`（个人档案、食材库、食谱详情、计划详情、后台管理，共 9 张运行截图）。

## 文档索引

| 文档 | 内容 |
| --- | --- |
| [数据库设计](docs/数据库设计.md) | 11 张表结构、1:1 / 1:N / M:N 关系说明 |
| [接口文档](docs/接口文档.md) | 全部 REST 接口、请求响应示例 |
| [AI 使用记录](docs/AI使用记录.md) | 开发过程中 AI 辅助的环节与人工校验 |
| [报告提纲](docs/报告提纲.md) | 课程报告的结构与要点 |
| [ER 图](docs/images/er-diagram.png) / [架构图](docs/images/architecture.png) | 数据模型与系统分层 |

## 二、目录结构

```
health-diet/
├── backend/                     Spring Boot 3 后端
│   ├── pom.xml
│   └── src/main/java/com/campus/health/
│       ├── common/              统一响应 Result、分页、异常处理
│       ├── config/              MyBatis-Plus 分页、CORS 与拦截器注册
│       ├── security/            JWT 工具、登录上下文、鉴权拦截器
│       ├── entity/              11 个实体（对应 11 张表）
│       ├── mapper/              MyBatis-Plus Mapper
│       ├── dto/                 请求与响应对象
│       ├── service/             业务逻辑（用户、档案、食材、食谱、记录、计划）
│       └── controller/          REST 接口
├── frontend/                    Vue 3 + Vite 前端
│   └── src/{api,layout,router,views}
├── sql/
│   ├── schema.sql               建库建表（含外键与索引）
│   └── data.sql                 初始化数据（账号、食材、食谱、标签、示例记录）
└── docs/                        数据库设计、接口文档、AI 使用记录、报告提纲
```

## 三、启动步骤

1. **建库导数据**（MySQL 8）
   - 省事做法：在项目根目录运行 `powershell -ExecutionPolicy Bypass -File .\sql\导入数据库.ps1`，按提示输入 MySQL 账号密码即可。
   - 手动做法：
   ```sql
   source sql/schema.sql;
   source sql/data.sql;
   ```
2. **改数据库账号**：`backend/src/main/resources/application.yml` 里的 `username/password`，或设置环境变量 `DB_USER`、`DB_PASSWORD`。
   最省事的做法：直接运行项目根目录的 `powershell -ExecutionPolicy Bypass -File .\启动后端.ps1`，按提示输入 MySQL 密码即可（密码只放环境变量，不写进代码，方便提交）。
3. **启动后端**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   端口 8080，接口前缀 `/api`。
4. **启动前端**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   访问 http://localhost:5173，Vite 已把 `/api` 代理到 8080。

> 已在本机验证：后端 `mvn -DskipTests package` 成功产出 `backend/target/health-diet-1.0.0.jar`（28 MB），前端 `npm run build` 成功产出 `frontend/dist`。也可以直接 `java -jar backend\target\health-diet-1.0.0.jar` 启动后端。

## 四、演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin | admin123 | 管理员 |
| user1 | 123456 | 普通用户 |
| user2 | 123456 | 普通用户 |

## 五、关键设计说明（答辩会被问）

- **为什么用 JWT 而不是 Session**：前后端分离部署，服务端无状态更易扩展；代价是注销无法即时失效，需要靠短过期时间或黑名单补偿。
- **1:1 关系怎么保证**：`user_profile.user_id` 建唯一索引，注册时同步建空档案，业务层不产生第二条。
- **多对多如何落地**：`recipe_ingredient`、`recipe_tag` 两张中间表，都加了 `(recipe_id, x_id)` 联合唯一索引防重复。
- **营养值怎么算**：食谱营养 = Σ(食材每 100g 营养 × 用量/100)；记录营养 = 食谱营养 × 份数。
- **目标热量怎么定**：Mifflin-St Jeor 算基础代谢，乘活动系数（1.2/1.375/1.55/1.725），再按减脂 -400、增肌 +300 调整；蛋白质/脂肪/碳水按 25%/25%/50% 分配。
- **计划怎么生成**：当天热量按早 30%、午 40%、晚 30% 拆预算，在同餐次食谱里筛热量不超过预算 1.2 倍的，从最接近预算的 3 个里随机取一个，避免每天完全重复。

## 六、常见问题

- **跨域报错**：后端 `WebConfig` 已开 CORS；若仍报错，确认前端走的是 Vite 代理而不是直连 8080。
- **401 一直跳登录**：token 过期（默认 24 小时），重新登录即可。
- **时间显示差 8 小时**：确认 `application.yml` 的 `serverTimezone=Asia/Shanghai` 与 `jackson.time-zone`。
- **中文乱码**：数据库、表、连接串都应是 `utf8mb4`。

## 七、许可证

本项目采用 [MIT](LICENSE) 许可证。
