# AI Agent 脚手架累计实现进度

本表回答两个问题：参考项目这一阶段增加了什么，以及学习者自己的仓库是否已经通过“理解、亲手实现、运行验证”真正接管该增量。

## 认领标准

只有同时满足以下条件才标记“已完成”：

1. 已用只读差异盘点该参考阶段的必要新增、修改、删除、配置、资源和测试。
2. 学习者能说明核心数据流，并在 `com.su46proj.ai` 下亲手新增、修改或重写核心 Java 代码。
3. 已有临时复制 Java 代码经过逐文件解释和有意识修改，不能仅因文件存在而认领。POM 块允许复制或保留，但必须解释引入目的、关键标签、模块影响、版本来源和删除后果。
4. 有编译、测试、日志或接口响应等可重复证据。

## 进度表

| 参考阶段 | 默认检查点 | 累计目标 | 当前状态 | 本人实现与证据 | 排期调整 |
|---|---:|---|---|---|---|
| `2-1-init-project` | Day 01 | 六模块工程基线、安全构建 | 已完成 | 六模块职责口述、JDK 17 构建成功、凭证清理与复查 | 无 |
| `2-2-api-test` 模型部分 | Day 02 | POM 依赖、Spring AI/LangChain4j 模型示例、确定性模型测试 | 已完成并推送 | 两套调用链已口述；确定性测试已亲手新增并通过；根 BOM、app 模型依赖及解析流程已理解；学习者已亲手完成 Spring AI 的 GLM-4.7 配置、无密钥保护和真实 `chatModel.call(...)` 联调；LangChain4j 首次 30 秒超时后，显式设为 60 秒、无自动重试并成功通过 `model.chat(...)` 获得 GLM 回答、退出码 0；最新 `mvn -DskipTests package` 六模块 `BUILD SUCCESS`，9.398 秒；提交 `c1f4c69` 已推送至 `origin/agent/day-02` | 将 Tool、MCP、ADK 工作流部分顺延到 Day 03，符合概念依赖 |
| `2-2-api-test` Tool/工作流部分 | Day 03 | Tool、MCP、Runner/Session/Event、Sequential/Parallel/Loop 示例 | 已完成 | Spring AI + 本人百度 MCP + MiMo 工具链已真实运行：SSE → Client → ToolCallbackProvider → ChatModel → AIsearch → 最终回答；Sequential、Parallel、Loop 与 Runner/Session/Content/Event 已学习并有运行证据；项目主线、三道概念题和一道场景题口述通过。LangChain4j MCP 保留为源码结构对照：`langchain4j-mcp` 依赖及真实 Provider 代码已编译，但远程运行失败，按学习者决定列为 C 类后续兼容深度，不计入真实联调 | 从 Day 02 拆出；保留真实 Spring AI 作为本阶段联调证据，避免为框架对照重复消耗模型额度 |
| `2-3` | Day 04 | 配置模型、YAML 和加载验证 | 未开始 | — | 待学习时确认 |
| `2-4`–`2-11` | Day 05–12 | Armory 骨架到 YAML 自动装配闭环 | 未开始 | — | 按节点依赖逐日累加 |
| `2-12`–`2-16` | Day 13–16 | Runner/Workflow、MCP 策略、Plugin、多模态适配 | 未开始 | — | 待学习时确认 |
| `2-17`–`2-18` | Day 17 | Chat Service、Trigger 与 SSE 完整请求流 | 未开始 | — | 必要时拆为同一 Day 的多个批次 |
| `2-19`–`2-20` | Day 18 | UI 对接、Skill 加载与完整项目验收 | 未开始 | — | 必要时拆为同一 Day 的多个批次 |

## 当前准确继续点

`agent/day-02` 已以 `c1f4c69` 推送。Day 03 已完成，当前仍位于 `agent/day-03`，待学习者明确授权提交/推送。下一次从 `2-3-ai-agent-config-table` 开始 Day 04：YAML 配置如何进入配置对象并触发最小自动加载验证。
