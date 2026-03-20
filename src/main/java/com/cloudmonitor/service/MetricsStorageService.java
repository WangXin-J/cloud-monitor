package com.cloudmonitor.service;

import com.cloudmonitor.entity.AlertHistoryEntity;
import com.cloudmonitor.entity.DiskMetricsEntity;
import com.cloudmonitor.entity.SystemMetricsEntity;
import com.cloudmonitor.repository.AlertHistoryRepository;
import com.cloudmonitor.repository.DiskMetricsRepository;
import com.cloudmonitor.repository.SystemMetricsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MetricsStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsStorageService.class);
    
    @Autowired
    private SystemMetricsRepository systemMetricsRepository;
    
    @Autowired
    private DiskMetricsRepository diskMetricsRepository;
    
    @Autowired
    private AlertHistoryRepository alertHistoryRepository;
    
    @Value("${monitor.store-interval:60}")
    private int storeInterval; // 数据存储间隔（秒）
    
    private LocalDateTime lastSystemMetricsStoreTime;
    private LocalDateTime lastDiskMetricsStoreTime;
    
    /**
     * 存储系统指标数据
     */
    public void storeSystemMetrics(SystemMetricsEntity metrics) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // 检查是否需要存储（根据存储间隔）
            if (lastSystemMetricsStoreTime != null && 
                ChronoUnit.SECONDS.between(lastSystemMetricsStoreTime, now) < storeInterval) {
                return;
            }
            
            systemMetricsRepository.save(metrics);
            lastSystemMetricsStoreTime = now;
            
            logger.debug("System metrics stored successfully");
            
        } catch (Exception e) {
            logger.error("Failed to store system metrics", e);
        }
    }
    
    /**
     * 存储磁盘指标数据
     */
    public void storeDiskMetrics(List<DiskMetricsEntity> diskMetrics) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // 检查是否需要存储（根据存储间隔）
            if (lastDiskMetricsStoreTime != null && 
                ChronoUnit.SECONDS.between(lastDiskMetricsStoreTime, now) < storeInterval) {
                return;
            }
            
            diskMetricsRepository.saveAll(diskMetrics);
            lastDiskMetricsStoreTime = now;
            
            logger.debug("Disk metrics stored successfully");
            
        } catch (Exception e) {
            logger.error("Failed to store disk metrics", e);
        }
    }
    
    /**
     * 存储告警历史
     */
    public void storeAlertHistory(AlertHistoryEntity alertHistory) {
        try {
            alertHistoryRepository.save(alertHistory);
            logger.debug("Alert history stored successfully");
        } catch (Exception e) {
            logger.error("Failed to store alert history", e);
        }
    }
    
    /**
     * 获取最新的系统指标
     */
    public SystemMetricsEntity getLatestSystemMetrics() {
        try {
            List<SystemMetricsEntity> allMetrics = systemMetricsRepository.findAll();
            return allMetrics.isEmpty() ? null : allMetrics.get(allMetrics.size() - 1);
        } catch (Exception e) {
            logger.error("Failed to get latest system metrics", e);
            return null;
        }
    }
    
    /**
     * 获取数据概览
     */
    public String getDataOverview() {
        try {
            long systemMetricsCount = systemMetricsRepository.count();
            long diskMetricsCount = diskMetricsRepository.count();
            long alertHistoryCount = alertHistoryRepository.count();
            
            return String.format("System metrics: %d, Disk metrics: %d, Alert history: %d", 
                systemMetricsCount, diskMetricsCount, alertHistoryCount);
        } catch (Exception e) {
            logger.error("获取数据概览失败", e);
            return "Error getting data overview";
        }
    }
}