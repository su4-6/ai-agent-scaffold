package com.su46proj.ai.test.tool;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import dev.langchain4j.service.AiServices;

import java.time.Duration;
import java.util.Map;

/**
 * Day 03：同一个百度 MCP，在 LangChain4j 中的真实工具调用版本。
 */
public class LangChain4jToolTest {

    interface Assistant {
        String chat(String message);
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("未配置环境变量：" + name);
        }

        return value.trim();
    }

    public static void main(String[] args) {
        // B：完整项目中的模型配置骨架；这里只替换为本机 MiMo 环境变量。
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://api.xiaomimimo.com/v1")
                .apiKey(requiredEnv("MIMO_API_KEY"))
                .modelName("mimo-v2.5")
                .timeout(Duration.ofSeconds(60))
                .maxRetries(0)
                .defaultRequestParameters(OpenAiChatRequestParameters.builder()
                        // A：关闭 MiMo thinking，保证工具调用第二轮可以正常返回。
                        .customParameters(Map.of("thinking", Map.of("type", "disabled")))
                        .build())
                .build();

        try (McpClient mcpClient = sseMcpClient()) {
            // A：参考项目的 .tools(...) 在此替换为真实的 LangChain4j MCP Provider。
            McpToolProvider toolProvider = McpToolProvider.builder()
                    .mcpClients(mcpClient)
                    .filterToolNames("AIsearch")
                    .build();

            Assistant assistant = AiServices.builder(Assistant.class)
                    .chatModel(model)
                    .toolProvider(toolProvider)
                    .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                    .maxSequentialToolsInvocations(1)
                    .build();

            String answer = assistant.chat("""
                    请使用 AIsearch 搜索“Spring AI MCP ToolCallback 官方文档”，
                    用三句话说明它的职责，并给出主要来源链接。
                    """);
            System.out.println("LangChain4j 测试结果：\n" + answer);
        } catch (Exception e) {
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }

            String message = String.valueOf(rootCause.getMessage())
                    .replaceAll("(?i)(api_key=Bearer\\+)[^&\\s]+", "$1***")
                    .replaceAll("(?i)(Bearer\\s+)[A-Za-z0-9._-]+", "$1***");

            System.err.println("本次模型或工具调用失败："
                    + rootCause.getClass().getSimpleName()
                    + " - " + message);
        }
    }

    /** 参考项目的 sseMcpClient() 形状；仅替换为环境变量和 LangChain4j 自己的客户端类型。 */
    private static McpClient sseMcpClient() {
        String baseUrl = requiredEnv("BAIDU_MCP_BASE_URL");
        String apiKey = requiredEnv("BAIDU_APPBUILDER_API_KEY");

        HttpMcpTransport transport = new HttpMcpTransport.Builder()
                .sseUrl(baseUrl + "sse?api_key=Bearer+" + apiKey)
                .timeout(Duration.ofSeconds(60))
                .build();

        return new DefaultMcpClient.Builder()
                .key("baidu-ai-search")
                .transport(transport)
                .initializationTimeout(Duration.ofSeconds(10))
                .toolExecutionTimeout(Duration.ofSeconds(60))
                .build();
    }
}
