// 声明当前 Java 文件所属的包；需要和目录结构对应
package com.su46proj.ai.test.model;

import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;

public class LangChain4jApiTest {

    public static void main(String[] args) {
        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("未配置 OPENAI_API_KEY，本次跳过真实模型调用。");
            return;
        }

        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .apiKey(apiKey)
                .modelName("glm-4.7")
                .timeout(Duration.ofSeconds(60))
                .maxRetries(0)
                .build();

        try {
            String answer = model.chat("你好请回复你的模型号具体到小数点后");
            System.out.println("模型回答：" + answer);
        } catch (Exception e) {
            System.err.println("模型调用失败："+e.getClass().getSimpleName());
        }
    }
}
