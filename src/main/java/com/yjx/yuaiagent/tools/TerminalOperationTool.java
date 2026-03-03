package com.yjx.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 本地 Mac 终端操作工具（仅用于开发测试）
 */
public class TerminalOperationTool {

    // 允许的命令白名单（主命令）
    private static final Set<String> ALLOWED_COMMANDS = Set.of(
            "ls", "pwd", "whoami", "date", "echo", "cat", "mkdir", "touch"
    );

    @Tool(description = "Execute a safe terminal command on local Mac machine")
    public String executeCommand(
            @ToolParam(description = "Terminal command to execute") String command) {

        try {

            // 基础非法字符过滤（防止链式攻击）
            if (command.contains("&&") ||
                    command.contains("|") ||
                    command.contains(";") ||
                    command.contains(">") ||
                    command.contains("<") ||
                    command.contains("rm") ||
                    command.contains("shutdown") ||
                    command.contains("reboot")) {

                return "Command contains illegal or dangerous operations.";
            }

            // 提取主命令
            String baseCommand = command.trim().split("\\s+")[0];

            if (!ALLOWED_COMMANDS.contains(baseCommand)) {
                return "Command not allowed for security reasons.";
            }

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "/bin/zsh", "-c", command
            );

            // 限制执行目录为当前用户目录
            processBuilder.directory(new File(System.getProperty("user.home")));

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            // 限制执行时间（最多5秒）
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);

            if (!finished) {
                process.destroy();
                return "Command execution timed out.";
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");

                // 限制输出长度（防止 token 爆炸）
                if (output.length() > 3000) {
                    output.append("\n(Output truncated)");
                    break;
                }
            }

            return output.toString();

        } catch (Exception e) {
            return "Error executing command: " + e.getMessage();
        }
    }
}
