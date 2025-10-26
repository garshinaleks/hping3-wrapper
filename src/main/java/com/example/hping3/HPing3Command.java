package com.example.hping3;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для построения команд hping3
 */
public class HPing3Command {
    
    private String target;
    private String protocol = "tcp";
    private int port = 80;
    private int count = 1;
    private int interval = 1;
    private int packetSize = 64;
    private boolean verbose = false;
    private boolean fast = false;
    private String sourceIp;
    private String sourceIpRange;  // CIDR диапазон для source IP
    private int sourcePort;
    private String ttl;
    private String tos;
    private boolean syn = false;
    private boolean ack = false;
    private boolean fin = false;
    private boolean rst = false;
    private boolean psh = false;
    private boolean urg = false;
    private boolean randomizeSource = false;  // Флаг для рандомизации source IP
    
    public HPing3Command(String target) {
        this.target = target;
    }
    
    public HPing3Command protocol(String protocol) {
        this.protocol = protocol;
        return this;
    }
    
    public HPing3Command port(int port) {
        this.port = port;
        return this;
    }
    
    public HPing3Command count(int count) {
        this.count = count;
        return this;
    }
    
    public HPing3Command interval(int interval) {
        this.interval = interval;
        return this;
    }
    
    public HPing3Command packetSize(int packetSize) {
        this.packetSize = packetSize;
        return this;
    }
    
    public HPing3Command verbose() {
        this.verbose = true;
        return this;
    }
    
    public HPing3Command fast() {
        this.fast = true;
        return this;
    }
    
    public HPing3Command sourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
        return this;
    }
    
    public HPing3Command sourceIpRange(String sourceIpRange) {
        this.sourceIpRange = sourceIpRange;
        return this;
    }
    
    public HPing3Command randomizeSource() {
        this.randomizeSource = true;
        return this;
    }
    
    public HPing3Command randomizeSource(boolean randomize) {
        this.randomizeSource = randomize;
        return this;
    }
    
    public HPing3Command sourcePort(int sourcePort) {
        this.sourcePort = sourcePort;
        return this;
    }
    
    public HPing3Command ttl(String ttl) {
        this.ttl = ttl;
        return this;
    }
    
    public HPing3Command tos(String tos) {
        this.tos = tos;
        return this;
    }
    
    public HPing3Command syn() {
        this.syn = true;
        return this;
    }
    
    public HPing3Command ack() {
        this.ack = true;
        return this;
    }
    
    public HPing3Command fin() {
        this.fin = true;
        return this;
    }
    
    public HPing3Command rst() {
        this.rst = true;
        return this;
    }
    
    public HPing3Command psh() {
        this.psh = true;
        return this;
    }
    
    public HPing3Command urg() {
        this.urg = true;
        return this;
    }
    
    /**
     * Строит команду hping3
     */
    public List<String> build() {
        List<String> command = new ArrayList<>();
        command.add("hping3");
        
        // Протокол
        if (StringUtils.isNotBlank(protocol)) {
            command.add("-" + protocol);
        }
        
        // Порт
        if (port > 0) {
            command.add("-p");
            command.add(String.valueOf(port));
        }
        
        // Количество пакетов
        if (count > 0) {
            command.add("-c");
            command.add(String.valueOf(count));
        }
        
        // Интервал
        if (interval > 0) {
            command.add("-i");
            command.add(String.valueOf(interval));
        }
        
        // Размер пакета
        if (packetSize > 0) {
            command.add("-d");
            command.add(String.valueOf(packetSize));
        }
        
        // Флаги
        if (verbose) {
            command.add("-V");
        }
        
        if (fast) {
            command.add("-F");
        }
        
        // IP источника
        String actualSourceIp = getActualSourceIp();
        if (StringUtils.isNotBlank(actualSourceIp)) {
            command.add("-a");
            command.add(actualSourceIp);
        }
        
        // Порт источника
        if (sourcePort > 0) {
            command.add("-s");
            command.add(String.valueOf(sourcePort));
        }
        
        // TTL
        if (StringUtils.isNotBlank(ttl)) {
            command.add("-t");
            command.add(ttl);
        }
        
        // TOS
        if (StringUtils.isNotBlank(tos)) {
            command.add("-T");
            command.add(tos);
        }
        
        // TCP флаги
        if (syn) {
            command.add("-S");
        }
        if (ack) {
            command.add("-A");
        }
        if (fin) {
            command.add("-F");
        }
        if (rst) {
            command.add("-R");
        }
        if (psh) {
            command.add("-P");
        }
        if (urg) {
            command.add("-U");
        }
        
        // Целевой хост
        command.add(target);
        
        return command;
    }
    
    /**
     * Получает актуальный source IP (либо фиксированный, либо случайный из диапазона)
     */
    private String getActualSourceIp() {
        if (StringUtils.isNotBlank(sourceIp)) {
            return sourceIp;
        }
        
        if (StringUtils.isNotBlank(sourceIpRange) && randomizeSource) {
            try {
                IPRangeGenerator.IPGenerationResult result = IPRangeGenerator.generateRandomIP(sourceIpRange);
                return result.getIpAddress();
            } catch (Exception e) {
                // В случае ошибки возвращаем null, чтобы не сломать команду
                return null;
            }
        }
        
        return null;
    }
    
    /**
     * Получает информацию о source IP диапазоне
     */
    public String getSourceIpInfo() {
        if (StringUtils.isNotBlank(sourceIp)) {
            return "Fixed IP: " + sourceIp;
        }
        
        if (StringUtils.isNotBlank(sourceIpRange)) {
            if (randomizeSource) {
                return "Random from range: " + sourceIpRange + " (" + IPRangeGenerator.getRangeInfo(sourceIpRange) + ")";
            } else {
                return "Range specified but not randomized: " + sourceIpRange;
            }
        }
        
        return "No source IP specified";
    }
    
    /**
     * Копирует параметры из другой команды
     */
    public HPing3Command copyFrom(HPing3Command other) {
        this.protocol = other.protocol;
        this.port = other.port;
        this.count = other.count;
        this.interval = other.interval;
        this.packetSize = other.packetSize;
        this.verbose = other.verbose;
        this.fast = other.fast;
        this.sourceIp = other.sourceIp;
        this.sourceIpRange = other.sourceIpRange;
        this.sourcePort = other.sourcePort;
        this.ttl = other.ttl;
        this.tos = other.tos;
        this.syn = other.syn;
        this.ack = other.ack;
        this.fin = other.fin;
        this.rst = other.rst;
        this.psh = other.psh;
        this.urg = other.urg;
        this.randomizeSource = other.randomizeSource;
        return this;
    }
    
    @Override
    public String toString() {
        return String.join(" ", build());
    }
}
