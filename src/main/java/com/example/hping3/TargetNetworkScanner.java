package com.example.hping3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для сканирования целевых сетей с перебором всех адресов
 */
public class TargetNetworkScanner {
    
    private static final Logger logger = LoggerFactory.getLogger(TargetNetworkScanner.class);
    
    // Паттерны для валидации CIDR нотации
    private static final Pattern IPV4_CIDR_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)/([0-9]|[1-2][0-9]|3[0-2])$"
    );
    
    private static final Pattern IPV6_CIDR_PATTERN = Pattern.compile(
        "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}/([0-9]|[1-9][0-9]|1[0-2][0-8])$"
    );
    
    /**
     * Результат сканирования сети
     */
    public static class NetworkScanResult {
        private final String network;
        private final List<String> targets;
        private final boolean isIPv6;
        private final int totalHosts;
        
        public NetworkScanResult(String network, List<String> targets, boolean isIPv6, int totalHosts) {
            this.network = network;
            this.targets = targets;
            this.isIPv6 = isIPv6;
            this.totalHosts = totalHosts;
        }
        
        public String getNetwork() {
            return network;
        }
        
        public List<String> getTargets() {
            return targets;
        }
        
        public boolean isIPv6() {
            return isIPv6;
        }
        
        public int getTotalHosts() {
            return totalHosts;
        }
        
        public int getTargetCount() {
            return targets.size();
        }
        
        @Override
        public String toString() {
            return String.format("NetworkScanResult{network='%s', targets=%d/%d, isIPv6=%s}", 
                network, targets.size(), totalHosts, isIPv6);
        }
    }
    
    /**
     * Итератор для перебора IP адресов в сети
     */
    public static class NetworkIterator implements Iterator<String> {
        private final String network;
        private final boolean isIPv6;
        private final long maxHosts;
        private final long networkLong;
        private final long mask;
        private final long hostMask;
        private long currentHost;
        
        // Для IPv6
        private final BigInteger maxHostsBigInt;
        private final BigInteger networkBigInt;
        private final BigInteger maskBigInt;
        private final BigInteger hostMaskBigInt;
        private BigInteger currentHostBigInt;
        
        public NetworkIterator(String network) throws UnknownHostException {
            this.network = network;
            this.isIPv6 = isIPv6CIDR(network);
            
            String[] parts = network.split("/");
            String networkAddress = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);
            
            if (isIPv6) {
                Inet6Address inet6Network = (Inet6Address) InetAddress.getByName(networkAddress);
                byte[] networkBytes = inet6Network.getAddress();
                
                int hostBits = 128 - prefixLength;
                this.maxHostsBigInt = BigInteger.valueOf(2).pow(hostBits);
                this.networkBigInt = bytesToBigInteger(networkBytes);
                this.maskBigInt = BigInteger.valueOf(2).pow(prefixLength).subtract(BigInteger.ONE)
                    .shiftLeft(128 - prefixLength);
                this.hostMaskBigInt = BigInteger.valueOf(2).pow(hostBits).subtract(BigInteger.ONE);
                this.currentHostBigInt = BigInteger.ZERO;
                
                this.maxHosts = 0; // Не используется для IPv6
                this.networkLong = 0;
                this.mask = 0;
                this.hostMask = 0;
                this.currentHost = 0;
            } else {
                Inet4Address inet4Network = (Inet4Address) InetAddress.getByName(networkAddress);
                byte[] networkBytes = inet4Network.getAddress();
                
                int hostBits = 32 - prefixLength;
                this.maxHosts = (1L << hostBits) - 2; // -2 для network и broadcast
                this.networkLong = bytesToLong(networkBytes);
                this.mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;
                this.hostMask = 0xFFFFFFFFL >>> prefixLength;
                this.currentHost = 1; // Начинаем с первого хоста
                
                this.maxHostsBigInt = BigInteger.ZERO; // Не используется для IPv4
                this.networkBigInt = BigInteger.ZERO;
                this.maskBigInt = BigInteger.ZERO;
                this.hostMaskBigInt = BigInteger.ZERO;
                this.currentHostBigInt = BigInteger.ZERO;
            }
        }
        
        @Override
        public boolean hasNext() {
            if (isIPv6) {
                return currentHostBigInt.compareTo(maxHostsBigInt) < 0;
            } else {
                return currentHost <= maxHosts;
            }
        }
        
        @Override
        public String next() {
            try {
                if (isIPv6) {
                    return getNextIPv6();
                } else {
                    return getNextIPv4();
                }
            } catch (UnknownHostException e) {
                logger.error("Error generating next IP address", e);
                throw new RuntimeException("Failed to generate next IP address", e);
            }
        }
        
        private String getNextIPv4() throws UnknownHostException {
            long ipLong = (networkLong & mask) | (currentHost & hostMask);
            byte[] ipBytes = longToBytes(ipLong);
            Inet4Address ip = (Inet4Address) InetAddress.getByAddress(ipBytes);
            currentHost++;
            return ip.getHostAddress();
        }
        
        private String getNextIPv6() throws UnknownHostException {
            BigInteger ipBigInt = networkBigInt.and(maskBigInt).or(currentHostBigInt.and(hostMaskBigInt));
            byte[] ipBytes = bigIntegerToBytes(ipBigInt);
            Inet6Address ip = (Inet6Address) InetAddress.getByAddress(ipBytes);
            currentHostBigInt = currentHostBigInt.add(BigInteger.ONE);
            return ip.getHostAddress();
        }
    }
    
    /**
     * Сканирует сеть и возвращает все возможные целевые адреса
     */
    public static NetworkScanResult scanNetwork(String cidrRange) {
        if (cidrRange == null || cidrRange.trim().isEmpty()) {
            throw new IllegalArgumentException("CIDR range cannot be null or empty");
        }
        
        cidrRange = cidrRange.trim();
        
        if (!isValidCIDR(cidrRange)) {
            throw new IllegalArgumentException("Invalid CIDR format: " + cidrRange);
        }
        
        try {
            List<String> targets = new ArrayList<>();
            NetworkIterator iterator = new NetworkIterator(cidrRange);
            
            int count = 0;
            while (iterator.hasNext() && count < 10000) { // Ограничение для безопасности
                targets.add(iterator.next());
                count++;
            }
            
            boolean isIPv6 = isIPv6CIDR(cidrRange);
            int totalHosts = calculateTotalHosts(cidrRange, isIPv6);
            
            logger.info("Scanned network {}: found {} targets (total possible: {})", 
                cidrRange, targets.size(), totalHosts);
            
            return new NetworkScanResult(cidrRange, targets, isIPv6, totalHosts);
            
        } catch (Exception e) {
            logger.error("Error scanning network: " + cidrRange, e);
            throw new RuntimeException("Failed to scan network: " + cidrRange, e);
        }
    }
    
    /**
     * Сканирует сеть с ограничением по количеству адресов
     */
    public static NetworkScanResult scanNetwork(String cidrRange, int maxTargets) {
        if (maxTargets <= 0) {
            throw new IllegalArgumentException("Max targets must be positive");
        }
        
        NetworkScanResult result = scanNetwork(cidrRange);
        
        if (result.getTargets().size() > maxTargets) {
            List<String> limitedTargets = result.getTargets().subList(0, maxTargets);
            return new NetworkScanResult(result.getNetwork(), limitedTargets, 
                result.isIPv6(), result.getTotalHosts());
        }
        
        return result;
    }
    
    /**
     * Проверяет, является ли строка IPv4 CIDR нотацией
     */
    public static boolean isIPv4CIDR(String cidr) {
        return IPV4_CIDR_PATTERN.matcher(cidr).matches();
    }
    
    /**
     * Проверяет, является ли строка IPv6 CIDR нотацией
     */
    public static boolean isIPv6CIDR(String cidr) {
        return IPV6_CIDR_PATTERN.matcher(cidr).matches();
    }
    
    /**
     * Валидирует CIDR диапазон
     */
    public static boolean isValidCIDR(String cidr) {
        if (cidr == null || cidr.trim().isEmpty()) {
            return false;
        }
        
        return isIPv4CIDR(cidr) || isIPv6CIDR(cidr);
    }
    
    /**
     * Вычисляет общее количество хостов в сети
     */
    public static int calculateTotalHosts(String cidr, boolean isIPv6) {
        try {
            String[] parts = cidr.split("/");
            int prefixLength = Integer.parseInt(parts[1]);
            
            if (isIPv6) {
                int hostBits = 128 - prefixLength;
                // Для IPv6 возвращаем примерное количество (может быть очень большим)
                return hostBits > 64 ? Integer.MAX_VALUE : (int) Math.pow(2, hostBits);
            } else {
                int hostBits = 32 - prefixLength;
                if (hostBits <= 0) return 0;
                return (int) ((1L << hostBits) - 2); // -2 для network и broadcast
            }
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * Получает информацию о сети
     */
    public static String getNetworkInfo(String cidr) {
        if (!isValidCIDR(cidr)) {
            return "Invalid CIDR range";
        }
        
        try {
            boolean isIPv6 = isIPv6CIDR(cidr);
            int totalHosts = calculateTotalHosts(cidr, isIPv6);
            
            if (isIPv6) {
                String[] parts = cidr.split("/");
                int prefixLength = Integer.parseInt(parts[1]);
                int hostBits = 128 - prefixLength;
                return String.format("IPv6 network: %d host bits, 2^%d possible hosts", hostBits, hostBits);
            } else {
                return String.format("IPv4 network: %d possible hosts", totalHosts);
            }
        } catch (Exception e) {
            return "Error analyzing network: " + e.getMessage();
        }
    }
    
    // Вспомогательные методы для работы с байтами (скопированы из IPRangeGenerator)
    
    private static long bytesToLong(byte[] bytes) {
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = (result << 8) | (bytes[i] & 0xFF);
        }
        return result;
    }
    
    private static byte[] longToBytes(long value) {
        byte[] bytes = new byte[4];
        for (int i = 3; i >= 0; i--) {
            bytes[i] = (byte) (value & 0xFF);
            value >>= 8;
        }
        return bytes;
    }
    
    private static BigInteger bytesToBigInteger(byte[] bytes) {
        return new BigInteger(1, bytes);
    }
    
    private static byte[] bigIntegerToBytes(BigInteger value) {
        byte[] bytes = new byte[16];
        byte[] valueBytes = value.toByteArray();
        
        int startIndex = 16 - valueBytes.length;
        if (startIndex < 0) {
            startIndex = 0;
        }
        
        System.arraycopy(valueBytes, 0, bytes, startIndex, 
            Math.min(valueBytes.length, 16 - startIndex));
        
        return bytes;
    }
}
