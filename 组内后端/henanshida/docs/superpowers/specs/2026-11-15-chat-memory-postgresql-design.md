# AI 会话 PostgreSQL 快照存储设计

## 目标

在现有 Redis 会话记忆之外，将同一份会话消息快照保存到 PostgreSQL。保留现有 LangChain4j 调用方式和 Redis 读取行为，不扩展为逐条消息永久存档。

## 存储模型

新增 `ai_chat_memory` 表，每个 `memory_id` 对应一行：

- `id`：`BIGSERIAL` 主键。
- `memory_id`：会话标识，非空且唯一。
- `messages_json`：`JSONB`，保存 LangChain4j 序列化后的消息数组；与 Redis 一样，仅包含 `MessageWindowChatMemory` 截断后的最近 20 条消息。
- `create_time`：首次保存时间。
- `update_time`：最近一次保存时间。

建表语句加入现有 `src/main/resources/schema.sql`，由项目已有的 Spring SQL 初始化机制执行。

## 组件

- 新增 `AiChatMemory` 实体，沿用项目现有 MyBatis-Flex 和 Lombok 风格。
- 新增 `AiChatMemoryMapper`，提供基于 `memory_id` 的原子 upsert 和删除操作。
- 修改 `RedisChatMemoryStore`，注入 Mapper 并执行 Redis/PostgreSQL 双写。

## 数据流

### 保存或更新

1. 将当前消息窗口序列化为 JSON。
2. 按现有逻辑写入 Redis。
3. Redis 写入成功后，使用 PostgreSQL `INSERT ... ON CONFLICT (memory_id) DO UPDATE` 新增或覆盖对应快照。
4. 更新时保留 `create_time`，刷新 `messages_json` 和 `update_time`。

### 读取

`getMessages()` 继续只从 Redis 读取，不增加 PostgreSQL 回源，避免改变现有会话恢复语义。

### 删除

`deleteMessages()` 删除 Redis key，并删除相同 `memory_id` 的 PostgreSQL 快照。数据库删除失败只记录错误，不影响 Redis 删除结果。

## 错误处理

Redis 仍是会话记忆主存储。PostgreSQL 写入或删除失败时记录包含 `memory_id` 的错误日志，不向上抛出异常，避免数据库故障中断正常聊天。Redis 自身失败仍按现有行为向上抛出，此时不继续写 PostgreSQL。

该方案不提供 Redis 与 PostgreSQL 的分布式事务；数据库异常可能造成短暂双写不一致，错误日志用于发现和处理该情况。

## 测试

使用 Mockito 单元测试验证：

- 更新会话时，Redis 与 PostgreSQL 收到相同 `memory_id` 和消息 JSON。
- 重复更新通过 Mapper 的 upsert 语义覆盖快照。
- 删除会话时，两种存储均按 `memory_id` 删除。
- 数据库保存或删除失败不会阻断 Redis 操作。
- Redis 保存失败时不调用数据库保存。

最后执行相关单元测试及 Maven 编译，验证代码和现有项目兼容。
