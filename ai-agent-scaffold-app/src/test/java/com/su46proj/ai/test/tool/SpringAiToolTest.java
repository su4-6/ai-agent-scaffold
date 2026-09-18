package com.su46proj.ai.test.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;

import java.time.Duration;

public class SpringAiToolTest {
    private static String requiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("未配置环境变量：" + name);
        }

        return value;
    }

    private static RestClient.Builder mimoRestClientBuilder() {
        // B：可直接复制——模型建立连接最多等 10 秒，单次响应最多等 60 秒。
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(60));

        ObjectMapper objectMapper = new ObjectMapper();

        return RestClient.builder()
                .requestFactory(requestFactory)
                .requestInterceptor((request, body, execution) -> {
                    ObjectNode requestBody = (ObjectNode) objectMapper.readTree(body);

                    // A：告诉 MiMo 本次关闭 thinking，避免工具调用第二轮协议不兼容
                    requestBody.putObject("thinking")
                            .put("type", "disabled");

                    return execution.execute(
                            request,
                            objectMapper.writeValueAsBytes(requestBody)
                    );
                });
    }

    private static McpSyncClient sseMcpClient() {
        String baseUrl = requiredEnv("BAIDU_MCP_BASE_URL").trim();
        String apiKey = requiredEnv("BAIDU_APPBUILDER_API_KEY").trim();

        HttpClientSseClientTransport sseTransport =
                HttpClientSseClientTransport.builder(baseUrl)
                        .sseEndpoint("sse?api_key=Bearer+" + apiKey)
                        .connectTimeout(Duration.ofSeconds(10))
                        .build();
        McpSyncClient mcpClient = McpClient.sync(sseTransport)
                .requestTimeout(Duration.ofSeconds(60))
                .build();

        mcpClient.initialize();
        return mcpClient;
    }

    public static void main(String[] args) {
        try (McpSyncClient mcpClient = sseMcpClient()) {
            System.out.println("MCP已初始化" + mcpClient.isInitialized());

            mcpClient.listTools()
                    .tools()
                    .forEach(tool -> System.out.println(
                            tool.name() + ": " + tool.description()
                    ));

            ToolCallback[] toolCallbacks = SyncMcpToolCallbackProvider.builder()
                    .mcpClients(mcpClient)
                    .build()
                    .getToolCallbacks();

            System.out.println("Spring AI 已登记的工具：");

            for (ToolCallback toolCallback : toolCallbacks) {
                System.out.println(
                        toolCallback.getToolDefinition().name()
                                + "："
                                + toolCallback.getToolDefinition().description()
                );
            }
            OpenAiApi openAiApi = OpenAiApi.builder()
                    .baseUrl("https://api.xiaomimimo.com/v1")
                    .apiKey(requiredEnv("MIMO_API_KEY"))
                    .completionsPath("/chat/completions")
                    .restClientBuilder(mimoRestClientBuilder())
                    .build();

            ChatModel chatModel = OpenAiChatModel.builder()
                    .openAiApi(openAiApi)
                    .defaultOptions(OpenAiChatOptions.builder()
                            .model("mimo-v2.5")
                            .toolCallbacks(toolCallbacks)
                            .build())
                    // B：可直接复制——失败不自动再次请求模型，避免额外消耗。
                    .retryTemplate(RetryTemplate.builder()
                            .maxAttempts(1)
                            .noBackoff()
                            .build())
                    .build();
            System.out.println(
                    "MiMo ChatModel 已挂载 "
                            + toolCallbacks.length
                            + " 个 Spring AI ToolCallback。"
            );

            // A：用户问题是整条运行链路的起点；它会真实调用 MiMo 和百度 MCP。
            String question = """
                    请使用 AIsearch 搜索“Spring AI MCP ToolCallback 官方文档”，
                    用三句话说明它的职责，并给出主要来源链接。
                    """;

            try {
                System.out.println("开始请求 MiMo，并允许其调用百度 AIsearch……");

                String answer = chatModel.call(question);

                System.out.println("MiMo 最终回答：");
                System.out.println(answer);
            }
            catch (Exception e) {
                System.err.println("本次模型或工具调用失败："
                        + e.getClass().getSimpleName());
            }

        }

    }
}
