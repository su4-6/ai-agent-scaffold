# AI Agent 脚手架学习入口

## 双仓库边界

- 学习仓库：`C:\Users\hp\Desktop\Agent学习\ai-agent-scaffold`
- 参考仓库：`C:\Users\hp\Desktop\Agent学习\ai-agent-scaffold-lite`
- 参考仓库永久只读，只允许使用 `git show`、`git diff`、`git log`、`git ls-tree` 等只读命令查看课程分支。
- 所有笔记、练习、代码修改、测试和提交只进入学习仓库。
- 参考仓库包名为 `cn.bugstack.ai`，学习仓库包名为 `com.su46proj.ai`；理解设计后按学习仓库命名实现，不整批复制。

## 固定阅读顺序

1. [冻结课程基线](original-18-day-baseline.md)
2. [执行计划](execution-plan.md)
3. [参考分支映射](reference-branch-map.md)
4. [累计实现进度](implementation-progress-map.md)
5. [架构主线图](architecture-map.md)
6. [项目讲解与演示清单](project-defense-checklist.md)
7. 当前 `day-XX.md`
8. [学习缺口台账](learning-gap-ledger.md)
9. [项目改进台账](project-improvement-ledger.md)
10. [可选扩展清单](optional-extension-backlog.md)

## 当前状态

| 项目 | 状态 |
|---|---|
| 当前学习日 | Day 02 |
| 当前分支 | `agent/day-02` |
| 当前课程 | Spring AI 与 LangChain4j |
| 完成状态 | Day 02 内容验收完成，待学习者授权提交/推送和创建下一分支 |
| 准确继续点 | Day 02：可选格式化后提交/推送；完成后才创建 `agent/day-03`，从项目总览与 Tool/MCP/工作流预备知识开始 |

## 分支与完成规则

- 每个学习日使用 `agent/day-XX`。
- 当前 Day 的复述、源码证据、练习、运行证据和口述检查未完成时，不创建下一分支。
- 当前仓库已有的 Spring AI、LangChain4j、MCP 和 ADK 示例来自教程临时复制，只能作为待学习材料，不自动计为已掌握或个人成果。
- 每个 Day 先盘点对应参考阶段的新增、修改、删除、配置和测试，再按最多三个源码入口一批，由学习者理解后亲手敲入、修改或重构核心 Java 逻辑。
- POM 是声明式工程清单，允许复制相关依赖或插件块；教练必须解释引入目的、关键标签、影响模块、版本来源和缺失后果，再由构建结果验收，不用机械重敲。
- 已经存在的临时示例必须逐文件解释、由学习者完成有意识的修改或重写并运行验证，才计入累计实现进度。
- 每个完成的 Day 必须同时推进可运行项目检查点；只有解释、亲手实现和验证三项齐全才算完成。
- 提交、推送和下一分支创建必须在当日验收后由学习者明确授权。

## 每日节奏

- 5–10 分钟：闭卷回忆或起点诊断。
- 15 分钟：概念、类比和参考分支变化。
- 20–25 分钟：学习仓库源码追踪与最小练习。
- 10 分钟：运行证据、3 道面试题、1 道场景题和准确继续点。

课程使用 18 个累计实现检查点。可根据代码依赖合理拆分、合并或顺延教学批次，但 `2-1` 到 `2-20` 的增量不能遗漏，也不能因为看过或已有复制代码就标记完成。
