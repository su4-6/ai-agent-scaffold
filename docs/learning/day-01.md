# Day 01：工程基线与 API 示例

## 状态

- 分支：`agent/day-01`
- 状态：已完成；学习者已明确授权收尾
- 参考分支：`origin/2-1-init-project`、`origin/2-2-api-test`
- 准确继续点：诊断并理解六个工程模块的职责

## 今日目标

1. 用自己的话说明根 POM 与六个模块分别解决什么问题。
2. 分清“教程临时复制代码”和“自己已完成并验证的学习成果”。
3. 理解项目目标 Java 17、本机 Java 21 与 Maven 当前 JDK 26 的区别。
4. 复现并定位 `ResponseCode` 构建失败，理解 Lombok 注解处理和编译插件的关系。
5. 找出源码中的明文模型/MCP 凭证，完成移除、外部化和轮换确认。
6. 获得一次无明文凭证的全模块构建结果；若仍失败，记录准确失败点。

## 起点诊断题

> 根 `pom.xml` 的 `<modules>` 和应用模块 `pom.xml` 的 `<dependencies>` 分别在解决什么问题？请先按自己的理解回答，不要求一次答对。

## 核心源码入口（最多三个）

1. `pom.xml`
2. `ai-agent-scaffold-app/pom.xml`
3. `ai-agent-scaffold-types/src/main/java/com/su46proj/ai/types/enums/ResponseCode.java`

模型、MCP 和工作流测试只做安全扫描与分类，详细代码流留到 Day 02–03。

## 最小练习

在教练引导下完成：

1. 分别记录 `java -version`、`mvn -version` 和项目编译目标。
2. 复现构建失败，只截取错误类型和源文件位置，不保存敏感配置。
3. 解释 Lombok 为何可能没有生成枚举构造器。
4. 先提出最小修复方案和验证命令，经确认后实施。
5. 对所有已跟踪和未跟踪源码做凭证模式扫描；对已暴露凭证执行外部轮换，仓库只保留环境变量或安全配置占位。

## 今日证据

- [x] 学习者自己的六模块说明
- [x] Java/Maven/编译目标记录
- [x] 初始构建失败记录（教练初始化时的后台诊断，不冒充学习者操作）
- [x] Lombok 原因复述与最小修复说明
- [x] 凭证扫描结果和轮换确认（不记录凭证值）
- [x] 修复后的构建或准确剩余失败记录

## 面试口述

1. Maven 聚合模块和普通依赖有什么区别？
2. Lombok 在编译期做了什么，IDE 能运行但 Maven 失败时你怎么排查？
3. 为什么 API Key 不能写进测试代码，即使仓库是私有的？
4. 场景题：本机 `java -version` 与 `mvn -version` 显示不同 JDK，你如何定位并统一？

## 面试口述结果

- 第 1 题：通过。学习者能区分 `<modules>` 的工程聚合构建职责与 `<dependencies>` 的当前模块使用关系。
- 第 2 题：通过。学习者能说明 Lombok 在编译期生成 Getter、Setter 和构造方法，并提出检查注解处理和 JDK 兼容；经补充形成依赖、注解处理、Maven 编译插件、JDK 四层排查。
- 第 3 题：通过。学习者指出私有仓库中的 Key 仍可能泄露，并能说明暴露后需到服务商控制台撤销；经补充明确仅删除代码不足，需撤销或轮换并改用环境变量。
- 第 4 题：通过。学习者能指出 Maven 选择 JDK 主要查看 `JAVA_HOME`；经引导形成对比版本、检查 PATH Java、检查 JAVA_HOME、统一并重开终端验证的完整步骤。

## 今日学习清单

| 目标 | 证据 | 状态 |
|---|---|---|
| Maven 聚合、依赖与六模块职责 | 学习者逐项口述并通过面试第 1 题 | completed |
| Java/Maven/编译目标 | 同一终端截图显示 Java 与 Maven 均为 Microsoft JDK 17.0.20，POM 目标为 17 | completed |
| Lombok 构建排错 | 能说明编译期代码生成及依赖、注解处理、编译插件、JDK 四层排查 | completed |
| 凭证安全 | 五个测试源码外部化、IDE 两处残留清理、扫描归零、旧密钥已撤销 | completed |
| 构建证据 | JDK 17 下测试源码完成编译、测试未执行、六模块 `BUILD SUCCESS` | completed |
| Day 01 口述 | 3 道面试题与 1 道场景题均通过 | completed |

## 完成记录

- 完成项：学习者已说明 `<modules>` 负责聚合构建，模块间要通过 `<dependencies>` 声明才能使用；并正确判断“可独立构建但不能直接使用”。已能说明 `app` 负责启动/组装，`trigger` 负责接收外部请求或事件，`api` 承载请求/响应契约，`domain` 承载核心业务逻辑，`infrastructure` 实现数据库和外部服务接入，`types` 保存通用错误码、常量和异常。已分清 Maven 使用的 JDK 与项目编译目标；学习者在同一项目终端取得截图证据：`java -version` 为 Microsoft OpenJDK 17.0.20，Maven 3.9.16 也使用 Microsoft JDK 17.0.20，POM 编译目标为 Java 17。执行 `mvn -DskipTests package` 后六模块成功。五个测试源码硬编码已全部改为环境变量，IDE 运行配置中的两处残留已由教练按学习者授权移除；全仓复查的 Key 字面量、Key 形状字符串和 Bearer 字面量均为 0。随后使用 Microsoft JDK 17 再次构建，8 个测试源码编译成功、测试未执行、六模块 `BUILD SUCCESS`。
- 未完成项：无
- 新增学习缺口：GAP-001、GAP-002、GAP-003 均已进入计划复习，不再视为当前阻塞
- 新增项目改进项：见项目改进台账初始记录
- 延期分类：模型确定性测试按冻结基线 scheduled carryover 至 Day 02；旧 Maven 插件警告为 intentional later-depth，不阻塞 Day 01；GLM-4.7 真实联调按计划在模型课程中处理
- 下一次准确继续点：Day 01 学习档案提交后创建 `agent/day-02`，从 Spring AI 与 LangChain4j 的角色诊断开始
