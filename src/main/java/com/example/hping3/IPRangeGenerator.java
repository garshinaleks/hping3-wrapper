package com.example.hping3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для генерации случайных IP адресов из указанных диапазонов
 */
public class IPRangeGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(IPRangeGenerator.class);
    private static final Random random = new Random();
    
    // Паттерны для валидации CIDR нотации
    private static final Pattern IPV4_CIDR_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)/([0-9]|[1-2][0-9]|3[0-2])$"
    );
    
    private static final Pattern IPV6_CIDR_PATTERN = Pattern.compile(
        "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}/([0-9]|[1-9][0-9]|1[0-2][0-8])$"
    );
    
    /**
     * Результат генерации IP адреса
     */
    public static class IPGenerationResult {
        private final String ipAddress;
        private final boolean isIPv6;
        private final String originalRange;
        
        public IPGenerationResult(String ipAddress, boolean isIPv6, String originalRange) {
            this.ipAddress = ipAddress;
            this.isIPv6 = isIPv6;
            this.originalRange = originalRange;
        }
        
        public String getIpAddress() {
            return ipAddress;
        }
        
        public boolean isIPv6() {
            return isIPv6;
        }
        
        public String getOriginalRange() {
            return originalRange;
        }
        
        @Override
        public String toString() {
            return String.format("IPGenerationResult{ip='%s', isIPv6=%s, range='%s'}", 
                ipAddress, isIPv6, originalRange);
        }
    }
    
    /**
     * Генерирует случайный IP адрес из указанного диапазона
     */
    public static IPGenerationResult generateRandomIP(String cidrRange) {
        if (cidrRange == null || cidrRange.trim().isEmpty()) {
            throw new IllegalArgumentException("CIDR range cannot be null or empty");
        }
        
        cidrRange = cidrRange.trim();
        
        try {
            if (isIPv4CIDR(cidrRange)) {
                return generateRandomIPv4(cidrRange);
            } else if (isIPv6CIDR(cidrRange)) {
                return generateRandomIPv6(cidrRange);
            } else {
                throw new IllegalArgumentException("Invalid CIDR format: " + cidrRange);
            }
        } catch (Exception e) {
            logger.error("Error generating random IP from range: " + cidrRange, e);
            throw new RuntimeException("Failed to generate random IP from range: " + cidrRange, e);
        }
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
     * Генерирует случайный IPv4 адрес из диапазона
     */
    private static IPGenerationResult generateRandomIPv4(String cidrRange) throws UnknownHostException {
        String[] parts = cidrRange.split("/");
        String networkAddress = parts[0];
        int prefixLength = Integer.parseInt(parts[1]);
        
        Inet4Address network = (Inet4Address) InetAddress.getByName(networkAddress);
        byte[] networkBytes = network.getAddress();
        
        // Вычисляем количество хостов в сети
        int hostBits = 32 - prefixLength;
        if (hostBits <= 0) {
            throw new IllegalArgumentException("Invalid prefix length for IPv4: " + prefixLength);
        }
        
        // Генерируем случайный хост
        long maxHosts = (1L << hostBits) - 2; // -2 для network и broadcast адресов
        if (maxHosts <= 0) {
            throw new IllegalArgumentException("No valid hosts in range: " + cidrRange);
        }
        
        long randomHost = random.nextLong() % (maxHosts + 1);
        if (randomHost < 0) randomHost = -randomHost;
        
        // Создаем IP адрес
        long networkLong = bytesToLong(networkBytes);
        long mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;
        long hostMask = 0xFFFFFFFFL >>> prefixLength;
        
        long ipLong = (networkLong & mask) | (randomHost & hostMask);
        byte[] ipBytes = longToBytes(ipLong);
        
        Inet4Address randomIP = (Inet4Address) InetAddress.getByAddress(ipBytes);
        
        logger.debug("Generated random IPv4: {} from range: {}", randomIP.getHostAddress(), cidrRange);
        
        return new IPGenerationResult(randomIP.getHostAddress(), false, cidrRange);
    }
    
    /**
     * Генерирует случайный IPv6 адрес из диапазона
     */
    private static IPGenerationResult generateRandomIPv6(String cidrRange) throws UnknownHostException {
        String[] parts = cidrRange.split("/");
        String networkAddress = parts[0];
        int prefixLength = Integer.parseInt(parts[1]);
        
        Inet6Address network = (Inet6Address) InetAddress.getByName(networkAddress);
        byte[] networkBytes = network.getAddress();
        
        // Вычисляем количество хостов в сети
        int hostBits = 128 - prefixLength;
        if (hostBits <= 0) {
            throw new IllegalArgumentException("Invalid prefix length for IPv6: " + prefixLength);
        }
        
        // Генерируем случайный хост
        BigInteger maxHosts = BigInteger.valueOf(2).pow(hostBits);
        if (maxHosts.compareTo(BigInteger.ZERO) <= 0) {
            throw new IllegalArgumentException("No valid hosts in range: " + cidrRange);
        }
        
        BigInteger randomHost = new BigInteger(hostBits, random);
        
        // Создаем IP адрес
        BigInteger networkBigInt = bytesToBigInteger(networkBytes);
        BigInteger mask = BigInteger.valueOf(2).pow(prefixLength).subtract(BigInteger.ONE)
            .shiftLeft(128 - prefixLength);
        BigInteger hostMask = BigInteger.valueOf(2).pow(hostBits).subtract(BigInteger.ONE);
        
        BigInteger ipBigInt = networkBigInt.and(mask).or(randomHost.and(hostMask));
        byte[] ipBytes = bigIntegerToBytes(ipBigInt);
        
        Inet6Address randomIP = (Inet6Address) InetAddress.getByAddress(ipBytes);
        
        logger.debug("Generated random IPv6: {} from range: {}", randomIP.getHostAddress(), cidrRange);
        
        return new IPGenerationResult(randomIP.getHostAddress(), true, cidrRange);
    }
    
    /**
     * Преобразует массив байтов в long для IPv4
     */
    private static long bytesToLong(byte[] bytes) {
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = (result << 8) | (bytes[i] & 0xFF);
        }
        return result;
    }
    
    /**
     * Преобразует long в массив байтов для IPv4
     */
    private static byte[] longToBytes(long value) {
        byte[] bytes = new byte[4];
        for (int i = 3; i >= 0; i--) {
            bytes[i] = (byte) (value & 0xFF);
            value >>= 8;
        }
        return bytes;
    }
    
    /**
     * Преобразует массив байтов в BigInteger для IPv6
     */
    private static BigInteger bytesToBigInteger(byte[] bytes) {
        return new BigInteger(1, bytes);
    }
    
    /**
     * Преобразует BigInteger в массив байтов для IPv6
     */
    private static byte[] bigIntegerToBytes(BigInteger value) {
        byte[] bytes = new byte[16];
        byte[] valueBytes = value.toByteArray();
        
        // Копируем байты с выравниванием по правому краю
        int startIndex = 16 - valueBytes.length;
        if (startIndex < 0) {
            startIndex = 0;
        }
        
        System.arraycopy(valueBytes, 0, bytes, startIndex, 
            Math.min(valueBytes.length, 16 - startIndex));
        
        return bytes;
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
     * Получает информацию о диапазоне
     */
    public static String getRangeInfo(String cidr) {
        if (!isValidCIDR(cidr)) {
            return "Invalid CIDR range";
        }
        
        try {
            String[] parts = cidr.split("/");
            int prefixLength = Integer.parseInt(parts[1]);
            
            if (isIPv4CIDR(cidr)) {
                int hostBits = 32 - prefixLength;
                long maxHosts = (1L << hostBits) - 2;
                return String.format("IPv4 range: %d host bits, %d possible hosts", hostBits, maxHosts);
            } else {
                int hostBits = 128 - prefixLength;
                return String.format("IPv6 range: %d host bits, 2^%d possible hosts", hostBits, hostBits);
            }
        } catch (Exception e) {
            return "Error analyzing range: " + e.getMessage();
        }
    }
}
