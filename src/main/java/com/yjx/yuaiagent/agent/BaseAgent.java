package com.yjx.yuaiagent.agent;


import cn.hutool.core.util.StrUtil;
import com.yjx.yuaiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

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
                String result = "step" + stepNumber + stepResult;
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
     * Agent流式执行版本，适用于需要实时输出结果的场景
     * @param userPrompt
     * @return
     */
    public SseEmitter runStream(String userPrompt){
        //创建SseEmitter，设置超时时间
        SseEmitter sseEmitter = new SseEmitter(300000L);
        //使用线程异步处理，避免阻塞主线程
        CompletableFuture.runAsync(() -> {
            //1.基础校验
            try {
                if(this.state != AgentState.IDEL){
                    sseEmitter.send("错误，无法从当前状态运行Agent: " + this.state);
                    sseEmitter.complete();
                    return;
                }
                if(StrUtil.isBlank(userPrompt)){
                    sseEmitter.send("错误，不能用空提示词运行Agent");
                    sseEmitter.complete();
                    return;
                }
            } catch (Exception e) {
                sseEmitter.completeWithError(e);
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
                    String result = "step" + stepNumber + stepResult;
                    //发送每一步的结果
                    sseEmitter.send(result);
                }
                //检查是否达到最大步骤限制
                if(currentStep >= maxSteps){
                    state = AgentState.FINISHED;
                    sseEmitter.send("执行结束: 达到最大步骤限制 (" + maxSteps + ")");
                }
                //正常完成
                sseEmitter.complete();
            }
            catch (Exception e){
                state = AgentState.ERROR;
                log.error("Agent执行失败" + e);
                try {
                    sseEmitter.send("执行错误: " + e.getMessage());
                    sseEmitter.complete();
                } catch (IOException ex) {
                    sseEmitter.completeWithError(ex);
                }
            }
            finally {
                //3，清理资源
                this.cleanup();
            }
        });

        //设置超时和完成回调
        sseEmitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanup();
            log.warn("Agent SSE connection timed out");
        });

        sseEmitter.onCompletion(() -> {
            if(this.state == AgentState.RUNNING){
                this.state = AgentState.FINISHED;
            }
            this.cleanup();
            log.info("Agent SSE connection completed");
        });

        return sseEmitter;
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
