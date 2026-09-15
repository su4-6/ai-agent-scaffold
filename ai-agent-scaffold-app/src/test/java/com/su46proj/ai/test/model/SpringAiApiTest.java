// 声明当前类所属的包；目录需要与包名保持一致
package com.su46proj.ai.test.model;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;

public class SpringAiApiTest {
    public static void main(String[] args) {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("未配置 OPENAI_API_KEY，本次跳过真实模型调用。");
            return;
        }
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .apiKey(apiKey)
                .completionsPath("/chat/completions")
                .build();
        ChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("glm-4.7")
                        .build())
                .build();
        try {
            String answer = chatModel.call("你好，请只回复：你是什么模型，模型号");
            System.out.println("模型回答" + answer);
        } catch (Exception e) {
            System.err.println("模型调用失败" + e.getClass().getSimpleName());
        }
    }
}
