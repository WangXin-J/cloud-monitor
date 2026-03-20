package com.cloudmonitor.controller;

import com.cloudmonitor.model.ApiResponse;
import com.cloudmonitor.model.SystemMetrics;
import com.cloudmonitor.model.DiskMetrics;
import com.cloudmonitor.model.NetworkMetrics;
import com.cloudmonitor.service.MetricsCollectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsController.class);
    
    @Autowired
    private MetricsCollectorService metricsCollectorService;
    
    /**
     * 获取实时系统指标
     */
    @GetMapping("/system")
    public ApiResponse<SystemMetrics> getSystemMetrics() {
        try {
            SystemMetrics metrics = metricsCollectorService.collectSystemMetrics();
            if (metrics != null) {
                logger.info("成功获取系统指标: CPU={}, 内存={}", 
                    metrics.getCpuUsage(), metrics.getMemoryUsage());
                return ApiResponse.success("系统指标获取成功", metrics);
            } else {
                return ApiResponse.error("系统指标采集失败");
            }
        } catch (Exception e) {
            logger.error("获取系统指标失败", e);
            return ApiResponse.error("获取系统指标失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取实时磁盘指标
     */
    @GetMapping("/disk")
    public ApiResponse<List<DiskMetrics>> getDiskMetrics() {
        try {
            List<DiskMetrics> diskMetrics = metricsCollectorService.collectDiskMetrics();
            logger.info("成功获取磁盘指标，共{}个挂载点", diskMetrics.size());
            return ApiResponse.success("磁盘指标获取成功", diskMetrics);
        } catch (Exception e) {
            logger.error("获取磁盘指标失败", e);
            return ApiResponse.error("获取磁盘指标失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取实时网络指标
     */
    @GetMapping("/network")
    public ApiResponse<List<NetworkMetrics>> getNetworkMetrics() {
        try {
            List<NetworkMetrics> networkMetrics = metricsCollectorService.collectNetworkMetrics();
            logger.info("成功获取网络指标，共{}个网络接口", networkMetrics.size());
            return ApiResponse.success("网络指标获取成功", networkMetrics);
        } catch (Exception e) {
            logger.error("获取网络指标失败", e);
            return ApiResponse.error("获取网络指标失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有实时指标
     */
    @GetMapping("/all")
    public ApiResponse<Map<String, Object>> getAllMetrics() {
        try {
            Map<String, Object> allMetrics = new HashMap<>();
            
            // 采集系统指标
            SystemMetrics systemMetrics = metricsCollectorService.collectSystemMetrics();
            allMetrics.put("system", systemMetrics);
            
            // 采集磁盘指标
            List<DiskMetrics> diskMetrics = metricsCollectorService.collectDiskMetrics();
            allMetrics.put("disk", diskMetrics);
            
            // 采集网络指标
            List<NetworkMetrics> networkMetrics = metricsCollectorService.collectNetworkMetrics();
            allMetrics.put("network", networkMetrics);
            
            // 添加时间戳
            allMetrics.put("timestamp", LocalDateTime.now());
            
            logger.info("成功获取所有实时指标");
            return ApiResponse.success("所有指标获取成功", allMetrics);
        } catch (Exception e) {
            logger.error("获取所有指标失败", e);
            return ApiResponse.error("获取所有指标失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统信息
     */
    @GetMapping("/system-info")
    public ApiResponse<Map<String, String>> getSystemInfo() {
        try {
            Map<String, String> systemInfo = new HashMap<>();
            
            // 获取基本的系统信息
            systemInfo.put("osName", System.getProperty("os.name"));
            systemInfo.put("osVersion", System.getProperty("os.version"));
            systemInfo.put("osArch", System.getProperty("os.arch"));
            systemInfo.put("javaVersion", System.getProperty("java.version"));
            systemInfo.put("javaVendor", System.getProperty("java.vendor"));
            systemInfo.put("availableProcessors", String.valueOf(Runtime.getRuntime().availableProcessors()));
            systemInfo.put("totalMemory", String.valueOf(Runtime.getRuntime().totalMemory() / 1024 / 1024) + " MB");
            systemInfo.put("freeMemory", String.valueOf(Runtime.getRuntime().freeMemory() / 1024 / 1024) + " MB");
            systemInfo.put("maxMemory", String.valueOf(Runtime.getRuntime().maxMemory() / 1024 / 1024) + " MB");
            
            logger.info("成功获取系统信息");
            return ApiResponse.success("系统信息获取成功", systemInfo);
        } catch (Exception e) {
            logger.error("获取系统信息失败", e);
            return ApiResponse.error("获取系统信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取健康状态
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> getHealthStatus() {
        try {
            Map<String, Object> healthStatus = new HashMap<>();
            
            // 检查系统指标
            SystemMetrics systemMetrics = metricsCollectorService.collectSystemMetrics();
            if (systemMetrics != null) {
                healthStatus.put("cpuStatus", systemMetrics.getCpuUsage() < 80 ? "healthy" : "warning");
                healthStatus.put("memoryStatus", systemMetrics.getMemoryUsage() < 80 ? "healthy" : "warning");
                healthStatus.put("loadStatus", systemMetrics.getLoadAverage() < 5.0 ? "healthy" : "warning");
            } else {
                healthStatus.put("systemStatus", "unknown");
            }
            
            // 检查磁盘状态
            List<DiskMetrics> diskMetrics = metricsCollectorService.collectDiskMetrics();
            boolean diskHealthy = true;
            for (DiskMetrics disk : diskMetrics) {
                if (disk.getUsage() > 90) {
                    diskHealthy = false;
                    break;
                }
            }
            healthStatus.put("diskStatus", diskHealthy ? "healthy" : "warning");
            
            // 总体健康状态
            boolean overallHealthy = healthStatus.values().stream()
                .allMatch(status -> "healthy".equals(status));
            healthStatus.put("overallStatus", overallHealthy ? "healthy" : "warning");
            
            healthStatus.put("timestamp", LocalDateTime.now());
            
            logger.info("成功获取健康状态: {}", overallHealthy ? "healthy" : "warning");
            return ApiResponse.success("健康状态获取成功", healthStatus);
        } catch (Exception e) {
            logger.error("获取健康状态失败", e);
            return ApiResponse.error("获取健康状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取服务状态
     */
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> getServiceStatus() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("service", "cloud-monitor");
            status.put("status", "running");
            status.put("timestamp", LocalDateTime.now());
            status.put("version", "1.0.0");
            status.put("uptime", getUptime());
            
            logger.info("成功获取服务状态");
            return ApiResponse.success("服务状态获取成功", status);
        } catch (Exception e) {
            logger.error("获取服务状态失败", e);
            return ApiResponse.error("获取服务状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取运行时间
     */
    private String getUptime() {
        try {
            // 获取JVM启动时间
            long uptime = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            long uptimeInSeconds = uptime / 1000;
            
            long hours = uptimeInSeconds / 3600;
            long minutes = (uptimeInSeconds % 3600) / 60;
            long seconds = uptimeInSeconds % 60;
            
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } catch (Exception e) {
            return "00:00:00";
        }
    }
}