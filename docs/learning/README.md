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
4. 当前 `day-XX.md`
5. [学习缺口台账](learning-gap-ledger.md)
6. [项目改进台账](project-improvement-ledger.md)
7. [可选扩展清单](optional-extension-backlog.md)

## 当前状态

| 项目 | 状态 |
|---|---|
| 当前学习日 | Day 01 |
| 当前分支 | `agent/day-01` |
| 当前课程 | 工程基线与 API 示例 |
| 完成状态 | Day 01 验收完成；学习者已授权收尾，正在提交学习档案并创建 Day 02 分支 |
| 准确继续点 | 仅提交 `docs/learning`，保留既有教程代码与暂存状态，不推送；随后创建 `agent/day-02` |

## 分支与完成规则

- 每个学习日使用 `agent/day-XX`。
- 当前 Day 的复述、源码证据、练习、运行证据和口述检查未完成时，不创建下一分支。
- 当前仓库已有的 Spring AI、LangChain4j、MCP 和 ADK 示例来自教程临时复制，不计为已掌握或个人成果。
- 只有自己解释、实现或修正，并获得运行/测试证据的内容才计入学习完成。
- 提交、推送和下一分支创建必须在当日验收后由学习者明确授权。

## 每日节奏

- 5–10 分钟：闭卷回忆或起点诊断。
- 15 分钟：概念、类比和参考分支变化。
- 20–25 分钟：学习仓库源码追踪与最小练习。
- 10 分钟：运行证据、3 道面试题、1 道场景题和准确继续点。

课程计划为 18 个学习日。未完成内容顺延，不压缩、不跳过，也不因为看过参考代码就标记完成。
