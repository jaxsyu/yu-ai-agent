package com.yjx.yuaiagent.agent;


import cn.hutool.core.util.StrUtil;
import com.yjx.yuaiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * 抽象的基础Agent类，用于管理Agent的状态和执行流程。具体的Agent实现可以继承这个类，并实现自己的执行逻辑。
 *
 *提供状态转换、内存管理和基于步骤的执行循环（Agent Loop）的基本功能
 * 子类必须实现step（）
 */
@Data
@Slf4j
public abstract class BaseAgent {

    //核心属性
    private String name;

    //提示词
    private String systemPrompt;
    private String nextStepPrompt;

    //状态
    private AgentState state = AgentState.IDEL;

    //执行控制
    private int maxSteps = 10;
    private int currentStep = 0;

    //LLM
    private ChatClient chatClient;

    //memory(需自主维护会话上下文)
    private List<Message> messageList = new ArrayList<>();

    public String run(String userPrompt){
        //1.基础校验
        if(this.state != AgentState.IDEL){
            throw new RuntimeException("Cannot run agent that is not in IDLE state: " + this.state);
        }
        if(StrUtil.isBlank(userPrompt)){
            throw new RuntimeException("Cannot run agent with empty user prompt");
        }
        //2.执行，更改状态
        state = AgentState.RUNNING;
        //记录消息上下文，添加用户输入到消息列表
        messageList.add(new UserMessage(userPrompt));
        //保存结果列表
        List<String> results = new ArrayList<>();
        try {
            for(int i = 0; i < maxSteps && state != AgentState.FINISHED; i++){
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Executing step {}/{}", stepNumber, maxSteps);
                //单步执行
                String stepResult = step();
                String result = "strp" + stepNumber + stepResult;
                results.add(result);
            }
            //检查是否达到最大步骤限制
            if(currentStep >= maxSteps){
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps (" + maxSteps + ")");
            }
            return String.join("\n", results);
        }
        catch (Exception e){
            state = AgentState.ERROR;
            log.error("Error agent execution" + e);
            return "执行错误: " + e.getMessage();
        }
        finally {
            //3，清理资源
            this.cleanup();
        }

    }


    /**
     * 执行单个步骤
     * @return 步骤执行结果，供下一步使用
     */
    public abstract String step();


    /**
     * 清理资源
     */
    protected void cleanup(){
        //子类可以重写该方法来清理资源
    }

}
