# Food 推荐服务（P3）

独立 FastAPI 服务，放在后端仓库的 `recommender/` 子目录，与 Java 主服务解耦。

## 算法流水线

```
多路召回(content/UserCF/hot) → 粗排(行为加权×时间衰减) → 精排(热度压缩+新菜谱保底) → 重排(过敏原硬过滤+同作者多样性)
```

- **跟做信号权重最高**：collect=5、coin=4，高于 like=2、click=1（对齐菜谱领域"跟做"最强的行业结论）
- **时间衰减**：半衰期 14 天，陈旧行为影响指数衰减
- **新菜谱保底**：7 天内新菜谱 ×1.35，防马太效应
- **过敏原硬过滤**：`ALLERGENS=花生,虾` 环境变量，命中直接剔除
- **多样性**：同一作者最多 3 篇进入结果

## 本地运行

```bash
cd recommender
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

## 接口

- `GET /health` — 数据源健康状态
- `GET /api/recommend?userId=1&size=10` — 个性化推荐
- `GET /api/recommend/hot?size=10` — 热门兜底

## 测试

```bash
pytest -q tests
```

测试为纯函数单测，不依赖 MySQL/Redis。

## 配置（环境变量）

| 变量 | 默认 | 说明 |
|---|---|---|
| `DB_URL` | `mysql+pymysql://root:123456@localhost:3306/food` | MySQL 只读连接 |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | 行为 ZSet |
| `ALLERGENS` | 空 | 逗号分隔的过敏原，硬过滤 |
| `RECALL_SIZE` | 200 | 召回候选上限 |
| `HALF_LIFE_DAYS` | 14 | 行为半衰期 |
| `FRESH_DAYS` / `FRESH_BOOST` | 7 / 1.35 | 新菜谱保底 |
| `MAX_PER_AUTHOR` | 3 | 同作者多样性上限 |
