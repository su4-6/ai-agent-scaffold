package com.su46proj.ai.test.model;
import org.junit.Assert;
import org.junit.Test;

public class DeterministicChatModelTest {
    interface ChatModel{
        String chat(String question);
    }
    static class FakeChatModel implements ChatModel{
        @Override
        public String chat(String question){
            return "你好";
        }
    }
    @Test
    public void shouldGetFixedAnswerWithoutNetwork(){
        ChatModel model=new FakeChatModel();
        String answer= model.chat("你是谁");
        Assert.assertEquals("你好",answer);
    }
}
