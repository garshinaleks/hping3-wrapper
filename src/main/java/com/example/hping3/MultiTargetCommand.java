package com.example.hping3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для выполнения команд hping3 с множественными целями
 */
public class MultiTargetCommand {
    
    private static final Logger logger = LoggerFactory.getLogger(MultiTargetCommand.class);
    
    private final HPing3Command baseCommand;
    private final List<String> targets;
    private final boolean isNetworkScan;
    private final String networkDescription;
    
    public MultiTargetCommand(HPing3Command baseCommand, List<String> targets) {
        this.baseCommand = baseCommand;
        this.targets = new ArrayList<>(targets);
        this.isNetworkScan = false;
        this.networkDescription = null;
    }
    
    public MultiTargetCommand(HPing3Command baseCommand, String networkCidr) {
        this.baseCommand = baseCommand;
        this.targets = new ArrayList<>();
        this.isNetworkScan = true;
        this.networkDescription = networkCidr;
        
        // Сканируем сеть и получаем все целевые адреса
        try {
            TargetNetworkScanner.NetworkScanResult result = TargetNetworkScanner.scanNetwork(networkCidr);
            this.targets.addAll(result.getTargets());
            logger.info("Network scan completed: {} targets from {}", 
                result.getTargetCount(), networkCidr);
        } catch (Exception e) {
            logger.error("Failed to scan network: " + networkCidr, e);
            throw new RuntimeException("Failed to scan network: " + networkCidr, e);
        }
    }
    
    public MultiTargetCommand(HPing3Command baseCommand, String networkCidr, int maxTargets) {
        this.baseCommand = baseCommand;
        this.targets = new ArrayList<>();
        this.isNetworkScan = true;
        this.networkDescription = networkCidr;
        
        // Сканируем сеть с ограничением
        try {
            TargetNetworkScanner.NetworkScanResult result = TargetNetworkScanner.scanNetwork(networkCidr, maxTargets);
            this.targets.addAll(result.getTargets());
            logger.info("Network scan completed: {} targets from {} (limited to {})", 
                result.getTargetCount(), networkCidr, maxTargets);
        } catch (Exception e) {
            logger.error("Failed to scan network: " + networkCidr, e);
            throw new RuntimeException("Failed to scan network: " + networkCidr, e);
        }
    }
    
    /**
     * Создает команды для всех целей
     */
    public List<HPing3Command> buildCommands() {
        List<HPing3Command> commands = new ArrayList<>();
        
        for (String target : targets) {
            // Создаем новую команду для каждой цели
            HPing3Command command = createCommandForTarget(target);
            commands.add(command);
        }
        
        return commands;
    }
    
    /**
     * Создает команду для конкретной цели
     */
    private HPing3Command createCommandForTarget(String target) {
        // Создаем новую команду на основе базовой
        HPing3Command command = new HPing3Command(target);
        
        // Копируем все параметры из базовой команды
        copyCommandParameters(command);
        
        return command;
    }
    
    /**
     * Копирует параметры из базовой команды
     */
    private void copyCommandParameters(HPing3Command targetCommand) {
        // Используем рефлексию или создаем метод копирования в HPing3Command
        // Пока что создадим метод в HPing3Command для копирования параметров
        targetCommand.copyFrom(baseCommand);
    }
    
    /**
     * Получает информацию о команде
     */
    public String getCommandInfo() {
        if (isNetworkScan) {
            return String.format("Network scan: %s (%d targets)", 
                networkDescription, targets.size());
        } else {
            return String.format("Multi-target scan: %d targets", targets.size());
        }
    }
    
    /**
     * Получает список целей
     */
    public List<String> getTargets() {
        return new ArrayList<>(targets);
    }
    
    /**
     * Получает количество целей
     */
    public int getTargetCount() {
        return targets.size();
    }
    
    /**
     * Проверяет, является ли это сканированием сети
     */
    public boolean isNetworkScan() {
        return isNetworkScan;
    }
    
    /**
     * Получает описание сети
     */
    public String getNetworkDescription() {
        return networkDescription;
    }
    
    /**
     * Получает базовую команду
     */
    public HPing3Command getBaseCommand() {
        return baseCommand;
    }
    
    @Override
    public String toString() {
        return String.format("MultiTargetCommand{targets=%d, isNetworkScan=%s, network='%s'}", 
            targets.size(), isNetworkScan, networkDescription);
    }
}
