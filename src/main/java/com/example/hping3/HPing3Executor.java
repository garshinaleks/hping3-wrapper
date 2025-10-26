package com.example.hping3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Класс для выполнения команд hping3
 */
public class HPing3Executor {
    
    private static final Logger logger = LoggerFactory.getLogger(HPing3Executor.class);
    private static final int DEFAULT_TIMEOUT_SECONDS = 30;
    
    /**
     * Результат выполнения команды
     */
    public static class ExecutionResult {
        private final int exitCode;
        private final String output;
        private final String error;
        private final long executionTimeMs;
        
        public ExecutionResult(int exitCode, String output, String error, long executionTimeMs) {
            this.exitCode = exitCode;
            this.output = output;
            this.error = error;
            this.executionTimeMs = executionTimeMs;
        }
        
        public int getExitCode() {
            return exitCode;
        }
        
        public String getOutput() {
            return output;
        }
        
        public String getError() {
            return error;
        }
        
        public long getExecutionTimeMs() {
            return executionTimeMs;
        }
        
        public boolean isSuccess() {
            return exitCode == 0;
        }
        
        @Override
        public String toString() {
            return String.format("ExecutionResult{exitCode=%d, executionTime=%dms, success=%s}", 
                exitCode, executionTimeMs, isSuccess());
        }
    }
    
    /**
     * Выполняет команду hping3
     */
    public ExecutionResult execute(HPing3Command command) {
        return execute(command, DEFAULT_TIMEOUT_SECONDS);
    }
    
    /**
     * Выполняет команду hping3 с таймаутом
     */
    public ExecutionResult execute(HPing3Command command, int timeoutSeconds) {
        List<String> commandList = command.build();
        logger.info("Executing command: {}", String.join(" ", commandList));
        
        long startTime = System.currentTimeMillis();
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(commandList);
            processBuilder.redirectErrorStream(false);
            
            Process process = processBuilder.start();
            
            // Читаем вывод
            StringBuilder output = new StringBuilder();
            StringBuilder error = new StringBuilder();
            
            try (BufferedReader outputReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                
                // Запускаем потоки для чтения вывода и ошибок
                Thread outputThread = new Thread(() -> {
                    try {
                        String line;
                        while ((line = outputReader.readLine()) != null) {
                            output.append(line).append("\n");
                            logger.debug("Output: {}", line);
                        }
                    } catch (IOException e) {
                        logger.error("Error reading output", e);
                    }
                });
                
                Thread errorThread = new Thread(() -> {
                    try {
                        String line;
                        while ((line = errorReader.readLine()) != null) {
                            error.append(line).append("\n");
                            logger.debug("Error: {}", line);
                        }
                    } catch (IOException e) {
                        logger.error("Error reading error stream", e);
                    }
                });
                
                outputThread.start();
                errorThread.start();
                
                // Ждем завершения процесса с таймаутом
                boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
                
                if (!finished) {
                    logger.warn("Command timed out after {} seconds, destroying process", timeoutSeconds);
                    process.destroyForcibly();
                    return new ExecutionResult(-1, output.toString(), 
                        "Command timed out after " + timeoutSeconds + " seconds", 
                        System.currentTimeMillis() - startTime);
                }
                
                // Ждем завершения потоков чтения
                outputThread.join(1000);
                errorThread.join(1000);
                
                int exitCode = process.exitValue();
                long executionTime = System.currentTimeMillis() - startTime;
                
                logger.info("Command completed with exit code: {}, execution time: {}ms", exitCode, executionTime);
                
                return new ExecutionResult(exitCode, output.toString(), error.toString(), executionTime);
                
            }
            
        } catch (IOException e) {
            logger.error("Failed to execute command", e);
            return new ExecutionResult(-1, "", "Failed to execute command: " + e.getMessage(), 
                System.currentTimeMillis() - startTime);
        } catch (InterruptedException e) {
            logger.error("Command execution was interrupted", e);
            Thread.currentThread().interrupt();
            return new ExecutionResult(-1, "", "Command execution was interrupted: " + e.getMessage(), 
                System.currentTimeMillis() - startTime);
        }
    }
    
    /**
     * Проверяет доступность hping3
     */
    public boolean isHPing3Available() {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("hping3", "--version");
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            logger.warn("hping3 is not available: {}", e.getMessage());
            return false;
        }
    }
}
