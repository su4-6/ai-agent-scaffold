# Day 02：Spring AI 与 LangChain4j

## 状态

- 分支：`agent/day-02`
- 状态：内容验收完成，待学习者授权提交/推送
- 参考分支：`origin/2-2-api-test`
- 准确继续点：对照参考分支与两个模型测试，理解两套最小调用链

## 今日目标

1. 分清 Spring AI、LangChain4j、OpenAI 兼容接口和实际模型服务的职责。
2. 分别画出两套最小模型调用链：配置 → 客户端/模型对象 → 提示词 → 返回结果。
3. 对照参考分支变化，理解根 POM、应用 POM 与两个模型测试之间的关系。
4. 在学习仓库中只追踪当前概念需要的最小代码，不把临时复制测试直接算作已学。
5. 完成一个不依赖付费模型的确定性测试；GLM-4.7 真实联调为可选证据。
6. 若进行 GLM-4.7 联调，先核对当时官方接口地址、模型标识、数据发送范围、费用、超时和失败行为，密钥只从环境变量读取。
7. 逐项接管 `2-2-api-test` 中属于 Day 02 的 POM、Spring AI 模型示例和 LangChain4j 模型示例增量；核心 Java 逻辑由学习者亲手修改或重写，POM 块允许复制但必须解释关键标签并构建验证，使自己的仓库形成可继续累加的实现检查点。

## 起点诊断题

> Spring AI 和 LangChain4j 是两个大模型，还是帮助 Java 程序调用大模型的框架？它们与 GLM-4.7 是什么关系？请先按自己的理解回答。

## 核心源码入口（最多三个）

1. `ai-agent-scaffold-app/src/test/java/com/su46proj/ai/test/model/SpringAiApiTest.java`
2. `ai-agent-scaffold-app/src/test/java/com/su46proj/ai/test/model/LangChain4jApiTest.java`
3. `ai-agent-scaffold-app/pom.xml`

## 最小练习

在教练引导下完成：

1. 对照参考分支 `2-1` 到 `2-2` 的最小差异，识别两套框架分别新增的依赖和对象。
2. 用自己的话复述两个测试从配置到返回文本的数据流。
3. 抽出一个不访问远程模型的替身或桩，验证调用方能稳定处理预期响应和失败。
4. 仅在学习者明确授权、配置新密钥并理解成本与数据边界后，选择性验证 GLM-4.7 兼容调用。
5. 核对本日增量清单，确认根/应用 POM 和两个模型示例均已由学习者理解、接管并取得证据；已有临时复制内容不直接计入完成。

## 今日证据

- [x] 学习者自己的框架/模型关系说明
- [x] Spring AI 调用链口述和源码定位
- [x] LangChain4j 调用链口述和源码定位
- [x] 两套方式的共同点与差异
- [x] 一个确定性测试及运行证据
- [x] 可选 GLM-4.7 联调脱敏证据
- [x] Day 02 累计实现清单已处理：相关 POM、Spring AI 模型示例、LangChain4j 模型示例和确定性测试均有本人实现/修改与验证证据

## 面试口述

1. Spring AI 和 LangChain4j 分别解决什么问题？
2. 什么是 OpenAI 兼容接口，它与具体模型提供商是什么关系？
3. 为什么核心测试不能强依赖真实模型 API？
4. 场景题：同一段业务需要可切换模型提供商，你会把哪些配置外部化，如何验证切换没有破坏调用方？

## 完成记录

- 完成项：学习者已正确判断 Spring AI 和 LangChain4j 是帮助 Java 程序调用模型的框架，GLM-4.7 是实际模型；并能说明模型生成回答，框架负责配置和发送 HTTP 调用、接收结果。已正确说明 `OpenAiApi` 承载连接配置，`OpenAiChatModel` 使用配置执行聊天，并完整复述到模型回答返回。
- 未完成项：Day 02 POM 与模型示例累计接管、可选联网决策和 3+1 口述验收
- 新增学习缺口：两套框架的对象职责与调用步骤待理解
- 新增项目改进项：待源码追踪后填写
- 新增口述证据：学习者已判断 LangChain4j 当前示例不是取消接口配置，而是把 `baseUrl`、`apiKey`、`modelName` 等配置合并进 `OpenAiChatModel.builder()`。
- 新增口述证据：学习者已完整复述 LangChain4j 的 `builder 配置 → 创建 model → 调用 model.chat() → 得到答案` 调用链。
- 新增口述证据：学习者已判断两套当前示例的主要差异是配置对象的组织方式不同，而不是必然调用不同模型。
- 新增口述证据：学习者已说明真实模型测试可能因为连接失败而失败，不能据此认定 Java 业务代码写错。
- 新增口述证据：学习者已说明假模型在断网时测试通过，只能证明 Java 调用与处理逻辑正确，不能证明真实 GLM-4.7 可用。
- 教学方式调整：自本检查点起，每日不仅完成概念和小练习，还要按参考阶段差异逐批亲手完成必要项目增量，使学习仓库持续向完整版本演进；允许按依赖调整批次，但不得漏掉核心增量。
- 运行观察：首次从 IDEA 运行 `DeterministicChatModelTest.shouldGetFixedAnswerWithoutNetwork` 时，测试尚未启动即提示“命令行过长”；这是 Windows/IDEA 启动参数问题，不是断言或假模型代码失败，待使用 IDEA 的缩短命令行功能重试。
- 运行证据：使用 IDEA 的缩短命令行功能后，`DeterministicChatModelTest.shouldGetFixedAnswerWithoutNetwork` 显示 1 个测试通过、退出代码 0、约 800 毫秒；证明本地假模型调用与断言逻辑可重复运行，不证明真实模型服务可用。
- 纠正记录：学习者起初认为根 POM 只管理 LangChain4j 版本、应用 POM 未声明 `langchain4j-open-ai` 时仍能直接使用 `OpenAiChatModel`。已纠正为：`dependencyManagement` 通常只集中管理版本，不自动把库加入模块；模块需要在 `<dependencies>` 中明确声明实际依赖。若其他依赖偶然传递引入，也不应当作稳定的直接依赖使用。
- 复述记录：学习者已说明“根 POM 负责管理版本，app POM 负责调用”；方向基本正确，进一步校准为“app POM 负责声明模块实际使用的依赖，Java 代码负责调用依赖中的类和方法”。
- 实现记录：学习者已在根 POM 的 `dependencyManagement` 中亲手重敲 `spring-ai-bom:1.1.0-M3` 与 `langchain4j-bom:1.4.0`；结构检查显示 `type=pom`、`scope=import` 和标签完整，待完成 app 依赖后一并构建验证。
- 教学偏好校准：POM 属于声明式工程配置，后续允许复制依赖或插件块；验收重点改为逐块理解引入原因和关键标签，并以构建结果证明配置有效。核心 Java 逻辑仍需亲手实现。
- 口述证据：学习者已确认仅导入 `spring-ai-bom`、但 app 未声明 `spring-ai-openai` 时，不能因此直接使用 `OpenAiChatModel`；已分清 BOM 版本管理与模块实际依赖。
- 追问记录：学习者仍不清楚为什么 BOM 有 `type=pom`、`scope=import` 而普通依赖没有，并将 `spring-ai-bom` 暂时理解为“在根目录引入仓库供 app 取东西”；需纠正 BOM 是版本表、Maven 仓库是存放构件的位置、app 仍须声明具体依赖。
- 口述证据：学习者已正确复述 app 声明无版本依赖时，Maven 先从 BOM 查询版本，再从 Maven 仓库下载对应构件；BOM、仓库和实际依赖的关系通过。
- 构建证据：学习者在项目根目录执行 `mvn -DskipTests package`，六个模块全部 `SUCCESS`，总耗时 8.795 秒；证明根 POM BOM、app 实际依赖和当前源码能够共同完成打包。该命令未执行测试或真实模型调用。
- 官方配置核对（2026-09-15）：智谱官方 GLM-4.7 文档给出的通用对话完整端点为 `https://open.bigmodel.cn/api/paas/v4/chat/completions`，模型标识为 `glm-4.7`。学习仓库统一使用 `OPENAI_API_KEY` 环境变量名以匹配 OpenAI 兼容调用习惯，但其中保存的是 GLM 密钥；真实调用仍须学习者单独授权。
- 实现与运行证据：学习者亲手完成 `SpringAiApiTest` 的 `OPENAI_API_KEY` 读取、GLM 通用接口地址、`/chat/completions` 路径、`OpenAiChatModel` 和 `glm-4.7` 默认模型配置；未配置环境变量时运行输出“未配置 OPENAI_API_KEY，本次跳过真实模型调用。”，进程退出代码为 0。此证据证明整段源码可编译且无密钥保护分支正确；由于提前 `return`，本次没有真正创建聊天对象或连接 GLM。
- 环境变量运行证据：学习者完全重启 IDEA 后再次运行，未出现“未配置 OPENAI_API_KEY”，进程退出代码为 0 且无输出；证明 IDEA 已读取用户环境变量，并执行到本地 `OpenAiApi`、`OpenAiChatModel` 对象创建。当前源码未调用 `chatModel.call(...)`，因此未向 GLM 发送数据或产生真实联调证据。
- 真实联调证据：经学习者明确授权后，学习者在 `SpringAiApiTest` 中亲手加入 `chatModel.call(...)` 和最小失败处理，发送固定测试问题；控制台输出“模型回答GLM-4.7 联调成功”，进程退出代码为 0。该证据证明 `OPENAI_API_KEY`、智谱通用端点、`glm-4.7`、Spring AI 请求发送与回答接收链路均已连通；不证明后续 Agent、Runner、MCP、HTTP 或 SSE 已实现。
- 架构记录：本增量解决“Java 如何把一个文本问题交给已配置的模型并拿回文本回答”；输入为固定问题字符串，交给 `ChatModel`，输出为 `answer` 并打印。失败时仅输出异常类型，避免在控制台暴露完整远程错误信息；后续需要补充超时、重试和业务级错误处理。
- LangChain4j 运行证据：学习者完成 B 类 OpenAI 兼容配置和 A 类 `model.chat(...)`/结果处理。首次使用 30 秒超时得到 `TimeoutException`；保留 `maxRetries(0)`、把超时调整为 60 秒后，真实调用成功并获得 GLM 回答、退出代码为 0。该结果说明两套框架对同一模型都可用；当前均为阻塞式完整返回，控制台会在整段文本生成后才显示，尚未实现流式体验。
- 口述验收：学习者已说明两套框架均需模型聊天对象；Spring AI 将连接配置 `OpenAiApi` 与聊天模型 `ChatModel` 分开，LangChain4j 在 `OpenAiChatModel.builder()` 中合并配置。学习者已说明假模型可隔离真实服务的超时等不稳定因素；已说明 60 秒超时防无限等待、0 自动重试防意外重复消耗；已说明正式系统还需用户反馈、脱敏日志、受控重试和降级。
- 构建证据：学习者在本日最终代码下执行 `mvn -DskipTests package`，六模块全部 `SUCCESS`、`BUILD SUCCESS`，总耗时 9.398 秒。该命令编译当前模型示例但不执行真实模型请求。
- 架构记录：`model.chat(...)`/`chatModel.call(...)` 的输入是问题文本，输出是完整回答文本；当前调用方会阻塞到完整回答生成后才显示。Day 17 的 HTTP/SSE 目标是将事件分段推送给前端，改善等待体验。
- 收尾检查：参考仓库工作区保持未修改；学习仓库差异检查无代码错误。`SpringAiApiTest` 与 `LangChain4jApiTest` 均无明文密钥。可选整理项：提交前使用 IDEA 格式化，统一空格、注释位置和文件末尾换行，不影响当前构建结果。
- 下一次准确继续点：学习者若授权，先格式化并提交/推送 Day 02；然后创建 `agent/day-03`，从两分钟项目主线复述和 Tool/MCP/工作流预备知识开始。
