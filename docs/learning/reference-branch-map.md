# 参考仓库课程分支映射

参考仓库：`C:\Users\hp\Desktop\Agent学习\ai-agent-scaffold-lite`

只读查看示例：

```powershell
git -C 'C:\Users\hp\Desktop\Agent学习\ai-agent-scaffold-lite' show origin/2-5-armory-node-ai-api:path/to/file
git -C 'C:\Users\hp\Desktop\Agent学习\ai-agent-scaffold-lite' diff origin/2-4-armory-design..origin/2-5-armory-node-ai-api --stat
```

禁止在参考仓库执行 `checkout`、`switch`、`reset`、提交、合并或文件修改。

| Day | 参考分支 | 参考提交 | 重点文件/变化 |
|---:|---|---|---|
| 01 | `origin/2-1-init-project`、`origin/2-2-api-test` | `0b32c62`、`512fbbd`、`4e4fee7` | 根/应用 POM、模型/工具/工作流示例测试 |
| 02 | `origin/2-2-api-test` | `512fbbd` | `SpringAiApiTest`、`LangChain4jApiTest` |
| 03 | `origin/2-2-api-test` | `512fbbd`、`4e4fee7` | Tool 测试、Sequential/Parallel/Loop 测试 |
| 04 | `origin/2-3-ai-agent-config-table` | `5cebda6` | `AiAgentAutoConfig`、配置 VO、`test-agent.yml` |
| 05 | `origin/2-4-armory-design` | `3b55f0f` | `IArmoryService`、`AbstractArmorySupport`、工厂、Root/AiApi 节点 |
| 06 | `origin/2-5-armory-node-ai-api` | `46ba959` | `AiApiNode`、工厂注册 |
| 07 | `origin/2-6-armory-node-chat-model` | `ec88b06` | `ChatModelNode`、Spring AI Tool 变化 |
| 08 | `origin/2-7-armory-node-agent` | `67e8fab` | `AgentNode`、`ChatModelNode` |
| 09 | `origin/2-8-armory-node-agent-work-flow` | `fc6ea97` | `AgentWorkflowNode`、工作流抽象节点、类型枚举 |
| 10 | `origin/2-9-armory-node-agent-loop-parallel-sequential` | `b3b560c` | 三类具体工作流节点、上下文传递 |
| 11 | `origin/2-10-armory-node-runner` | `87fddaa` | `RunnerNode`、Agent 注册值对象 |
| 12 | `origin/2-11-armory-config-yml` | `e263060` | 自动配置、YAML、`AiAgentAutoConfigTest` |
| 13 | `origin/2-12-enhance-armory-runner`、`origin/2-13-enhance-armory-agent-work-flow` | `93d6ec9`、`1e22afb` | 单 Agent/工作流配置、多 Runner 注册、并行研究配置 |
| 14 | `origin/2-14-enhance-armory-mcp-strategy` | `79f077c` | MCP 创建接口、工厂、Local/SSE/Stdio 实现、本地服务 |
| 15 | `origin/2-15-enhance-armory-runner-plugin` | `e4305a6` | Runner Plugin、日志/测试插件、回调配置 |
| 16 | `origin/2-16-fix-spring-ai-mime-type` | `e2d1303` | `MySpringAI`、`MyMessageConverter`、图片输入测试 |
| 17 | `origin/2-17-chat-service`、`origin/2-18-chat-trigger` | `1b030d7`、`cb9f141` | Chat 命令、Service、DTO、API、Controller、SSE |
| 18 | `origin/2-19-chat-ui`、`origin/2-20-enhance-armory-skill` | `ee2b112`、`2378d29` | HTML/JS 接口对接、Agent Skills 配置与资源 |

## 命名适配规则

- 参考实现中的 `cn.bugstack.ai` 只能作为阅读对象。
- 学习实现保持 `com.su46proj.ai`。
- 类名和设计可以对照，但每次先解释职责和依赖，再在学习仓库写最小实现。
- 参考仓库中的密钥、URL、环境配置和构建产物不得复制。
