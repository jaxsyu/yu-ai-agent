//package com.yjx.yuaiagent.demo.invoke;
//
//import dev.langchain4j.community.model.dashscope.QwenChatModel;
//import dev.langchain4j.model.chat.ChatLanguageModel;
//
//public class LangChainAiInvoke {
//
//    public static void main(String[] args) {
//        ChatLanguageModel qwenModel = QwenChatModel.builder()
//                .apiKey(TestApiKey.API_KEY)
//                .modelName("qwen-max")
//                .build();
//        String answer = qwenModel.chat("hi ,我是于在游");
//        System.out.println(answer);
//    }
//}
