package com.su46proj.ai.test.agent;


import com.google.adk.agents.LlmAgent;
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
 * Day 03 的顺序工作流学习入口。
 *
 * <p>原临时示例含远程 MCP 配置，已整体移除。后续将在不含远程凭证的
 * 本地确定性环境中，重建顺序 Agent 工作流。</p>
 */
public class SequentialAgentTest {
    private static final String APP_NAME = "CodePipelineAgent";
    private static final String USER_ID = "learning_user";
    private static LlmAgent codeWriterAgent(ChatModel chatModel){
        return LlmAgent.builder()
                .name("CodeWriterAgent")
                .model(new SpringAI(chatModel))
                .instruction("根据用户需求生成可运行的JAVA代码，只输出代码。")
                .description("负责生成第一版代码。")
                .outputKey("generated_code")
                .build();
    }
    private static LlmAgent codeReviewerAgent(ChatModel chatModel){
        return LlmAgent.builder()
                .name("CodeReviewerAgent")
                .model(new SpringAI(chatModel))
                .instruction("""
                    审查下面的Java代码，找出具体问题并给我改进建议：
                    {generated_code}
                    """)
                .description("负责审查生成的代码。")
                .outputKey("review_comments")
                .build();
    }
    private static LlmAgent codeRefactorerAgent(ChatModel chatModel){
        return LlmAgent.builder()
                .name("CodeRefactorerAgent")
                .model(new SpringAI(chatModel))
                .instruction("""
                    根据原始Java代码和审查意见，输出改进后的完整Java代码。

                    原始代码：
                    {generated_code}
                    审查意见：
                    {review_comments}
                    """)
                .description("负责根据审查意见重构代码")
                .outputKey("refactored_code")
                .build();
    }

    private static SequentialAgent codePipelineAgent(ChatModel chatModel){
        return SequentialAgent.builder()
                .name("CodePipelineAgent")
                .subAgents(
                        codeWriterAgent(chatModel),
                        codeReviewerAgent(chatModel),
                        codeRefactorerAgent(chatModel)
                )
                .build();
    }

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

    public static void main(String[] args) {
        ChatModel chatModel=createChatModel();
        if(chatModel==null){
            return;
        }
        InMemoryRunner runner=new InMemoryRunner(codePipelineAgent(chatModel),APP_NAME);
        Session session=runner.sessionService()
                .createSession(APP_NAME,USER_ID)
                .blockingGet();
        Content userMessage= Content.fromParts(
                Part.fromText("编写一个判断整数是否为偶数的Java方法。")
        );
        Flowable<Event> events=runner.runAsync(USER_ID, session.id(), userMessage);

        events.blockingForEach(event -> {
            if(event.finalResponse()&&"CodeRefactorerAgent".equals(event.author())){
                System.out.println(event.stringifyContent());
            }
        });
    }

}
