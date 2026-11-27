# Food-Server — 美食菜谱社区后端

基于 Spring Boot 的美食菜谱社区 REST 服务，为 [Food-Client](../Food-Client) Android 客户端提供接口。包含用户鉴权、菜谱发布、点赞关注评论、直播、全文搜索与 ItemCF 协同过滤推荐。

## 技术栈

| 类别 | 技术 |
|---|---|
| 核心框架 | Spring Boot 2.1.4、Spring MVC、Java 8 |
| 持久层 | MyBatis-Plus 3.3.1、MySQL |
| 缓存/消息 | Redis（StringRedisTemplate + Jedis）、Kafka、Canal |
| 搜索 | Elasticsearch |
| 推荐 | Hadoop 3.1.3 MapReduce（ItemCF 协同过滤） |
| 存储 | 阿里云 OSS |
| 其他 | Swagger2、Fastjson、Lombok |

## 快速开始

### 前置条件

- JDK 8、Maven（或用项目自带的 `./mvnw`）
- MySQL 3306、Redis 6379
- Elasticsearch、Kafka 按功能需要启动

### 配置

编辑 `src/main/resources/application.yml`，通过环境变量或占位符提供敏感配置：

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_password
export ALIYUN_ACCESS_KEY_ID=your_key
export ALIYUN_ACCESS_KEY_SECRET=your_secret
```

> 安全约定：禁止在配置文件中提交明文密钥，详见 [AGENTS.md](AGENTS.md)。

### 运行

```bash
./mvnw clean package     # 构建
./mvnw spring-boot:run   # 启动，端口 8081，上下文路径 /food
./mvnw test              # 测试
```

Swagger 文档：启动后访问 `http://localhost:8081/food/swagger-ui.html`（如已启用）。

## 接口概览

所有接口前缀为 `/food`，统一返回 `RespBean`。

| 模块 | 路径 | 主要接口 |
|---|---|---|
| 用户 | `/user` | `POST /register`、`POST /login`、`GET /logout`、`GET profile/{userId}` |
| 菜谱 | `/post` | `POST /postArticle`、`GET /getArticle/{id}`、`GET /recommend/{userId}`、`GET /rank` |
| 行为 | `/action` | `GET /{action}/{entityType}/{entityId}/{entityUserId}`、`GET /status/...`、`GET /user/...` |
| 点赞 | `/like` | `GET /{entityType}/{entityId}/{entityUserId}` |
| 关注 | `/attention`、`/follow` | 关注/取关、粉丝与关注列表 |
| 评论 | `/comment` | `POST /add`、`GET /getPostComment/{id}`、`GET /getMyComment/{userId}` |
| 直播 | `/live` | `POST /createLive`、`POST /deleteLive`、`POST /getLives`、`POST /getPull` |
| 搜索 | `/search` | `GET /post/{keyword}/{current}/{limit}`、`GET /suggest/{...}`、`GET /prefixQuery/{...}` |
| 上传 | `/oss` | `POST /upload`（封面与步骤图片） |

接口调试样本见 [`http/`](http/) 目录。

## 核心设计

- **鉴权链路**：注册 MD5 加盐 → 登录下发 ticket Cookie → 拦截器从 Redis 恢复用户 → `@LoginRequired` 控制访问。客户端用持久 CookieJar 自动携带 ticket。
- **用户行为**：点赞/收藏/关注/点击统一走 `ActionServiceImpl`，Redis ZSet 维护"实体→用户"与"用户→实体"双向索引，事务保证一致性。
- **排行榜**：按行为权重实时算分（点击 1、点赞 2、收藏 3、打赏 4、分享 5）。
- **推荐**：`recommend/` 下 6 步 MapReduce 离线计算 ItemCF 相似度，结果写入 Redis ZSet `recommend:{userId}:1`，接口直接读取。
- **搜索**：ES 全文搜索与前缀建议；Canal → Kafka → ES 的 binlog 自动同步当前处于停用状态（`CanalConsumer` 已注释）。

## 注意事项

- `ScheduledServiceImpl` 中 `@Scheduled(fixedDelay = 5000)` 为调试残留，生产环境应调大。
- Hadoop MapReduce 输出产物 `recommend/data/output1-6/` 已排除版本控制。
- 代码规范与 Git 流程见 [AGENTS.md](AGENTS.md)。

## 远程仓库

- Gitee：https://gitee.com/Wallfacer-Wan/Food-Server
- GitHub：https://github.com/Wallfacer-Wan/Food-Server
