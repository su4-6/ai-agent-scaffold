# AI Agent 脚手架架构主线图

本图用于学习和面试表达，不把参考仓库最终能力误记成个人已实现。每一项均标记为“参考设计”“本人已验证”或“待学习”。

## 这个项目解决什么问题

它要解决的是：当系统有多个 Agent、不同模型、不同工作流和不同 MCP 接入方式时，不希望每增加一个 Agent 都重新手写一套 Java 装配和执行代码。项目把 Agent 的描述放到 YAML，再通过 Armory 装配为可运行的 Runner，最后通过 HTTP/SSE 提供对话能力。

## 主线一：启动装配（参考最终设计）

```text
agent/*.yml
  → AiAgentAutoConfigProperties
  → AiAgentAutoConfig（应用启动完成时触发）
  → IArmoryService / DefaultArmoryFactory
  → AiApiNode → ChatModelNode → AgentNode → WorkflowNode → RunnerNode
  → AgentId 对应的 Runner 注册表
```

作用：把“配置里的 Agent 描述”变成“程序里可执行的 Runner”。

当前证据：Day 02 已用 Spring AI 和 LangChain4j 完成 GLM-4.7 的真实调用。Day 03 又以 Spring AI + MiMo + 百度 MCP 跑通工具链：模型决定调用 AIsearch，`ToolCallback` 经 `McpSyncClient` 让 MCP Server 执行搜索，结果回到模型形成最终回答。当前均为阻塞式完整返回：调用方等待整个回答完成，控制台才显示文本；YAML、Armory 和 Runner 仍是待学习的参考设计。

## 主线二：一次对话请求（参考最终设计）

```text
ChatRequestDTO
  → AgentServiceController
  → IChatService / ChatService
  → 按 agentId 取 Runner，按 userId 创建或复用 Session
  → Content → runner.runAsync(...)
  → Event
  → 普通 List<String> 或 SSE 流返回
```

作用：让外部调用者不需要知道 Agent、模型或工作流的内部细节，只提供“谁在问哪个 Agent、问什么”。

当前证据：待 Day 17 完成；目前仅作为参考仓库的最终数据流阅读地图。

## 模块职责

| 模块 | 负责什么 | 在两条主线中的位置 |
|---|---|---|
| `api` | DTO 和对外接口契约 | 请求入口的参数/返回约定 |
| `trigger` | Controller、HTTP 与 SSE | 接收外部请求、把结果返回给调用方 |
| `domain` | Agent 装配规则、聊天业务、工作流 | 两条主线的核心协作层 |
| `infrastructure` | 外部技术接入 | 后续数据库、外部服务等适配位置 |
| `types` | 通用响应、异常、常量 | 各层共同使用的基础定义 |
| `app` | Spring Boot 启动与配置 | 启动装配的触发位置 |

## 当前可讲版本（Day 03）

“这是一个帮助快速搭建智能体的 Java 脚手架。当前我已验证 Spring AI 接入 MiMo，并通过百度 MCP 调用 AIsearch；模型负责决定工具，MCP Server 负责执行。完整项目后续会继续把 YAML 装配成 Runner，再由 HTTP/SSE 对外提供多 Agent 对话。”

这段只对应当前真实进度，不能提前说已经完成 Runner、MCP 或 SSE。
