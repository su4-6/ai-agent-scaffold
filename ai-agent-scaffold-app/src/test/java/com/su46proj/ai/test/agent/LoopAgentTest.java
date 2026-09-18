package com.su46proj.ai.test.agent;

import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.LoopAgent;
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
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Optional;

import static com.google.adk.agents.LlmAgent.IncludeContents.NONE;

/**
 * Day 03：初稿、批评、改写的安全循环工作流。
 */
public class LoopAgentTest {

    private static final String APP_NAME = "IterativeWritingPipeline";
    private static final String USER_ID = "learning_user";
    private static final String STATE_CURRENT_DOC = "current_document";
    private static final String STATE_CRITICISM = "criticism";

    private static ChatModel createChatModel() {
        String apiKey = System.getenv("MIMO_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("未配置 MIMO_API_KEY，本次跳过真实模型调用。");
            return null;
        }

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(60));

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://api.xiaomimimo.com/v1")
                .apiKey(apiKey)
                .completionsPath("/chat/completions")
                .restClientBuilder(RestClient.builder().requestFactory(requestFactory))
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("mimo-v2.5")
                        .build())
                .retryTemplate(RetryTemplate.builder().maxAttempts(1).build())
                .build();
    }

    private static LlmAgent initialWriterAgent(ChatModel chatModel) {
        return LlmAgent.builder()
                .name("InitialWriterAgent")
                .model(new SpringAI(chatModel))
                .instruction("""
                        根据用户给出的主题，写一段 2 到 4 句短文。
                        只输出文章正文，不要解释。
                        """)
                .description("负责生成第一版短文。")
                .outputKey(STATE_CURRENT_DOC)
                .includeContents(NONE)
                .build();
    }

    private static LlmAgent criticAgent(ChatModel chatModel) {
        return LlmAgent.builder()
                .name("CriticAgent")
                .model(new SpringAI(chatModel))
                .instruction("""
                        检查下面短文的清晰度、连贯性与是否符合主题：

                        {current_document}

                        若有明确且可操作的改进意见，只输出简短批评。
                        若无需修改，必须只输出：无需修改
                        """)
                .description("负责审查当前文章并给出改进意见。")
                .outputKey(STATE_CRITICISM)
                .includeContents(NONE)
                .build();
    }

    private static LlmAgent refinerAgent(ChatModel chatModel) {
        return LlmAgent.builder()
                .name("RefinerAgent")
                .model(new SpringAI(chatModel))
                .instruction("""
                        根据当前文章和批评意见改写文章：

                        当前文章：
                        {current_document}

                        批评意见：
                        {criticism}

                        只输出改写后的完整文章，不要解释。
                        """)
                .description("负责按照批评意见改写文章。")
                .outputKey(STATE_CURRENT_DOC)
                .includeContents(NONE)
                .build();
    }

    private static LoopAgent refinementLoop(ChatModel chatModel) {
        return LoopAgent.builder()
                .name("RefinementLoop")
                .description("固定执行两轮批评和改写。")
                .subAgents(criticAgent(chatModel), refinerAgent(chatModel))
                .maxIterations(2)
                .build();
    }

    private static SequentialAgent iterativeWriterAgent(ChatModel chatModel) {
        return SequentialAgent.builder()
                .name(APP_NAME)
                .description("先生成初稿，再循环批评和改写。")
                .subAgents(initialWriterAgent(chatModel), refinementLoop(chatModel))
                .build();
    }

    public static void main(String[] args) {
        ChatModel chatModel = createChatModel();
        if (chatModel == null) {
            return;
        }

        InMemoryRunner runner = new InMemoryRunner(iterativeWriterAgent(chatModel), APP_NAME);
        Session session = runner.sessionService()
                .createSession(APP_NAME, USER_ID)
                .blockingGet();
        Content userMessage = Content.fromParts(
                Part.fromText("写一段关于雨天的短文。")
        );
        Flowable<Event> events = runner.runAsync(USER_ID, session.id(), userMessage);

        try {
            // Event 是过程消息；先等待整条工作流结束。
            events.blockingForEach(event -> {
            });

            // 重新从 SessionService 取回已更新的 Session；创建时的 session 对象不会原地更新。
            Session completedSession = runner.sessionService()
                    .getSession(APP_NAME, USER_ID, session.id(), Optional.empty())
                    .blockingGet();
            Object finalDocument = completedSession == null
                    ? null
                    : completedSession.state().get(STATE_CURRENT_DOC);
            if (finalDocument != null) {
                System.out.println("最终文章：\n" + finalDocument);
            }
        } catch (Exception e) {
            System.err.println("循环工作流调用失败：" + e.getClass().getSimpleName());
        }
    }
}
