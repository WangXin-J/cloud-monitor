package com.cloudmonitor.config;

import com.cloudmonitor.service.MetricsCollectorService;
import com.cloudmonitor.service.MetricsStorageService;
import com.cloudmonitor.service.AlertService;
import com.cloudmonitor.model.SystemMetrics;
import com.cloudmonitor.model.DiskMetrics;
import com.cloudmonitor.model.NetworkMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableScheduling
public class SchedulingConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(SchedulingConfig.class);
    
    @Autowired
    private MetricsCollectorService metricsCollectorService;
    
    @Autowired
    private MetricsStorageService metricsStorageService;
    
    @Autowired
    private AlertService alertService;
    
    @Value("${monitor.collect-interval:5}")
    private int collectInterval;
    
    @Value("${monitor.store-interval:60}")
    private int storeInterval;
    
    @Value("${monitor.alert-interval:30}")
    private int alertInterval;
    
    // 数据采集计数器
    private int collectCounter = 0;
    
    /**
     * 定时采集系统指标
     * 每5秒执行一次（可配置）
     */
    @Scheduled(fixedDelayString = "${monitor.collect-interval:5000}")
    public void collectSystemMetrics() {
        try {
            logger.debug("开始采集系统指标...");
            
            // 采集系统指标
            SystemMetrics systemMetrics = metricsCollectorService.collectSystemMetrics();
            if (systemMetrics != null) {
                logger.debug("系统指标采集完成: CPU={}, 内存={}", 
                    systemMetrics.getCpuUsage(), systemMetrics.getMemoryUsage());
                
                // 检查告警
                alertService.checkSystemAlerts(systemMetrics);
            }
            
        } catch (Exception e) {
            logger.error("采集系统指标失败", e);
        }
    }
    
    /**
     * 定时采集磁盘指标
     * 每30秒执行一次
     */
    @Scheduled(fixedDelay = 30000)
    public void collectDiskMetrics() {
        try {
            logger.debug("开始采集磁盘指标...");
            
            // 采集磁盘指标
            List<DiskMetrics> diskMetrics = metricsCollectorService.collectDiskMetrics();
            if (diskMetrics != null && !diskMetrics.isEmpty()) {
                logger.debug("磁盘指标采集完成，共{}个挂载点", diskMetrics.size());
                
                // 检查告警
                alertService.checkDiskAlerts(diskMetrics);
            }
            
        } catch (Exception e) {
            logger.error("采集磁盘指标失败", e);
        }
    }
    
    /**
     * 定时采集网络指标
     * 每30秒执行一次
     */
    @Scheduled(fixedDelay = 30000)
    public void collectNetworkMetrics() {
        try {
            logger.debug("开始采集网络指标...");
            
            // 采集网络指标
            List<NetworkMetrics> networkMetrics = metricsCollectorService.collectNetworkMetrics();
            if (networkMetrics != null && !networkMetrics.isEmpty()) {
                logger.debug("网络指标采集完成，共{}个网络接口", networkMetrics.size());
                
                // 检查告警
                alertService.checkNetworkAlerts(networkMetrics);
            }
            
        } catch (Exception e) {
            logger.error("采集网络指标失败", e);
        }
    }
    
    /**
     * 定时生成系统报告
     * 每天早上8点执行
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void generateSystemReport() {
        try {
            logger.info("开始生成系统报告...");
            
            // 这里可以添加生成系统报告的逻辑
            // 例如：统计过去24小时的系统状态，发送邮件报告等
            
            logger.info("系统报告生成完成");
            
        } catch (Exception e) {
            logger.error("生成系统报告失败", e);
        }
    }
}