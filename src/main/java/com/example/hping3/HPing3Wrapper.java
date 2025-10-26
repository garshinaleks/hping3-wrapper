package com.example.hping3;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Основной класс приложения для работы с hping3
 */
public class HPing3Wrapper {
    
    private static final Logger logger = LoggerFactory.getLogger(HPing3Wrapper.class);
    private final HPing3Executor executor;
    private final ObjectMapper objectMapper;
    
    public HPing3Wrapper() {
        this.executor = new HPing3Executor();
        this.objectMapper = new ObjectMapper();
    }
    
    public static void main(String[] args) {
        HPing3Wrapper wrapper = new HPing3Wrapper();
        
        if (args.length == 0) {
            wrapper.runInteractiveMode();
        } else {
            wrapper.runCommandLineMode(args);
        }
    }
    
    /**
     * Интерактивный режим работы
     */
    private void runInteractiveMode() {
        logger.info("Starting HPing3 Wrapper in interactive mode");
        
        if (!executor.isHPing3Available()) {
            logger.error("hping3 is not available. Please install hping3 first.");
            System.exit(1);
        }
        
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== HPing3 Wrapper ===");
            System.out.println("1. TCP SYN scan");
            System.out.println("2. TCP ACK scan");
            System.out.println("3. UDP scan");
            System.out.println("4. ICMP ping");
            System.out.println("5. Custom command");
            System.out.println("6. Load from config file");
            System.out.println("7. Scan with random source IP range");
            System.out.println("8. Scan target network (all hosts)");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1:
                        runTCPSynScan(scanner);
                        break;
                    case 2:
                        runTCPAckScan(scanner);
                        break;
                    case 3:
                        runUDPScan(scanner);
                        break;
                    case 4:
                        runICMPPing(scanner);
                        break;
                    case 5:
                        runCustomCommand(scanner);
                        break;
                    case 6:
                        runFromConfigFile(scanner);
                        break;
                    case 7:
                        runRandomSourceScan(scanner);
                        break;
                    case 8:
                        runTargetNetworkScan(scanner);
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            } catch (Exception e) {
                logger.error("Error in interactive mode", e);
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }
    
    /**
     * Режим командной строки
     */
    private void runCommandLineMode(String[] args) {
        logger.info("Starting HPing3 Wrapper in command line mode");
        
        if (!executor.isHPing3Available()) {
            logger.error("hping3 is not available. Please install hping3 first.");
            System.exit(1);
        }
        
        try {
            if (args.length >= 2) {
                String target = args[0];
                String commandType = args[1];
                
                HPing3Command command = createCommandFromArgs(target, commandType, Arrays.copyOfRange(args, 2, args.length));
                executeAndDisplayResult(command);
            } else {
                System.out.println("Usage: java -jar hping3-wrapper.jar <target> <command_type> [options]");
                System.out.println("Command types: syn, ack, udp, icmp, custom");
                System.exit(1);
            }
        } catch (Exception e) {
            logger.error("Error in command line mode", e);
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private void runTCPSynScan(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter port (default 80): ");
        String portStr = scanner.nextLine();
        int port = portStr.isEmpty() ? 80 : Integer.parseInt(portStr);
        System.out.print("Enter count (default 1): ");
        String countStr = scanner.nextLine();
        int count = countStr.isEmpty() ? 1 : Integer.parseInt(countStr);
        
        HPing3Command command = new HPing3Command(target)
            .protocol("tcp")
            .port(port)
            .count(count)
            .syn()
            .verbose();
        
        executeAndDisplayResult(command);
    }
    
    private void runTCPAckScan(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter port (default 80): ");
        String portStr = scanner.nextLine();
        int port = portStr.isEmpty() ? 80 : Integer.parseInt(portStr);
        System.out.print("Enter count (default 1): ");
        String countStr = scanner.nextLine();
        int count = countStr.isEmpty() ? 1 : Integer.parseInt(countStr);
        
        HPing3Command command = new HPing3Command(target)
            .protocol("tcp")
            .port(port)
            .count(count)
            .ack()
            .verbose();
        
        executeAndDisplayResult(command);
    }
    
    private void runUDPScan(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter port (default 53): ");
        String portStr = scanner.nextLine();
        int port = portStr.isEmpty() ? 53 : Integer.parseInt(portStr);
        System.out.print("Enter count (default 1): ");
        String countStr = scanner.nextLine();
        int count = countStr.isEmpty() ? 1 : Integer.parseInt(countStr);
        
        HPing3Command command = new HPing3Command(target)
            .protocol("udp")
            .port(port)
            .count(count)
            .verbose();
        
        executeAndDisplayResult(command);
    }
    
    private void runICMPPing(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter count (default 4): ");
        String countStr = scanner.nextLine();
        int count = countStr.isEmpty() ? 4 : Integer.parseInt(countStr);
        System.out.print("Enter interval in seconds (default 1): ");
        String intervalStr = scanner.nextLine();
        int interval = intervalStr.isEmpty() ? 1 : Integer.parseInt(intervalStr);
        
        HPing3Command command = new HPing3Command(target)
            .protocol("icmp")
            .count(count)
            .interval(interval)
            .verbose();
        
        executeAndDisplayResult(command);
    }
    
    private void runCustomCommand(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter protocol (tcp/udp/icmp): ");
        String protocol = scanner.nextLine();
        System.out.print("Enter port (optional): ");
        String portStr = scanner.nextLine();
        System.out.print("Enter count: ");
        String countStr = scanner.nextLine();
        System.out.print("Enter additional options (space-separated): ");
        String options = scanner.nextLine();
        
        HPing3Command command = new HPing3Command(target)
            .protocol(protocol)
            .count(Integer.parseInt(countStr))
            .verbose();
        
        if (!portStr.isEmpty()) {
            command.port(Integer.parseInt(portStr));
        }
        
        executeAndDisplayResult(command);
    }
    
    private void runFromConfigFile(Scanner scanner) {
        System.out.print("Enter config file path: ");
        String configPath = scanner.nextLine();
        
        try {
            HPing3Config config = objectMapper.readValue(new File(configPath), HPing3Config.class);
            
            if (config.isNetworkScan()) {
                System.out.println("Config info: " + config.getTargetInfo());
                System.out.print("Proceed with network scan? (y/n): ");
                String confirm = scanner.nextLine();
                if (!confirm.toLowerCase().startsWith("y")) {
                    System.out.println("Network scan cancelled.");
                    return;
                }
                
                MultiTargetCommand multiCommand = config.toMultiTargetCommand();
                executeMultiTargetCommand(multiCommand);
            } else {
                HPing3Command command = config.toCommand();
                executeAndDisplayResult(command);
            }
        } catch (IOException e) {
            logger.error("Error loading config file", e);
            System.out.println("Error loading config file: " + e.getMessage());
        }
    }
    
    private void runRandomSourceScan(Scanner scanner) {
        System.out.print("Enter target IP: ");
        String target = scanner.nextLine();
        System.out.print("Enter protocol (tcp/udp/icmp): ");
        String protocol = scanner.nextLine();
        System.out.print("Enter port (optional): ");
        String portStr = scanner.nextLine();
        System.out.print("Enter count: ");
        String countStr = scanner.nextLine();
        System.out.print("Enter source IP range (CIDR, e.g., 192.168.0.0/24): ");
        String sourceRange = scanner.nextLine();
        
        if (!IPRangeGenerator.isValidCIDR(sourceRange)) {
            System.out.println("Invalid CIDR range format!");
            return;
        }
        
        System.out.println("Range info: " + IPRangeGenerator.getRangeInfo(sourceRange));
        
        HPing3Command command = new HPing3Command(target)
            .protocol(protocol)
            .count(Integer.parseInt(countStr))
            .sourceIpRange(sourceRange)
            .randomizeSource(true)
            .verbose();
        
        if (!portStr.isEmpty()) {
            command.port(Integer.parseInt(portStr));
        }
        
        // Показываем информацию о source IP
        System.out.println("Source IP: " + command.getSourceIpInfo());
        
        executeAndDisplayResult(command);
    }
    
    private void runTargetNetworkScan(Scanner scanner) {
        System.out.print("Enter target network (CIDR, e.g., 192.168.0.0/24): ");
        String targetNetwork = scanner.nextLine();
        
        if (!TargetNetworkScanner.isValidCIDR(targetNetwork)) {
            System.out.println("Invalid CIDR range format!");
            return;
        }
        
        System.out.println("Network info: " + TargetNetworkScanner.getNetworkInfo(targetNetwork));
        
        System.out.print("Enter protocol (tcp/udp/icmp): ");
        String protocol = scanner.nextLine();
        System.out.print("Enter port (optional): ");
        String portStr = scanner.nextLine();
        System.out.print("Enter count per target: ");
        String countStr = scanner.nextLine();
        System.out.print("Enter max targets to scan (0 for all): ");
        String maxTargetsStr = scanner.nextLine();
        
        int maxTargets = 0;
        if (!maxTargetsStr.isEmpty()) {
            maxTargets = Integer.parseInt(maxTargetsStr);
        }
        
        // Создаем базовую команду
        HPing3Command baseCommand = new HPing3Command("dummy") // Будет заменен в MultiTargetCommand
            .protocol(protocol)
            .count(Integer.parseInt(countStr))
            .verbose();
        
        if (!portStr.isEmpty()) {
            baseCommand.port(Integer.parseInt(portStr));
        }
        
        // Создаем MultiTargetCommand
        MultiTargetCommand multiCommand;
        if (maxTargets > 0) {
            multiCommand = new MultiTargetCommand(baseCommand, targetNetwork, maxTargets);
        } else {
            multiCommand = new MultiTargetCommand(baseCommand, targetNetwork);
        }
        
        System.out.println("Command info: " + multiCommand.getCommandInfo());
        System.out.println("Total targets: " + multiCommand.getTargetCount());
        
        // Подтверждение
        System.out.print("Proceed with network scan? (y/n): ");
        String confirm = scanner.nextLine();
        if (!confirm.toLowerCase().startsWith("y")) {
            System.out.println("Network scan cancelled.");
            return;
        }
        
        executeMultiTargetCommand(multiCommand);
    }
    
    private HPing3Command createCommandFromArgs(String target, String commandType, String[] options) {
        HPing3Command command = new HPing3Command(target);
        
        switch (commandType.toLowerCase()) {
            case "syn":
                command.protocol("tcp").syn().verbose();
                break;
            case "ack":
                command.protocol("tcp").ack().verbose();
                break;
            case "udp":
                command.protocol("udp").verbose();
                break;
            case "icmp":
                command.protocol("icmp").verbose();
                break;
            case "custom":
                // Для custom команды ожидаем дополнительные параметры
                break;
            default:
                throw new IllegalArgumentException("Unknown command type: " + commandType);
        }
        
        // Парсим дополнительные опции
        for (int i = 0; i < options.length; i++) {
            switch (options[i]) {
                case "-p":
                    if (i + 1 < options.length) {
                        command.port(Integer.parseInt(options[++i]));
                    }
                    break;
                case "-c":
                    if (i + 1 < options.length) {
                        command.count(Integer.parseInt(options[++i]));
                    }
                    break;
                case "-i":
                    if (i + 1 < options.length) {
                        command.interval(Integer.parseInt(options[++i]));
                    }
                    break;
                case "-d":
                    if (i + 1 < options.length) {
                        command.packetSize(Integer.parseInt(options[++i]));
                    }
                    break;
            }
        }
        
        return command;
    }
    
    private void executeAndDisplayResult(HPing3Command command) {
        System.out.println("\nExecuting: " + command.toString());
        System.out.println("Source IP: " + command.getSourceIpInfo());
        System.out.println("=" + "=".repeat(50));
        
        HPing3Executor.ExecutionResult result = executor.execute(command);
        
        System.out.println("Exit Code: " + result.getExitCode());
        System.out.println("Execution Time: " + result.getExecutionTimeMs() + "ms");
        System.out.println("Success: " + result.isSuccess());
        
        if (!result.getOutput().isEmpty()) {
            System.out.println("\nOutput:");
            System.out.println(result.getOutput());
        }
        
        if (!result.getError().isEmpty()) {
            System.out.println("\nError:");
            System.out.println(result.getError());
        }
        
        System.out.println("=" + "=".repeat(50));
    }
    
    private void executeMultiTargetCommand(MultiTargetCommand multiCommand) {
        System.out.println("\nExecuting network scan: " + multiCommand.getCommandInfo());
        System.out.println("=" + "=".repeat(60));
        
        List<HPing3Command> commands = multiCommand.buildCommands();
        int totalCommands = commands.size();
        int successCount = 0;
        int failureCount = 0;
        long totalTime = 0;
        
        System.out.println("Starting scan of " + totalCommands + " targets...");
        System.out.println();
        
        for (int i = 0; i < commands.size(); i++) {
            HPing3Command command = commands.get(i);
            System.out.printf("[%d/%d] Scanning %s... ", i + 1, totalCommands, command.toString().split(" ")[command.toString().split(" ").length - 1]);
            
            long startTime = System.currentTimeMillis();
            HPing3Executor.ExecutionResult result = executor.execute(command);
            long executionTime = System.currentTimeMillis() - startTime;
            totalTime += executionTime;
            
            if (result.isSuccess()) {
                successCount++;
                System.out.printf("✓ (%dms)\n", executionTime);
            } else {
                failureCount++;
                System.out.printf("✗ (%dms) - Exit code: %d\n", executionTime, result.getExitCode());
            }
            
            // Небольшая пауза между командами
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        System.out.println();
        System.out.println("=" + "=".repeat(60));
        System.out.println("Network scan completed!");
        System.out.println("Total targets: " + totalCommands);
        System.out.println("Successful: " + successCount);
        System.out.println("Failed: " + failureCount);
        System.out.println("Total time: " + totalTime + "ms");
        System.out.println("Average time per target: " + (totalTime / totalCommands) + "ms");
        System.out.println("=" + "=".repeat(60));
    }
}
