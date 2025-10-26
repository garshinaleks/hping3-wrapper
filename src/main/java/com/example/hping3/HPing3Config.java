package com.example.hping3;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Класс конфигурации для hping3 команд
 */
public class HPing3Config {
    
    @JsonProperty("target")
    private String target;
    
    @JsonProperty("targetNetwork")
    private String targetNetwork;
    
    @JsonProperty("maxTargets")
    private Integer maxTargets;
    
    @JsonProperty("protocol")
    private String protocol = "tcp";
    
    @JsonProperty("port")
    private Integer port;
    
    @JsonProperty("count")
    private Integer count = 1;
    
    @JsonProperty("interval")
    private Integer interval = 1;
    
    @JsonProperty("packetSize")
    private Integer packetSize = 64;
    
    @JsonProperty("verbose")
    private Boolean verbose = false;
    
    @JsonProperty("fast")
    private Boolean fast = false;
    
    @JsonProperty("sourceIp")
    private String sourceIp;
    
    @JsonProperty("sourceIpRange")
    private String sourceIpRange;
    
    @JsonProperty("randomizeSource")
    private Boolean randomizeSource = false;
    
    @JsonProperty("sourcePort")
    private Integer sourcePort;
    
    @JsonProperty("ttl")
    private String ttl;
    
    @JsonProperty("tos")
    private String tos;
    
    @JsonProperty("syn")
    private Boolean syn = false;
    
    @JsonProperty("ack")
    private Boolean ack = false;
    
    @JsonProperty("fin")
    private Boolean fin = false;
    
    @JsonProperty("rst")
    private Boolean rst = false;
    
    @JsonProperty("psh")
    private Boolean psh = false;
    
    @JsonProperty("urg")
    private Boolean urg = false;
    
    // Конструкторы
    public HPing3Config() {}
    
    public HPing3Config(String target) {
        this.target = target;
    }
    
    // Геттеры и сеттеры
    public String getTarget() {
        return target;
    }
    
    public void setTarget(String target) {
        this.target = target;
    }
    
    public String getTargetNetwork() {
        return targetNetwork;
    }
    
    public void setTargetNetwork(String targetNetwork) {
        this.targetNetwork = targetNetwork;
    }
    
    public Integer getMaxTargets() {
        return maxTargets;
    }
    
    public void setMaxTargets(Integer maxTargets) {
        this.maxTargets = maxTargets;
    }
    
    public String getProtocol() {
        return protocol;
    }
    
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }
    
    public Integer getPort() {
        return port;
    }
    
    public void setPort(Integer port) {
        this.port = port;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
    
    public Integer getInterval() {
        return interval;
    }
    
    public void setInterval(Integer interval) {
        this.interval = interval;
    }
    
    public Integer getPacketSize() {
        return packetSize;
    }
    
    public void setPacketSize(Integer packetSize) {
        this.packetSize = packetSize;
    }
    
    public Boolean getVerbose() {
        return verbose;
    }
    
    public void setVerbose(Boolean verbose) {
        this.verbose = verbose;
    }
    
    public Boolean getFast() {
        return fast;
    }
    
    public void setFast(Boolean fast) {
        this.fast = fast;
    }
    
    public String getSourceIp() {
        return sourceIp;
    }
    
    public void setSourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
    }
    
    public String getSourceIpRange() {
        return sourceIpRange;
    }
    
    public void setSourceIpRange(String sourceIpRange) {
        this.sourceIpRange = sourceIpRange;
    }
    
    public Boolean getRandomizeSource() {
        return randomizeSource;
    }
    
    public void setRandomizeSource(Boolean randomizeSource) {
        this.randomizeSource = randomizeSource;
    }
    
    public Integer getSourcePort() {
        return sourcePort;
    }
    
    public void setSourcePort(Integer sourcePort) {
        this.sourcePort = sourcePort;
    }
    
    public String getTtl() {
        return ttl;
    }
    
    public void setTtl(String ttl) {
        this.ttl = ttl;
    }
    
    public String getTos() {
        return tos;
    }
    
    public void setTos(String tos) {
        this.tos = tos;
    }
    
    public Boolean getSyn() {
        return syn;
    }
    
    public void setSyn(Boolean syn) {
        this.syn = syn;
    }
    
    public Boolean getAck() {
        return ack;
    }
    
    public void setAck(Boolean ack) {
        this.ack = ack;
    }
    
    public Boolean getFin() {
        return fin;
    }
    
    public void setFin(Boolean fin) {
        this.fin = fin;
    }
    
    public Boolean getRst() {
        return rst;
    }
    
    public void setRst(Boolean rst) {
        this.rst = rst;
    }
    
    public Boolean getPsh() {
        return psh;
    }
    
    public void setPsh(Boolean psh) {
        this.psh = psh;
    }
    
    public Boolean getUrg() {
        return urg;
    }
    
    public void setUrg(Boolean urg) {
        this.urg = urg;
    }
    
    /**
     * Преобразует конфигурацию в команду hping3
     */
    public HPing3Command toCommand() {
        if ((target == null || target.isEmpty()) && (targetNetwork == null || targetNetwork.isEmpty())) {
            throw new IllegalArgumentException("Target or targetNetwork is required");
        }
        
        // Если указана целевая сеть, используем её, иначе используем target
        String commandTarget = (targetNetwork != null && !targetNetwork.isEmpty()) ? targetNetwork : target;
        HPing3Command command = new HPing3Command(commandTarget);
        
        if (protocol != null) {
            command.protocol(protocol);
        }
        
        if (port != null) {
            command.port(port);
        }
        
        if (count != null) {
            command.count(count);
        }
        
        if (interval != null) {
            command.interval(interval);
        }
        
        if (packetSize != null) {
            command.packetSize(packetSize);
        }
        
        if (verbose != null && verbose) {
            command.verbose();
        }
        
        if (fast != null && fast) {
            command.fast();
        }
        
        if (sourceIp != null) {
            command.sourceIp(sourceIp);
        }
        
        if (sourceIpRange != null) {
            command.sourceIpRange(sourceIpRange);
        }
        
        if (randomizeSource != null) {
            command.randomizeSource(randomizeSource);
        }
        
        if (sourcePort != null) {
            command.sourcePort(sourcePort);
        }
        
        if (ttl != null) {
            command.ttl(ttl);
        }
        
        if (tos != null) {
            command.tos(tos);
        }
        
        if (syn != null && syn) {
            command.syn();
        }
        
        if (ack != null && ack) {
            command.ack();
        }
        
        if (fin != null && fin) {
            command.fin();
        }
        
        if (rst != null && rst) {
            command.rst();
        }
        
        if (psh != null && psh) {
            command.psh();
        }
        
        if (urg != null && urg) {
            command.urg();
        }
        
        return command;
    }
    
    /**
     * Преобразует конфигурацию в MultiTargetCommand для сканирования сети
     */
    public MultiTargetCommand toMultiTargetCommand() {
        if (targetNetwork == null || targetNetwork.isEmpty()) {
            throw new IllegalArgumentException("TargetNetwork is required for multi-target scanning");
        }
        
        // Создаем базовую команду
        HPing3Command baseCommand = toCommand();
        
        // Создаем MultiTargetCommand
        if (maxTargets != null && maxTargets > 0) {
            return new MultiTargetCommand(baseCommand, targetNetwork, maxTargets);
        } else {
            return new MultiTargetCommand(baseCommand, targetNetwork);
        }
    }
    
    /**
     * Проверяет, является ли конфигурация сканированием сети
     */
    public boolean isNetworkScan() {
        return targetNetwork != null && !targetNetwork.isEmpty();
    }
    
    /**
     * Получает информацию о целях
     */
    public String getTargetInfo() {
        if (isNetworkScan()) {
            String info = "Network: " + targetNetwork;
            if (maxTargets != null && maxTargets > 0) {
                info += " (max " + maxTargets + " targets)";
            }
            return info;
        } else {
            return "Target: " + target;
        }
    }
}
