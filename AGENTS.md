# AGENTS.md — Food-Server 后端项目协作规范

本文件供 AI 编码助手与开发者共同遵守。修改代码前请先阅读本文件。

## 项目概览

- **项目**：美食菜谱社区后端服务
- **技术栈**：Spring Boot 2.1.4 + Java 8 + Maven
- **服务端口**：8081，上下文路径 `/food`
- **基础包**：`com.weiyun.food`
- **核心依赖**：MyBatis-Plus 3.3.1、MySQL、Redis、Elasticsearch、Kafka、Canal、Hadoop MapReduce、阿里云 OSS、Swagger2

## 目录结构

```
src/main/java/com/weiyun/food/
├── controller/    REST 接口（user/post/action/like/follow/attention/comment/search/oss/live）
├── service/       业务接口与 impl 实现
├── mapper/        MyBatis-Plus Mapper 与 XML
├── pojo/          Post/User/Measure/Comment 等实体、Vo、RespBean
├── config/        Cookie ticket 鉴权、拦截器、CORS、Swagger、Redis、ES
├── recommend/     ItemCF 协同过滤（6 步 MapReduce → Redis ZSet）
└── hadoop/        用户行为 Writable 实体
src/main/resources/application.yml   配置（密钥用环境变量占位符）
http/                                 接口调试请求样本
```

## 构建与运行命令

```bash
./mvnw clean package          # 构建
./mvnw spring-boot:run        # 运行
./mvnw test                   # 测试
```

运行前需本地启动 MySQL（3306）、Redis（6379）；Elasticsearch/Kafka 按功能需要启动。

## Git 规范（强制，禁止混乱）

- **分支**：只保留 `main` 分支，禁止创建或使用 `master`
- **remote**：只保留两个，名称固定：
  - `gitee` → `https://gitee.com/Wallfacer-Wan/Food-Server.git`
  - `github` → `https://github.com/Wallfacer-Wan/Food-Server.git`
- **推送**：双平台同步推送
  ```bash
  git push gitee main
  git push github main
  ```
- **GitHub 推送注意**：本机代理会拦截 github.com（CONNECT 502），推送需直连：
  ```bash
  https_proxy= HTTPS_PROXY= http_proxy= HTTP_PROXY= git -c http.proxy= push github main
  ```
- 提交信息使用中文，格式 `类型: 简述`（如 `feat: 新增评论接口`、`security: 密钥改为占位符`）

## 密钥与安全规范（强制）

- **禁止在代码或配置中提交任何明文密钥**
- `application.yml` 中所有敏感值必须用环境变量占位符：
  ```yaml
  username: ${DB_USERNAME:root}
  password: ${DB_PASSWORD:123456}
  accessKeyId: ${ALIYUN_ACCESS_KEY_ID:}
  accessKeySecret: ${ALIYUN_ACCESS_KEY_SECRET:}
  ```
- GitHub 开启了 Secret Scanning，推送含明文密钥的历史会被拒绝；历史中一旦混入密钥必须用 `git filter-branch` 清除后再强推
- Hadoop MapReduce 产物 `recommend/data/output1-6/` 已加入 `.gitignore`，禁止纳入版本控制

## 已知设计要点

- **鉴权**：注册 MD5 加盐 → 登录下发 ticket Cookie → 拦截器从 Redis 恢复用户 → `@LoginRequired` 控制访问
- **用户行为**：点赞/收藏/关注/点击走 `ActionServiceImpl`，Redis ZSet 双向索引，事务保证一致性
- **推荐**：`recommend:{userId}:1` ZSet 存 ItemCF 结果；排行榜按行为权重实时算分
- **搜索**：ES 全文搜索与前缀建议接口在 SearchController
- **定时任务**：`ScheduledServiceImpl` 的 `@Scheduled(fixedDelay = 5000)` 是调试残留，生产需调大

## 协作约定

- 修改接口后同步更新 `http/` 下的调试请求样本
- 新增配置项必须使用环境变量占位符，不得写死明文
- 提交前确认工作区干净、无密钥、无 MR 产物
