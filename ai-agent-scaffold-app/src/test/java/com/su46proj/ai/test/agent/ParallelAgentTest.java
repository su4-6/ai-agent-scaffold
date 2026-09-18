package com.su46proj.ai.test.agent;

import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.ParallelAgent;
import com.google.adk.agents.SequentialAgent;
import com.google.adk.events.Event;
import com.google.adk.models.springai.SpringAI;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;

/**
 * Day 03 的并行工作流学习入口。
 *
 * <p>旧的复制样例含非本项目的模型地址和未实际接入的搜索描述，已移除。
 * 后续将按“并行评审，再汇总”的真实运行链逐步重建。</p>
 */
public class ParallelAgentTest {
    private static final String APP_NAME = "ParallelCodeReviewApp";
    private static final String USER_ID = "learning_user";
    private static ChatModel createChatModel() {
        String apiKey = System.getenv("MIMO_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("未配置 MIMO_API_KEY，本次跳过真实模型调用。");
            return null;
        }

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://api.xiaomimimo.com/v1")
                .apiKey(apiKey)
                .completionsPath("/chat/completions")
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("mimo-v2.5")
                        .build())
                .build();
    }
    private static LlmAgent correctnessReviewer(ChatModel chatModel){
        return LlmAgent.builder()
                .name("CorrectnessReviewer")
                .model(new SpringAI(chatModel))
                .instruction("检查用户给出的 Java 代码需求是否存在逻辑、边界或异常处理风险。")
                .description("负责检查正确性和边界条件。")
                .outputKey("correctness_review")
                .build();

    }
    private  static LlmAgent readabilityReviewer(ChatModel chatModel){
        return LlmAgent.builder()
                .name("ReadabilityReviewer")
                .model(new SpringAI(chatModel))
                .instruction("检查用户给出的 Java 代码需求在命名、结构、注释和可维护性方面应注意什么。")
                .description("负责检查可读性和可维护性。")
                .outputKey("readability_review")
                .build();


    }
    private static LlmAgent testDesigner(ChatModel chatModel){
        return LlmAgent.builder()
                .name("TestDesigner")
                .model(new SpringAI(chatModel))
                .instruction("""
                         根据用户给出的 Java 代码需求，设计必要的测试场景，
                         覆盖正常值、边界值和异常情况。
                    """)
                .description("负责设计测试覆盖场景。")
                .outputKey("test_suggestions")
                .build();
    }
    private static LlmAgent reportMerger(ChatModel chatModel){
        return LlmAgent.builder()
                .name("ReportMerger")
                .model(new SpringAI(chatModel))
                .instruction("""
                        根据以下三份评审结果，输出一份简洁的代码评审报告。

                                    正确性评审：
                                    {correctness_review}

                                    可读性评审：
                                    {readability_review}

                                    测试建议：
                                    {test_suggestions}

                                    使用三个标题：正确性、可读性、测试建议。
                                    只基于以上内容汇总，不补充外部事实。
                        """)
                .description("负责汇总并行评审结果。")
                .build();
    }
    private static ParallelAgent parallelReviewers(ChatModel chatModel){
        return ParallelAgent.builder()
                .name("ParallelReviewers")
                .subAgents(
                        correctnessReviewer(chatModel),
                        readabilityReviewer(chatModel),
                        testDesigner(chatModel)
                )
                .description("并行完成正确性、可读性和测试评审。")
                .build();
    }
    private static SequentialAgent reviewPipeline(ChatModel chatModel){
        ParallelAgent reviewers=parallelReviewers(chatModel);
        return SequentialAgent.builder()
                .name("ParallelReviewPipeline")
                .subAgents(reviewers,reportMerger(chatModel))
                .description("先并行评审，再汇总评审报告。")
                .build();
    }

    public static void main(String[] args) {
        ChatModel chatModel = createChatModel();
        if (chatModel == null) {
            return;

    }
        InMemoryRunner runner=new InMemoryRunner(reviewPipeline(chatModel),APP_NAME);
        Session session=runner.sessionService()
                .createSession(APP_NAME,USER_ID)
                .blockingGet();
        Content userMessage=Content.fromParts(
                Part.fromText(
                        """
                        请评审下面的需求：
                        编写一个 Java 方法，接收两个整数并返回它们的商；
                        需要考虑除数为 0 的情况。
                        """
                ));
        Flowable<Event> events=runner.runAsync(USER_ID, session.id(), userMessage);
        try {
            events.blockingForEach(event -> {
            if (event.finalResponse()
                    &&"ReportMerger".equals(event.author())){
                System.out.println(event.stringifyContent());
            }
        });
        }catch (Exception e){
            System.err.println("并行工作流调用失败："
                    + e.getClass().getSimpleName());
        }
    }

}
