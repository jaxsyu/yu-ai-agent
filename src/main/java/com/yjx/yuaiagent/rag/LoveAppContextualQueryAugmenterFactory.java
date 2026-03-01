package com.yjx.yuaiagent.rag;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

public class LoveAppContextualQueryAugmenterFactory {
    public static ContextualQueryAugmenter createInstance(){
        PromptTemplate emptyContextpromptTemplate = new PromptTemplate("""
                {context}
                
                用户问题：{query}
                
                回答要求：
                1. 如果上下文为空或不包含恋爱内容，请回复：
                抱歉，我只能回答恋爱相关的问题，别的没办法帮到您哦，
                有问题可以联系我的Boss（程序员yu），他会继续完善我的能力的。
                
                2. 如果上下文包含恋爱内容，请基于上下文给出专业回答
                """);
        return ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .promptTemplate(emptyContextpromptTemplate)
                .build();
    }
}
