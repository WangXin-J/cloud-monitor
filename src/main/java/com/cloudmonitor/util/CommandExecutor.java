package com.cloudmonitor.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

@Component
public class CommandExecutor {
    
    private static final Logger logger = LoggerFactory.getLogger(CommandExecutor.class);
    
    /**
     * 执行系统命令
     */
    public String executeCommand(String command) {
        try {
            logger.debug("执行命令: {}", command);
            
            ProcessBuilder processBuilder;
            
            // Windows系统处理
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                // Windows系统使用cmd.exe
                processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
            } else {
                // Linux/Unix系统使用/bin/sh
                processBuilder = new ProcessBuilder("/bin/sh", "-c", command);
            }
            
            Process process = processBuilder.start();
            
            // 读取输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            // 读取错误输出
            StringBuilder error = new StringBuilder();
            try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), Charset.defaultCharset()))) {
                String line;
                while ((line = errorReader.readLine()) != null) {
                    error.append(line).append("\n");
                }
            }
            
            // 等待进程完成
            int exitCode = process.waitFor();
            
            if (exitCode != 0) {
                logger.warn("命令执行失败，退出码: {}，命令: {}", exitCode, command);
                if (error.length() > 0) {
                    logger.warn("错误输出: {}", error.toString());
                }
                // 对于非零退出码，仍然返回输出，因为某些命令可能输出有用信息
            }
            
            String result = output.toString().trim();
            logger.debug("命令执行成功，输出长度: {}", result.length());
            return result;
            
        } catch (Exception e) {
            logger.error("执行命令失败: {}", command, e);
            throw new RuntimeException("执行命令失败: " + command, e);
        }
    }
}