package com.yjx.yuaiagent.agent;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * ReAct（Reasoning and Acting）模式的Agent抽象类
 * 实现了思考-行动模式的单步step方法，具体的思考（think）和行动（act）逻辑由子类实现
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{

    /**
     * 处理当前状态，决定是否需要行动
     * @return true表示需要行动，false表示不需要行动
     */
    public abstract boolean think();


    /**
     * 执行行动
     * @return 返回行动结果
     */
    public abstract String act();

    @Override
    public String step(){
        try {
            boolean shouldAct = think();
            if(!shouldAct){
                return "思考完成，无需行动";
            }
            return act();
        } catch (Exception e) {
            //记录异常
            e.printStackTrace();
            return "步骤执行错误：" + e.getMessage();
        }
    }
}
