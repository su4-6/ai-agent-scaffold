# Day 03：MCP 与工作流预备知识

## 状态

- 分支：`agent/day-03`
- 状态：已完成，待学习者授权提交/推送
- 参考分支：`origin/2-2-api-test`
- 准确继续点：Day 04 从 `2-3-ai-agent-config-table` 的 YAML 配置与自动加载关系开始。

## 本日目标

1. 巩固已讲解的 Tool、MCP Client、MCP Server 与模型的职责边界，并将其落地为真实代码。
2. 说明 Runner、Session、Content、Event 的最小运行关系。
3. 区分 Sequential、Parallel、Loop 的执行顺序、状态传递与终止条件。
4. 接管参考阶段的两份 Tool/MCP 示例和三份工作流示例：必要代码最终进入学习仓库，但按 A/B/C 分批处理，不把临时复制文件自动算作已学。
5. 不复制参考仓库中的远程 MCP 地址、密钥或超长超时配置；真实百度联调只通过环境变量读取本人的服务配置。
6. 完成 Day 03 的两分钟项目概览阶段门。

## 参考增量清单

| 参考文件 | 作用 | 初始分类 |
|---|---|---|
| `SpringAiToolTest` | 将 MCP 工具回调交给 Spring AI 模型 | 待逐块分类 |
| `LangChain4jToolTest` | 将工具交给 LangChain4j 模型 | 待逐块分类 |
| `SequentialAgentTest` | 子 Agent 按顺序运行、使用上一步状态 | 待逐块分类 |
| `ParallelAgentTest` | 子 Agent 并发执行并汇合结果 | 待逐块分类 |
| `LoopAgentTest` | 按条件循环执行，必须有退出边界 | 待逐块分类 |

## 当前连续组装链路

MCP 概念链路已讲解，不再把基础定义拆开重学。后续在同一份
`SpringAiToolTest` 中累计下列代码；每段都必须先解释该节点在链路中的
输入、输出、上下游和失败边界，再给当前小段源码、运行并由学习者复述。

```text
百度 SSE Transport
→ McpSyncClient
→ initialize() / listTools()
→ SyncMcpToolCallbackProvider
→ ToolCallbacks
→ MiMo OpenAiChatModel
→ 真实工具调用与最终回答
```

第一小段只处理 `sseMcpClient()`：真实连接、初始化并读取工具清单；本段不调用 MiMo。
第二段把同一 Client 接到 `SyncMcpToolCallbackProvider`。
第三段再把 ToolCallbacks 挂到已学过的 MiMo ChatModel；最后才进行一次经授权的真实工具调用。

## 本日完成与证据

| 项目 | 分类 | 结果与证据 |
|---|---|---|
| `SpringAiToolTest` 百度 MCP 接入 | A | 学习者完成环境变量读取、SSE Transport、`McpSyncClient` 初始化/工具列表、`SyncMcpToolCallbackProvider`、MiMo `ChatModel` 工具挂载与真实提问。控制台先显示 `MCP已初始化true`、`AIsearch` 与 Spring AI 登记工具，再输出 MiMo 基于搜索结果生成的最终回答；退出码 0。 |
| MiMo 工具调用兼容层 | A | 因当前 Spring AI 版本不能完整回传 MiMo thinking 多轮字段，在发送 MiMo 请求前加入 `thinking.disabled`；真实工具调用已成功完成。 |
| 超时与无自动重试 | B | 百度 SSE 连接 10 秒、MCP 请求 60 秒、MiMo 单次 HTTP 响应 60 秒；Spring AI 使用 `maxAttempts(1)`，避免失败后的自动模型重发。 |
| Sequential / Parallel / Loop 工作流 | A | 已分别完成代码生成→审查→重构的顺序状态传递、并行分支汇合、循环状态覆盖与最大次数退出的源码学习和控制台运行。并行示例结构为并发，但当前 MiMo 适配器仍为阻塞调用，不能把结构并行表述为模型请求必然并行。 |
| Runner / Session / Content / Event | A | 已追踪 `Runner → Session → Agent/Workflow → Event`，并运行 `events.blockingForEach` 仅输出 `finalResponse()` 的最终内容。 |
| `LangChain4jToolTest` | C | 已对照 `2-2` 参考文件的 `model → AiServices → sseMcpClient → assistant.chat` 结构。参考 `.tools(sseMcpClient())` 不是当前 LangChain4j 官方 MCP Provider 路径；学习仓库已引入 `langchain4j-mcp` 并编译通过，但真实运行在 `assistant.chat(...)` 内失败。按学习者决定，不为该对照示例继续消耗远程模型额度；不把它计为真实 MCP 联调证据。 |

## 关键链路复述

```text
用户问题
→ ChatModel
→ ToolCallback 第一次：把 AIsearch 的说明交给 MiMo
→ MiMo 第一次：决定调用 AIsearch
→ ToolCallback 第二次：经 McpSyncClient 调百度 MCP
→ 百度 AIsearch 真正搜索一次
→ MiMo 第二次：根据结果形成最终回答
```

一句话：MiMo 决定用什么工具；`ToolCallback` 先提供工具说明、后提供执行入口；MCP Server 真正执行搜索；失败时由超时与无自动重试边界终止。

## 已完成证据与待收尾项

- 已覆盖：MCP 概念、Spring AI 真实工具链、三种工作流和运行对象关系，均有学习者运行证据。
- LangChain4j MCP 的“真实运行”属于当前版本适配深度，已明确分类为 C，不阻塞本日主线；后续如需恢复，先以脱敏根因输出定位，不直接重复付费调用。
- 学习者完成项目主线口述：“帮助快速搭建智能体，跑通了 MCP 和三种工作流，后面还要学 YAML 等配置化能力。”已纠正为可用于面试的边界：已真实验证 Spring AI + MiMo + 百度 MCP 与三种工作流；YAML 配置化装配和 HTTP/SSE 仍是后续目标。
- Day 03 的三道概念题与一道场景题均完成：模型决定/MCP Server 执行；三种工作流差异；Loop 退出边界；Session 保存上下文与中间状态；模型超时、不重试与 Loop 限制分别控制单次请求和流程成本。
- 下一次进入 Day 04 前，不重复 Day 03 的基础 MCP 概念。

## 教学输入规则

| 分类 | 当前 Day 的处理 |
|---|---|
| A | 新的 Client、Provider、工具挂载和真实调用关系由学习者手敲并解释。 |
| B | 已学过的 MiMo Builder、import、超时和异常样板可复制，代码中标注 `// B：可直接复制`。 |
| A 替换点 | 模板标注 `// A：这里替换为当前节点内容`；同时给出准确填写内容和用途。 |
| C | 第三方库内部或重复背景只定位说明，不要求敲。 |

同一种样板第三次出现起默认归为 B；只要求学习者修改本次新增职责。

## 安全边界

- 参考代码中的远程 MCP 凭证仅说明“客户端要连接服务端”，不得复制到学习仓库、文档、日志或聊天。学习者自己的百度服务配置仅可存于本机环境变量。
- 任何远程 MCP 联调需单独说明发送的数据、费用、权限、超时和失败行为，并获得学习者授权。
- 每个循环都必须有明确最大次数或停止条件；不以无限循环作为演示。
- 后续新的真实模型联调统一使用 MiMo，并通过 `MIMO_API_KEY` 提供凭证；Day 02 的 GLM 运行证据保留为历史学习证据，不回写或混同。

## 安全处理记录

- Day 03 初始化时发现两份临时 Tool 示例和一份 Sequential 示例含远程 MCP 凭证；已整体替换为不连接远程服务的安全入口。
- 该移除不计作学习实现。学习者需撤销旧 MCP 凭证；后续按真实百度 MCP 的环境变量方案重新实现并验证。
